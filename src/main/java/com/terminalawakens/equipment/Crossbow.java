package com.terminalawakens.equipment;

public class Crossbow extends Weapon {
    public Crossbow() {
        super("Crossbow", 6);
    }

    public Crossbow(String name, int bonusAttack) {
        super(name, bonusAttack);
    }
}
