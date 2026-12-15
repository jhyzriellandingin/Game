package model;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import util.Json;

// Tuning numbers loaded from config.json.
public class Config {
    public final int levelCap;
    public final int[] xpThresholds;
    public final int[] levelStatPoints;
    public final int stepsPerPhase;
    public final int winHealPercent;
    public final int restHealPercent;
    public final int restsPerFloor;
    public final int bossBaseHp;
    public final double enemyHpGrowthPerFloor;
    public final int bossAcBonus;
    public final int enemyAttackBase;
    public final int enemyAttackFloorDivisor;
    public final int xpPerFloor;
    public final int bossXpMultiplier;
    public final int goldPerFloor;
    public final int bossGoldPerFloor;
    public final int potionHealBase;
    public final int potionHealPerFloor;
    public final int startingPotions;
    public final int fleeDc;
    public final int[] gearPrices;
    private final Map<String, int[]> typeNumbers = new LinkedHashMap<>();
    private final Map<String, String> typeTexts = new LinkedHashMap<>();

    public Config(Map<String, Object> data) {
        Map<String, Object> types = Json.getMap(data, "attackTypes");

        levelCap = Json.getInt(data, "levelCap", 5);
        xpThresholds = toIntArray(Json.getList(data, "xpThresholds"));
        levelStatPoints = toIntArray(Json.getList(data, "levelStatPoints"));
        stepsPerPhase = Json.getInt(data, "stepsPerPhase", 3);
        winHealPercent = Json.getInt(data, "winHealPercent", 25);
        restHealPercent = Json.getInt(data, "restHealPercent", 50);
        restsPerFloor = Json.getInt(data, "restsPerFloor", 2);
        bossBaseHp = Json.getInt(data, "bossBaseHp", 20);
        enemyHpGrowthPerFloor = Json.getDouble(data, "enemyHpGrowthPerFloor", 0.1);
        bossAcBonus = Json.getInt(data, "bossAcBonus", 2);
        enemyAttackBase = Json.getInt(data, "enemyAttackBase", 2);
        enemyAttackFloorDivisor = Json.getInt(data, "enemyAttackFloorDivisor", 3);
        xpPerFloor = Json.getInt(data, "xpPerFloor", 5);
        bossXpMultiplier = Json.getInt(data, "bossXpMultiplier", 3);
        goldPerFloor = Json.getInt(data, "goldPerFloor", 3);
        bossGoldPerFloor = Json.getInt(data, "bossGoldPerFloor", 10);
        potionHealBase = Json.getInt(data, "potionHealBase", 8);
        potionHealPerFloor = Json.getInt(data, "potionHealPerFloor", 2);
        startingPotions = Json.getInt(data, "startingPotions", 2);
        fleeDc = Json.getInt(data, "fleeDc", 10);
        gearPrices = toIntArray(Json.getList(data, "gearPrices"));
        for (Map.Entry<String, Object> entry : types.entrySet()) {
            @SuppressWarnings("unchecked")
            Map<String, Object> typeData = (Map<String, Object>) entry.getValue();
            typeNumbers.put(entry.getKey(), new int[]{Json.getInt(typeData, "toHit", 0), Json.getInt(typeData, "damage", 0)});
            typeTexts.put(entry.getKey(), Json.getString(typeData, "text", ""));
        }
    }

    private static int[] toIntArray(List<Object> list) {
        int[] result = new int[list.size()];

        for (int i = 0; i < result.length; i++) {
            result[i] = ((Number) list.get(i)).intValue();
        }
        return result;
    }

    public List<String> attackTypeNames() {
        return new java.util.ArrayList<>(typeNumbers.keySet());
    }

    public int typeToHit(String type) {
        return typeNumbers.containsKey(type) ? typeNumbers.get(type)[0] : 0;
    }

    public int typeDamage(String type) {
        return typeNumbers.containsKey(type) ? typeNumbers.get(type)[1] : 0;
    }

    public String typeText(String type) {
        return typeTexts.getOrDefault(type, "");
    }
}
