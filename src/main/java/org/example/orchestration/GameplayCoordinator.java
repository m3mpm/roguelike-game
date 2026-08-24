package org.example.orchestration;

import org.example.domain.model.Direction;
import org.example.domain.model.PlayerStats;
import org.example.domain.model.Position;
import org.example.domain.model.entity.item.Item;
import org.example.domain.model.entity.item.ItemType;

import java.util.List;

public interface GameplayCoordinator {
    void createNewGame(String playerName, boolean enableFogOfWar);

    void move(Direction playerDir);

    void goToNextLevel();

    boolean loadGame();

    void saveGame();

    void saveToLeaders();

    List<PlayerStats> loadLeaders();

    List<Item> getItemsByType(ItemType type);

    char[][] getGridWithItemAndEnemies();

    Position getPlayerPosition();

    void unequipCurrentWeapon();

    void useItemFromInventory(int choiceIndex, ItemType itemType);

    String getPlayerHUDStatus();

    String getPlayerWeaponInfo();

    String getPlayerTreasuresInfo();

    List<String> getPlayerActiveEffectsInfo();

    List<String> getLatestGameEvents();

    int getCurrentDepth();

    int getTreasures();

    boolean isGameActive();

    boolean isPlayerOnExit();

    boolean isPlayerVictorious();

    PlayerStats getPlayerStats();

    boolean[][] getVisibleNowMatrix();

    boolean isFogOfWarEnabled();

    void handleDefaultInput(String key);

}
