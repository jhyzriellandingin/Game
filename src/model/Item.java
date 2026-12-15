package model;

import java.util.Map;
import util.Json;

public class Item {
    public static final String[] TIER_NAMES = {"Common", "Fine", "Rare"};

    public final String id;
    public final String name;
    public final Slot slot;
    public final int tier;
    public final String weaponType;
    public final int die;
    public final int attack;
    public final int ac;
    public final Stat stat;
    public final int statBonus;
    public final String special;
    public final int price;
    public final boolean perFloor;
    public final String effect;
    public final String desc;

    public Item(Map<String, Object> data) {
        id = Json.getString(data, "id", "");
        name = Json.getString(data, "name", id);
        slot = Slot.parse(Json.getString(data, "slot", "consumable"));
        tier = Json.getInt(data, "tier", 0);
        weaponType = Json.getString(data, "weaponType", "");
        die = Json.getInt(data, "die", 0);
        attack = Json.getInt(data, "attack", 0);
        ac = Json.getInt(data, "ac", 0);
        stat = Stat.parse(Json.getString(data, "stat", ""));
        statBonus = Json.getInt(data, "statBonus", 0);
        special = Json.getString(data, "special", "");
        price = Json.getInt(data, "price", 0);
        perFloor = Json.getBool(data, "perFloor", false);
        effect = Json.getString(data, "effect", "");
        desc = Json.getString(data, "desc", "");
    }

    public boolean isConsumable() {
        return slot == Slot.CONSUMABLE;
    }

    public String tierName() {
        return TIER_NAMES[Math.max(0, Math.min(TIER_NAMES.length - 1, tier))];
    }

    // One-line stats for lists and the shop.
    public String summary() {
        StringBuilder text = new StringBuilder();

        if (slot == Slot.WEAPON) {
            text.append("d").append(die).append(" damage");
            if (attack != 0) {
                text.append(", +").append(attack).append(" attack");
            }
        } else if (slot == Slot.ARMOR) {
            text.append("+").append(ac).append(" AC");
        } else if (slot == Slot.ACCESSORY && stat != null) {
            text.append("+").append(statBonus).append(" ").append(stat.name());
        }
        if (!desc.isEmpty() && (slot == Slot.CONSUMABLE || !special.isEmpty())) {
            if (text.length() > 0) {
                text.append(". ");
            }
            text.append(desc);
        }
        return text.toString();
    }
}
