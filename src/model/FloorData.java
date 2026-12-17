package model;

import java.util.List;
import java.util.Map;
import util.Json;

public class FloorData {
    public final int floor;
    public final int tier;
    public final List<String> pool;
    public final String bossId;

    public FloorData(Map<String, Object> data) {
        floor = Json.getInt(data, "floor", 1);
        tier = Json.getInt(data, "tier", 0);
        pool = Json.getStringList(data, "pool");
        bossId = Json.getString(data, "boss", "");
    }
}
