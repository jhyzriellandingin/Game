package controller;

import model.Phase;

/**
 * Time-of-day bonuses and penalties for each enemy type. Bosses feel them twice as much.
 */
public class TimeEffects {

    public static int attackMod(String type, boolean boss, Phase phase) {
        int mod = 0;

        if (type.equals("Dark")) {
            if (phase == Phase.NIGHT) {
                mod = 1;
            } else if (phase == Phase.DAY) {
                mod = -1;
            }
        } else if (type.equals("Beast")) {
            if (phase == Phase.NIGHT) {
                mod = 1;
            }
        } else if (type.equals("Aquatic")) {
            if (phase == Phase.DUSK || phase == Phase.NIGHT) {
                mod = 1;
            }
        }
        return boss ? mod * 2 : mod;
    }

    public static int damageMod(String type, boolean boss, Phase phase) {
        int mod = 0;

        if (type.equals("Dark")) {
            if (phase == Phase.NIGHT) {
                mod = 1;
            } else if (phase == Phase.DAY) {
                mod = -1;
            }
        }
        return boss ? mod * 2 : mod;
    }

    // Short text for the enemy panel, empty when nothing applies.
    public static String describe(String type, boolean boss, Phase phase) {
        int attack = attackMod(type, boss, phase);
        int damage = damageMod(type, boss, phase);
        StringBuilder text = new StringBuilder();

        if (attack == 0 && damage == 0) {
            return "";
        }
        text.append(phase.getLabel()).append(": ");
        text.append(attack > 0 ? "+" : "").append(attack).append(" attack");
        if (damage != 0) {
            text.append(", ").append(damage > 0 ? "+" : "").append(damage).append(" damage");
        }
        return text.toString();
    }

    public static String sign(int value) {
        return value >= 0 ? "+" + value : String.valueOf(value);
    }
}
