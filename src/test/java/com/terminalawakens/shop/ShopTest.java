package com.terminalawakens.shop;

import com.terminalawakens.character.Character;
import com.terminalawakens.character.Knight;
import com.terminalawakens.items.ItemFactory;
import com.terminalawakens.testsupport.QuietTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShopTest extends QuietTest {

    private static final int HEALTH_POTION = 1; // 50 gold
    private static final int MANA_POTION = 2;   // 40 gold

    private Character player;
    private Shop shop;

    @BeforeEach
    void setUp() {
        player = new Knight("Arthur");
        shop = new Shop(ItemFactory.getShopItems(), ItemFactory.getShopPrices().subList(0, 2));
    }

    @Test
    void buyingItemsSpendsGoldAndAddsThemToTheInventory() {
        player.addGold(1000);

        shop.buyItem(player, HEALTH_POTION, 3);

        assertEquals(850, player.getGold());
        String inventory = capture(player::showInventory);
        assertTrue(inventory.contains("Health Potion x3"), inventory);
    }

    @Test
    void playerCanSpendExactlyAllTheirGold() {
        player.addGold(80);

        shop.buyItem(player, MANA_POTION, 2);

        assertEquals(0, player.getGold());
        assertTrue(player.hasItems());
    }

    @Test
    void notEnoughGoldBuysNothing() {
        player.addGold(49);

        shop.buyItem(player, HEALTH_POTION, 1);

        assertEquals(49, player.getGold());
        assertFalse(player.hasItems());
    }

    @Test
    void quantityOutsideTheLimitsIsRejected() {
        player.addGold(1000);

        shop.buyItem(player, HEALTH_POTION, 0);
        shop.buyItem(player, HEALTH_POTION, -5);
        shop.buyItem(player, HEALTH_POTION, Shop.MAX_QUANTITY + 1);

        assertEquals(1000, player.getGold());
        assertFalse(player.hasItems());
    }

    @Test
    void hugeQuantityCannotOverflowThePriceIntoFreeGold() {
        // Regression: 85899345 * 50 overflowed an int to -46 and the player received gold
        player.addGold(10);

        shop.buyItem(player, HEALTH_POTION, 85_899_345);
        shop.buyItem(player, HEALTH_POTION, Integer.MAX_VALUE);

        assertEquals(10, player.getGold());
        assertFalse(player.hasItems());
    }

    @Test
    void invalidItemNumberIsRejected() {
        player.addGold(1000);

        shop.buyItem(player, 0, 1);
        shop.buyItem(player, 3, 1);
        shop.buyItem(player, -1, 1);

        assertEquals(1000, player.getGold());
        assertFalse(player.hasItems());
    }

    @Test
    void maximumQuantityIsAllowedWhenAffordable() {
        player.addGold(Shop.MAX_QUANTITY * 40);

        shop.buyItem(player, MANA_POTION, Shop.MAX_QUANTITY);

        assertEquals(0, player.getGold());
        String inventory = capture(player::showInventory);
        assertTrue(inventory.contains("Mana Potion x" + Shop.MAX_QUANTITY), inventory);
    }
}
