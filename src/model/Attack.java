package model;

import java.util.Map;
import util.Json;

public class Attack {
    public final String id;
    public final String role;
    public final String type;
    public final String name;
    public final int toHit;
    public final int damage;
    public final int critMin;
    public final int ignoreAc;
    public final int weaken;
    public final String text;

    public Attack(Map<String, Object> data) {
        id = Json.getString(data, "id", "");
        role = Json.getString(data, "role", "");
        type = Json.getString(data, "type", "Normal");
        name = Json.getString(data, "name", id);
        toHit = Json.getInt(data, "toHit", 0);
        damage = Json.getInt(data, "damage", 0);
        critMin = Json.getInt(data, "critMin", 20);
        ignoreAc = Json.getInt(data, "ignoreAc", 0);
        weaken = Json.getInt(data, "weaken", 0);
        text = Json.getString(data, "text", "");
    }
}
