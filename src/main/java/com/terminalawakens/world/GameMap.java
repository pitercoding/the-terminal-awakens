package com.terminalawakens.world;

import com.terminalawakens.util.ui.Ui;

import static com.terminalawakens.world.TileType.*;

/**
 * The game world: a grid of tiles. It stores the map, prints it with the
 * player's position and clears the tiles that are consumed (monsters and loot).
 */
public class GameMap {
    private final TileType[][] map = {
            {EMPTY, MONSTER, EMPTY, MONSTER, LOOT, EMPTY},
            {MONSTER, EMPTY, MONSTER, EMPTY, MONSTER, LOOT},
            {EMPTY, LOOT, SHOP, NPC, MONSTER, EMPTY},
            {MONSTER, EMPTY, MONSTER, EMPTY, LOOT, MONSTER},
            {LOOT, MONSTER, EMPTY, MONSTER, EMPTY, MONSTER},
            {EMPTY, NPC, EMPTY, MONSTER, NPC, BOSS}
    };

    public int getWidth() {
        return map[0].length;
    }

    public int getHeight() {
        return map.length;
    }

    public TileType getTile(int x, int y) {
        return map[y][x];
    }

    public void printMap(int playerX, int playerY) {
        for (int y = 0; y < map.length; y++) {
            for (int x = 0; x < map[y].length; x++) {
                if (x == playerX && y == playerY) {
                    System.out.print("\uD83E\uDDDD ");
                } else {
                    System.out.print(
                            switch (map[y][x]) {
                                case EMPTY -> "⬜ ";
                                case MONSTER -> "👹 ";
                                case LOOT -> "🎁 ";
                                case NPC -> "🧙 ";
                                case SHOP -> "🏪 ";
                                case BOSS -> "👑 ";
                            }
                    );
                }
            }
            System.out.println();
        }
        Ui.story("You 🧝  Monster 👹  Loot 🎁  NPC 🧙  Shop 🏪  Boss 👑");
    }

    public void clearTileIfConsumable(int x, int y) {
        if (map[y][x] == MONSTER || map[y][x] == LOOT) {
            map[y][x] = EMPTY;
        }
    }
}
