package model;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import util.Json;

// Saved data of the player's character. Derived numbers (AC, attack, max HP) are never stored.
public class Player {
    private String name;
    private String role;
    private final EnumMap<Stat, Integer> baseStats = new EnumMap<>(Stat.class);
    private int level = 1;
    private int xp = 0;
    private int gold = 0;
    private int hp = 1;
    private final List<String> inventory = new ArrayList<>();
    private final EnumMap<Slot, String> equipped = new EnumMap<>(Slot.class);
    private int floor = 1;
    private int chamber = 1;
    private int clock = 0;
    private int restsLeft = 2;
    private final List<String> shopBought = new ArrayList<>();
    private Enemy combat = null;
    private boolean awaitingNext = false;
    private boolean elixirActive = false;
    private int poisonTurns = 0;

    public Player(String name, String role) {
        this.name = name;
        this.role = role;
    }

    public String getName() { return name; }
    public String getRole() { return role; }
    public int getBaseStat(Stat stat) { return baseStats.getOrDefault(stat, 10); }
    public void setBaseStat(Stat stat, int value) { baseStats.put(stat, value); }
    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }
    public int getXp() { return xp; }
    public void setXp(int xp) { this.xp = xp; }
    public int getGold() { return gold; }
    public void setGold(int gold) { this.gold = gold; }
    public int getHp() { return hp; }
    public void setHp(int hp) { this.hp = hp; }
    public List<String> getInventory() { return inventory; }
    public String getEquipped(Slot slot) { return equipped.get(slot); }
    public void setEquipped(Slot slot, String itemId) {
        if (itemId == null) {
            equipped.remove(slot);
        } else {
            equipped.put(slot, itemId);
        }
    }
    public int getFloor() { return floor; }
    public void setFloor(int floor) { this.floor = floor; }
    public int getChamber() { return chamber; }
    public void setChamber(int chamber) { this.chamber = chamber; }
    public int getClock() { return clock; }
    public void setClock(int clock) { this.clock = clock; }
    public int getRestsLeft() { return restsLeft; }
    public void setRestsLeft(int restsLeft) { this.restsLeft = restsLeft; }
    public List<String> getShopBought() { return shopBought; }
    public Enemy getCombat() { return combat; }
    public void setCombat(Enemy combat) { this.combat = combat; }
    public boolean isAwaitingNext() { return awaitingNext; }
    public void setAwaitingNext(boolean awaitingNext) { this.awaitingNext = awaitingNext; }
    public boolean isElixirActive() { return elixirActive; }
    public void setElixirActive(boolean elixirActive) { this.elixirActive = elixirActive; }
    public int getPoisonTurns() { return poisonTurns; }
    public void setPoisonTurns(int poisonTurns) { this.poisonTurns = poisonTurns; }

    public int count(String itemId) {
        int total = 0;

        for (String id : inventory) {
            if (id.equals(itemId)) {
                total++;
            }
        }
        return total;
    }

    public boolean removeOne(String itemId) {
        return inventory.remove(itemId);
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();
        Map<String, Object> stats = new LinkedHashMap<>();
        Map<String, Object> gear = new LinkedHashMap<>();

        map.put("name", name);
        map.put("role", role);
        for (Stat stat : Stat.values()) {
            stats.put(stat.name(), getBaseStat(stat));
        }
        map.put("stats", stats);
        map.put("level", level);
        map.put("xp", xp);
        map.put("gold", gold);
        map.put("hp", hp);
        map.put("inventory", new ArrayList<Object>(inventory));
        for (Slot slot : Slot.values()) {
            if (equipped.get(slot) != null) {
                gear.put(slot.name(), equipped.get(slot));
            }
        }
        map.put("equipped", gear);
        map.put("floor", floor);
        map.put("chamber", chamber);
        map.put("clock", clock);
        map.put("restsLeft", restsLeft);
        map.put("shopBought", new ArrayList<Object>(shopBought));
        map.put("awaitingNext", awaitingNext);
        map.put("elixirActive", elixirActive);
        map.put("poisonTurns", poisonTurns);
        map.put("combat", combat == null ? null : combat.toMap());
        return map;
    }

    public static Player fromMap(Map<String, Object> map) {
        Player player = new Player(Json.getString(map, "name", "Hero"), Json.getString(map, "role", "Warrior"));
        Map<String, Object> stats = Json.getMap(map, "stats");
        Map<String, Object> gear = Json.getMap(map, "equipped");
        Map<String, Object> combatMap = Json.getMap(map, "combat");

        for (Stat stat : Stat.values()) {
            player.baseStats.put(stat, stats == null ? 10 : Json.getInt(stats, stat.name(), 10));
        }
        player.level = Json.getInt(map, "level", 1);
        player.xp = Json.getInt(map, "xp", 0);
        player.gold = Json.getInt(map, "gold", 0);
        player.hp = Json.getInt(map, "hp", 1);
        player.inventory.addAll(Json.getStringList(map, "inventory"));
        if (gear != null) {
            for (Slot slot : Slot.values()) {
                if (gear.get(slot.name()) != null) {
                    player.equipped.put(slot, gear.get(slot.name()).toString());
                }
            }
        }
        player.floor = Json.getInt(map, "floor", 1);
        player.chamber = Json.getInt(map, "chamber", 1);
        player.clock = Json.getInt(map, "clock", 0);
        player.restsLeft = Json.getInt(map, "restsLeft", 2);
        player.shopBought.addAll(Json.getStringList(map, "shopBought"));
        player.awaitingNext = Json.getBool(map, "awaitingNext", false);
        player.elixirActive = Json.getBool(map, "elixirActive", false);
        player.poisonTurns = Json.getInt(map, "poisonTurns", 0);
        player.combat = combatMap == null ? null : Enemy.fromMap(combatMap);
        return player;
    }
}
