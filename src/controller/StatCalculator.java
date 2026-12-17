package controller;

import model.Config;
import model.Derived;
import model.Item;
import model.Player;
import model.RoleData;
import model.Slot;
import model.Stat;

/**
 * Works out AC, attack bonus, damage bonus, max HP and so on from the saved
 * character and its equipped gear. Nothing here is stored.
 */
public class StatCalculator {

    public static int levelPoints(Config config, int level) {
        int total = 0;

        for (int i = 0; i < level - 1 && i < config.levelStatPoints.length; i++) {
            total += config.levelStatPoints[i];
        }
        return total;
    }

    public static Derived compute(Player player, DataCatalog catalog) {
        Derived d = new Derived();
        RoleData role = catalog.getRole(player.getRole());
        Config config = catalog.getConfig();
        int value;

        d.weapon = catalog.getItem(player.getEquipped(Slot.WEAPON));
        d.armor = catalog.getItem(player.getEquipped(Slot.ARMOR));
        d.accessory = catalog.getItem(player.getEquipped(Slot.ACCESSORY));
        d.mainStat = role.mainStat;
        for (Stat stat : Stat.values()) {
            value = player.getBaseStat(stat);
            if (stat == role.mainStat) {
                value += levelPoints(config, player.getLevel());
            }
            if (d.accessory != null && d.accessory.stat == stat) {
                value += d.accessory.statBonus;
            }
            d.stats.put(stat, value);
        }
        d.mainMod = Derived.modifier(d.stats.get(role.mainStat));
        d.dexMod = Derived.modifier(d.stats.get(Stat.DEX));
        d.maxHp = role.startHp + (player.getLevel() - 1) * role.hpPerLevel;
        d.weaponMatch = d.weapon != null && role.weapons.contains(d.weapon.weaponType);
        d.weaponDie = d.weapon == null ? 4 : d.weapon.die;
        d.attackBonus = d.mainMod + (d.weaponMatch ? 1 : 0) + (d.weapon == null ? 0 : d.weapon.attack);
        d.damageFlat = Math.floorDiv(d.mainMod, 2) + (d.weaponMatch ? 1 : 0);
        d.ac = 10 + d.dexMod + (d.armor == null ? 0 : d.armor.ac);
        return d;
    }

    public static Item find(DataCatalog catalog, String id) {
        return catalog.getItem(id);
    }
}
