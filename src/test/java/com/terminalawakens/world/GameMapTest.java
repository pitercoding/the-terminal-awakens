package com.terminalawakens.world;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameMapTest {

    @Test
    void mapIsSixBySix() {
        GameMap map = new GameMap();

        assertEquals(6, map.getWidth());
        assertEquals(6, map.getHeight());
    }

    @Test
    void bossIsInTheLastCorner() {
        assertEquals(TileType.BOSS, new GameMap().getTile(5, 5));
    }

    @Test
    void monsterAndLootTilesAreConsumed() {
        GameMap map = new GameMap();
        assertEquals(TileType.MONSTER, map.getTile(1, 0));
        assertEquals(TileType.LOOT, map.getTile(4, 0));

        map.clearTileIfConsumable(1, 0);
        map.clearTileIfConsumable(4, 0);

        assertEquals(TileType.EMPTY, map.getTile(1, 0));
        assertEquals(TileType.EMPTY, map.getTile(4, 0));
    }

    private static GameMap mapWithOneMonsterLeft(int[] last) {
        GameMap map = new GameMap();
        for (int y = 0; y < map.getHeight(); y++) {
            for (int x = 0; x < map.getWidth(); x++) {
                if (map.getTile(x, y) == TileType.MONSTER && last[0] < 0) {
                    last[0] = x;
                    last[1] = y;
                } else if (map.getTile(x, y) == TileType.MONSTER) {
                    map.clearTileIfConsumable(x, y);
                }
            }
        }
        return map;
    }

    @Test
    void mapIsRestoredWhenTheLastMonsterIsDefeated() {
        int[] last = {-1, -1};
        GameMap map = mapWithOneMonsterLeft(last);
        map.clearTileIfConsumable(4, 0); // loot is gone too
        assertEquals(TileType.EMPTY, map.getTile(4, 0));

        boolean restored = map.clearTileIfConsumable(last[0], last[1]);

        assertTrue(restored);
        assertEquals(TileType.LOOT, map.getTile(4, 0));
        assertEquals(TileType.MONSTER, map.getTile(3, 0));
        assertEquals(TileType.SHOP, map.getTile(2, 2));
        assertEquals(TileType.BOSS, map.getTile(5, 5));
    }

    @Test
    void tileUnderThePlayerStaysEmptyAfterRestore() {
        int[] last = {-1, -1};
        GameMap map = mapWithOneMonsterLeft(last);

        map.clearTileIfConsumable(last[0], last[1]);

        assertEquals(TileType.EMPTY, map.getTile(last[0], last[1]));
    }

    @Test
    void mapIsNotRestoredWhileMonstersRemain() {
        GameMap map = new GameMap();

        assertFalse(map.clearTileIfConsumable(1, 0));
        assertEquals(TileType.MONSTER, map.getTile(3, 0));
    }

    @Test
    void clearingLootAloneNeverRestoresTheMap() {
        GameMap map = new GameMap();

        assertFalse(map.clearTileIfConsumable(4, 0));
        assertEquals(TileType.EMPTY, map.getTile(4, 0));
    }

    @Test
    void restoredMapCanBeClearedAgain() {
        int[] last = {-1, -1};
        GameMap map = mapWithOneMonsterLeft(last);
        map.clearTileIfConsumable(last[0], last[1]); // first restore

        map.clearTileIfConsumable(3, 0); // a fresh monster is consumed normally

        assertEquals(TileType.EMPTY, map.getTile(3, 0));
        assertEquals(TileType.MONSTER, map.getTile(0, 1));
    }

    @Test
    void shopNpcAndBossTilesAreNeverConsumed() {
        GameMap map = new GameMap();

        map.clearTileIfConsumable(2, 2); // shop
        map.clearTileIfConsumable(3, 2); // NPC
        map.clearTileIfConsumable(5, 5); // boss

        assertEquals(TileType.SHOP, map.getTile(2, 2));
        assertEquals(TileType.NPC, map.getTile(3, 2));
        assertEquals(TileType.BOSS, map.getTile(5, 5));
    }
}
