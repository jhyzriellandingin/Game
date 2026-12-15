package model;

import java.util.EnumMap;

// Numbers worked out fresh from the saved character and its gear every time they are needed.
public class Derived {
    public int maxHp;
    public int ac;
    public Stat mainStat;
    public final EnumMap<Stat, Integer> stats = new EnumMap<>(Stat.class);
    public int mainMod;
    public int dexMod;
    public int attackBonus;
    public int damageFlat;
    public int weaponDie;
    public boolean weaponMatch;
    public Item weapon;
    public Item armor;
    public Item accessory;

    public static int modifier(int statValue) {
        return Math.floorDiv(statValue - 10, 2);
    }
}
