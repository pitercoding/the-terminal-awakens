package com.terminalawakens.creatures;

import java.util.List;
import java.util.Random;
import java.util.function.Supplier;

public class MonsterFactory {

    /** A monster type and its relative chance of appearing (weights of a tier add up to 100). */
    private record Spawn(int weight, Supplier<Monster> factory) {
    }

    private static final List<Spawn> TIER_1 = List.of( // levels 1-2
            new Spawn(50, Goblin::new),
            new Spawn(30, Orc::new),
            new Spawn(20, Vampire::new));

    private static final List<Spawn> TIER_2 = List.of( // levels 3-4
            new Spawn(25, Vampire::new),
            new Spawn(20, Orc::new),
            new Spawn(20, Dragon::new),
            new Spawn(20, GiantSpider::new),
            new Spawn(15, Troll::new));

    private static final List<Spawn> TIER_3 = List.of( // levels 5-6
            new Spawn(30, Troll::new),
            new Spawn(25, GiantSpider::new),
            new Spawn(20, Dragon::new),
            new Spawn(15, Orc::new),
            new Spawn(10, Cyclops::new));

    private static final List<Spawn> TIER_4 = List.of( // level 7 and above
            new Spawn(35, Cyclops::new),
            new Spawn(25, Troll::new),
            new Spawn(20, GiantSpider::new),
            new Spawn(20, Dragon::new));

    /**
     * Picks a random monster for a normal encounter. Stronger monsters
     * become more likely as the player's level grows.
     */
    public static Monster spawnByLevel(int playerLevel, Random random) {
        List<Spawn> tier = tierFor(playerLevel);
        int roll = random.nextInt(100); // 0 to 99

        int accumulated = 0;
        for (Spawn spawn : tier) {
            accumulated += spawn.weight();
            if (roll < accumulated) {
                return spawn.factory().get();
            }
        }
        throw new IllegalStateException("Spawn weights must add up to 100");
    }

    /**
     * Creates the final boss.
     */
    public static Monster spawnBoss() {
        return new TerminalOfVortex();
    }

    private static List<Spawn> tierFor(int playerLevel) {
        if (playerLevel < 3) return TIER_1;
        if (playerLevel < 5) return TIER_2;
        if (playerLevel < 7) return TIER_3;
        return TIER_4;
    }
}
