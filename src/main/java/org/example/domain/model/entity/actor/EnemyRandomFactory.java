package org.example.domain.model.entity.actor;

import org.example.domain.model.Position;
import org.example.domain.model.utils.GameRandom;
import org.example.domain.model.utils.IRandom;

public class EnemyRandomFactory {

    private final IRandom gameRandom;

    public EnemyRandomFactory() {
        this.gameRandom = GameRandom.getInstance(); // Автоматически подтягивает из класса синглтон GameRandom
    }

    public EnemyRandomFactory(IRandom gameRandom) {
        this.gameRandom = gameRandom;
    }

    public Enemy createRandomEnemy(Position position, int depth) {

        int roll = gameRandom.nextInt(100); // бросок кубика, получение рандомного числа

        EnemyType type = getEnemyType(depth, roll);

        // Базовые параметры, растущие с каждым этажом (глубиной подземелья)
        int baseHp = (int)(15 + (depth - 1) * 1.5);
        int baseAgility = (int)(6 + (depth - 1) * 1.5);
        int baseStrength = (int)(4 + (depth - 1) * 1.5);
        int baseHostility = 10 + (depth - 1) / 7;

        // Применяем специфические модификаторы характеристик на основе ТЗ
        return switch (type) {
            case ZOMBIE -> new Zombie(
                    position,
                    baseHp * 2,         // Высокое здоровье
                    baseAgility / 2,          // Низкая ловкость
                    baseStrength,             // Средняя сила
                    baseHostility             // Средняя враждебность
            );
            case VAMPIRE -> new Vampire(
                    position,
                    (int) (baseHp * 1.3),      // Высокое здоровье
                    (int) (baseAgility * 1.5), // Высокая ловкость
                    baseStrength,             // Средняя сила
                    (int) (baseHostility * 1.5) // Высокая враждебность
            );
            case OGRE -> new Ogre(
                    position,
                    baseHp * 5,      // Очень высокое здоровье
                    (int) (baseAgility * 0.8), // Низкая ловкость
                    baseStrength * 2,         // Очень высокая сила
                    baseHostility,            // Средняя враждебность
                    false                     // Флаг отдыха (начинает готовым к атаке)
            );
            case GHOST -> new Ghost(
                    position,
                    (int) (baseHp * 0.6),      // Низкое здоровье
                    (int) (baseAgility * 3.1), // Высокая ловкость
                    (int) (baseStrength * 0.5),// Низкая сила
                    (int) (baseHostility * 0.6)// Низкая враждебность
            );
            case SNAKE_MAGE -> new SnakeMage(
                    position,
                    baseHp,                   // Среднее здоровье
                    baseAgility * 2,          // Очень высокая ловкость
                    baseStrength,             // Средняя сила
                    (int) (baseHostility * 1.5) // Высокая враждебность
            );
        };
    }

    private static EnemyType getEnemyType(int depth, int roll) {
        EnemyType type;
        if (depth < 3) {
            type = roll < 70 ? EnemyType.ZOMBIE : EnemyType.VAMPIRE;
        } else if (depth < 6) {
            type = roll < 30 ? EnemyType.ZOMBIE :
                    roll < 70 ? EnemyType.VAMPIRE : EnemyType.OGRE;
        } else if (depth < 11) {
            type = roll < 50 ? EnemyType.VAMPIRE : EnemyType.OGRE;
        } else if (depth < 16) {
            type = roll < 30 ? EnemyType.SNAKE_MAGE :
                    roll < 70 ? EnemyType.VAMPIRE : EnemyType.OGRE;
        } else if (depth < 17) {
            type = roll < 70 ? EnemyType.SNAKE_MAGE : EnemyType.VAMPIRE;
        } else {
            type = roll < 5 ? EnemyType.GHOST :
                    roll < 40 ? EnemyType.SNAKE_MAGE :
                            roll < 60 ? EnemyType.VAMPIRE : EnemyType.OGRE;
        }
        return type;
    }

}
