package org.example.domain.gameplay;

import org.example.domain.model.GameSession;

import java.util.List;

public interface InfoService {

    // --- 1. Статические и динамические характеристики игрока ---
    String getPlayerStatusInfo(GameSession session);

    String getEquippedWeaponInfo(GameSession session);

    List<String> getActiveEffectsInfo(GameSession session);

    String getTreasures(GameSession session);

    boolean isPlayerVictorious(GameSession session);

    // --- 2. Лог динамических событий (боевая фаза) ---
    void addLogEvent(String message);

    List<String> getLatestEvents();

}
