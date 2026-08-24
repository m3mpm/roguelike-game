package org.example.domain.model.entity.item;

import org.example.domain.model.Position;
import org.example.domain.model.entity.Color;

/**
 * Класс, описывающий оружие (Weapon), расширяющий базовый класс Item.
 * Оружие имеет характеристику силы — она влияет на формулу вычисления наносимого урона.
 *
 */
public class Weapon extends Item {

    private final char symbol = ')';

    private final Color color = Color.BLUE;

    /**
     * Конструктор класса Weapon.
     *
     * @param position позиция предмета на игровом поле
     * @param value    характеристика силы оружия (влияет на урон)
     */
    private Weapon(Position position, int value) {
        super(position, ItemType.WEAPON, value);
    }

    /**
     * Создаёт экземпляр оружия с заданной позицией и силой.
     *
     * @param position    позиция предмета на игровом поле
     * @param weaponPower характеристика силы оружия (влияет на урон)
     * @return новый объект Weapon с указанными параметрами
     */
    public static Weapon of(Position position, int weaponPower) {
        return new Weapon(position, weaponPower);
    }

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
     * Возвращает строку с описанием предмета Weapon.
     *
     * @return строка в формате "Weapon{super.toString()}"
     */
    @Override
    public String toString() {
        return "Weapon{" + super.toString() + "}";
    }

}
