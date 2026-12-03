package com.terminalawakens.items;

import com.terminalawakens.character.Druid;
import com.terminalawakens.character.Knight;
import com.terminalawakens.character.Paladin;
import com.terminalawakens.character.Sorcerer;
import com.terminalawakens.equipment.Equipment;
import com.terminalawakens.equipment.Weapon;
import com.terminalawakens.testsupport.QuietTest;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ItemFactoryTest extends QuietTest {

    @Test
    void everyShopProductHasAPositivePrice() {
        int products = ItemFactory.getShopItems().size() + ItemFactory.getShopEquipments().size();
        List<Integer> prices = ItemFactory.getShopPrices();

        assertEquals(products, prices.size());
        assertTrue(prices.stream().allMatch(price -> price > 0));
    }

    @Test
    void everyWeaponSoldInTheShopCanBeEquippedByAtLeastOneVocation() {
        // Regression: the shop used to sell a weapon that no vocation could equip
        for (Equipment equipment : ItemFactory.getShopEquipments()) {
            if (equipment instanceof Weapon weapon) {
                boolean usable = new Knight("k").canEquip(weapon)
                        || new Paladin("p").canEquip(weapon)
                        || new Druid("d").canEquip(weapon)
                        || new Sorcerer("s").canEquip(weapon);

                assertTrue(usable, weapon.getName() + " cannot be used by any vocation");
            }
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
