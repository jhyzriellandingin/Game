package controller;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import model.Account;
import model.Attack;
import model.Config;
import model.Derived;
import model.Enemy;
import model.Item;
import model.Phase;
import model.Player;
import model.RoleData;
import model.Slot;
import model.Stat;
import util.Dice;

/**
 * Everything the game screens need, with no Swing code inside. The windows call these
 * methods and the headless playtest tool calls the very same ones.
 */
public class GameSession {
    private final Account account;
    private final DataCatalog catalog;
    private final EntityFactory factory;
    private final Dice dice;
    private final Config config;

    public GameSession(Account account, DataCatalog catalog, Dice dice) {
        this.account = account;
        this.catalog = catalog;
        this.dice = dice;
        this.factory = new EntityFactory(catalog, dice);
        this.config = catalog.getConfig();
    }

    // Creates a brand new character for the account and starts the first fight.
    public static GameSession startNew(Account account, DataCatalog catalog, Dice dice,
                                       String name, String role, EnumMap<Stat, Integer> stats) {
        GameSession session = new GameSession(account, catalog, dice);
        Player player = session.factory.createPlayer(name, role, stats);

        account.setCharacter(player);
        account.setBestFloor(Math.max(account.getBestFloor(), 1));
        session.save();
        return session;
    }

    public Account getAccount() { return account; }
    public DataCatalog getCatalog() { return catalog; }
    public Player getPlayer() { return account.getCharacter(); }
    public Dice getDice() { return dice; }

    public Derived derived() {
        return StatCalculator.compute(getPlayer(), catalog);
    }

    public Phase phase() {
        return Phase.of(getPlayer().getClock(), config.stepsPerPhase);
    }

    public void save() {
        AccountStore.save(account);
    }

    public boolean isAwaitingNext() {
        return getPlayer().isAwaitingNext();
    }

    // The enemy currently being fought. A fight is created and saved the moment a chamber opens.
    public Enemy currentEnemy() {
        Player player = getPlayer();

        if (player.getCombat() == null && !player.isAwaitingNext()) {
            player.setCombat(factory.spawn(player.getFloor(), player.getChamber()));
            player.setElixirActive(false);
            player.setPoisonTurns(0);
            save();
        }
        return player.getCombat();
    }

    private CombatEngine engine() {
        return new CombatEngine(getPlayer(), currentEnemy(), catalog, dice);
    }

    public List<Attack> attacksFor(String type) {
        return catalog.getAttacks(getPlayer().getRole(), type);
    }

    public CombatEngine.TurnResult attack(Attack attack) {
        CombatEngine.TurnResult result = engine().attack(attack);

        save();
        return result;
    }

    public CombatEngine.TurnResult useConsumable(Item item) {
        CombatEngine.TurnResult result = engine().useConsumable(item);

        save();
        return result;
    }

    public CombatEngine.TurnResult flee() {
        CombatEngine.TurnResult result = engine().flee();

        save();
        return result;
    }

    public int currentEnemyMaxHp() {
        return currentEnemy().getMaxHp();
    }

    // Distinct potions and elixirs the player owns with how many of each.
    public Map<Item, Integer> getCatalogCounts() {
        return consumableCounts();
    }

    public Map<Item, Integer> consumableCounts() {
        Map<Item, Integer> counts = new LinkedHashMap<>();
        Item item;

        for (String id : getPlayer().getInventory()) {
            item = catalog.getItem(id);
            if (item != null && item.isConsumable()) {
                counts.merge(item, 1, Integer::sum);
            }
        }
        return counts;
    }

    // After a successful flee: no reward, the clock moves on and a new enemy appears.
    public void afterFlee() {
        Player player = getPlayer();

        player.setClock(player.getClock() + 1);
        player.setCombat(null);
        currentEnemy();
        save();
    }

