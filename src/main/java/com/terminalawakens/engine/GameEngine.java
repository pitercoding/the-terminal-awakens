package com.terminalawakens.engine;

import com.terminalawakens.character.*;
import com.terminalawakens.character.Character;
import com.terminalawakens.creatures.MonsterFactory;
import com.terminalawakens.items.Item;
import com.terminalawakens.items.ItemFactory;
import com.terminalawakens.shop.EquipmentShop;
import com.terminalawakens.shop.Shop;
import com.terminalawakens.util.InputParser;
import com.terminalawakens.util.messages.GameEnd;
import com.terminalawakens.util.messages.GameStart;
import com.terminalawakens.util.messages.Portraits;
import com.terminalawakens.util.messages.SlowConsole;
import com.terminalawakens.util.ui.Style;
import com.terminalawakens.util.ui.Ui;
import com.terminalawakens.world.GameMap;
import com.terminalawakens.world.Position;
import com.terminalawakens.world.TileType;

import java.util.NoSuchElementException;
import java.util.OptionalInt;
import java.util.Random;
import java.util.Scanner;

public class GameEngine {

    private Character player;
    private final Scanner scanner;
    private final Random random;
    private final CombatEngine combatEngine;
    private final GameMap gameMap = new GameMap();
    private final Position playerPosition = new Position(0, 0);
    private boolean gameWon = false;

    private static final int BOSS_MIN_LEVEL = 4;

    private static final String[] EMPTY_MESSAGES = {
            "🌫️ The wind whispers ancient secrets...",
            "🍃 The path is silent, yet uneasy...",
            "🕯️ You feel like something is watching you...",
            "🌑 Only darkness answers your steps..."
    };

    public GameEngine(Scanner scanner, Random random) {
        this.scanner = scanner;
        this.random = random;
        this.combatEngine = new CombatEngine(scanner, random);
    }

    // ===================== Player Creation =====================
    private void createPlayer() {
        Ui.header("CREATE YOUR CHARACTER");

        System.out.print("Enter your character name: ");
        String characterName = scanner.nextLine();

        System.out.print("Enter your battle phrase: ");
        String catchPhrase = scanner.nextLine();

        Ui.blank();
        Ui.action("Choose your vocation:");
        Ui.line(" 1 - Knight     (tough, steady damage)");
        Ui.line(" 2 - Paladin    (balanced)");
        Ui.line(" 3 - Druid      (magic, a bit fragile)");
        Ui.line(" 4 - Sorcerer   (strongest attacks, fragile)");
        System.out.print("Your choice: ");

        int choice;
        while (true) {
            try {
                choice = Integer.parseInt(scanner.nextLine());
                if (choice >= 1 && choice <= 4) break;
            } catch (NumberFormatException ignored) {}
            Ui.error("❌ Invalid choice. Try again.");
        }

        switch (choice) {
            case 1 -> player = new Knight(characterName);
            case 2 -> player = new Paladin(characterName);
            case 3 -> player = new Druid(characterName);
            case 4 -> player = new Sorcerer(characterName);
        }

        Ui.blank();
        Ui.say(Style.BOLD_YELLOW, "🌟 " + player.getName() + " says: \"" + catchPhrase + "\"");
        Ui.say(Style.BOLD_YELLOW, "🌟 A new hero awakens...");
    }

    // ===================== Show Player Status =====================
    private void showPlayerStatus() {
        Ui.header("CHARACTER STATUS");
        Ui.line("Name:        " + player.getName());
        Ui.line("Vocation:    " + player.getClass().getSimpleName());
        Ui.line("Level:       " + player.getLevel());
        Ui.line("XP:          " + Ui.xpBar(player.getCurrentXp(), player.getXpToNextLevel())
                + " " + player.getCurrentXp() + "/" + player.getXpToNextLevel());
        Ui.line("HP:          " + Ui.healthBar(player.getCurrentHealth(), player.getMaxHealth())
                + " " + player.getCurrentHealth() + "/" + player.getMaxHealth());
        Ui.line("Mana:        " + Ui.manaBar(player.getCurrentMana(), player.getMaxMana())
                + " " + player.getCurrentMana() + "/" + player.getMaxMana());
        Ui.line("Basic ATK:   " + player.getBasicAttack());
        Ui.line("Special ATK: " + player.getSpecialAttack());
        Ui.line("Defense:     " + player.getDefense());

        String weaponName = (player.getEquippedWeapon() != null)
                ? player.getEquippedWeapon().getName()
                : "None";
        Ui.line("Weapon:      " + weaponName);
        Ui.gold("Gold:        " + player.getGold());
    }

