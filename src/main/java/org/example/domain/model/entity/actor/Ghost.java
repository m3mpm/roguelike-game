package org.example.domain.model.entity.actor;

import org.example.domain.model.Position;
import org.example.domain.model.entity.Color;
import org.example.domain.model.entity.IEntity;

/**
 * Класс Ghost, представляющий призрака в игре. Наследует от класса {@link Enemy}.
 *
 */
public class Ghost extends Enemy {

    /**
     * Символ, отображающий призрака на игровой карте.
     *
     * @see IEntity#getSymbol()
     */
    private char symbol = 'g';

    /**
     * Цвет, используемый для отображения призрака на карте. Белый цвет подчёркивает призрачную природу.
     *
     * @see IEntity#getColor()
     */
    private final Color color = Color.WHITE;

    /**
     * Флаг видимости призрака. Если false, призрак становится невидимым для игрока.
     */
    private boolean isVisible = true;

    /**
     * Флаг состояния боя. Если true, призрак находится в активном бою с игроком.
     */
    private boolean inCombat = false;

    /**
     * Конструктор для создания призрака.
     *
     * @param position  начальная позиция призрака на игровом поле
     * @param health    уровень здоровья призрака
     * @param agility   уровень ловкости призрака
     * @param strength  уровень силы призрака
     * @param hostility уровень враждебности призрака (определяет дистанцию начала преследования игрока)
     */
    public Ghost(Position position, int health, int agility, int strength, int hostility) {
        super(EnemyType.GHOST, position, health, agility, strength, hostility);
    }

    /**
     * Получает символ, отображаемый на карте для призрака.
     *
     * @return символ 'g'
     */
    @Override
    public char getSymbol() {
        return symbol;
    }

    /**
     * Получает цвет, используемый для отображения призрака на карте.
     * Белый цвет подчёркивает призрачную, неосязаемую природу существа.
     *
     * @return объект Color.WHITE, задающий белый цвет отображения
     */
    @Override
    public Color getColor() {
        return color;
    }

    /**
     * Определяет, может ли призрак перемещаться.
     * Привидение всегда может двигаться (телепортироваться).
     *
     * @return true, так как призрак является подвижной сущностью
     */
    @Override
    public boolean isMoveable() {
        return true;
    }

    /**
     * Проверяет, виден ли призрак игроку в текущий момент.
     *
     * @return true, если призрак видим; false, если невидим
     */
    public boolean isVisible() {
        return isVisible;
    }

    /**
     * Устанавливает видимость призрака.
     * Используется для реализации механики периодической невидимости.
     *
     * @param visible новое состояние видимости (true — видим, false — невидим)
     */
    public void setVisible(boolean visible) {
        this.isVisible = visible;
    }

    /**
     * Проверяет, находится ли призрак в состоянии боя с игроком.
     *
     * @return true, если призрак в бою; false, если вне боя
     */
    public boolean inCombat() {
        return inCombat;
    }

    /**
     * Устанавливает состояние боя для призрака.
     * В бою призрак перестаёт становиться невидимым.
     *
     * @param inCombat новое состояние боя (true — в бою, false — вне боя)
     */
    public void setInCombat(boolean inCombat) {
        this.inCombat = inCombat;
    }
}
