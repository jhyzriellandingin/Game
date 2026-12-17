package controller;

import java.util.ArrayList;
import java.util.List;
import model.Attack;
import model.Config;
import model.Derived;
import model.Enemy;
import model.Item;
import model.Phase;
import model.Player;
import util.Dice;

/**
 * Runs one fight turn by turn. Every action returns a list of beats (lines of text,
 * some with a d20 value) that the screen plays back slowly.
 * The player always acts first, then the enemy answers.
 */
public class CombatEngine {

    public enum Outcome { ONGOING, WON, DEAD, FLED }

    // One step of a turn: a line of text, the d20 that was rolled (or -1), and HP after it happened.
    public static class Beat {
        public final String text;
        public final int die;
        public final boolean playerSide;
        public final int playerHp;
        public final int enemyHp;

        public Beat(String text, int die, boolean playerSide, int playerHp, int enemyHp) {
            this.text = text;
            this.die = die;
            this.playerSide = playerSide;
            this.playerHp = playerHp;
            this.enemyHp = enemyHp;
        }
    }

    public static class TurnResult {
        public final List<Beat> beats = new ArrayList<>();
        public Outcome outcome = Outcome.ONGOING;
    }

    private final Player player;
    private final Enemy enemy;
    private final DataCatalog catalog;
    private final Config config;
    private final Dice dice;

    public CombatEngine(Player player, Enemy enemy, DataCatalog catalog, Dice dice) {
        this.player = player;
        this.enemy = enemy;
        this.catalog = catalog;
        this.config = catalog.getConfig();
        this.dice = dice;
    }

    private Phase phase() {
        return Phase.of(player.getClock(), config.stepsPerPhase);
    }

    private void say(TurnResult result, String text, int die, boolean playerSide) {
        result.beats.add(new Beat(text, die, playerSide, Math.max(0, player.getHp()), enemy.getHp()));
    }

    // Extra damage from special gear such as the Sunblade, Moonfang Dagger and Tide Charm.
    private int specialDamage(Derived d) {
        int bonus = 0;
        Phase phase = phase();
        Item[] pieces = {d.weapon, d.accessory};

        for (Item piece : pieces) {
            if (piece == null) {
                continue;
            }
            if (piece.special.equals("SUN") && enemy.getType().equals("Dark")) {
                bonus += phase == Phase.DAY ? 4 : 2;
            } else if (piece.special.equals("MOON") && phase == Phase.NIGHT) {
                bonus += 2;
            } else if (piece.special.equals("TIDE") && enemy.getType().equals("Aquatic")) {
                bonus += 2;
            }
        }
        return bonus;
    }

    public TurnResult attack(Attack attack) {
        TurnResult result = new TurnResult();
        Derived d = StatCalculator.compute(player, catalog);
        int roll = dice.d20();
        int bonus;
        int total;
        int targetAc;
        int damage = 0;
        int special;
        boolean hit;
        boolean crit;
        StringBuilder text = new StringBuilder();

        bonus = d.attackBonus + config.typeToHit(attack.type) + attack.toHit + (player.isElixirActive() ? 1 : 0);
        total = roll + bonus;
        targetAc = enemy.getAc() - attack.ignoreAc;
        hit = roll != 1 && (roll == 20 || total >= targetAc);
        crit = hit && roll >= attack.critMin;
        text.append("You use ").append(attack.name).append(" (").append(attack.type).append("). d20: ")
            .append(roll).append(" ").append(TimeEffects.sign(bonus)).append(" = ").append(total)
            .append(" vs AC ").append(targetAc).append(". ");
        if (hit) {
            damage = dice.roll(d.weaponDie);
            if (crit) {
                damage += dice.roll(d.weaponDie);
            }
            special = specialDamage(d);
            damage += d.damageFlat + config.typeDamage(attack.type) + attack.damage + special;
            damage = Math.max(1, damage);
            enemy.setHp(enemy.getHp() - damage);
            text.append(crit ? "CRITICAL HIT for " : "HIT for ").append(damage).append(" damage")
                .append(special > 0 ? " (gear bonus +" + special + ")" : "").append(crit ? "!" : ".");
        } else if (roll == 1) {
            text.append("Natural 1, a clumsy miss.");
        } else {
            text.append("MISS.");
        }
        say(result, text.toString(), roll, true);
        if (enemy.isDead()) {
            say(result, enemy.getName() + " is defeated!", -1, true);
            result.outcome = Outcome.WON;
            return result;
        }
        if (hit && attack.weaken > 0) {
            enemy.setWeakenTurns(Math.max(enemy.getWeakenTurns(), attack.weaken));
            say(result, enemy.getName() + " is shaken: -2 attack for " + attack.weaken + " turn(s).", -1, true);
        }
        enemyTurn(result);
        return result;
    }

