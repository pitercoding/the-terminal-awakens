package com.terminalawakens.character;

import com.terminalawakens.testsupport.QuietTest;
import com.terminalawakens.testsupport.TestMonster;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ManaShieldTest extends QuietTest {

    // Sorcerer: HP 60, Mana 110, DEF 8 - shield absorbs 60%
    // Druid:    HP 70, Mana 100, DEF 10 - shield absorbs 70%

    @Test
    void sorcererWithoutShieldTakesFullDamage() {
        Sorcerer sorcerer = new Sorcerer("Merlin");

        sorcerer.takeDamage(48); // 48 - 8 = 40

        assertEquals(20, sorcerer.getCurrentHealth());
        assertEquals(110, sorcerer.getCurrentMana());
    }

    @Test
    void sorcererShieldAbsorbsSixtyPercentUsingMana() {
        Sorcerer sorcerer = new Sorcerer("Merlin");
        sorcerer.toggleManaShield();

        sorcerer.takeDamage(48); // 40 damage: 24 absorbed by mana, 16 hits health

        assertEquals(44, sorcerer.getCurrentHealth());
        assertEquals(86, sorcerer.getCurrentMana());
    }

    @Test
    void togglingTheShieldTwiceTurnsItOff() {
        Sorcerer sorcerer = new Sorcerer("Merlin");
        sorcerer.toggleManaShield();
        sorcerer.toggleManaShield();

        sorcerer.takeDamage(48);

        assertEquals(20, sorcerer.getCurrentHealth());
        assertEquals(110, sorcerer.getCurrentMana());
    }

    @Test
    void shieldBreaksWhenManaRunsOut() {
        Sorcerer sorcerer = new Sorcerer("Merlin");
        TestMonster dummy = new TestMonster(1000, 0, 0, 0);
        for (int i = 0; i < 4; i++) {
            sorcerer.performSpecialAttack(dummy); // Fireball: 25 mana each -> 10 left
        }
        assertEquals(10, sorcerer.getCurrentMana());
        sorcerer.toggleManaShield();

        sorcerer.takeDamage(38); // 30 damage, 18 absorbable but only 10 mana left

        assertEquals(0, sorcerer.getCurrentMana());
        assertEquals(40, sorcerer.getCurrentHealth()); // 60 - (30 - 10)

        sorcerer.takeDamage(38); // shield is gone: full 30 damage
        assertEquals(10, sorcerer.getCurrentHealth());
    }

    @Test
    void druidShieldAbsorbsSeventyPercentUsingMana() {
        Druid druid = new Druid("Radagast");
        druid.toggleManaShield();

        druid.takeDamage(60); // 50 damage: 35 absorbed by mana, 15 hits health

        assertEquals(55, druid.getCurrentHealth());
        assertEquals(65, druid.getCurrentMana());
    }
}
