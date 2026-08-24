package org.example.presentation;

import org.example.domain.model.PlayerStats;
import org.example.domain.model.entity.item.ItemType;
import org.example.orchestration.GameplayCoordinator;

import java.util.List;


public interface GameView {

    void clear();

    String readInputKey();

    void displayStartMenu();

    void displayWelcomeSplashScreen();

    String displayPlayerNameInput();

    void displayPauseMenu();

    void displayInventory(GameplayCoordinator coordinator, ItemType type);

    void displayLeaderBoard(List<PlayerStats> leaders);

    void displayPlayerStats(PlayerStats stats);

    void renderGame(GameplayCoordinator coordinator);

    void displayGameOverScreen(int depthReached, int goldCollected);

    void displayVictoryScreen(int goldCollected);

    void displayLevelTransitionScreen(int nextLevel);

    void displayExitGoodbyeScreen();

    void displayErrorMessage(String message);

}
