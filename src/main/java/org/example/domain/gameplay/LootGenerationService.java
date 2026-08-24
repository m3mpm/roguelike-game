package org.example.domain.gameplay;

import org.example.domain.model.entity.actor.Enemy;

public interface LootGenerationService {
    /**
     * Вычисляет количество золота, выпадающего с монстра при его смерти
     */
    int calculateTreasureLoot(Enemy enemy, int depth);
}
