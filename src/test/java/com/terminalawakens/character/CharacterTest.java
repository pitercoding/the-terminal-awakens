package com.terminalawakens.character;

import com.terminalawakens.equipment.Armor;
import com.terminalawakens.equipment.Axe;
import com.terminalawakens.equipment.Bow;
import com.terminalawakens.equipment.Club;
import com.terminalawakens.equipment.Crossbow;
import com.terminalawakens.equipment.Rod;
import com.terminalawakens.equipment.Sword;
import com.terminalawakens.equipment.Wand;
import com.terminalawakens.equipment.Weapon;
import com.terminalawakens.items.HealthPotion;
import com.terminalawakens.items.ManaPotion;
import com.terminalawakens.testsupport.QuietTest;
import com.terminalawakens.testsupport.TestMonster;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CharacterTest extends QuietTest {

    // Knight base stats: HP 120, Mana 30, ATK 13, Special 19, DEF 15
    private Knight knight;

    @BeforeEach
    void setUp() {
        knight = new Knight("Arthur");
    }

    // ---------- Damage ----------

    @Test
    void damageIsReducedByDefense() {
        knight.takeDamage(20); // 20 - 15 defense

        assertEquals(115, knight.getCurrentHealth());
    }

    @Test
    void damageBelowDefenseDoesNothing() {
        knight.takeDamage(10);

        assertEquals(120, knight.getCurrentHealth());
    }

    @Test
    void healthNeverGoesBelowZero() {
        knight.takeDamage(1000);

        assertEquals(0, knight.getCurrentHealth());
        assertFalse(knight.isAlive());
    }

    // ---------- XP and levels ----------

    @Test
    void xpBelowThresholdDoesNotLevelUp() {
        knight.gainXp(99);

        assertEquals(1, knight.getLevel());
        assertEquals(99, knight.getCurrentXp());
    }

    @Test
    void reachingTheThresholdLevelsUp() {
        knight.gainXp(100);

        assertEquals(2, knight.getLevel());
        assertEquals(0, knight.getCurrentXp());
        assertEquals(150, knight.getXpToNextLevel());
    }

    @Test
    void extraXpCarriesOverToNextLevel() {
        knight.gainXp(130);

        assertEquals(2, knight.getLevel());
        assertEquals(30, knight.getCurrentXp());
    }

    @Test
    void largeXpGainCanLevelUpSeveralTimes() {
        knight.gainXp(250); // 100 for level 2, then 150 for level 3

        assertEquals(3, knight.getLevel());
        assertEquals(0, knight.getCurrentXp());
        assertEquals(225, knight.getXpToNextLevel());
    }

    @Test
    void knightLevelUpAppliesKnightStats() {
        knight.gainXp(100);

        assertEquals(135, knight.getMaxHealth());
        assertEquals(35, knight.getMaxMana());
        assertEquals(15, knight.getBasicAttack());
        assertEquals(21, knight.getSpecialAttack());
        assertEquals(17, knight.getDefense());
    }

    @Test
    void sorcererLevelUpAppliesSorcererStats() {
        Sorcerer sorcerer = new Sorcerer("Merlin");

        sorcerer.gainXp(100);

        assertEquals(65, sorcerer.getMaxHealth());
        assertEquals(140, sorcerer.getMaxMana());
        assertEquals(20, sorcerer.getBasicAttack());
        assertEquals(30, sorcerer.getSpecialAttack());
        assertEquals(9, sorcerer.getDefense());
    }

    @Test
    void paladinLevelUpAppliesPaladinStats() {
        Paladin paladin = new Paladin("Uther");

        paladin.gainXp(100);

        assertEquals(105, paladin.getMaxHealth());
        assertEquals(72, paladin.getMaxMana());
        assertEquals(17, paladin.getBasicAttack());
        assertEquals(24, paladin.getSpecialAttack());
        assertEquals(12, paladin.getDefense());
    }

    @Test
    void druidLevelUpAppliesDruidStats() {
        Druid druid = new Druid("Radagast");

        druid.gainXp(100);

        assertEquals(75, druid.getMaxHealth());
        assertEquals(130, druid.getMaxMana());
        assertEquals(19, druid.getBasicAttack());
        assertEquals(26, druid.getSpecialAttack());
        assertEquals(10, druid.getDefense());
    }

    @Test
    void levelUpRestoresHealthAndMana() {
        knight.takeDamage(65); // -50 HP

        knight.gainXp(100);

        assertEquals(knight.getMaxHealth(), knight.getCurrentHealth());
        assertEquals(knight.getMaxMana(), knight.getCurrentMana());
    }

    // ---------- Healing and mana ----------

    @Test
    void healingIsCappedAtMaxHealth() {
        knight.takeDamage(35); // -20 HP

        knight.heal(1000);

        assertEquals(120, knight.getCurrentHealth());
    }

    @Test
    void defeatedCharacterCannotBeHealed() {
        knight.takeDamage(1000);

        knight.heal(50);

        assertEquals(0, knight.getCurrentHealth());
    }

    @Test
    void restoringManaIsCappedAtMaxMana() {
        Sorcerer sorcerer = new Sorcerer("Merlin");
        sorcerer.performSpecialAttack(new TestMonster(1000, 0, 0, 0)); // Fireball: -25 mana
        assertEquals(85, sorcerer.getCurrentMana());

        sorcerer.restoreMana(1000);

        assertEquals(110, sorcerer.getCurrentMana());
    }

    // ---------- Special attacks ----------

    @Test
    void specialAttackSpendsManaAndDealsSpecialDamage() {
        TestMonster target = new TestMonster(1000, 0, 0, 0);

        knight.performSpecialAttack(target); // Power Strike: 10 mana

        assertEquals(20, knight.getCurrentMana());
        assertEquals(1000 - 19, target.getCurrentHealth());
    }

    @Test
    void specialAttackWithoutEnoughManaDoesNothing() {
        TestMonster target = new TestMonster(1000, 0, 0, 0);
        for (int i = 0; i < 3; i++) {
            knight.performSpecialAttack(target); // 30 mana = exactly 3 casts
        }
        int healthBefore = target.getCurrentHealth();

        knight.performSpecialAttack(target);

        assertEquals(0, knight.getCurrentMana());
        assertEquals(healthBefore, target.getCurrentHealth());
    }

    @Test
    void basicAttackDealsBasicDamage() {
        TestMonster target = new TestMonster(100, 0, 0, 0);

        knight.performBasicAttack(target);

        assertEquals(100 - 13, target.getCurrentHealth());
    }

    // ---------- Weapons ----------

    @Test
    void equippingAWeaponAddsItsBonus() {
        boolean equipped = knight.equipWeapon(new Sword()); // +5 ATK, +2 special (half, rounded down)

        assertTrue(equipped);
        assertEquals(18, knight.getBasicAttack());
        assertEquals(21, knight.getSpecialAttack());
    }

    @Test
    void unequippingRestoresTheOriginalStats() {
        knight.equipWeapon(new Sword());

        knight.unequipWeapon();

        assertNull(knight.getEquippedWeapon());
        assertEquals(13, knight.getBasicAttack());
        assertEquals(19, knight.getSpecialAttack());
    }

    @Test
    void replacingAWeaponDoesNotStackBonuses() {
        knight.equipWeapon(new Sword());
        Weapon bigger = new Sword("Big Sword", 7); // +7 ATK, +3 special

        knight.equipWeapon(bigger);

        assertSame(bigger, knight.getEquippedWeapon());
        assertEquals(20, knight.getBasicAttack());
        assertEquals(22, knight.getSpecialAttack());

        knight.unequipWeapon();
        assertEquals(13, knight.getBasicAttack());
        assertEquals(19, knight.getSpecialAttack());
    }

    @Test
    void incompatibleWeaponIsRejectedWithoutChangingStats() {
        boolean equipped = knight.equipWeapon(new Wand());

        assertFalse(equipped);
        assertNull(knight.getEquippedWeapon());
        assertEquals(13, knight.getBasicAttack());
        assertEquals(19, knight.getSpecialAttack());
    }

    @Test
    void eachVocationOnlyUsesItsOwnWeapons() {
        Weapon[] all = {new Sword(), new Axe(), new Club(), new Bow(), new Crossbow(), new Wand(), new Rod()};

        assertCanEquipOnly(new Knight("k"), all, Sword.class, Axe.class, Club.class);
        assertCanEquipOnly(new Paladin("p"), all, Sword.class, Bow.class, Crossbow.class);
        assertCanEquipOnly(new Druid("d"), all, Rod.class, Bow.class);
        assertCanEquipOnly(new Sorcerer("s"), all, Wand.class, Rod.class);
    }

    private void assertCanEquipOnly(com.terminalawakens.character.Character character, Weapon[] weapons,
                                    Class<?>... allowed) {
        for (Weapon weapon : weapons) {
            boolean shouldBeAllowed = false;
            for (Class<?> type : allowed) {
                shouldBeAllowed |= type.isInstance(weapon);
            }
            assertEquals(shouldBeAllowed, character.canEquip(weapon),
                    character.getClass().getSimpleName() + " with " + weapon.getClass().getSimpleName());
        }
    }

    // ---------- Armor ----------

    @Test
    void equippingArmorAddsMaxHealthAndDefense() {
        knight.equipArmor(new Armor("Plate", 20, 5));

        assertEquals(140, knight.getMaxHealth());
        assertEquals(20, knight.getDefense());
    }

    @Test
    void unequippingArmorRestoresStatsAndCapsCurrentHealth() {
        knight.equipArmor(new Armor("Plate", 20, 5));
        knight.gainXp(100); // level up restores HP to the (armor-boosted) maximum

        knight.unequipArmor();

        assertNull(knight.getEquippedArmor());
        assertEquals(135, knight.getMaxHealth());
        assertEquals(135, knight.getCurrentHealth());
        assertEquals(17, knight.getDefense());
    }

    @Test
    void replacingArmorDoesNotStackBonuses() {
        knight.equipArmor(new Armor("Leather", 20, 5));

        knight.equipArmor(new Armor("Plate", 40, 10));

        assertEquals(160, knight.getMaxHealth());
        assertEquals(25, knight.getDefense());
    }

    // ---------- Inventory ----------

    @Test
    void usingAHealthPotionConsumesOneAndHeals() {
        knight.addItem(new HealthPotion());
        knight.addItem(new HealthPotion());
        knight.takeDamage(65); // HP 70

        knight.useItemByType(HealthPotion.class);

        assertEquals(120, knight.getCurrentHealth());
        assertTrue(knight.hasItems());
        String inventory = capture(knight::showInventory);
        assertTrue(inventory.contains("Health Potion x1"), inventory);
    }

    @Test
    void usingTheLastItemEmptiesTheInventory() {
        knight.addItem(new ManaPotion());

        knight.useItemByType(ManaPotion.class);

        assertFalse(knight.hasItems());
    }

    @Test
    void usingAnItemThePlayerDoesNotHaveChangesNothing() {
        knight.addItem(new HealthPotion());

        knight.useItemByType(ManaPotion.class);

        assertTrue(knight.hasItems());
        assertEquals(1, knight.getInventoryItemTypes().size());
    }

    @Test
    void inventoryTypesAreListedOncePerType() {
        knight.addItem(new HealthPotion());
        knight.addItem(new HealthPotion());
        knight.addItem(new ManaPotion());

        assertEquals(2, knight.getInventoryItemTypes().size());
    }

    // ---------- Gold ----------

    @Test
    void goldCanBeAddedAndSpent() {
        knight.addGold(100);
        knight.addGold(-30);

        assertEquals(70, knight.getGold());
    }

    @Test
    void gainingGoldIsAnnouncedButSpendingIsNot() {
        knight.addGold(100);

        String gained = capture(() -> knight.addGold(50));
        String spent = capture(() -> knight.addGold(-30));

        assertTrue(gained.contains("received 50 gold"));
        assertEquals("", spent);
    }
}
