package com.terminalawakens.character;

import com.terminalawakens.creatures.Monster;
import com.terminalawakens.equipment.Rod;
import com.terminalawakens.equipment.Wand;
import com.terminalawakens.equipment.Weapon;

public class Sorcerer extends Spellcaster {

    public Sorcerer(String name) {
        super(name, 60, 110, 18, 25, 8);
    }

    @Override
    public void performSpecialAttack(Monster target) {
        castSpell(target, 25, "Fireball");
    }

    @Override
    protected double manaShieldAbsorption() {
        return 0.60; // 60% absorption
    }

    @Override
    protected void increaseStats() {
        maxHealth += 5;
        maxMana += 30;
        basicAttack += 2;
        specialAttack += 5;
        defense += 1;
    }

    @Override
    public boolean canEquip(Weapon weapon) {
        return weapon instanceof Wand || weapon instanceof Rod;
    }

}
