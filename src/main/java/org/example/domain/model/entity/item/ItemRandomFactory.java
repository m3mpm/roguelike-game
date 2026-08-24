package org.example.domain.model.entity.item;

import org.example.domain.model.Position;
import org.example.domain.model.utils.GameRandom;
import org.example.domain.model.utils.IRandom;


/**
 * Фабрика для создания случайных игровых предметов.
 * Генерирует предметы разных типов с рандомными характеристиками.
 *
 */
public class ItemRandomFactory {

    /**
     * Генератора случайных чисел, используемый фабрикой для создания предметов.
     */
    private final IRandom gameRandom;

    /**
     * Конструктор по умолчанию
     */
    public ItemRandomFactory() {
        this.gameRandom = GameRandom.getInstance(); // Автоматически подтягивает из класса синглтон GameRandom
    }

    /**
     * Конструктор класса ItemRandomFactory.
     * Инициализирует фабрику с заданным генератором случайных чисел.
     *
     * @param customRandom экземпляр IRandom, который будет использоваться для генерации вероятностей и случайных значений
     */
    public ItemRandomFactory(IRandom customRandom) {
        this.gameRandom = customRandom;
    }

    /**
     * Создаёт случайный предмет заданного типа с рандомными параметрами.
     *
     * @param position позиция на игровом поле, где будет размещён предмет
     * @return новый объект Item случайного типа
     */
    public Item createRandomItem(Position position, int depth) {

        // 1. Выбираем случайный тип предмета из всех доступных в Enum, кроме TREASURE(сокровищ)
        ItemType rolledType;
        do {
            rolledType = gameRandom.nextEnum(ItemType.class);
        } while (rolledType == ItemType.TREASURE);


        return switch (rolledType) {
            // Еда - восстанавливает здоровье
            case FOOD -> {
                int foodValue = gameRandom.nextRange(10, 15) + (depth * 2);
                yield Food.of(position, foodValue);
            }
            // Оружие - постоянный бонус к атаке, увеличивает силу
            case WEAPON -> {
                int weaponValue = (depth / 3) + gameRandom.nextRange(1, 3);
                yield Weapon.of(position, weaponValue);
            }
            // Сокровище - очки итогового рейтинга
            case TREASURE -> {
                int treasureValue = gameRandom.nextRange(10, 30) * depth;
                yield Treasure.of(position, treasureValue);
            }
            // Свиток - ПОСТОЯННЫЙ бонус к случайной характеристике
            case SCROLL -> {
                int scrollValue = gameRandom.nextRange(2, 4) + (depth / 5);
                StatType scrollStat = gameRandom.nextEnum(StatType.class);
                yield Scroll.of(position, scrollStat, scrollValue);
            }
            // Эликсир - ВРЕМЕННЫЙ бонуск случайной характеристике
            case POTION -> {
                int potionBonus = gameRandom.nextRange(5, 8) + depth;
                StatType potionStat = gameRandom.nextEnum(StatType.class);
                yield Potion.of(position, potionStat, potionBonus);
            }
        };
    }
}