    // ===================== Game Loop =====================
    public void start() {
        try {
            play();
        } catch (NoSuchElementException e) {
            // Scanner has no more input (for example Ctrl+D / Ctrl+Z or a closed pipe)
            Ui.blank();
            Ui.line("👋 Input closed. Exiting the game.");
        }
    }

    private void play() {
        // 1. Show the title and the lore before creating the character
        GameStart.showTitle();
        GameStart.startLore();

        // 2. Create the character
        createPlayer();
        StarterVocationKit.applyKit(player);
        showPlayerStatus();

        boolean running = true;

        while (running && player.isAlive() && !gameWon) {
            Ui.header("MENU");
            Ui.line(" 1 - Explore");
            Ui.line(" 2 - Show Player Status");
            Ui.line(" 3 - Visit Items Shop");
            Ui.line(" 4 - Visit Equipment Shop");
            Ui.line(" 5 - Exit");

            System.out.print("Your option: ");
            String choice = scanner.nextLine();

            switch (choice) {
                case "1" -> explore();
                case "2" -> showPlayerStatus();
                case "3" -> visitItemShop();
                case "4" -> visitEquipmentShop();
                case "5" -> running = false;
                default -> Ui.error("❌ Invalid option.");
            }
        }

        if (!player.isAlive()) {
            Ui.blank();
            Ui.say(Style.BOLD_RED, "💀 Game Over.");
        } else if (!gameWon) {
            Ui.blank();
            Ui.line("👋 Thanks for playing!");
        }
    }

    // ===================== Explore =====================
    private void explore() {
        boolean exploring = true;

        Ui.header("EXPLORE");
        Ui.warn("🧭 Use W A S D to move | Q to exit exploration");

        while (exploring) {
            Ui.blank();
            gameMap.printMap(playerPosition.x, playerPosition.y);

            System.out.print("Move: ");
            String input = scanner.nextLine().toUpperCase();

            int newX = playerPosition.x;
            int newY = playerPosition.y;

            switch (input) {
                case "W" -> newY--;
                case "S" -> newY++;
                case "A" -> newX--;
                case "D" -> newX++;
                case "Q" -> {
                    exploring = false;
                    continue; // leave without triggering the current tile again
                }
                default -> {
                    Ui.error("❌ Invalid command");
                    continue;
                }
            }

            if (newX < 0 || newY < 0 ||
                    newX >= gameMap.getWidth() ||
                    newY >= gameMap.getHeight()) {
                Ui.error("⛔ You can't go there.");
                continue;
            }

            playerPosition.x = newX;
            playerPosition.y = newY;

            TileType tile = gameMap.getTile(newX, newY);

            switch (tile) {
                case MONSTER -> handleMonster();
                case LOOT -> handleLoot();
                case NPC -> handleNpc();
                case SHOP -> visitItemShop();
                case EMPTY -> handleEmpty();
                case BOSS -> {
                    handleBoss();
                    exploring = false; // end the exploration
                }
            }

            // Stop exploring if the player died or the game was won
            if (!player.isAlive() || gameWon) {
                exploring = false;
            }
        }
    }

    private void handleMonster() {
        Ui.blank();
        Ui.warn("⚔️ You feel a hostile presence...");
        BattleResult result = combatEngine.battle(player, MonsterFactory.spawnByLevel(player.getLevel(), random));

        // Only a victory removes the monster; if the player fled, it is still there
        if (result != BattleResult.VICTORY) {
            return;
        }

        boolean mapRestored = gameMap.clearTileIfConsumable(playerPosition.x, playerPosition.y);
        if (mapRestored) {
            Ui.blank();
            Ui.story("🌫️ The labyrinth shifts... new monsters and treasures appear.");
        }
    }

    private void handleLoot() {
        Item loot = ItemFactory.getRandomLoot();
        player.addItem(loot);

        Ui.blank();
        Ui.success("🎁 You found: " + loot.getName());

        gameMap.clearTileIfConsumable(playerPosition.x, playerPosition.y);
    }

