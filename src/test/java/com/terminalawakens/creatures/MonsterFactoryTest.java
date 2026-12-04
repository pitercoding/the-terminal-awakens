package com.terminalawakens.creatures;

import com.terminalawakens.testsupport.QuietTest;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MonsterFactoryTest extends QuietTest {

    private static final int DRAWS = 10_000;

    private static Map<String, Integer> spawnCounts(int level) {
        Random random = new Random(42); // fixed seed: the test is deterministic
        Map<String, Integer> counts = new HashMap<>();
        for (int i = 0; i < DRAWS; i++) {
            counts.merge(MonsterFactory.spawnByLevel(level, random).getName(), 1, Integer::sum);
        }
        return counts;
    }

    private static Set<String> spawnableNames(int level) {
        return new TreeSet<>(spawnCounts(level).keySet());
    }

    @Test
    void levelsOneAndTwoFaceTheWeakestMonsters() {
        Set<String> expected = new TreeSet<>(Set.of("Goblin", "Orc", "Vampire"));

        assertEquals(expected, spawnableNames(1));
        assertEquals(expected, spawnableNames(2));
    }

    @Test
    void levelsThreeAndFourAddDragonSpiderAndTroll() {
        Set<String> expected = new TreeSet<>(Set.of("Vampire", "Orc", "Dragon", "Giant Spider", "Troll"));

        assertEquals(expected, spawnableNames(3));
        assertEquals(expected, spawnableNames(4));
    }

    @Test
    void levelsFiveAndSixMeetTheFirstCyclopsAndNoMoreGoblinsOrVampires() {
        Set<String> expected = new TreeSet<>(Set.of("Troll", "Giant Spider", "Dragon", "Orc", "Cyclops"));

        assertEquals(expected, spawnableNames(5));
        assertEquals(expected, spawnableNames(6));
    }

    @Test
    void levelSevenAndAboveFaceOnlyTheStrongestMonsters() {
        Set<String> expected = new TreeSet<>(Set.of("Cyclops", "Troll", "Giant Spider", "Dragon"));

        assertEquals(expected, spawnableNames(7));
        assertEquals(expected, spawnableNames(50));
    }

    @Test
    void spawnChancesFollowTheConfiguredWeights() {
        Map<String, Integer> counts = spawnCounts(1); // Goblin 50%, Orc 30%, Vampire 20%

        assertEquals(0.50, counts.get("Goblin") / (double) DRAWS, 0.05);
        assertEquals(0.30, counts.get("Orc") / (double) DRAWS, 0.05);
        assertEquals(0.20, counts.get("Vampire") / (double) DRAWS, 0.05);
    }

    @Test
    void everyNewSpawnIsAFreshMonsterAtFullHealth() {
        Random random = new Random(7);

        for (int i = 0; i < 200; i++) {
            Monster monster = MonsterFactory.spawnByLevel(1 + i % 10, random);

            assertEquals(monster.getMaxHealth(), monster.getCurrentHealth());
            assertTrue(monster.isAlive());
        }
    }

    @Test
    void newMonstersHaveTheirOwnNamesAndSensibleStats() {
        Monster orc = new Orc();
        Monster troll = new Troll();
        Monster cyclops = new Cyclops();

        assertEquals("Orc", orc.getName());
        assertEquals("Troll", troll.getName());
        assertEquals("Cyclops", cyclops.getName());
        // Each one is tougher than the previous
        assertTrue(orc.getMaxHealth() < troll.getMaxHealth() && troll.getMaxHealth() < cyclops.getMaxHealth());
        assertTrue(orc.getDamage() < troll.getDamage() && troll.getDamage() < cyclops.getDamage());
        assertTrue(orc.getXpReward() < troll.getXpReward() && troll.getXpReward() < cyclops.getXpReward());
    }

    @Test
    void theBossIsStrongerThanEveryNormalMonster() {
        Monster boss = MonsterFactory.spawnBoss();
        Random random = new Random(1);

        assertEquals("Terminal of Vortex", boss.getName());
        for (int level : new int[]{1, 3, 5, 7}) {
            for (int i = 0; i < 500; i++) {
                Monster normal = MonsterFactory.spawnByLevel(level, random);

                assertTrue(boss.getMaxHealth() > normal.getMaxHealth(), normal.getName());
                assertTrue(boss.getDamage() > normal.getDamage(), normal.getName());
            }
        }
    }
}
