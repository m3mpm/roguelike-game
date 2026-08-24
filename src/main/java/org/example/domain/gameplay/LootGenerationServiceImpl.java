package org.example.domain.gameplay;

import org.example.domain.model.entity.actor.Enemy;
import org.example.domain.model.utils.GameRandom;
import org.example.domain.model.utils.IRandom;

public class LootGenerationServiceImpl implements LootGenerationService {

    private final IRandom gameRandom;

    public LootGenerationServiceImpl() {
        gameRandom = GameRandom.getInstance();
    }

    /**
     * Вычисляет количество золота, выпадающего с монстра при его смерти
     */
    @Override
    public int calculateTreasureLoot(Enemy enemy, int depth) {
        // 1. Рассчитываем ценность монстра на основе его характеристик
        int monsterValue = enemy.getMaxHp() + enemy.getStrength() + enemy.getAgility() + enemy.getHostility();

        // 2. Добавляем случайность для подсчета сокровища
        // Используем метод nextRange() для создания диапазона от 50% до 120% для базовой ценности монстра
        int minLoot = (int) (monsterValue * 0.5);
        int maxLoot = (int) (monsterValue * 1.2);
        int baseLoot = gameRandom.nextRange(Math.max(1, minLoot), Math.max(2, maxLoot));

        // 3. Учитываем глубину: чем глубже, тем больше золота падает с врагов
        // На 1 этаже множитель х1.0, на 21 этаже множитель х2.0
        double depthModifier = 1.0 + ((double) (depth - 1) / 20.0);
        int finalGold = (int) (baseLoot * depthModifier);

        // 4. Дополнительный бонус
        // Используем метод chance() — с вероятностью 10% монстр окажется "богатым" и принесет х1.5 золота
        if (gameRandom.chance(10)) { //
            finalGold = (int) (finalGold * 1.5);
        }

        return finalGold;
    }
}