    private void handleNpc() {
        String[] dialogues = {
                "The deeper you go, the quieter the world becomes.",
                "Gold fades. Wisdom doesn't.",
                "The boss waits where the map ends.",
                "You must grow stronger before facing him..."
        };

        Ui.blank();
        Ui.say(Style.BOLD_MAGENTA, "🧙 Old Eremo:");
        String dialogue = dialogues[random.nextInt(dialogues.length)];
        Ui.story("\"" + dialogue + "\"");
    }

    private void handleEmpty() {
        String msg = EMPTY_MESSAGES[random.nextInt(EMPTY_MESSAGES.length)];

        Ui.blank();
        Ui.story(msg);

        double roll = random.nextDouble();

        if (roll < 0.10) {
            handleMonster();
        } else if (roll < 0.15) {
            handleLoot();
        }
    }

    private void handleBoss() {
        if (player.getLevel() < BOSS_MIN_LEVEL) {
            Ui.blank();
            Ui.warn("⚠️ You feel you are not strong enough to face this foe. "
                    + "Reach at least Level " + BOSS_MIN_LEVEL + " before challenging the boss.");
            return; // the boss does not appear yet
        }

        Ui.blank();
        Ui.say(Style.BOLD_RED, "👑 A dark presence overwhelms the air...");
        Ui.say(Style.BOLD_RED, "This is it.");

        SlowConsole.printSlowly(Portraits.PortraitTerminalOfVortex(), 5);

        GameStart.encounterTerminal();

        BattleResult result = combatEngine.battle(player, MonsterFactory.spawnBoss());

        switch (result) {
            case VICTORY -> {
                Ui.victory("🏆 You defeated the Terminal of Vortex!");

                // ================== FINAL LORE ==================
                GameEnd.finishTerminalOfVortex(player.getName());
                gameWon = true; // the main loop ends the game
            }
            case ESCAPED -> Ui.story(
                    "🌫️ You fled. The Terminal of Vortex still waits where the map ends.");
            case DEFEAT -> { } // the main loop handles the game over
        }
    }

    // ===================== Item Shop =====================
    private void visitItemShop() {
        Shop shop = new Shop(ItemFactory.getItemOffers());
        boolean shopping = true;

        Ui.header("ITEM SHOP");

        while (shopping) {
            shop.showItems();
            System.out.print("Choose item (number) or 0 to exit: ");
            OptionalInt itemChoiceInput = InputParser.parseInRange(scanner.nextLine(), 0, shop.size());

            if (itemChoiceInput.isEmpty()) {
                Ui.error("❌ Invalid choice.");
                continue;
            }

            int itemChoice = itemChoiceInput.getAsInt();

            if (itemChoice == 0) {
                shopping = false;
                continue;
            }

            System.out.print("Quantity (1-" + Shop.MAX_QUANTITY + "): ");
            OptionalInt quantityInput = InputParser.parseInRange(scanner.nextLine(), 1, Shop.MAX_QUANTITY);

            if (quantityInput.isEmpty()) {
                Ui.error("❌ Invalid quantity. Choose a number between 1 and " + Shop.MAX_QUANTITY + ".");
                continue;
            }

            shop.buyItem(player, itemChoice, quantityInput.getAsInt());
            Ui.gold("💰 Current gold: " + player.getGold());
        }
    }

    // ===================== Equipment Shop =====================
    private void visitEquipmentShop() {
        EquipmentShop shop = new EquipmentShop(ItemFactory.getEquipmentOffers(player));
        boolean shopping = true;

        Ui.header("EQUIPMENT SHOP");

        while (shopping) {
            shop.showItems();
            System.out.print("Your choice: ");

            OptionalInt choiceInput = InputParser.parseInRange(scanner.nextLine(), 0, shop.size());

            if (choiceInput.isEmpty()) {
                Ui.error("❌ Invalid choice.");
                continue;
            }

            int choice = choiceInput.getAsInt();

            if (choice == 0) {
                shopping = false;
                continue;
            }

            shop.buy(player, choice);
            Ui.gold("💰 Current gold: " + player.getGold());
        }
    }
}
