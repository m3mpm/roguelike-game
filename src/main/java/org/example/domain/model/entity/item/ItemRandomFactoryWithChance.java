package org.example.domain.model.entity.item;

import org.example.domain.model.Position;
import org.example.domain.model.utils.GameRandom;
import org.example.domain.model.utils.IRandom;


/**
 * Фабрика для создания случайных игровых предметов с учётом вероятностей выпадения.
 * Предметы генерируются с разной вероятностью: редкие типы имеют меньший шанс появления.
 *
 */
public class ItemRandomFactoryWithChance {

    /**
     * Генератора случайных чисел, используемый фабрикой для создания предметов.
     */
    private final IRandom gameRandom;

    /**
     * Конструктор по умолчанию
     */
    public ItemRandomFactoryWithChance() {
        this.gameRandom = GameRandom.getInstance();  // Автоматически подтягивает из класса синглтон GameRandom
    }

    /**
     * Конструктор класса ItemRandomFactoryWithChance.
     * Инициализирует фабрику с заданным генератором случайных чисел.
     *
     * @param customRandom экземпляр IRandom, который будет использоваться для генерации вероятностей и случайных значений
     */
    public ItemRandomFactoryWithChance(IRandom customRandom) {
        this.gameRandom = customRandom;
    }

    /**
     * Создает случайный предмет с учетом вероятностей выпадения и баланса ценности (value)
     * для конкретного этажа подземелья.
     *
     * @param position координаты появления предмета на карте
     * @param depth    текущая глубина подземелья (1-21)
     * @return сгенерированный объект Item нужного типа
     */
    public Item createRandomItem(Position position, int depth) {

        // 1. Бросаем кубик и узнаем тип предмета в зависимости от этажа, все предметы кроме TREASURE(сокровищ)
        int roll = gameRandom.nextInt(100);
        ItemType rolledType = getItemTypeByRoll(depth, roll);

        // 2. Рассчитываем сбалансированное value индивидуально под каждый тип и этаж
        return switch (rolledType) {
            // Еда - восстанавливает здоровье
            case FOOD -> {
                int foodValue = gameRandom.nextRange(10, 15) + (depth * 2);
                yield Food.of(position, foodValue);
            }
            // Оружие - постоянный бонус к атаке, увеличивает силу
            case WEAPON -> {
                int weaponValue = (depth / 3) * 2 + gameRandom.nextRange(1, 4);
                yield Weapon.of(position, weaponValue);
            }
            // Сокровище - очки итогового рейтинга
            case TREASURE -> {
                int treasureValue = gameRandom.nextRange(10, 30) * depth / 2;
                yield Treasure.of(position, treasureValue);
            }
            // Свиток - ПОСТОЯННЫЙ бонус к случайной характеристике
            case SCROLL -> {
                int scrollValue = gameRandom.nextRange(2, 3) + (depth / 5);
                StatType scrollStat = gameRandom.nextEnum(StatType.class);
                yield Scroll.of(position, scrollStat, scrollValue);
            }
            // Эликсир - ВРЕМЕННЫЙ бонус к случайной характеристике
            case POTION -> {
                int potionBonus = gameRandom.nextRange(8, 10) + (depth / 7 * 8);
                StatType potionStat = gameRandom.nextEnum(StatType.class);
                yield Potion.of(position, potionStat, potionBonus);
            }
        };
    }

    /**
     * Высчитывает тип выпадающего предмета на основе броска кубика и текущей глубины.
     * Все типы предметов кроме TREASURE(сокровищ)
     *
     * @param roll  случайное число от 0 до 99
     * @param depth текущий этаж
     * @return типа предмета
     */
    private ItemType getItemTypeByRoll(int depth, int roll) {
        if (depth <= 5) {
            // --- РАННИЕ ЭТАЖИ (Без золота на полу) ---
            if (roll < 40) return ItemType.FOOD;       // 40% шанс на Еду
            else if (roll < 60) return ItemType.WEAPON; // 20% шанс на Оружие
            else if (roll < 80) return ItemType.SCROLL; // 20% шанс на Свитки
            else return ItemType.POTION;                // 20% шанс на Эликсиры
        } else if (depth <= 12) {
            // --- СРЕДНИЕ ЭТАЖИ ---
            if (roll < 25) return ItemType.FOOD;       // 25% Еда
            else if (roll < 50) return ItemType.WEAPON; // 25% Оружие
            else if (roll < 75) return ItemType.SCROLL; // 25% Свитки
            else return ItemType.POTION;                // 25% Эликсиры
        } else {
            // --- ГЛУБОКИЕ ЭТАЖИ ---
            if (roll < 10) return ItemType.FOOD;       // 10% Еда — выживание усложняется!
            else if (roll < 40) return ItemType.WEAPON; // 30% Оружие
            else if (roll < 70) return ItemType.SCROLL; // 30% Свитки
            else return ItemType.POTION;                // 30% Эликсиры
        }
    }

}

