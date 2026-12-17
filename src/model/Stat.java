package model;

public enum Stat {
    STR, DEX, INT;

    public static Stat parse(String text) {
        for (Stat stat : values()) {
            if (stat.name().equalsIgnoreCase(text)) {
                return stat;
            }
        }
        return null;
    }
}