    private void gainXp(int amount, WinReport report) {
        Player player = getPlayer();
        RoleData role = catalog.getRole(player.getRole());
        int points;

        player.setXp(player.getXp() + amount);
        while (player.getLevel() < config.levelCap && player.getXp() >= config.xpThresholds[player.getLevel() - 1]) {
            player.setLevel(player.getLevel() + 1);
            player.setHp(player.getHp() + role.hpPerLevel);
            points = config.levelStatPoints[player.getLevel() - 2];
            report.levelsGained++;
            report.lines.add("LEVEL UP! You are now level " + player.getLevel() + ": +" + points + " "
                + role.mainStat.name() + ", +" + role.hpPerLevel + " max HP.");
        }
    }

    // Called once the enemy is dead. Applies XP, gold, healing and boss drops.
    public WinReport resolveWin() {
        Player player = getPlayer();
        Enemy enemy = player.getCombat();
        WinReport report = new WinReport();
        Derived d;
        int heal;
        int before;

        report.boss = enemy.isBoss();
        report.enemyName = enemy.getName();
        report.xp = enemy.getXpValue();
        report.gold = enemy.getGoldValue();
        player.setGold(player.getGold() + report.gold);
        report.lines.add(enemy.getName() + " defeated! +" + report.xp + " XP, +" + report.gold + " gold.");
        gainXp(report.xp, report);
        player.setClock(player.getClock() + 1);
        d = derived();
        before = player.getHp();
        heal = (int) Math.ceil(config.winHealPercent / 100.0 * d.maxHp);
        player.setHp(Math.min(d.maxHp, player.getHp() + heal));
        if (d.accessory != null && d.accessory.special.equals("REGEN")) {
            player.setHp(Math.min(d.maxHp, player.getHp() + 1));
        }
        report.healed = player.getHp() - before;
        report.lines.add("You catch your breath and recover " + report.healed + " HP.");
        if (enemy.isBoss()) {
            report.drop = giveBossDrop(enemy.getFloor(), report);
        }
        player.setCombat(null);
        player.setElixirActive(false);
        player.setPoisonTurns(0);
        if (enemy.isBoss() && enemy.getFloor() >= 10) {
            report.victory = true;
            account.setClears(account.getClears() + 1);
            account.setBestFloor(10);
            account.setCharacter(null);
            save();
            return report;
        }
        player.setAwaitingNext(true);
        save();
        return report;
    }

    // Every boss leaves one guaranteed upgrade of that floor's tier.
    private Item giveBossDrop(int floor, WinReport report) {
        Player player = getPlayer();
        RoleData role = catalog.getRole(player.getRole());
        int tier = catalog.getFloor(floor).tier;
        List<Item> options = new ArrayList<>();
        Item current;
        Item drop = null;

        current = catalog.getItem(player.getEquipped(Slot.WEAPON));
        if (current == null || current.tier < tier) {
            for (Item item : catalog.itemsOf(Slot.WEAPON, tier)) {
                if (role.weapons.contains(item.weaponType)) {
                    options.add(item);
                }
            }
        }
        current = catalog.getItem(player.getEquipped(Slot.ARMOR));
        if (options.isEmpty() && (current == null || current.tier < tier)) {
            options.addAll(catalog.itemsOf(Slot.ARMOR, tier));
        }
        current = catalog.getItem(player.getEquipped(Slot.ACCESSORY));
        if (options.isEmpty() && (current == null || current.tier < tier)) {
            for (Item item : catalog.itemsOf(Slot.ACCESSORY, tier)) {
                if (item.stat == role.mainStat || !item.special.isEmpty()) {
                    options.add(item);
                }
            }
        }
        if (options.isEmpty()) {
            player.getInventory().add("healing_potion");
            player.getInventory().add("healing_potion");
            report.lines.add("Boss drop: 2 Healing Potions (your gear is already top tier).");
            return catalog.getItem("healing_potion");
        }
        drop = options.get(dice.pick(options.size()));
        player.getInventory().add(drop.id);
        player.setEquipped(drop.slot, drop.id);
        report.lines.add("Boss drop: " + drop.name + " (" + drop.tierName() + "). It is now equipped.");
        return drop;
    }

