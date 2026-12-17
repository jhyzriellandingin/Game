package model;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import util.Json;

public class RoleData {
    public final String name;
    public final Stat mainStat;
    public final int hitDie;
    public final int startHp;
    public final int hpPerLevel;
    public final EnumMap<Stat, Integer> stats = new EnumMap<>(Stat.class);
    public final List<String> weapons;
    public final String starterWeapon;
    public final String portrait;
    public final String blurb;

    public RoleData(String name, Map<String, Object> data) {
        Map<String, Object> statMap = Json.getMap(data, "stats");

        this.name = name;
        mainStat = Stat.parse(Json.getString(data, "mainStat", "STR"));
        hitDie = Json.getInt(data, "hitDie", 8);
        startHp = Json.getInt(data, "startHp", 10);
        hpPerLevel = Json.getInt(data, "hpPerLevel", 5);
        for (Stat stat : Stat.values()) {
            stats.put(stat, Json.getInt(statMap, stat.name(), 10));
        }
        weapons = Json.getStringList(data, "weapons");
        starterWeapon = Json.getString(data, "starterWeapon", "");
        portrait = Json.getString(data, "portrait", name.toLowerCase());
        blurb = Json.getString(data, "blurb", "");
    }
}
