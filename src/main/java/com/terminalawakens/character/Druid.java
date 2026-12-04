package com.terminalawakens.character;

import com.terminalawakens.creatures.Monster;
import com.terminalawakens.equipment.Bow;
import com.terminalawakens.equipment.Rod;
import com.terminalawakens.equipment.Weapon;

public class Druid extends Spellcaster {

    public Druid(String name) {
        super(name, 70, 100, 16, 22, 10);
    }

    @Override
    public void performSpecialAttack(Monster target) {
        castSpell(target, 20, "Nature's Wrath");
    }

    @Override
    protected double manaShieldAbsorption() {
        return 0.70; // 70% absorption
    }

    @Override
    protected void increaseStats() {
        maxHealth += 5;
        maxMana += 30;
        basicAttack += 1;
        specialAttack += 4;
        defense += 1;
    }

    @Override
    public boolean canEquip(Weapon weapon) {
        return weapon instanceof Rod || weapon instanceof Bow;
    }

}
