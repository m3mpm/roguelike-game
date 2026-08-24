package org.example.domain.model.entity.item;

import org.example.domain.model.Position;
import org.example.domain.model.entity.Color;


/**
 * Класс, описывающий предмет типа еда (Food), расширяющий базовый класс Item.
 * При использовании даёт восстанавливает здоровье на некоторую величину у персонажа.
 *
 */
public class Food extends Item {

    private final char symbol = '%';

    private final Color color = Color.BLUE;

    /**
     * Конструктор класса Food.
     *
     * @param position позиция предмета на игровом поле
     * @param value    величина восстановления здоровья (например, +20 здоровья)
     */
    private Food(Position position, int value) {
        super(position, ItemType.FOOD, value);
    }

    /**
     * Создаёт экземпляр предмета «еда» с заданной позицией и величиной восстановления здоровья.
     *
     * @param position   позиция предмета на игровом поле
     * @param healAmount величина восстановления здоровья (например, +20)
     * @return новый объект Food с указанными параметрами
     */
    public static Food of(Position position, int healAmount) {
        return new Food(position, healAmount);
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
     * Возвращает строку с описанием предмета Food.
     *
     * @return строка в формате "Food{super.toString()}", где super.toString() содержит данные из класса Item
     */
    @Override
    public String toString() {
        return "Food{" + super.toString() + "}";
    }

}
