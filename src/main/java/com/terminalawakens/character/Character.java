package com.terminalawakens.character;

import com.terminalawakens.creatures.Monster;
import com.terminalawakens.equipment.Armor;
import com.terminalawakens.equipment.Weapon;
import com.terminalawakens.items.Item;
import com.terminalawakens.util.ui.Ui;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public abstract class Character {

    protected String name;
    protected int currentHealth;
    protected int maxHealth;
    protected int currentMana;
    protected int maxMana;
    protected int basicAttack;
    protected int specialAttack;
    protected int defense;
    protected int level;
    protected int currentXp;
    protected int xpToNextLevel;
    protected List<Item> inventory;
    protected Weapon equippedWeapon;
    protected Armor equippedArmor;
    protected int gold;


    // =========== Constructor =========== //
    public Character(String name, int maxHealth, int maxMana, int basicAttack, int specialAttack, int defense) {
        this.name = name;
        this.maxHealth = maxHealth;
        this.currentHealth = maxHealth;
        this.maxMana = maxMana;
        this.currentMana = maxMana;
        this.basicAttack = basicAttack;
        this.specialAttack = specialAttack;
        this.defense = defense;
        this.level = 1;
        this.currentXp = 0;
        this.xpToNextLevel = 100;
        this.inventory = new ArrayList<>();
        this.gold = 0;
    }

    // =========== Getters =========== //
    public String getName() { return name; }
    public int getCurrentHealth() { return currentHealth; }
    public int getMaxHealth() { return maxHealth; }
    public int getCurrentMana() { return currentMana; }
    public int getMaxMana() { return maxMana; }
    public int getBasicAttack() { return basicAttack; }
    public int getSpecialAttack() { return specialAttack; }
    public int getDefense() { return defense; }
    public int getGold() { return gold; }
    public Weapon getEquippedWeapon() {return equippedWeapon; }
    public Armor getEquippedArmor() { return equippedArmor; }
    public int getLevel() { return level; }
    public int getCurrentXp() { return currentXp; }
    public int getXpToNextLevel() { return xpToNextLevel; }

    // ************** SPECIAL METHODS ************** //

    // =========== Attack =========== //
    public void performBasicAttack(Monster target) {
        String weaponName = (equippedWeapon != null)
                ? equippedWeapon.getName()
                : "Fists";

        Ui.action("⚔️ " + name + " attacks with " + weaponName + "!");
        target.takeDamage(basicAttack);
    }

    public abstract void performSpecialAttack(Monster target);

    protected void castSpell(Monster target, int manaCost, String spellName) {
        if (currentMana >= manaCost) {
            Ui.action("✨ " + name + " uses " + spellName + "!");
            target.takeDamage(specialAttack);
            currentMana -= manaCost;
        } else {
            Ui.warn("⚠️ " + name + " doesn't have enough mana to cast " + spellName + "!");
        }
    }

    // =========== Damage Handling =========== //
    public void takeDamage(int damage) {
        int actualDamage = Math.max(0, damage - defense);
        actualDamage = applyManaShield(actualDamage);

        currentHealth = Math.max(0, currentHealth - actualDamage);
        Ui.damageTaken(name + " took " + actualDamage + " damage. (" + currentHealth + "/" + maxHealth + " HP)");
    }

    protected int applyManaShield(int damage) { return damage; }

    public boolean isAlive() { return currentHealth > 0; }

    // =========== XP & Level =========== //
    public void gainXp(int amount) {
        Ui.xp("🎉 " + name + " gained " + amount + " XP!");
        currentXp += amount;

        while (currentXp >= xpToNextLevel) {
            levelUp();
        }
    }

    public void levelUp() {
        currentXp -= xpToNextLevel;
        level++;
        xpToNextLevel = (int) (xpToNextLevel * 1.5);

        increaseStats();
        restoreResources();

        Ui.levelUp("✨ LEVEL UP! " + name + " reached Level " + level + "!");
    }

    protected void restoreResources() {
        currentHealth = maxHealth;
        currentMana = maxMana;
    }

    protected void increaseStats() {
        maxHealth += 10;
        maxMana += 5;
        basicAttack += 2;
        specialAttack += 2;
        defense += 1;
    }

    // =========== Healing =========== //
    public void heal(int amount) {
        if (currentHealth == 0) {
            Ui.warn(name + " cannot be healed (defeated).");
            return;
        }

        int healed = Math.min(amount, maxHealth - currentHealth);
        currentHealth += healed;

        Ui.heal("💖 " + name + " healed " + healed + " HP. (" + currentHealth + "/" + maxHealth + " HP)");
    }

    public void restoreMana(int amount) {
        int restored = Math.min(amount, maxMana - currentMana);
        currentMana += restored;

        Ui.manaGain("🔮 " + name + " restored " + restored + " Mana. (" + currentMana + "/" + maxMana + " MP)");
    }

    // =========== Inventory =========== //
    public void addItem(Item item) {
        inventory.add(item);
    }

    public boolean hasItems() { return !inventory.isEmpty(); }

    private Map<String, Integer> getInventorySummary() {
        Map<String, Integer> summary = new LinkedHashMap<>();
        for (Item item : inventory) {
            summary.put(item.getName(), summary.getOrDefault(item.getName(), 0) + 1);
        }
        return summary;
    }

    public void showInventory() {
        Ui.header("INVENTORY");

        if (inventory.isEmpty()) {
            Ui.line(" Empty");
            return;
        }

        Map<String, Integer> summary = getInventorySummary();
        int index = 1;
        for (Map.Entry<String, Integer> entry : summary.entrySet()) {
            Ui.line(" " + index + " - " + entry.getKey() + " x" + entry.getValue());
            index++;
        }

        Ui.separator();
    }

    public List<Class<? extends Item>> getInventoryItemTypes() {
        return inventory.stream()
                .map(Item::getClass)
                .distinct()
                .collect(java.util.stream.Collectors.toList());
    }

    public void useItemByType(Class<? extends Item> itemType) {
        for (Item item : inventory) {
            if (item.getClass().equals(itemType)) {
                item.use(this);
                inventory.remove(item);
                return;
            }
        }

        Ui.error("❌ You don't have this item.");
    }

    // =========== Equipments =========== //
    public boolean canEquip(Weapon weapon) {
        return true; // default: any weapon can be used
    }

    /**
     * Equips the weapon if this vocation can use it.
     *
     * @return true if the weapon was equipped, false if this vocation cannot use it
     */
    public boolean equipWeapon(Weapon weapon) {
        if (!canEquip(weapon)) {
            Ui.error("❌ " + name + " cannot use " + weapon.getName());
            return false;
        }

        if (equippedWeapon != null) {
            Ui.line("🔁 Replacing weapon: " + equippedWeapon.getName());
            unequipWeapon();
        }

        equippedWeapon = weapon;
        basicAttack += weapon.getBonusAttack();
        specialAttack += weapon.getBonusAttack() / 2; // half of the weapon bonus

        Ui.success("⚔️ Equipped weapon: " + weapon.getName()
                + " (ATK +" + weapon.getBonusAttack() + ")");
        return true;
    }

    public void unequipWeapon() {
        if (equippedWeapon == null) return;

        basicAttack -= equippedWeapon.getBonusAttack();
        specialAttack -= equippedWeapon.getBonusAttack() / 2; // remove the special bonus too
        Ui.line("⚔️ Unequipped weapon: " + equippedWeapon.getName());
        equippedWeapon = null;
    }

    public void equipArmor(Armor armor) {
        if (equippedArmor != null) {
            Ui.line("🔁 Replacing armor: " + equippedArmor.getName());
            unequipArmor();
        }

        equippedArmor = armor;
        maxHealth += armor.getBonusHealth();
        defense += armor.getBonusDefense();

        Ui.success("🛡️ Equipped armor: " + armor.getName()
                + " (HP +" + armor.getBonusHealth()
                + ", DEF +" + armor.getBonusDefense() + ")");
    }

    public void unequipArmor() {
        if (equippedArmor == null) return;

        maxHealth -= equippedArmor.getBonusHealth();
        defense -= equippedArmor.getBonusDefense();

        if (currentHealth > maxHealth) {
            currentHealth = maxHealth;
        }

        Ui.line("🛡️ Unequipped armor: " + equippedArmor.getName());
        equippedArmor = null;
    }

    // =========== Gold =========== //
    public void addGold(int amount) {
        if (amount > 0) {
            Ui.gold("💰 " + name + " received " + amount + " gold.");
        } else if (amount < 0) {
            Ui.gold("💰 " + name + " spent " + (-amount) + " gold.");
        }
        gold += amount;
    }
}