    // Moves on to the next chamber, or the next floor after a boss, and opens the fight.
    public void advance() {
        Player player = getPlayer();

        player.setAwaitingNext(false);
        if (player.getChamber() >= 10) {
            player.setFloor(player.getFloor() + 1);
            player.setChamber(1);
            player.setRestsLeft(config.restsPerFloor);
            player.getShopBought().clear();
            account.setBestFloor(Math.max(account.getBestFloor(), player.getFloor()));
        } else {
            player.setChamber(player.getChamber() + 1);
        }
        player.setCombat(null);
        currentEnemy();
        save();
    }

    public DeathReport die(String killer) {
        Player player = getPlayer();
        DeathReport report = new DeathReport();

        report.characterName = player.getName();
        report.role = player.getRole();
        report.level = player.getLevel();
        report.floor = player.getFloor();
        report.chamber = player.getChamber();
        report.killer = killer;
        account.setBestFloor(Math.max(account.getBestFloor(), player.getFloor()));
        report.bestFloor = account.getBestFloor();
        account.setCharacter(null);
        save();
        return report;
    }

    public int restPreview() {
        return (int) Math.ceil(config.restHealPercent / 100.0 * derived().maxHp);
    }

    public boolean rest() {
        Player player = getPlayer();
        Derived d = derived();

        if (player.getRestsLeft() <= 0) {
            return false;
        }
        player.setHp(Math.min(d.maxHp, player.getHp() + restPreview()));
        player.setClock(player.getClock() + 1);
        player.setRestsLeft(player.getRestsLeft() - 1);
        save();
        return true;
    }

    public int potionPrice(Item item) {
        return item.perFloor ? item.price * getPlayer().getFloor() : item.price;
    }

    // Potions and elixirs are always on sale. Gear changes each floor: one weapon, one armor, one accessory.
    public List<ShopEntry> shopStock() {
        Player player = getPlayer();
        int floor = player.getFloor();
        int tier = catalog.getFloor(floor).tier;
        Random random = new Random(player.getName().hashCode() * 31L + floor * 7919L);
        List<ShopEntry> stock = new ArrayList<>();
        Slot[] gearSlots = {Slot.WEAPON, Slot.ARMOR, Slot.ACCESSORY};
        List<Item> pool;
        Item pick;

        stock.add(new ShopEntry(catalog.getItem("healing_potion"), potionPrice(catalog.getItem("healing_potion")), true, false));
        stock.add(new ShopEntry(catalog.getItem("dawn_elixir"), potionPrice(catalog.getItem("dawn_elixir")), true, false));
        for (Slot slot : gearSlots) {
            pool = catalog.itemsOf(slot, tier);
            if (pool.isEmpty()) {
                continue;
            }
            pick = pool.get(random.nextInt(pool.size()));
            stock.add(new ShopEntry(pick, pick.price, false, player.getShopBought().contains(pick.id)));
        }
        return stock;
    }

    public boolean buy(ShopEntry entry) {
        Player player = getPlayer();

        if (entry.sold || player.getGold() < entry.price) {
            return false;
        }
        player.setGold(player.getGold() - entry.price);
        player.getInventory().add(entry.item.id);
        if (!entry.unlimited) {
            player.getShopBought().add(entry.item.id);
            entry.sold = true;
        }
        save();
        return true;
    }

    public boolean equip(Item item) {
        Player player = getPlayer();

        if (item == null || item.isConsumable() || !player.getInventory().contains(item.id)) {
            return false;
        }
        player.setEquipped(item.slot, item.id);
        save();
        return true;
    }

    public void unequip(Slot slot) {
        getPlayer().setEquipped(slot, null);
        save();
    }
}
