package org.example.datalayer.dto;

public class GameSessionDTO {
    private PlayerDTO player;
    private LevelDTO currentLevel;
    private int currentDepth;
    private boolean active;
    private boolean fogOfWarEnabled;

    public GameSessionDTO() {
    }

    public PlayerDTO getPlayer() {
        return player;
    }

    public void setPlayer(PlayerDTO player) {
        this.player = player;
    }

    public LevelDTO getCurrentLevel() {
        return currentLevel;
    }

    public void setCurrentLevel(LevelDTO currentLevel) {
        this.currentLevel = currentLevel;
    }

    public int getCurrentDepth() {
        return currentDepth;
    }

    public void setCurrentDepth(int currentDepth) {
        this.currentDepth = currentDepth;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean isFogOfWarEnabled() {
        return fogOfWarEnabled;
    }

    public void setFogOfWarEnabled(boolean fogOfWarEnabled) {
        this.fogOfWarEnabled = fogOfWarEnabled;
    }
}