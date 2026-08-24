package org.example.datalayer.dto;

import java.util.List;

public class PlayerDTO {
    private String name;
    private int x;
    private int y;
    private int hp;
    private int maxHp;
    private int agility;
    private int strength;
    private boolean isAsleep;
    private BackpackDTO inventory;
    private ItemDTO currentWeapon;
    private PlayerStatsDTO stats;
    private List<EffectDTO> effects;

    public PlayerDTO() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public int getHp() {
        return hp;
    }

    public void setHp(int hp) {
        this.hp = hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public void setMaxHp(int maxHp) {
        this.maxHp = maxHp;
    }

    public int getAgility() {
        return agility;
    }

    public void setAgility(int agility) {
        this.agility = agility;
    }

    public int getStrength() {
        return strength;
    }

    public void setStrength(int strength) {
        this.strength = strength;
    }

    public boolean isAsleep() {
        return isAsleep;
    }

    public void setAsleep(boolean asleep) {
        isAsleep = asleep;
    }

    public BackpackDTO getInventory() {
        return inventory;
    }

    public void setInventory(BackpackDTO inventory) {
        this.inventory = inventory;
    }

    public ItemDTO getCurrentWeapon() {
        return currentWeapon;
    }

    public void setCurrentWeapon(ItemDTO currentWeapon) {
        this.currentWeapon = currentWeapon;
    }

    public PlayerStatsDTO getStats() {
        return stats;
    }

    public void setStats(PlayerStatsDTO stats) {
        this.stats = stats;
    }

    public List<EffectDTO> getEffects() {
        return effects;
    }

    public void setEffects(List<EffectDTO> effects) {
        this.effects = effects;
    }
}