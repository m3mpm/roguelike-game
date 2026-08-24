package org.example.domain.model.entity.actor;


import org.example.domain.model.Position;
import org.example.domain.model.entity.Color;

/**
 * Класс Ogre представляет противника типа «Огр» в игре. Наследует от класса {@link Enemy}.
 * Огр обладает высокой силой и здоровьем, но после каждой атаки отдыхает один ход,
 * затем гарантированно контратакует. Имеет низкую ловкость и среднюю враждебность.
 *
 */
public class Ogre extends Enemy {

    /**
     * Символ, используемый для отображения огра на игровой карте.
     */
    private final char symbol = 'O';

    /**
     * Цвет, используемый для отображения огра на игровой карте (жёлтый).
     */
    private final Color color = Color.YELLOW;

    /**
     * Флаг, указывающий, может ли огр перемещаться. Огр может ходить по комнате.
     */
    private final boolean moving = true;

    /**
     * Флаг, указывающий, нуждается ли огр в отдыхе после атаки.
     * Если true, огр пропускает ход после атаки перед контратакой.
     */
    private boolean needsRest = false;

    /**
     * Конструктор для создания экземпляра Огра.
     *
     * @param position  начальная позиция огра на карте
     * @param health    уровень здоровья огра
     * @param agility   уровень ловкости огра
     * @param strength  уровень силы огра
     * @param hostility уровень враждебности огра (определяет дистанцию начала преследования игрока)
     * @param needsRest флаг, указывающий, нуждается ли огр в отдыхе после атаки
     */
    public Ogre(Position position, int health, int agility, int strength, int hostility, boolean needsRest) {
        super(EnemyType.OGRE, position, health, agility, strength, hostility);
        this.needsRest = needsRest;
    }

    /**
     * Возвращает символ, используемый для визуализации огра на игровой карте.
     *
     * @return символ 'O'
     */
    @Override
    public char getSymbol() {
        return symbol;
    }

    /**
     * Возвращает цвет, используемый для визуализации огра на игровой карте.
     *
     * @return цвет Color.YELLOW (жёлтый)
     */
    @Override
    public Color getColor() {
        return color;
    }

    /**
     * Определяет, может ли огр перемещаться по игровому полю.
     * Огр является подвижной сущностью и может ходить на две клетки за ход.
     *
     * @return true, так как огр может перемещаться
     */
    @Override
    public boolean isMoveable() {
        return moving;
    }

    /**
     * Проверяет, нуждается ли огр в отдыхе после последней атаки.
     * Используется для реализации механики отдыха после атаки и последующей контратаки.
     *
     * @return true, если огр нуждается в отдыхе; false в противном случае
     */
    public boolean isNeedsRest() {
        return needsRest;
    }

    /**
     * Устанавливает флаг необходимости отдыха после атаки.
     * Вызывается после успешной атаки огра для активации механики отдыха.
     *
     * @param needsRest новое состояние флага (true — нуждается в отдыхе, false — не нуждается)
     */
    public void setNeedsRest(boolean needsRest) {
        this.needsRest = needsRest;
    }
}
