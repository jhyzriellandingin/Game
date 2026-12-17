package model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import util.Json;

// An enemy or boss that is currently in play. Everything needed to resume a fight is saved.
public class Enemy {
    private String id;
    private String name;
    private String type;
    private String portrait;
    private String blurb;
    private boolean boss;
    private int floor;
    private int maxHp;
    private int hp;
    private int die;
    private int ac;
    private int attackBonus;
    private int xpValue;
    private int goldValue;
    private List<String> abilities = new ArrayList<>();
    private int weakenTurns;
    private int turnCount;

    public Enemy() {
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getPortrait() { return portrait; }
    public void setPortrait(String portrait) { this.portrait = portrait; }
    public String getBlurb() { return blurb; }
    public void setBlurb(String blurb) { this.blurb = blurb; }
    public boolean isBoss() { return boss; }
    public void setBoss(boolean boss) { this.boss = boss; }
    public int getFloor() { return floor; }
    public void setFloor(int floor) { this.floor = floor; }
    public int getMaxHp() { return maxHp; }
    public void setMaxHp(int maxHp) { this.maxHp = maxHp; }
    public int getHp() { return hp; }
    public void setHp(int hp) { this.hp = Math.max(0, Math.min(maxHp, hp)); }
    public int getDie() { return die; }
    public void setDie(int die) { this.die = die; }
    public int getAc() { return ac; }
    public void setAc(int ac) { this.ac = ac; }
    public int getAttackBonus() { return attackBonus; }
    public void setAttackBonus(int attackBonus) { this.attackBonus = attackBonus; }
    public int getXpValue() { return xpValue; }
    public void setXpValue(int xpValue) { this.xpValue = xpValue; }
    public int getGoldValue() { return goldValue; }
    public void setGoldValue(int goldValue) { this.goldValue = goldValue; }
    public List<String> getAbilities() { return abilities; }
    public void setAbilities(List<String> abilities) { this.abilities = new ArrayList<>(abilities); }
    public int getWeakenTurns() { return weakenTurns; }
    public void setWeakenTurns(int weakenTurns) { this.weakenTurns = weakenTurns; }
    public int getTurnCount() { return turnCount; }
    public void setTurnCount(int turnCount) { this.turnCount = turnCount; }

    public boolean has(String ability) {
        return abilities.contains(ability);
    }

    public boolean isDead() {
        return hp <= 0;
    }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();

        map.put("id", id);
        map.put("name", name);
        map.put("type", type);
        map.put("portrait", portrait);
        map.put("blurb", blurb);
        map.put("boss", boss);
        map.put("floor", floor);
        map.put("maxHp", maxHp);
        map.put("hp", hp);
        map.put("die", die);
        map.put("ac", ac);
        map.put("attackBonus", attackBonus);
        map.put("xpValue", xpValue);
        map.put("goldValue", goldValue);
        map.put("abilities", new ArrayList<Object>(abilities));
        map.put("weakenTurns", weakenTurns);
        map.put("turnCount", turnCount);
        return map;
    }

    public static Enemy fromMap(Map<String, Object> map) {
        Enemy enemy = new Enemy();

        enemy.id = Json.getString(map, "id", "");
        enemy.name = Json.getString(map, "name", "Enemy");
        enemy.type = Json.getString(map, "type", "Humanoid");
        enemy.portrait = Json.getString(map, "portrait", enemy.id);
        enemy.blurb = Json.getString(map, "blurb", "");
        enemy.boss = Json.getBool(map, "boss", false);
        enemy.floor = Json.getInt(map, "floor", 1);
        enemy.maxHp = Json.getInt(map, "maxHp", 1);
        enemy.hp = Json.getInt(map, "hp", 1);
        enemy.die = Json.getInt(map, "die", 4);
        enemy.ac = Json.getInt(map, "ac", 10);
        enemy.attackBonus = Json.getInt(map, "attackBonus", 0);
        enemy.xpValue = Json.getInt(map, "xpValue", 0);
        enemy.goldValue = Json.getInt(map, "goldValue", 0);
        enemy.abilities = Json.getStringList(map, "abilities");
        enemy.weakenTurns = Json.getInt(map, "weakenTurns", 0);
        enemy.turnCount = Json.getInt(map, "turnCount", 0);
        return enemy;
    }
}
