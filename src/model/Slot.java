package model;

public enum Slot {
    WEAPON, ARMOR, ACCESSORY, CONSUMABLE;

    public static Slot parse(String text) {
        for (Slot slot : values()) {
            if (slot.name().equalsIgnoreCase(text)) {
                return slot;
            }
        }
        return CONSUMABLE;
    }

    public String label() {
        return name().charAt(0) + name().substring(1).toLowerCase();
    }
}
