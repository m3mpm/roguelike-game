package org.example.domain.model.entity.item;

import org.example.domain.model.Position;
import org.example.domain.model.entity.Color;


/**
 * Класс, описывающий зелье (Potion), расширяющий базовый класс Item.
 * Зелье временно повышает одну из характеристик персонажа (ловкость, силу, максимальное здоровье).
 *
 */
public class Potion extends Item {

    private final char symbol = '!';

    private final Color color = Color.BLUE;

    /**
     * Характеристика, которую повышает зелье (например, ловкость, сила, макс. здоровье).
     * Поле объявлено как final, так как характеристика свитка задаётся при создании и не изменяется.
     */
    private final StatType statType;

    /**
     * Конструктор класса Potion.
     *
     * @param position позиция предмета на игровом поле
     * @param statType характеристика, которую повышает зелье
     * @param value    величина временного бонуса (например, +5 к силе на 3 хода)
     */
    private Potion(Position position, StatType statType, int value) {
        super(position, ItemType.POTION, value);
        this.statType = statType;
    }

    /**
     * Создаёт экземпляр зелья с заданной позицией, характеристикой и величиной временного бонуса.
     *
     * @param position позиция предмета на игровом поле
     * @param statType характеристика, которую повышает зелье (например, ловкость, сила, максимальное здоровье)
     * @param value    величина временного бонуса (например, +5 к характеристике на ограниченное время)
     * @return новый объект Potion с указанными параметрами
     */
    public static Potion of(Position position, StatType statType, int value) {
        return new Potion(position, statType, value);
    }

    /**
     * Возвращает характеристику, которую повышает зелье.
     *
     * @return объект StatType с описанием повышаемой характеристики
     */
    public StatType getStatType() {
        return statType;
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
     * Возвращает строку с описанием предмета Potion.
     *
     * @return строка в формате "Potion{super.toString(), statType=...}"
     */
    @Override
    public String toString() {
        return "Potion{" + super.toString() + ", statType=" + statType + "}";
    }

}
