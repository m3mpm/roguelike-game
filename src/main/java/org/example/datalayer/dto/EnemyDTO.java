package org.example.datalayer.dto;

public class EnemyDTO {
    private String type;        // "ZOMBIE", "VAMPIRE", "GHOST", "OGRE", "SNAKE_MAGE"
    private int x;
    private int y;
    private int hp;
    private int maxHp;
    private int agility;
    private int strength;
    private int hostility;

    // Особые поля для конкретных врагов
    private Boolean needsRest;      // для Ogre
    private Boolean isVisible;      // для Ghost
    private Boolean inCombat;       // для Ghost
    private String lastDir;         // для SnakeMage (Direction.name())

    public EnemyDTO() {
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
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

    public int getHostility() {
        return hostility;
    }

    public void setHostility(int hostility) {
        this.hostility = hostility;
    }

    public Boolean getNeedsRest() {
        return needsRest;
    }

    public void setNeedsRest(Boolean needsRest) {
        this.needsRest = needsRest;
    }

    public Boolean getIsVisible() {
        return isVisible;
    }

    public void setIsVisible(Boolean isVisible) {
        this.isVisible = isVisible;
    }

    public Boolean getInCombat() {
        return inCombat;
    }

    public void setInCombat(Boolean inCombat) {
        this.inCombat = inCombat;
    }

    public String getLastDir() {
        return lastDir;
    }

    public void setLastDir(String lastDir) {
        this.lastDir = lastDir;
    }
}
