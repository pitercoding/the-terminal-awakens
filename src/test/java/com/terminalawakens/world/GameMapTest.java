package com.terminalawakens.world;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
