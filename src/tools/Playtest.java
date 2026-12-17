package tools;

import controller.AccountStore;
import controller.CombatEngine;
import controller.DataCatalog;
import controller.GameSession;
import controller.ShopEntry;
import controller.WinReport;
import java.util.EnumMap;
import java.util.Map;
import java.util.Random;
import model.Account;
import model.Attack;
import model.Derived;
import model.Enemy;
import model.Item;
import model.Player;
import model.RoleData;
import model.Slot;
import model.Stat;
import util.Dice;

/**
 * Plays the real game engine with no window, using a simple automatic player,
 * to check that the numbers are balanced.
 * Run: java -cp out tools.Playtest [runsPerRole]
 */
public class Playtest {

    static class Result {
        boolean cleared;
        int floorReached;
        int levelAtEnd;
        String killer = "";
    }

    private static Dice dice;

    public static void main(String[] args) throws Exception {
        int runs = args.length > 0 ? Integer.parseInt(args[0]) : 1000;
        DataCatalog catalog = DataCatalog.load();
        int[] deathByFloor;
        int clears;
        int totalLevel;
        Result result;
        Map<String, Integer> killers;

        AccountStore.disabled = true;
        dice = new Dice(new Random(12345));
        for (String role : catalog.getRoleNames()) {
            deathByFloor = new int[12];
            clears = 0;
            totalLevel = 0;
            killers = new java.util.TreeMap<>();
            for (int i = 0; i < runs; i++) {
                result = playOne(catalog, role);
                if (result.cleared) {
                    clears++;
                } else {
                    deathByFloor[result.floorReached]++;
                    killers.merge(result.killer, 1, Integer::sum);
                }
                totalLevel += result.levelAtEnd;
            }
            System.out.printf("%-8s clears %5.1f%%  avg end level %.1f%n", role, 100.0 * clears / runs, (double) totalLevel / runs);
            System.out.print("   deaths by floor 1..10: ");
            for (int f = 1; f <= 10; f++) {
                System.out.print(String.format("%4.1f%% ", 100.0 * deathByFloor[f] / runs));
            }
            System.out.println();
            if (args.length > 1) {
                System.out.println("   killers: " + killers);
            }
        }
    }

    static Result playOne(DataCatalog catalog, String role) {
        Account account = new Account("playtest", "x");
        RoleData data = catalog.getRole(role);
        EnumMap<Stat, Integer> stats = new EnumMap<>(data.stats);
        GameSession session = GameSession.startNew(account, catalog, dice, "Tester", role, stats);
        Result result = new Result();
        Player player = session.getPlayer();
        Enemy enemy;
        CombatEngine.TurnResult turn;
        WinReport report;
        boolean fled;

        while (true) {
            enemy = session.currentEnemy();
            fled = false;
            while (true) {
                turn = takeTurn(session, enemy);
                if (turn.outcome == CombatEngine.Outcome.DEAD) {
                    result.floorReached = player.getFloor();
                    result.levelAtEnd = player.getLevel();
                    result.killer = enemy.isBoss() ? "BOSS f" + enemy.getFloor() : enemy.getName();
                    return result;
                }
                if (turn.outcome == CombatEngine.Outcome.FLED) {
                    fled = true;
                    break;
                }
                if (turn.outcome == CombatEngine.Outcome.WON) {
                    break;
                }
            }
            if (fled) {
                session.afterFlee();
                continue;
            }
            report = session.resolveWin();
            if (report.victory) {
                result.cleared = true;
                result.floorReached = 10;
                result.levelAtEnd = player.getLevel();
                return result;
            }
            afterWin(session);
            session.advance();
        }
    }

    static CombatEngine.TurnResult takeTurn(GameSession session, Enemy enemy) {
        Player player = session.getPlayer();
        Derived d = session.derived();
        Item potion = session.getCatalog().getItem("healing_potion");
        double bestEv = -1;
        Attack best = null;
        double ev;

        if (player.getHp() < 0.35 * d.maxHp && player.count("healing_potion") > 0) {
            return session.useConsumable(potion);
        }
        if (!enemy.isBoss() && player.getHp() < 0.25 * d.maxHp && player.count("healing_potion") == 0) {
            return session.flee();
        }
        for (String type : session.getCatalog().getConfig().attackTypeNames()) {
            for (Attack attack : session.attacksFor(type)) {
                ev = expectedValue(session, d, enemy, attack);
                if (ev > bestEv) {
                    bestEv = ev;
                    best = attack;
                }
            }
        }
        return session.attack(best);
    }

    static double expectedValue(GameSession session, Derived d, Enemy enemy, Attack attack) {
        var config = session.getCatalog().getConfig();
        int bonus = d.attackBonus + config.typeToHit(attack.type) + attack.toHit;
        int need = Math.max(2, Math.min(20, (enemy.getAc() - attack.ignoreAc) - bonus));
        double pHit = Math.max(0.05, Math.min(0.95, (21 - need) / 20.0));
        double avg = Math.max(1, (d.weaponDie + 1) / 2.0 + d.damageFlat + config.typeDamage(attack.type) + attack.damage);
        double crit = (21 - attack.critMin) / 20.0;

        return pHit * avg + crit * (d.weaponDie + 1) / 2.0 + attack.weaken * 0.10 * ((enemy.getDie() + 1) / 2.0);
    }

    // Rest when hurt, spend gold on gear that fits the role, then top up potions.
    static void afterWin(GameSession session) {
        Player player = session.getPlayer();
        Derived d = session.derived();
        RoleData role = session.getCatalog().getRole(player.getRole());
        Item current;

        if (player.getHp() < 0.5 * d.maxHp && player.getRestsLeft() > 0) {
            session.rest();
        }
        for (ShopEntry entry : session.shopStock()) {
            if (entry.sold || entry.unlimited || player.getGold() < entry.price) {
                continue;
            }
            current = session.getCatalog().getItem(player.getEquipped(entry.item.slot));
            if (current != null && current.tier >= entry.item.tier) {
                continue;
            }
            if (entry.item.slot == Slot.WEAPON && !role.weapons.contains(entry.item.weaponType)) {
                continue;
            }
            if (entry.item.slot == Slot.ACCESSORY && entry.item.stat != role.mainStat && entry.item.special.isEmpty()) {
                continue;
            }
            if (session.buy(entry)) {
                session.equip(entry.item);
            }
        }
        for (ShopEntry entry : session.shopStock()) {
            while (entry.item.id.equals("healing_potion") && player.count("healing_potion") < 4 && session.buy(entry)) {
                // keep buying until four potions are carried or gold runs out
            }
        }
    }
}
