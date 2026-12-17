package util;

import java.util.Arrays;
import java.util.Random;

/**
 * All random rolling for the game goes through this class.
 */
public class Dice {
    private final Random random;

    public Dice(Random random) {
        this.random = random;
    }

    public Dice() {
        this(new Random());
    }

    public int roll(int sides) {
        return random.nextInt(sides) + 1;
    }

    public int d20() {
        return roll(20);
    }

    public int pick(int bound) {
        return random.nextInt(bound);
    }

    // D&D method: roll four six-sided dice and drop the lowest one.
    public int rollAbility() {
        int[] dice = new int[4];

        for (int i = 0; i < 4; i++) {
            dice[i] = roll(6);
        }
        Arrays.sort(dice);
        return dice[1] + dice[2] + dice[3];
    }

    public Random getRandom() {
        return random;
    }
}
