package com.terminalawakens.character;

import com.terminalawakens.util.ui.Style;
import com.terminalawakens.util.ui.Ui;

/**
 * A vocation that can turn mana into protection (Mana Shield).
 * Subclasses only decide how much of the damage the shield absorbs.
 */
public abstract class Spellcaster extends Character {

    private boolean manaShieldActive = false;

    protected Spellcaster(String name, int maxHealth, int maxMana, int basicAttack, int specialAttack, int defense) {
        super(name, maxHealth, maxMana, basicAttack, specialAttack, defense);
    }

    /** Fraction of the incoming damage that the shield tries to absorb with mana (0.0 to 1.0). */
    protected abstract double manaShieldAbsorption();

    public void toggleManaShield() {
        manaShieldActive = !manaShieldActive;
        Ui.say(manaShieldActive ? Style.BOLD_CYAN : Style.GRAY, "🛡️ " + name + " has " + (manaShieldActive ? "activated" : "deactivated") + " Mana Shield!");
    }

    @Override
    protected int applyManaShield(int damage) {
        if (!manaShieldActive || currentMana <= 0) return damage;

        int absorbableDamage = (int) (damage * manaShieldAbsorption());
        int manaCost = Math.min(currentMana, absorbableDamage);

        currentMana -= manaCost;

        int finalDamage = damage - manaCost;

        if (currentMana == 0) {
            manaShieldActive = false;
            Ui.warn("🔮 Mana Shield broke!");
        }

        return finalDamage;
    }
}
