package com.terminalawakens.equipment;

public abstract class Equipment {
    protected String name;
    protected int bonusHealth;
    protected int bonusAttack;
    protected int bonusDefense;

    public Equipment(String name, int bonusHealth, int bonusAttack, int bonusDefense) {
        this.name = name;
        this.bonusHealth = bonusHealth;
        this.bonusAttack = bonusAttack;
        this.bonusDefense = bonusDefense;
    }

    public String getName() {
        return name;
    }

    public int getBonusHealth() {
        return bonusHealth;
    }

    public int getBonusAttack() {
        return bonusAttack;
    }

    public int getBonusDefense() {
        return bonusDefense;
    }
}
