package org.example.datalayer.dto;

import java.util.Date;

public class PlayerStatsDTO {
    private String name;
    private int treasuresCollected;      // собрано сокровищ
    private int depthReached;            // достигнутый уровень
    private int enemiesDefeated;         // побеждено противников
    private int foodEaten;               // съедено еды
    private int potionsDrunk;            // выпито эликсиров
    private int scrollsRead;             // прочитано свитков
    private int hitsDealt;               // нанесено ударов
    private int hitsMissed;              // пропущено ударов
    private int cellsWalked;             // пройдено клеток
    private Date date;

    public PlayerStatsDTO() {
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public int getTreasuresCollected() {
        return treasuresCollected;
    }

    public void setTreasuresCollected(int treasuresCollected) {
        this.treasuresCollected = treasuresCollected;
    }

    public int getDepthReached() {
        return depthReached;
    }

    public void setDepthReached(int depthReached) {
        this.depthReached = depthReached;
    }

    public int getEnemiesDefeated() {
        return enemiesDefeated;
    }

    public void setEnemiesDefeated(int enemiesDefeated) {
        this.enemiesDefeated = enemiesDefeated;
    }

    public int getFoodEaten() {
        return foodEaten;
    }

    public void setFoodEaten(int foodEaten) {
        this.foodEaten = foodEaten;
    }

    public int getPotionsDrunk() {
        return potionsDrunk;
    }

    public void setPotionsDrunk(int potionsDrunk) {
        this.potionsDrunk = potionsDrunk;
    }

    public int getScrollsRead() {
        return scrollsRead;
    }

    public void setScrollsRead(int scrollsRead) {
        this.scrollsRead = scrollsRead;
    }

    public int getHitsDealt() {
        return hitsDealt;
    }

    public void setHitsDealt(int hitsDealt) {
        this.hitsDealt = hitsDealt;
    }

    public int getHitsMissed() {
        return hitsMissed;
    }

    public void setHitsMissed(int hitsMissed) {
        this.hitsMissed = hitsMissed;
    }

    public int getCellsWalked() {
        return cellsWalked;
    }

    public void setCellsWalked(int cellsWalked) {
        this.cellsWalked = cellsWalked;
    }
}