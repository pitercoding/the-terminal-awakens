package com.terminalawakens.engine;

import com.terminalawakens.character.Character;
import com.terminalawakens.character.Druid;
import com.terminalawakens.character.Sorcerer;
import com.terminalawakens.creatures.Monster;
import com.terminalawakens.util.InputParser;
import com.terminalawakens.util.LootGenerator;
import com.terminalawakens.util.messages.Portraits;
import com.terminalawakens.util.messages.SlowConsole;

import java.util.OptionalInt;
import java.util.Random;
import java.util.Scanner;

public class CombatEngine {

    private final Scanner scanner;
    private final Random random;

    public CombatEngine(Scanner scanner, Random random) {
        this.scanner = scanner;
        this.random = random;
    }

    public BattleResult battle(Character player, Monster monster) {

        System.out.println("\n=== Battle Start ===");
        System.out.println(player.getName() + " vs. " + monster.getName() + "\n");

        switch (monster.getName()) {
            case "Dragon" -> SlowConsole.printSlowly(Portraits.PortraitDragon(), 3);
            case "Giant Spider" -> SlowConsole.printSlowly(Portraits.PortraitGiantSpider(), 3);
            case "Goblin" -> SlowConsole.printSlowly(Portraits.PortraitGoblin(), 3);
            case "Vampire" -> SlowConsole.printSlowly(Portraits.PortraitVampire(), 3);
        }

        while (player.isAlive() && monster.isAlive()) {

            showStatus(player, monster);
            showCombatMenu();

            String input = scanner.nextLine();
            if (!input.matches("[1-5]")) {
                System.out.println("\n❌ Invalid option. Choose a number between 1 and 5.\n");
                continue; // volta pro menu sem perder turno
            }

            int choice = Integer.parseInt(input);
            System.out.println();

            switch (choice) {
                case 1 -> {
                    System.out.println("⚔️ " + player.getName() + " performs a Basic Attack!");
                    player.performBasicAttack(monster);
                    System.out.println();
                }
                case 2 -> {
                    System.out.println("✨ " + player.getName() + " uses Special Attack!");
                    player.performSpecialAttack(monster);
                    System.out.println();
                }
                case 3 -> {
                    if (!player.hasItems()) {
                        System.out.println("🧪 Your inventory is empty.\n");
                        continue;
                    }

                    player.showInventory();

                    var itemTypes = player.getInventoryItemTypes();

                    System.out.print("Choose an item: ");
                    OptionalInt itemChoiceInput = InputParser.parseInRange(scanner.nextLine(), 1, itemTypes.size());

                    if (itemChoiceInput.isEmpty()) {
                        System.out.println("❌ Invalid item choice.\n");
                        continue;
                    }

                    Class<? extends com.terminalawakens.items.Item> chosenType =
                            itemTypes.get(itemChoiceInput.getAsInt() - 1);
                    player.useItemByType(chosenType);

                    System.out.println();
                    continue; // usar item não perde turno
                }
                case 4 -> {
                    if (player instanceof Sorcerer sorcerer) sorcerer.toggleManaShield();
                    else if (player instanceof Druid druid) druid.toggleManaShield();
                    else System.out.println("🛡️ Mana Shield not available for your vocation.\n");
                    continue; // não perde o turno
                }
                case 5 -> {
                    if (attemptEscape()) {
                        System.out.println("🏃 " + player.getName() + " successfully escaped!\n");
                        return BattleResult.ESCAPED;
                    } else {
                        System.out.println("🏃 " + player.getName() + " failed to escape!\n");
                    }
                }
                default -> {
                    System.out.println("❌ Invalid option!\n");
                    continue; // não perde o turno
                }
            }

            if (monster.isAlive()) {
                System.out.println("⚔️ " + monster.getName() + " attacks!");
                monster.attack(player);
                System.out.println();
            }
        }

        // Resultado do combate
        if (player.isAlive()) {
            System.out.println("🎉 " + player.getName() + " won the battle!");

            player.gainXp(monster.getXpReward());
            player.addGold(monster.getGoldReward());

            LootGenerator.generateLoot(player);
            return BattleResult.VICTORY;
        }

        return BattleResult.DEFEAT;
    }

    private void showStatus(Character player, Monster monster) {
        System.out.println("--- Combat Status ---");
        String weaponName = (player.getEquippedWeapon() != null)
                ? player.getEquippedWeapon().getName()
                : "Fists";

        System.out.println(player.getName() +
                " | Level: " + player.getLevel() +
                " | XP: " + player.getCurrentXp() + "/" + player.getXpToNextLevel() +
                " | HP: " + player.getCurrentHealth() + "/" + player.getMaxHealth() +
                " | Mana: " + player.getCurrentMana() + "/" + player.getMaxMana() +
                " | Weapon: " + weaponName);

        System.out.println(monster.getName() +
                " | HP: " + monster.getCurrentHealth() + "/" + monster.getMaxHealth());

        System.out.println("---------------------\n");
    }

    private void showCombatMenu() {
        System.out.println("Choose your action:");
        System.out.println("1 - Basic Attack");
        System.out.println("2 - Special Attack");
        System.out.println("3 - Use Item");
        System.out.println("4 - Toggle Mana Shield");
        System.out.println("5 - Run");
        System.out.print("Your choice: ");
    }

    private boolean attemptEscape() {
        return random.nextDouble() < 0.5;
    }
}