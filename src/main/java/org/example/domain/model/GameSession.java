package org.example.domain.model;

import org.example.domain.model.entity.actor.*;
import org.example.domain.model.level.Level;

/**
 * Класс GameSession хранит текущее состояние игровой сессии.
 * Объединяет данные об игроке, текущем уровне подземелья, глубине исследования
 * и статусе активности сессии.
 *
 */
public class GameSession {

    private Player player;
    private Level currentLevel;
    private int currentDepth;
    private boolean active;
    private boolean isExit;
    private boolean isVictory;
    private boolean fogOfWarEnabled; // включение и отключения тумана войны

    public GameSession() {
    }

    public GameSession(Player player, boolean fogOfWarEnabled) {
        this.player = player;
        this.currentDepth = 1;
        this.active = true;
        this.isExit = false;
        this.isVictory = false;
        this.fogOfWarEnabled = fogOfWarEnabled;
    }

    public void setCurrentLevel(Level level) {
        this.currentLevel = level;
    }

    public Level getCurrentLevel() {
        return currentLevel;
    }

    public Player getPlayer() {
        return player;
    }

    public void setPlayer(Player player) {
        this.player = player;
    }

    public int getCurrentDepth() {
        return currentDepth;
    }

    public void setCurrentDepth(int depth) {
        this.currentDepth = depth;
    }

    public void incrementDepth() {
        player.updateDepthReached(++this.currentDepth);
    }

    public boolean isActive() {
        return active;
    }

    public void activate() {
        this.active = true;
    }

    public void terminate() {
        this.active = false;
    }

    public boolean isExit() {
        return isExit;
    }

    public void setExit(boolean exit) {
        isExit = exit;
    }

    public boolean isVictory() {
        return isVictory;
    }

    public void setVictory(boolean victory) {
        isVictory = victory;
    }

    public boolean isFogOfWarEnabled() {
        return fogOfWarEnabled;
    }

    public void setFogOfWarEnabled(boolean fogOfWarEnabled) {
        this.fogOfWarEnabled = fogOfWarEnabled;
    }
}