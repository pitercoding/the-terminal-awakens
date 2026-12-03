package com.terminalawakens.testsupport;

import com.terminalawakens.creatures.Monster;

/**
 * A simple monster with fully controlled stats, for deterministic tests.
 * Its name has no portrait, so no slow console printing happens.
 */
public class TestMonster extends Monster {

    public TestMonster(int maxHealth, int damage, int xpReward, int goldReward) {
        super("Test Dummy", maxHealth, damage, xpReward, goldReward);
    }
}
