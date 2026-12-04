package com.terminalawakens.items;

import com.terminalawakens.character.Character;
import com.terminalawakens.character.Druid;
import com.terminalawakens.character.Knight;
import com.terminalawakens.character.Paladin;
import com.terminalawakens.character.Sorcerer;
import com.terminalawakens.character.StarterVocationKit;
import com.terminalawakens.equipment.Armor;
import com.terminalawakens.equipment.Equipment;
import com.terminalawakens.equipment.Weapon;
import com.terminalawakens.shop.Offer;
import com.terminalawakens.testsupport.QuietTest;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ItemFactoryTest extends QuietTest {

    private static List<Character> allVocations() {
        return List.of(new Knight("k"), new Paladin("p"), new Druid("d"), new Sorcerer("s"));
    }

    @Test
    void itemOffersHaveNamesAndPositivePrices() {
        List<Offer<Item>> offers = ItemFactory.getItemOffers();

        assertFalse(offers.isEmpty());
        for (Offer<Item> offer : offers) {
            assertFalse(offer.product().getName().isBlank());
            assertTrue(offer.price() > 0);
        }
    }

    @Test
    void everyVocationIsOfferedItsOwnSignatureWeaponAndAnArmor() {
        String[] expectedWeapons = {"Iron Sword", "Crossbow Of Heavens", "Wrath Rod", "Volcano Wand"};
        List<Character> vocations = allVocations();

        for (int i = 0; i < vocations.size(); i++) {
            List<Offer<Equipment>> offers = ItemFactory.getEquipmentOffers(vocations.get(i));

            assertEquals(2, offers.size());
            assertEquals(expectedWeapons[i], offers.get(0).product().getName());
            assertInstanceOf(Armor.class, offers.get(1).product());
            assertTrue(offers.stream().allMatch(offer -> offer.price() > 0));
        }
    }

    @Test
    void theOfferedWeaponCanBeUsedByThatVocation() {
        // Regression: the shop used to sell a weapon that no vocation could equip
        for (Character vocation : allVocations()) {
            Weapon weapon = (Weapon) ItemFactory.getEquipmentOffers(vocation).get(0).product();

            assertTrue(vocation.canEquip(weapon),
                    vocation.getClass().getSimpleName() + " cannot use " + weapon.getName());
        }
    }

    @Test
    void theOfferedWeaponIsAnUpgradeOverTheStarterWeapon() {
        for (Character vocation : allVocations()) {
            StarterVocationKit.applyKit(vocation);
            Weapon starter = vocation.getEquippedWeapon();
            Weapon offered = (Weapon) ItemFactory.getEquipmentOffers(vocation).get(0).product();

            assertTrue(offered.getBonusAttack() > starter.getBonusAttack(),
                    offered.getName() + " should beat " + starter.getName());
        }
    }

    @Test
    void randomLootIsAlwaysAnItem() {
        for (int i = 0; i < 50; i++) {
            Item loot = ItemFactory.getRandomLoot();

            assertFalse(loot.getName().isBlank());
        }
    }
}