    public TurnResult useConsumable(Item item) {
        TurnResult result = new TurnResult();
        Derived d = StatCalculator.compute(player, catalog);
        int heal;
        int before;

        if (!player.removeOne(item.id)) {
            say(result, "You have no " + item.name + ".", -1, true);
            return result;
        }
        if (item.effect.equals("heal")) {
            heal = config.potionHealBase + config.potionHealPerFloor * player.getFloor();
            before = player.getHp();
            player.setHp(Math.min(d.maxHp, player.getHp() + heal));
            say(result, "You drink a " + item.name + " and recover " + (player.getHp() - before) + " HP.", -1, true);
        } else {
            player.setElixirActive(true);
            say(result, "You drink a " + item.name + ". Your aim sharpens: +1 to attack rolls this fight.", -1, true);
        }
        enemyTurn(result);
        return result;
    }

    public TurnResult flee() {
        TurnResult result = new TurnResult();
        Derived d = StatCalculator.compute(player, catalog);
        int roll = dice.d20();
        int total = roll + d.dexMod;

        if (enemy.isBoss()) {
            say(result, "There is no escape from a boss!", -1, true);
            return result;
        }
        if (total >= config.fleeDc) {
            say(result, "You try to flee. d20: " + roll + " " + TimeEffects.sign(d.dexMod) + " = " + total
                + " vs DC " + config.fleeDc + ". You slip away!", roll, true);
            result.outcome = Outcome.FLED;
            return result;
        }
        say(result, "You try to flee. d20: " + roll + " " + TimeEffects.sign(d.dexMod) + " = " + total
            + " vs DC " + config.fleeDc + ". You are caught!", roll, true);
        enemyTurn(result);
        return result;
    }

    private void enemyTurn(TurnResult result) {
        int strikes;
        int heal;

        enemy.setTurnCount(enemy.getTurnCount() + 1);
        strikes = (enemy.has("double") && enemy.getTurnCount() % 3 == 0) ? 2 : 1;
        if (strikes == 2) {
            say(result, enemy.getName() + " moves in a blur and strikes twice!", -1, false);
        }
        for (int i = 0; i < strikes; i++) {
            enemyStrike(result);
            if (player.getHp() <= 0) {
                playerDown(result);
                return;
            }
        }
        if (enemy.getWeakenTurns() > 0) {
            enemy.setWeakenTurns(enemy.getWeakenTurns() - 1);
        }
        if (player.getPoisonTurns() > 0) {
            player.setHp(player.getHp() - 2);
            player.setPoisonTurns(player.getPoisonTurns() - 1);
            say(result, "Poison burns you for 2 damage.", -1, false);
            if (player.getHp() <= 0) {
                playerDown(result);
                return;
            }
        }
        if (enemy.has("regen")) {
            heal = (int) Math.ceil(0.05 * enemy.getMaxHp());
            if (enemy.getHp() < enemy.getMaxHp()) {
                enemy.setHp(enemy.getHp() + heal);
                say(result, enemy.getName() + " regenerates " + heal + " HP.", -1, false);
            }
        }
    }

    private void playerDown(TurnResult result) {
        say(result, "You collapse. The dungeon claims another adventurer...", -1, false);
        result.outcome = Outcome.DEAD;
    }

    private void enemyStrike(TurnResult result) {
        Derived d = StatCalculator.compute(player, catalog);
        Phase phase = phase();
        int roll = dice.d20();
        int timeAttack = TimeEffects.attackMod(enemy.getType(), enemy.isBoss(), phase);
        int timeDamage = TimeEffects.damageMod(enemy.getType(), enemy.isBoss(), phase);
        int weakened = enemy.getWeakenTurns() > 0 ? -2 : 0;
        int bonus = enemy.getAttackBonus() + timeAttack + weakened;
        int total = roll + bonus;
        int damage;
        boolean hit = roll != 1 && (roll == 20 || total >= d.ac);
        boolean crit = hit && roll == 20;
        StringBuilder text = new StringBuilder();

        text.append(enemy.getName()).append(" attacks. d20: ").append(roll).append(" ").append(TimeEffects.sign(bonus));
        if (timeAttack != 0 || weakened != 0) {
            text.append(" (");
            if (timeAttack != 0) {
                text.append(phase.getLabel().toLowerCase()).append(" ").append(TimeEffects.sign(timeAttack));
            }
            if (weakened != 0) {
                text.append(timeAttack != 0 ? ", " : "").append("shaken -2");
            }
            text.append(")");
        }
        text.append(" = ").append(total).append(" vs your AC ").append(d.ac).append(". ");
        if (hit) {
            damage = dice.roll(enemy.getDie());
            if (crit) {
                damage += dice.roll(enemy.getDie());
            }
            damage += timeDamage;
            if (enemy.has("enrage") && enemy.getHp() * 2 < enemy.getMaxHp()) {
                damage += 2;
                text.append("Enraged! ");
            }
            damage = Math.max(1, damage);
            player.setHp(player.getHp() - damage);
            text.append(crit ? "CRITICAL HIT for " : "HIT for ").append(damage).append(" damage")
                .append(timeDamage != 0 ? " (" + phase.getLabel().toLowerCase() + " " + TimeEffects.sign(timeDamage) + ")" : "")
                .append(crit ? "!" : ".");
            if (enemy.has("poison")) {
                player.setPoisonTurns(3);
                text.append(" You are poisoned!");
            }
        } else if (roll == 1) {
            text.append("Natural 1, it stumbles and misses.");
        } else {
            text.append("MISS.");
        }
        say(result, text.toString(), roll, false);
    }
}
