package com.terminalawakens.shop;

import com.terminalawakens.character.Character;
import com.terminalawakens.character.Druid;
import com.terminalawakens.character.Knight;
import com.terminalawakens.character.Paladin;
import com.terminalawakens.character.Sorcerer;
import com.terminalawakens.character.StarterVocationKit;
import com.terminalawakens.equipment.Armor;
import com.terminalawakens.equipment.Equipment;
import com.terminalawakens.equipment.Wand;
import com.terminalawakens.items.ItemFactory;
import com.terminalawakens.testsupport.QuietTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EquipmentShopTest extends QuietTest {

    private static final int WEAPON = 1; // signature weapon of the vocation, 200 gold
    private static final int ARMOR = 2;  // Leather Armor, 100 gold

    private Knight knight;
    private EquipmentShop knightShop;

    @BeforeEach
    void setUp() {
        knight = new Knight("Arthur");
        knightShop = new EquipmentShop(ItemFactory.getEquipmentOffers(knight));
    }

    @Test
    void buyingTheWeaponChargesGoldAndEquipsIt() {
        knight.addGold(1000);

        boolean bought = knightShop.buy(knight, WEAPON);

        assertTrue(bought);
        assertEquals(800, knight.getGold());
        assertEquals("Iron Sword", knight.getEquippedWeapon().getName());
        assertEquals(13 + 7, knight.getBasicAttack());
    }

    @Test
    void everyVocationCanBuyItsOwnWeapon() {
        List<Character> vocations = List.of(new Knight("k"), new Paladin("p"), new Druid("d"), new Sorcerer("s"));

        for (Character vocation : vocations) {
            vocation.addGold(1000);
            EquipmentShop shop = new EquipmentShop(ItemFactory.getEquipmentOffers(vocation));

            assertTrue(shop.buy(vocation, WEAPON), vocation.getClass().getSimpleName());
            assertEquals(800, vocation.getGold());
        }
    }

    @Test
    void buyingTheWeaponReplacesTheStarterWithoutStackingBonuses() {
        StarterVocationKit.applyKit(knight); // Club +4
        knight.addGold(1000);

        knightShop.buy(knight, WEAPON);

        assertEquals("Iron Sword", knight.getEquippedWeapon().getName());
        assertEquals(13 + 7, knight.getBasicAttack());
    }

    @Test
    void buyingTheSameWeaponAgainIsRefusedAndNotCharged() {
        knight.addGold(1000);
        knightShop.buy(knight, WEAPON);
        int goldAfterFirstPurchase = knight.getGold();

        boolean boughtAgain = knightShop.buy(knight, WEAPON);

        assertFalse(boughtAgain);
        assertEquals(goldAfterFirstPurchase, knight.getGold());
        assertEquals(13 + 7, knight.getBasicAttack());
    }

    @Test
    void buyingTheSameArmorAgainIsRefusedAndNotCharged() {
        knight.addGold(1000);
        knightShop.buy(knight, ARMOR);

        boolean boughtAgain = knightShop.buy(knight, ARMOR);

        assertFalse(boughtAgain);
        assertEquals(900, knight.getGold());
        assertEquals(140, knight.getMaxHealth());
    }

    @Test
    void armorIsBoughtAndEquipped() {
        knight.addGold(100);

        boolean bought = knightShop.buy(knight, ARMOR);

        assertTrue(bought);
        assertEquals(0, knight.getGold());
        assertEquals("Leather Armor", knight.getEquippedArmor().getName());
        assertEquals(15 + 5, knight.getDefense());
    }

    @Test
    void notEnoughGoldBuysNothing() {
        knight.addGold(199);

        boolean bought = knightShop.buy(knight, WEAPON);

        assertFalse(bought);
        assertEquals(199, knight.getGold());
        assertNull(knight.getEquippedWeapon());
    }

    @Test
    void invalidChoiceBuysNothing() {
        knight.addGold(1000);

        assertFalse(knightShop.buy(knight, 0));
        assertFalse(knightShop.buy(knight, 3));
        assertFalse(knightShop.buy(knight, -1));

        assertEquals(1000, knight.getGold());
    }

    @Test
    void weaponTheVocationCannotUseIsNeverCharged() {
        // Regression: the shop used to take the gold even when equipping failed
        Equipment wand = new Wand("Volcano Wand", 9);
        EquipmentShop wrongShop = new EquipmentShop(List.of(new Offer<>(wand, 200)));
        knight.addGold(1000);

        boolean bought = wrongShop.buy(knight, 1);

        assertFalse(bought);
        assertEquals(1000, knight.getGold());
        assertNull(knight.getEquippedWeapon());
    }

    @Test
    void shopCanSellArmorOnlyToo() {
        Equipment armor = new Armor("Plate", 40, 10);
        EquipmentShop armorShop = new EquipmentShop(List.of(new Offer<>(armor, 300)));
        knight.addGold(300);

        assertTrue(armorShop.buy(knight, 1));
        assertEquals(0, knight.getGold());
    }
}
