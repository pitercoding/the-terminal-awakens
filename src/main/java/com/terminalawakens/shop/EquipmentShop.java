package com.terminalawakens.shop;

import com.terminalawakens.character.Character;
import com.terminalawakens.equipment.Armor;
import com.terminalawakens.equipment.Equipment;
import com.terminalawakens.equipment.Weapon;

import java.util.List;

/**
 * Sells weapons and armor. The item is equipped right away, and the player
 * is only charged if it was actually equipped.
 */
public class EquipmentShop {

    private final List<Offer<Equipment>> offers;

    public EquipmentShop(List<Offer<Equipment>> offers) {
        this.offers = offers;
    }

    public int size() {
        return offers.size();
    }

    public void showItems() {
        for (int i = 0; i < offers.size(); i++) {
            Offer<Equipment> offer = offers.get(i);
            System.out.printf(
                    "%d - %-20s | Price: %d gold%n",
                    i + 1,
                    offer.product().getName(),
                    offer.price()
            );
        }
        System.out.println("0 - Exit shop");
    }

    /**
     * Buys and equips the offer with the given number (1-based).
     *
     * @return true if the player paid and equipped the item, false otherwise (nothing is charged)
     */
    public boolean buy(Character player, int choice) {

        if (choice < 1 || choice > offers.size()) {
            System.out.println("❌ Invalid choice.");
            return false;
        }

        Offer<Equipment> offer = offers.get(choice - 1);
        Equipment equipment = offer.product();

        if (isAlreadyEquipped(player, equipment)) {
            System.out.println("ℹ️ " + equipment.getName() + " is already equipped. No gold was spent.");
            return false;
        }

        if (player.getGold() < offer.price()) {
            System.out.println("❌ Not enough gold.");
            return false;
        }

        boolean equipped = false;
        if (equipment instanceof Weapon weapon) {
            equipped = player.equipWeapon(weapon);
        } else if (equipment instanceof Armor armor) {
            player.equipArmor(armor);
            equipped = true;
        }

        if (!equipped) {
            System.out.println("No gold was spent.");
            return false;
        }

        player.addGold(-offer.price());
        System.out.println("✅ " + player.getName() + " bought "
                + equipment.getName() + " for " + offer.price() + " gold.");
        return true;
    }

    private boolean isAlreadyEquipped(Character player, Equipment equipment) {
        Equipment current = (equipment instanceof Weapon) ? player.getEquippedWeapon() : player.getEquippedArmor();
        return current != null && current.getName().equals(equipment.getName());
    }
}
