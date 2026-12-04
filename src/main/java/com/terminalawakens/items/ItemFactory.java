package com.terminalawakens.items;

import com.terminalawakens.character.Character;
import com.terminalawakens.character.Druid;
import com.terminalawakens.character.Knight;
import com.terminalawakens.character.Paladin;
import com.terminalawakens.character.Sorcerer;
import com.terminalawakens.equipment.Armor;
import com.terminalawakens.equipment.Crossbow;
import com.terminalawakens.equipment.Equipment;
import com.terminalawakens.equipment.Rod;
import com.terminalawakens.equipment.Sword;
import com.terminalawakens.equipment.Wand;
import com.terminalawakens.shop.Offer;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ItemFactory {

    private static final Random random = new Random();

    // Each vocation has one signature weapon in the shop, 3 attack above its starter weapon
    private static final int SIGNATURE_WEAPON_PRICE = 200;
    private static final int ARMOR_PRICE = 100;

    public static Item getRandomLoot() {
        List<Item> lootPool = List.of(
                new HealthPotion(30),
                new ManaPotion(25),
                new HealthPotion(50)
        );

        return lootPool.get(random.nextInt(lootPool.size()));
    }

    public static List<Offer<Item>> getItemOffers() {
        return List.of(
                new Offer<>(new HealthPotion(50), 50),
                new Offer<>(new ManaPotion(40), 40)
        );
    }

    /**
     * The equipment sold to this player: the signature weapon of their vocation and an armor.
     */
    public static List<Offer<Equipment>> getEquipmentOffers(Character player) {
        List<Offer<Equipment>> offers = new ArrayList<>();
        offers.add(new Offer<>(signatureWeapon(player), SIGNATURE_WEAPON_PRICE));
        offers.add(new Offer<>(new Armor("Leather Armor", 20, 5), ARMOR_PRICE));
        return offers;
    }

    private static Equipment signatureWeapon(Character player) {
        if (player instanceof Knight) return new Sword("Iron Sword", 7);                    // Club +4
        if (player instanceof Paladin) return new Crossbow("Crossbow Of Heavens", 8);       // Bow +5
        if (player instanceof Druid) return new Rod("Wrath Rod", 7);                        // Rod +4
        if (player instanceof Sorcerer) return new Wand("Volcano Wand", 9);                 // Wand +6
        throw new IllegalArgumentException("Unknown vocation: " + player.getClass().getSimpleName());
    }
}
