package model;

import java.util.List;
import java.util.Map;
import util.Json;

// Base description of an enemy or boss as written in entities.json.
public class EntityTemplate {
    public final String id;
    public final String name;
    public final String type;
    public final int hp;
    public final int die;
    public final int acAdj;
    public final int atkAdj;
    public final int floor;
    public final String portrait;
    public final String blurb;
    public final List<String> abilities;

    public EntityTemplate(String id, Map<String, Object> data) {
        this.id = id;
        name = Json.getString(data, "name", id);
        type = Json.getString(data, "type", "Humanoid");
        hp = Json.getInt(data, "hp", 0);
        die = Json.getInt(data, "die", 4);
        acAdj = Json.getInt(data, "acAdj", 0);
        atkAdj = Json.getInt(data, "atkAdj", 0);
        floor = Json.getInt(data, "floor", 0);
        portrait = Json.getString(data, "portrait", id);
        blurb = Json.getString(data, "blurb", "");
        abilities = Json.getStringList(data, "abilities");
    }
}
