package com.terminalawakens.util.messages;

import com.terminalawakens.creatures.Monster;
import com.terminalawakens.creatures.MonsterFactory;
import org.junit.jupiter.api.Test;

import java.util.Random;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PortraitsTest {

    @Test
    void everyMonsterThatCanSpawnHasAPortrait() {
        Random random = new Random(3);
        Set<String> names = new TreeSet<>();
        for (int level = 1; level <= 8; level++) {
            for (int i = 0; i < 1000; i++) {
                Monster monster = MonsterFactory.spawnByLevel(level, random);
                names.add(monster.getName());
            }
        }

        assertTrue(names.size() >= 7, "expected all 7 normal monsters, got " + names);
        for (String name : names) {
            assertTrue(Portraits.forMonster(name).isPresent(), "no portrait for " + name);
        }
    }

    @Test
    void portraitsAreNotBlankAndFitInAnEightyColumnTerminal() {
        for (String name : new String[]{"Goblin", "Orc", "Vampire", "Giant Spider", "Troll", "Dragon", "Cyclops"}) {
            String portrait = Portraits.forMonster(name).orElseThrow();

            assertFalse(portrait.isBlank(), name);
            for (String line : portrait.split("\n")) {
                assertTrue(line.length() <= 80, name + " has a line wider than 80 columns: " + line);
            }
        }
    }

    @Test
    void unknownMonstersAndTheBossHaveNoNormalPortrait() {
        // The boss portrait is shown separately by the game engine
        assertTrue(Portraits.forMonster("Test Dummy").isEmpty());
        assertTrue(Portraits.forMonster("Terminal of Vortex").isEmpty());
        assertTrue(Portraits.forMonster("").isEmpty());
    }
}
