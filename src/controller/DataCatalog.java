package controller;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import model.Attack;
import model.Config;
import model.EntityTemplate;
import model.FloorData;
import model.Item;
import model.RoleData;
import model.Slot;
import util.FileHelper;
import util.Json;

/**
 * Loads every JSON data file once and keeps the content in HashMaps and Lists
 * so the rest of the game can look things up by id.
 */
public class DataCatalog {
    private Config config;
    private final HashMap<String, RoleData> roles = new LinkedHashMap<>();
    private final HashMap<String, Item> items = new LinkedHashMap<>();
    private final HashMap<String, EntityTemplate> enemies = new LinkedHashMap<>();
    private final HashMap<String, EntityTemplate> bosses = new LinkedHashMap<>();
    private final HashMap<Integer, FloorData> floors = new HashMap<>();
    private final HashMap<String, List<Attack>> attacksByRoleAndType = new HashMap<>();

    public static DataCatalog load() throws IOException {
        DataCatalog catalog = new DataCatalog();

        catalog.readAll();
        return catalog;
    }

    private Map<String, Object> readFile(String name) throws IOException {
        return Json.parseObject(FileHelper.read(FileHelper.dataFile(name)));
    }

    @SuppressWarnings("unchecked")
    private void readAll() throws IOException {
        Map<String, Object> entityFile = readFile("entities.json");
        Map<String, Object> roleMap = Json.getMap(entityFile, "roles");
        Map<String, Object> enemyMap = Json.getMap(entityFile, "enemies");
        Map<String, Object> bossMap = Json.getMap(entityFile, "bosses");
        String key;

        config = new Config(readFile("config.json"));
        for (Map.Entry<String, Object> entry : roleMap.entrySet()) {
            roles.put(entry.getKey(), new RoleData(entry.getKey(), (Map<String, Object>) entry.getValue()));
        }
        for (Map.Entry<String, Object> entry : enemyMap.entrySet()) {
            enemies.put(entry.getKey(), new EntityTemplate(entry.getKey(), (Map<String, Object>) entry.getValue()));
        }
        for (Map.Entry<String, Object> entry : bossMap.entrySet()) {
            bosses.put(entry.getKey(), new EntityTemplate(entry.getKey(), (Map<String, Object>) entry.getValue()));
        }
        for (Object raw : Json.getList(readFile("floors.json"), "floors")) {
            FloorData floor = new FloorData((Map<String, Object>) raw);
            floors.put(floor.floor, floor);
        }
        for (Object raw : Json.getList(readFile("items.json"), "items")) {
            Item item = new Item((Map<String, Object>) raw);
            items.put(item.id, item);
        }
        for (Object raw : Json.getList(readFile("attacks.json"), "attacks")) {
            Attack attack = new Attack((Map<String, Object>) raw);
            key = attack.role + "|" + attack.type;
            attacksByRoleAndType.computeIfAbsent(key, k -> new ArrayList<>()).add(attack);
        }
    }

    public Config getConfig() { return config; }
    public RoleData getRole(String name) { return roles.get(name); }
    public List<String> getRoleNames() { return new ArrayList<>(roles.keySet()); }
    public Item getItem(String id) { return id == null ? null : items.get(id); }
    public EntityTemplate getEnemy(String id) { return enemies.get(id); }
    public EntityTemplate getBoss(String id) { return bosses.get(id); }
    public FloorData getFloor(int floor) { return floors.get(Math.max(1, Math.min(10, floor))); }

    public List<Attack> getAttacks(String role, String type) {
        List<Attack> list = attacksByRoleAndType.get(role + "|" + type);

        return list == null ? new ArrayList<>() : list;
    }

    public List<Item> itemsOf(Slot slot, int tier) {
        List<Item> result = new ArrayList<>();

        for (Item item : items.values()) {
            if (item.slot == slot && item.tier == tier) {
                result.add(item);
            }
        }
        return result;
    }
}
