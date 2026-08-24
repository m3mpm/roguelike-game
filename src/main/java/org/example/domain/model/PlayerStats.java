package org.example.domain.model;


public class PlayerStats {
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

    public PlayerStats(String name) {
        this.name = name;
        this.treasuresCollected = 0;
        this.depthReached = 1;
        this.enemiesDefeated = 0;
        this.foodEaten = 0;
        this.potionsDrunk = 0;
        this.scrollsRead = 0;
        this.hitsDealt = 0;
        this.hitsMissed = 0;
        this.cellsWalked = 0;
    }

    // Методы для обновления статистики

    public void addTreasures(int amount) {
        this.treasuresCollected += amount;
    }

    public void setDepthReached(int depth) {
        if (depth > this.depthReached) {
            this.depthReached = depth;
        }
    }

    public void incrementEnemiesDefeated() {
        this.enemiesDefeated++;
    }

    public void incrementFoodEaten() {
        this.foodEaten++;
    }

    public void incrementPotionsDrunk() {
        this.potionsDrunk++;
    }

    public void incrementScrollsRead() {
        this.scrollsRead++;
    }

    public void incrementHitsDealt() {
        this.hitsDealt++;
    }

    public void incrementHitsMissed() {
        this.hitsMissed++;
    }

    public void incrementCellsWalked() {
        this.cellsWalked++;
    }

    // Геттеры

    public int getTreasuresCollected() {
        return treasuresCollected;
    }

    public int getDepthReached() {
        return depthReached;
    }

    public int getEnemiesDefeated() {
        return enemiesDefeated;
    }

    public int getFoodEaten() {
        return foodEaten;
    }

    public int getPotionsDrunk() {
        return potionsDrunk;
    }

    public int getScrollsRead() {
        return scrollsRead;
    }

    public int getHitsDealt() {
        return hitsDealt;
    }

    public int getHitsMissed() {
        return hitsMissed;
    }

    public int getCellsWalked() {
        return cellsWalked;
    }

    public String getName() {
        return name;
    }

    // Подсчёт производных показателей

    public int getTotalHits() {
        return hitsDealt + hitsMissed;
    }

    public double getHitAccuracy() {
        int total = getTotalHits();
        return total > 0 ? (double) hitsDealt / total * 100 : 0;
    }

    public int getTotalItemsUsed() {
        return foodEaten + potionsDrunk + scrollsRead;
    }

    public void setTreasuresCollected(int treasuresCollected) {
        this.treasuresCollected = treasuresCollected;
    }

    public void setEnemiesDefeated(int enemiesDefeated) {
        this.enemiesDefeated = enemiesDefeated;
    }

    public void setFoodEaten(int foodEaten) {
        this.foodEaten = foodEaten;
    }

    public void setPotionsDrunk(int potionsDrunk) {
        this.potionsDrunk = potionsDrunk;
    }

    public void setScrollsRead(int scrollsRead) {
        this.scrollsRead = scrollsRead;
    }

    public void setHitsDealt(int hitsDealt) {
        this.hitsDealt = hitsDealt;
    }

    public void setHitsMissed(int hitsMissed) {
        this.hitsMissed = hitsMissed;
    }

    public void setCellsWalked(int cellsWalked) {
        this.cellsWalked = cellsWalked;
    }

    public void setName(String name) {
        this.name = name;
    }
}
