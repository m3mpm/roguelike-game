package org.example.domain.model.entity.actor;


import org.example.domain.model.Position;
import org.example.domain.model.entity.Color;

/**
 * Класс Zombie представляет противника типа «Зомби» в игре Rogue. Наследует от класса {@link Enemy}.
 * Зомби обладает следующими особенностями:
 * - очень высокая сила и здоровье;
 * - низкая ловкость и враждебность;
 * - ходит по комнате на одну клетку за ход;
 * - при успешной атаке отнимает фиксированное количество здоровья у игрока;
 * - не может уклоняться от атак.
 *
 */
public class Zombie extends Enemy {

    /**
     * Символ, отображаемый на карте для зомби.
     * Зелёный символ 'z' визуально отражает сущность противника —
     * ассоциируется с разложением и гниением.
     */
    private final char symbol = 'z';

    /**
     * Цвет, используемый для отображения зомби на карте.
     * Зелёный цвет подчёркивает нежить и разложение.
     */
    private final Color color = Color.GREEN;

    /**
     * Флаг, указывающий, может ли зомби перемещаться.
     * Зомби является подвижной сущностью и может ходить по карте,
     * поэтому значение установлено как true.
     */
    private final boolean moving = true;

    /**
     * Конструктор для создания экземпляра Зомби.
     * Инициализирует базовые характеристики противника и его позицию на карте.
     *
     * @param position  позиция зомби на игровом поле
     * @param health    уровень здоровья зомби
     * @param agility   уровень ловкости зомби
     * @param strength  уровень силы зомби
     * @param hostility уровень враждебности зомби (определяет дистанцию начала преследования игрока)
     */
    public Zombie(Position position, int health, int agility, int strength, int hostility) {
        super(EnemyType.ZOMBIE, position, health, agility, strength, hostility);
    }

    /**
     * Получает символ, отображаемый на карте для зомби.
     *
     * @return символ 'z', представляющий зомби на игровой карте
     */
    @Override
    public char getSymbol() {
        return symbol;
    }

    /**
     * Получает цвет, используемый для отображения зомби на карте.
     *
     * @return объект Color.GREEN, задающий зелёный цвет отображения
     */
    @Override
    public Color getColor() {
        return color;
    }

    /**
     * Определяет, может ли зомби перемещаться по игровому полю.
     * Зомби является подвижной сущностью и может преследовать игрока.
     *
     * @return true, так как зомби может перемещаться (на одну клетку за ход)
     */
    @Override
    public boolean isMoveable() {
        return moving;
    }
}
