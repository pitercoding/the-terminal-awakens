package com.terminalawakens.character;

import com.terminalawakens.creatures.Monster;
import com.terminalawakens.equipment.*;

public class Paladin extends Character {

    public Paladin(String name) {
        super(name, 95, 60, 15, 21, 10);
    }

    @Override
    public void performSpecialAttack(Monster target) {
        System.out.println("\n✨ " + name + " uses Divine Caldera!");
        castSpell(target, 15, "Divine Caldera");
    }

    @Override
    protected void increaseStats() {
        maxHealth += 10;
        maxMana += 12;
        basicAttack += 2;
        specialAttack += 3;
        defense += 2;
    }

    @Override
    public boolean canEquip(Weapon weapon) {
        return weapon instanceof Sword
                || weapon instanceof Bow
                || weapon instanceof Crossbow;
    }
}