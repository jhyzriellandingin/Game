package controller;

import java.util.EnumMap;
import java.util.List;
import model.Config;
import model.Enemy;
import model.EntityTemplate;
import model.FloorData;
import model.Player;
import model.RoleData;
import model.Slot;
import model.Stat;
import util.Dice;

/**
 * Builds every entity in the game. The steps are always the same: find the template
 * by id, build the entity, scale it by floor, then attach abilities.
 * Player bonuses are applied on demand by StatCalculator.
 */
public class EntityFactory {
    private static final int[] DIE_LADDER = {4, 6, 8, 10, 12};

    private final DataCatalog catalog;
    private final Dice dice;

    public EntityFactory(DataCatalog catalog, Dice dice) {
        this.catalog = catalog;
        this.dice = dice;
    }

    public static int stepDie(int sides, int steps) {
        int index = 0;

        for (int i = 0; i < DIE_LADDER.length; i++) {
            if (DIE_LADDER[i] == sides) {
                index = i;
            }
        }
        return DIE_LADDER[Math.min(DIE_LADDER.length - 1, index + steps)];
    }

    private int scaledHp(int baseHp, int floor) {
        return (int) Math.round(baseHp * (1 + catalog.getConfig().enemyHpGrowthPerFloor * (floor - 1)));
    }

    public Enemy createEnemy(String id, int floor) {
        EntityTemplate template = catalog.getEnemy(id);
        Config config = catalog.getConfig();
        Enemy enemy = new Enemy();

        enemy.setId(template.id);
        enemy.setName(template.name);
        enemy.setType(template.type);
        enemy.setPortrait(template.portrait);
        enemy.setBlurb(template.blurb);
        enemy.setBoss(false);
        enemy.setFloor(floor);
        enemy.setMaxHp(scaledHp(template.hp, floor));
        enemy.setHp(enemy.getMaxHp());
        enemy.setDie(stepDie(template.die, (floor - 1) / 3));
        enemy.setAc(10 + floor + template.acAdj);
        enemy.setAttackBonus(config.enemyAttackBase + floor / config.enemyAttackFloorDivisor + template.atkAdj);
        enemy.setXpValue(config.xpPerFloor * floor);
        enemy.setGoldValue(config.goldPerFloor * floor);
        enemy.setAbilities(template.abilities);
        return enemy;
    }

    public Enemy createBoss(int floor) {
        FloorData floorData = catalog.getFloor(floor);
        EntityTemplate template = catalog.getBoss(floorData.bossId);
        Config config = catalog.getConfig();
        Enemy enemy = new Enemy();
        int topDie = 4;

        for (String id : floorData.pool) {
            topDie = Math.max(topDie, catalog.getEnemy(id).die);
        }
        enemy.setId(template.id);
        enemy.setName(template.name);
        enemy.setType(template.type);
        enemy.setPortrait(template.portrait);
        enemy.setBlurb(template.blurb);
        enemy.setBoss(true);
        enemy.setFloor(floor);
        enemy.setMaxHp(scaledHp(config.bossBaseHp, floor));
        enemy.setHp(enemy.getMaxHp());
        enemy.setDie(stepDie(topDie, (floor - 1) / 3 + 1));
        enemy.setAc(10 + floor + config.bossAcBonus);
        enemy.setAttackBonus(config.enemyAttackBase + floor / config.enemyAttackFloorDivisor);
        enemy.setXpValue(config.xpPerFloor * floor * config.bossXpMultiplier);
        enemy.setGoldValue(config.bossGoldPerFloor * floor);
        enemy.setAbilities(template.abilities);
        return enemy;
    }

    // Chamber 10 of every floor is the boss, the others draw from the floor's pool.
    public Enemy spawn(int floor, int chamber) {
        List<String> pool;

        if (chamber >= 10) {
            return createBoss(floor);
        }
        pool = catalog.getFloor(floor).pool;
        return createEnemy(pool.get(dice.pick(pool.size())), floor);
    }

    public Player createPlayer(String name, String role, EnumMap<Stat, Integer> stats) {
        RoleData data = catalog.getRole(role);
        Player player = new Player(name, role);

        for (Stat stat : Stat.values()) {
            player.setBaseStat(stat, stats.get(stat));
        }
        player.setLevel(1);
        player.setHp(data.startHp);
        player.getInventory().add(data.starterWeapon);
        player.getInventory().add("leather_armor");
        for (int i = 0; i < catalog.getConfig().startingPotions; i++) {
            player.getInventory().add("healing_potion");
        }
        player.setEquipped(Slot.WEAPON, data.starterWeapon);
        player.setEquipped(Slot.ARMOR, "leather_armor");
        player.setFloor(1);
        player.setChamber(1);
        player.setClock(0);
        player.setRestsLeft(catalog.getConfig().restsPerFloor);
        player.setCombat(spawn(1, 1));
        return player;
    }
}
