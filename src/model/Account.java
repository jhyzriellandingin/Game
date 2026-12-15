package model;

import java.util.LinkedHashMap;
import java.util.Map;
import util.Json;

public class Account {
    private final String username;
    private String password;
    private int bestFloor = 0;
    private int clears = 0;
    private Player character = null;

    public Account(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public int getBestFloor() { return bestFloor; }
    public void setBestFloor(int bestFloor) { this.bestFloor = bestFloor; }
    public int getClears() { return clears; }
    public void setClears(int clears) { this.clears = clears; }
    public Player getCharacter() { return character; }
    public void setCharacter(Player character) { this.character = character; }

    public Map<String, Object> toMap() {
        Map<String, Object> map = new LinkedHashMap<>();

        map.put("username", username);
        map.put("password", password);
        map.put("bestFloor", bestFloor);
        map.put("clears", clears);
        map.put("character", character == null ? null : character.toMap());
        return map;
    }

    public static Account fromMap(Map<String, Object> map) {
        Account account = new Account(Json.getString(map, "username", ""), Json.getString(map, "password", ""));
        Map<String, Object> characterMap = Json.getMap(map, "character");

        account.bestFloor = Json.getInt(map, "bestFloor", 0);
        account.clears = Json.getInt(map, "clears", 0);
        account.character = characterMap == null ? null : Player.fromMap(characterMap);
        return account;
    }
}
