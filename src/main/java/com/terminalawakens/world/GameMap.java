package com.terminalawakens.world;

import com.terminalawakens.util.ui.Ui;

import static com.terminalawakens.world.TileType.*;

/**
 * The game world: a grid of tiles. It stores the map, prints it with the
 * player's position and clears the tiles that are consumed (monsters and loot).
 * When every monster has been defeated, the map goes back to its original layout.
 */
public class GameMap {
    private static final TileType[][] INITIAL_LAYOUT = {
            {EMPTY, MONSTER, EMPTY, MONSTER, LOOT, EMPTY},
            {MONSTER, EMPTY, MONSTER, EMPTY, MONSTER, LOOT},
            {EMPTY, LOOT, SHOP, NPC, MONSTER, EMPTY},
            {MONSTER, EMPTY, MONSTER, EMPTY, LOOT, MONSTER},
            {LOOT, MONSTER, EMPTY, MONSTER, EMPTY, MONSTER},
            {EMPTY, NPC, EMPTY, MONSTER, NPC, BOSS}
    };

    private final TileType[][] map = copyOf(INITIAL_LAYOUT);

    private static TileType[][] copyOf(TileType[][] layout) {
        TileType[][] copy = new TileType[layout.length][];
        for (int y = 0; y < layout.length; y++) {
            copy[y] = layout[y].clone();
        }
        return copy;
    }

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

    /**
     * Clears the tile if it is a monster or loot. When this was the last monster,
     * the map is restored to its original layout (the cleared tile stays empty, because
     * the player is standing on it).
     *
     * @return true if the map was restored, so monsters and loot are back
     */
    public boolean clearTileIfConsumable(int x, int y) {
        TileType tile = map[y][x];
        if (tile != MONSTER && tile != LOOT) {
            return false;
        }

        map[y][x] = EMPTY;

        if (tile == MONSTER && !hasMonsters()) {
            restore();
            map[y][x] = EMPTY;
            return true;
        }
        return false;
    }

    private boolean hasMonsters() {
        for (TileType[] row : map) {
            for (TileType tile : row) {
                if (tile == MONSTER) return true;
            }
        }
        return false;
    }

    private void restore() {
        for (int y = 0; y < INITIAL_LAYOUT.length; y++) {
            map[y] = INITIAL_LAYOUT[y].clone();
        }
    }
}
