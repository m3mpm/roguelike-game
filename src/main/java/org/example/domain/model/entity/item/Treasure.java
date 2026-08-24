package org.example.domain.model.entity.item;

import org.example.domain.model.Position;
import org.example.domain.model.entity.Color;

/**
 * Класс, описывающий предмет-сокровище (Treasure).
 * Накапливается, влияет на итоговый рейтинг
 * Значение представляет собой стоимость сокровища.
 *
 */
public class Treasure extends Item {

    private final char symbol = '$';

    private final Color color = Color.BLUE;

    /**
     * Конструктор класса Treasure.
     *
     * @param position позиция предмета на игровом поле
     * @param value    стоимость сокровища (влияет на рейтинг)
     */
    private Treasure(Position position, int value) {
        super(position, ItemType.TREASURE, value);
    }

    /**
     * Создаёт экземпляр сокровища с заданной позицией и количеством золота.
     *
     * @param position   позиция предмета на игровом поле
     * @param goldAmount стоимость сокровища в золоте (влияет на рейтинг)
     * @return новый объект Treasure с указанными параметрами
     */
    public static Treasure of(Position position, int goldAmount) {
        return new Treasure(position, goldAmount);
    }

    /**
     * Возвращает символ, отображаемый для предмета на игровом поле.
     *
     * @return символ визуализации предмета
     */
    @Override
    public char getSymbol() {
        return symbol;
    }

    @Override
    public Color getColor() {
        return color;
    }

    @Override
    public boolean isMoveable() {
        return false;
    }

    /**
     * Возвращает строку с описанием предмета Treasure.
     *
     * @return строка в формате "Treasure{super.toString()}"
     */
    @Override
    public String toString() {
        return "Treasure{" + super.toString() + "}";
    }

}
