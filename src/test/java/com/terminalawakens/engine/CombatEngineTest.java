package com.terminalawakens.engine;

import com.terminalawakens.character.Character;
import com.terminalawakens.character.Knight;
import com.terminalawakens.character.Sorcerer;
import com.terminalawakens.creatures.Monster;
import com.terminalawakens.items.HealthPotion;
import com.terminalawakens.testsupport.QuietTest;
import com.terminalawakens.testsupport.TestMonster;
import com.terminalawakens.util.ui.Ansi;
import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;
import java.util.Random;
import java.util.Scanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Combat tests use scripted input (one line per choice), a fixed Random and a monster
 * with controlled stats. Knight base stats: HP 120, ATK 13, Special 16, DEF 15.
 */
class CombatEngineTest extends QuietTest {

    private static final Random ESCAPE_SUCCEEDS = fixedRoll(0.1);
    private static final Random ESCAPE_FAILS = fixedRoll(0.9);

    private static Random fixedRoll(double value) {
        return new Random() {
            @Override
            public double nextDouble() {
                return value;
            }
        };
    }

    private BattleResult fight(String input, Random random, Character player, Monster monster) {
        CombatEngine engine = new CombatEngine(new Scanner(input), random);
        return engine.battle(player, monster);
    }

    private BattleResult fight(String input, Character player, Monster monster) {
        return fight(input, ESCAPE_FAILS, player, monster);
    }

    private static String lines(String... choices) {
        return String.join("\n", choices) + "\n";
    }

    // ---------- Outcomes ----------

    @Test
    void killingTheMonsterIsAVictoryThatGivesXpAndGold() {
        Knight knight = new Knight("Arthur");

        BattleResult result = fight(lines("1"), knight, new TestMonster(10, 20, 50, 30));

        assertEquals(BattleResult.VICTORY, result);
        assertEquals(50, knight.getCurrentXp());
        assertEquals(30, knight.getGold());
    }

    @Test
    void dyingIsADefeatWithNoRewards() {
        Knight knight = new Knight("Arthur");
        knight.takeDamage(134); // 119 real damage -> 1 HP left

        BattleResult result = fight(lines("1", "1"), knight, new TestMonster(1000, 100, 50, 30));

        assertEquals(BattleResult.DEFEAT, result);
        assertEquals(0, knight.getCurrentHealth());
        assertEquals(0, knight.getCurrentXp());
        assertEquals(0, knight.getGold());
    }

    @Test
    void successfulEscapeEndsTheBattleWithoutRewardsOrDamage() {
        // Regression: escaping used to be indistinguishable from winning
        Knight knight = new Knight("Arthur");
        TestMonster monster = new TestMonster(100, 50, 50, 30);

        BattleResult result = fight(lines("5"), ESCAPE_SUCCEEDS, knight, monster);

        assertEquals(BattleResult.ESCAPED, result);
        assertEquals(120, knight.getCurrentHealth());
        assertEquals(100, monster.getCurrentHealth());
        assertEquals(0, knight.getCurrentXp());
        assertEquals(0, knight.getGold());
    }

    @Test
    void failedEscapeGivesTheMonsterATurn() {
        Knight knight = new Knight("Arthur");
        TestMonster monster = new TestMonster(10, 20, 0, 0); // hits for 20 - 15 = 5

        BattleResult result = fight(lines("5", "1"), ESCAPE_FAILS, knight, monster);

        assertEquals(BattleResult.VICTORY, result);
        assertEquals(115, knight.getCurrentHealth());
    }

    // ---------- Actions ----------

    @Test
    void basicAttackDamagesTheMonsterAndThenItAttacksBack() {
        Knight knight = new Knight("Arthur");
        TestMonster monster = new TestMonster(30, 20, 0, 0);

        // attack (monster 30 -> 17, hits back for 5), attack (17 -> 4, hits back), attack kills
        BattleResult result = fight(lines("1", "1", "1"), knight, monster);

        assertEquals(BattleResult.VICTORY, result);
        assertEquals(110, knight.getCurrentHealth());
    }

