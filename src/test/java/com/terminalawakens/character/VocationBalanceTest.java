package com.terminalawakens.character;

import com.terminalawakens.testsupport.QuietTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.function.ToIntFunction;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Locks the design of the vocations at every level, so a future change to the stats
 * cannot silently break it:
 * <ul>
 *   <li>Attack:     Sorcerer &gt; Druid &gt; Paladin &gt; Knight</li>
 *   <li>Durability: Knight &gt; Paladin &gt; Druid &gt; Sorcerer (health and defense)</li>
 *   <li>A special attack always hits harder than a basic attack</li>
 * </ul>
 * Characters carry their starter weapon, as in the real game.
 */
class VocationBalanceTest extends QuietTest {

    private static Character atLevel(Character character, int level) {
        StarterVocationKit.applyKit(character);
        while (character.getLevel() < level) {
            character.gainXp(character.getXpToNextLevel());
        }
        return character;
    }

    private static List<Character> allAtLevel(int level) {
        return List.of(
                atLevel(new Sorcerer("sorcerer"), level),
                atLevel(new Druid("druid"), level),
                atLevel(new Paladin("paladin"), level),
                atLevel(new Knight("knight"), level));
    }

    /** Asserts that the stat strictly decreases along the list (first has the most). */
    private static void assertStrictlyDescending(List<Character> ordered,
                                                 ToIntFunction<Character> stat,
                                                 String statName, int level) {
        for (int i = 0; i < ordered.size() - 1; i++) {
            Character stronger = ordered.get(i);
            Character weaker = ordered.get(i + 1);

            assertTrue(stat.applyAsInt(stronger) > stat.applyAsInt(weaker),
                    "Level " + level + ", " + statName + ": " + stronger.getName() + " ("
                            + stat.applyAsInt(stronger) + ") should beat " + weaker.getName()
                            + " (" + stat.applyAsInt(weaker) + ")");
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4, 5, 6, 7, 8, 10, 15})
    void basicAttackOrderIsSorcererDruidPaladinKnight(int level) {
        assertStrictlyDescending(allAtLevel(level), Character::getBasicAttack, "basic attack", level);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4, 5, 6, 7, 8, 10, 15})
    void specialAttackOrderIsSorcererDruidPaladinKnight(int level) {
        assertStrictlyDescending(allAtLevel(level), Character::getSpecialAttack, "special attack", level);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4, 5, 6, 7, 8, 10, 15})
    void healthOrderIsKnightPaladinDruidSorcerer(int level) {
        List<Character> byDurability = reversed(allAtLevel(level));

        assertStrictlyDescending(byDurability, Character::getMaxHealth, "max health", level);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4, 5, 6, 7, 8, 10, 15})
    void defenseOrderIsKnightPaladinDruidSorcerer(int level) {
        List<Character> byDurability = reversed(allAtLevel(level));

        assertStrictlyDescending(byDurability, Character::getDefense, "defense", level);
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 2, 3, 4, 5, 6, 7, 8, 10, 15})
    void specialAttackAlwaysBeatsBasicAttack(int level) {
        for (Character character : allAtLevel(level)) {
            assertTrue(character.getSpecialAttack() > character.getBasicAttack(),
                    "Level " + level + ", " + character.getName() + ": special ("
                            + character.getSpecialAttack() + ") should beat basic ("
                            + character.getBasicAttack() + ")");
        }
    }

    @Test
    void sorcererLeadOverKnightDoesNotShrinkAsTheyLevelUp() {
        // The Sorcerer must stay the strongest attacker as levels grow, not just at level 1
        int earlyGap = specialGap(1);
        int lateGap = specialGap(15);

        assertTrue(lateGap >= earlyGap, "gap at level 1: " + earlyGap + ", at level 15: " + lateGap);
    }

    private static int specialGap(int level) {
        return atLevel(new Sorcerer("s"), level).getSpecialAttack()
                - atLevel(new Knight("k"), level).getSpecialAttack();
    }

    private static <T> List<T> reversed(List<T> list) {
        return list.reversed();
    }
}
