package com.terminalawakens.engine;

import com.terminalawakens.character.Character;
import com.terminalawakens.character.Spellcaster;
import com.terminalawakens.creatures.Monster;
import com.terminalawakens.items.Item;
import com.terminalawakens.util.InputParser;
import com.terminalawakens.util.LootGenerator;
import com.terminalawakens.util.messages.Portraits;
import com.terminalawakens.util.messages.SlowConsole;
import com.terminalawakens.util.ui.Ui;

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

        Ui.header("BATTLE");
        Ui.action(player.getName() + " vs. " + monster.getName());
        Ui.blank();

        Portraits.forMonster(monster.getName())
                .ifPresent(portrait -> SlowConsole.printSlowly(portrait, 3));

        while (player.isAlive() && monster.isAlive()) {

            showStatus(player, monster);
            showCombatMenu();

            String input = scanner.nextLine();
            if (!input.matches("[1-5]")) {
                Ui.error("❌ Invalid option. Choose a number between 1 and 5.");
                continue; // back to the menu without losing the turn
            }

            int choice = Integer.parseInt(input);
            Ui.blank();

            switch (choice) {
                case 1 -> player.performBasicAttack(monster);
                case 2 -> player.performSpecialAttack(monster);
                case 3 -> {
                    if (!player.hasItems()) {
                        Ui.warn("🧪 Your inventory is empty.");
                        continue;
                    }

                    player.showInventory();

                    var itemTypes = player.getInventoryItemTypes();

                    System.out.print("Choose an item: ");
                    OptionalInt itemChoiceInput = InputParser.parseInRange(scanner.nextLine(), 1, itemTypes.size());

                    if (itemChoiceInput.isEmpty()) {
                        Ui.error("❌ Invalid item choice.");
                        continue;
                    }

                    Class<? extends Item> chosenType = itemTypes.get(itemChoiceInput.getAsInt() - 1);
                    player.useItemByType(chosenType);
                    continue; // using an item does not cost a turn
                }
                case 4 -> {
                    if (player instanceof Spellcaster caster) caster.toggleManaShield();
                    else Ui.warn("🛡️ Mana Shield not available for your vocation.");
                    continue; // does not cost a turn
                }
                case 5 -> {
                    if (attemptEscape()) {
                        Ui.success("🏃 " + player.getName() + " successfully escaped!");
                        return BattleResult.ESCAPED;
                    }
                    Ui.warn("🏃 " + player.getName() + " failed to escape!");
                }
                default -> {
                    Ui.error("❌ Invalid option!");
                    continue; // does not cost a turn
                }
            }

            if (monster.isAlive()) {
                Ui.blank();
                monster.attack(player);
            }
        }

        // Battle result
        Ui.blank();
        if (player.isAlive()) {
            Ui.victory("🎉 " + player.getName() + " won the battle!");

            player.gainXp(monster.getXpReward());
            player.addGold(monster.getGoldReward());

            LootGenerator.generateLoot(player);
            return BattleResult.VICTORY;
        }

        return BattleResult.DEFEAT;
    }

    private void showStatus(Character player, Monster monster) {
        String weaponName = (player.getEquippedWeapon() != null)
                ? player.getEquippedWeapon().getName()
                : "Fists";

        Ui.blank();
        Ui.separator();
        Ui.line(String.format("%s  Lv.%d  |  %s", player.getName(), player.getLevel(), weaponName));
        Ui.line(String.format("HP   %s %d/%d", Ui.healthBar(player.getCurrentHealth(), player.getMaxHealth()),
                player.getCurrentHealth(), player.getMaxHealth()));
        Ui.line(String.format("MP   %s %d/%d", Ui.manaBar(player.getCurrentMana(), player.getMaxMana()),
                player.getCurrentMana(), player.getMaxMana()));
        Ui.line(String.format("XP   %s %d/%d", Ui.xpBar(player.getCurrentXp(), player.getXpToNextLevel()),
                player.getCurrentXp(), player.getXpToNextLevel()));
        Ui.blank();
        Ui.line(monster.getName());
        Ui.line(String.format("HP   %s %d/%d", Ui.healthBar(monster.getCurrentHealth(), monster.getMaxHealth()),
                monster.getCurrentHealth(), monster.getMaxHealth()));
        Ui.separator();
    }

    private void showCombatMenu() {
        Ui.line(" 1 - Basic Attack     2 - Special Attack");
        Ui.line(" 3 - Use Item         4 - Toggle Mana Shield");
        Ui.line(" 5 - Run");
        System.out.print("Your choice: ");
    }

    private boolean attemptEscape() {
        return random.nextDouble() < 0.5;
    }
}
