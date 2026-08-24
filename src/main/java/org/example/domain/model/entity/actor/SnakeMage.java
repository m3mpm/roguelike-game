package org.example.domain.model.entity.actor;


import org.example.domain.model.Direction;
import org.example.domain.model.Position;
import org.example.domain.model.entity.Color;

/**
 * Класс SnakeMage представляет противника типа «Змей‑маг» в игре Rogue. Наследует от класса {@link Enemy}.
 * Змей‑маг обладает следующими особенностями:
 * - очень высокая ловкость;
 * - высокая враждебность;
 * - ходит по карте по диагонали, постоянно меняя сторону;
 * - при успешной атаке есть вероятность «усыпить» игрока на один ход.
 *
 */
public class SnakeMage extends Enemy {

    /**
     * Символ, отображаемый на карте для змея‑мага.
     * Белый символ 's' визуально отражает сущность противника.
     */
    private final char symbol = 's';

    /**
     * Цвет, используемый для отображения змея‑мага на карте.
     * Белый цвет подчёркивает магическую природу существа.
     */
    private final Color color = Color.WHITE;

    /**
     * Флаг, указывающий, может ли змей‑маг перемещаться.
     * Согласно игровой механике, змей‑маг может двигаться (по диагонали),
     * поэтому значение установлено как true.
     */
    private final boolean moving = true;

    /**
     * Предыдущее направление змея-мага
     * Он должен постоянно менять направление движения
     */
    private Direction lastDir = Direction.STOP;

    /**
     * Конструктор для создания экземпляра Змея‑мага.
     * Инициализирует базовые характеристики противника и его позицию на карте.
     *
     * @param position  позиция Змея‑мага на карте
     * @param health    уровень здоровья Змея‑мага
     * @param agility   уровень ловкости Змея‑мага
     * @param strength  уровень силы Змея‑мага
     * @param hostility уровень враждебности Змея‑мага (определяет дистанцию начала преследования игрока)
     */
    public SnakeMage(Position position, int health, int agility, int strength, int hostility) {
        super(EnemyType.SNAKE_MAGE, position, health, agility, strength, hostility);
    }

    /**
     * Получает символ, отображаемый на карте для змея‑мага.
     *
     * @return символ 's', представляющий змея‑мага на игровой карте
     */
    @Override
    public char getSymbol() {
        return symbol;
    }

    /**
     * Получает цвет, используемый для отображения змея‑мага на карте.
     *
     * @return объект Color.WHITE, задающий белый цвет отображения
     */
    @Override
    public Color getColor() {
        return color;
    }

    /**
     * Определяет, может ли змей‑маг перемещаться по игровому полю.
     * Змей‑маг является подвижной сущностью и может двигаться по диагонали.
     *
     * @return true, так как змей‑маг может перемещаться
     */
    @Override
    public boolean isMoveable() {
        return moving;
    }

    public Direction getLastDir() {
        return lastDir;
    }

    public void setLastDir(Direction lastDir) {
        this.lastDir = lastDir;
    }
}
