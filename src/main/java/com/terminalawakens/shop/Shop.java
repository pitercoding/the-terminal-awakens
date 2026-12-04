package com.terminalawakens.shop;

import com.terminalawakens.character.Character;
import com.terminalawakens.items.Item;

import java.util.List;

/**
 * Sells consumable items (potions), in any quantity up to {@link #MAX_QUANTITY}.
 */
public class Shop {

    public static final int MAX_QUANTITY = 99;

    private final List<Offer<Item>> offers;

    public Shop(List<Offer<Item>> offers) {
        this.offers = offers;
    }

    public int size() {
        return offers.size();
    }

    public void showItems() {
        for (int i = 0; i < offers.size(); i++) {
            Offer<Item> offer = offers.get(i);
            System.out.println((i + 1) + " - " + offer.product().getName()
                    + " | Price: " + offer.price() + " gold");
        }
        System.out.println("0 - Exit shop");
    }

    public void buyItem(Character player, int choice, int quantity) {

        if (choice < 1 || choice > offers.size()) {
            System.out.println("❌ Invalid item choice.");
            return;
        }

        if (quantity < 1 || quantity > MAX_QUANTITY) {
            System.out.println("❌ Quantity must be between 1 and " + MAX_QUANTITY + ".");
            return;
        }

        Offer<Item> offer = offers.get(choice - 1);
        long totalPrice = (long) offer.price() * quantity; // long: no int overflow

        if (player.getGold() < totalPrice) {
            System.out.println("❌ Not enough gold.");
            return;
        }

        for (int i = 0; i < quantity; i++) {
            player.addItem(offer.product());
        }

        // Safe cast: totalPrice <= player's gold, which is an int
        player.addGold(-(int) totalPrice);

        System.out.println("✅ Bought " + quantity + "x " + offer.product().getName()
                + " for " + totalPrice + " gold.");
    }
}