    @Test
    void specialAttackSpendsMana() {
        Sorcerer sorcerer = new Sorcerer("Merlin");

        BattleResult result = fight(lines("2"), sorcerer, new TestMonster(25, 0, 0, 0)); // Fireball: 25 dmg

        assertEquals(BattleResult.VICTORY, result);
        assertEquals(85, sorcerer.getCurrentMana());
    }

    // ---------- Input handling ----------

    @Test
    void invalidMenuInputDoesNotCostATurn() {
        Knight knight = new Knight("Arthur");

        BattleResult result = fight(lines("abc", "9", "0", "", "1"), knight, new TestMonster(10, 50, 0, 0));

        assertEquals(BattleResult.VICTORY, result);
        assertEquals(120, knight.getCurrentHealth()); // the monster never got to attack
    }

    @Test
    void usingAnItemDoesNotCostATurn() {
        Knight knight = new Knight("Arthur");
        knight.addItem(new HealthPotion());
        knight.takeDamage(65); // HP 70
        TestMonster monster = new TestMonster(20, 20, 0, 0); // 5 damage per hit

        // potion (no monster turn): 70 -> 120, attack: monster 20 -> 7 and hits back, attack kills
        BattleResult result = fight(lines("3", "1", "1", "1"), knight, monster);

        assertEquals(BattleResult.VICTORY, result);
        assertEquals(115, knight.getCurrentHealth());
    }

    @Test
    void hugeItemNumberIsRejectedWithoutCrashing() {
        // Regression: digits that do not fit in an int used to throw NumberFormatException
        Knight knight = new Knight("Arthur");
        knight.addItem(new HealthPotion());
        knight.takeDamage(65); // HP 70

        BattleResult result = fight(lines("3", "99999999999", "1"), knight, new TestMonster(10, 20, 0, 0));

        assertEquals(BattleResult.VICTORY, result);
        assertEquals(70, knight.getCurrentHealth()); // potion was not used
    }

    @Test
    void emptyInventoryDoesNotCostATurn() {
        Knight knight = new Knight("Arthur");

        BattleResult result = fight(lines("3", "1"), knight, new TestMonster(10, 50, 0, 0));

        assertEquals(BattleResult.VICTORY, result);
        assertEquals(120, knight.getCurrentHealth());
    }

    @Test
    void manaShieldToggleDoesNotCostATurn() {
        Sorcerer sorcerer = new Sorcerer("Merlin");

        BattleResult result = fight(lines("4", "1"), sorcerer, new TestMonster(18, 50, 0, 0));

        assertEquals(BattleResult.VICTORY, result);
        assertEquals(60, sorcerer.getCurrentHealth());
        assertEquals(110, sorcerer.getCurrentMana());
    }

    @Test
    void manaShieldIsNotAvailableToOtherVocationsAndDoesNotCostATurn() {
        Knight knight = new Knight("Arthur");

        BattleResult result = fight(lines("4", "1"), knight, new TestMonster(10, 50, 0, 0));

        assertEquals(BattleResult.VICTORY, result);
        assertEquals(120, knight.getCurrentHealth());
    }

    @Test
    void endOfInputIsReportedToTheCaller() {
        // GameEngine.start() catches this and exits cleanly
        Knight knight = new Knight("Arthur");

        assertThrows(NoSuchElementException.class,
                () -> fight("", knight, new TestMonster(100, 10, 0, 0)));
    }

    // ---------- Output ----------

    @Test
    void combatPanelShowsBarsAndHasNoEscapeCodesWhenColorIsOff() {
        Ansi.setEnabled(false);
        Knight knight = new Knight("Hero");
        String out = capture(() -> fight(lines("5"), ESCAPE_SUCCEEDS, knight, new TestMonster(50, 5, 10, 10)));

        assertTrue(out.contains("HP   ["));
        assertTrue(out.contains("MP   ["));
        assertFalse(out.contains(""));
    }

    @Test
    void combatUsesColorWhenEnabled() {
        Ansi.setEnabled(true);
        try {
            Knight knight = new Knight("Hero");
            String out = capture(() -> fight(lines("5"), ESCAPE_SUCCEEDS, knight, new TestMonster(50, 5, 10, 10)));
            assertTrue(out.contains("["));
        } finally {
            Ansi.setEnabled(false);
        }
    }
}
