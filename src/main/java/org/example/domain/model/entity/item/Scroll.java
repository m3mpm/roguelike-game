package org.example.domain.model.entity.item;

import org.example.domain.model.Position;
import org.example.domain.model.entity.Color;


/**
 * Класс, описывающий свиток (Scroll), расширяющий базовый класс Item.
 * Свиток постоянно повышает одну из характеристик персонажа (ловкость, силу, максимальное здоровье).
 *
 */
public class Scroll extends Item {

    private final char symbol = '?';

    private final Color color = Color.BLUE;

    /**
     * Характеристика, которую повышает свиток (например, ловкость, сила, макс. здоровье).
     * Поле объявлено как final, так как характеристика свитка задаётся при создании и не изменяется.
     */
    private final StatType statType;

    /**
     * Конструктор класса Scroll.
     *
     * @param position позиция предмета на игровом поле
     * @param statType характеристика, которую повышает свиток
     * @param value    величина постоянного бонуса (например, +3 к ловкости навсегда)
     */
    public Scroll(Position position, StatType statType, int value) {
        super(position, ItemType.SCROLL, value);
        this.statType = statType;
    }

    /**
     * Создаёт экземпляр свитка с заданной позицией, характеристикой и величиной бонуса.
     *
     * @param position позиция предмета на игровом поле
     * @param statType характеристика, которую повышает свиток (например, ловкость, сила, максимальное здоровье)
     * @param value    величина постоянного бонуса (например, +3 к характеристике навсегда)
     * @return новый объект Scroll с указанными параметрами
     */
    public static Scroll of(Position position, StatType statType, int value) {
        return new Scroll(position, statType, value);
    }

    /**
     * Возвращает характеристику, которую повышает свиток.
     *
     * @return объект StatType с описанием повышаемой характеристики
     */
    public StatType getStatType() {
        return statType;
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
     * Возвращает строку с описанием предмета Scroll.
     *
     * @return строка в формате "Scroll{super.toString(), statType=...}"
     */
    @Override
    public String toString() {
        return "Scroll{" + super.toString() + ", statType=" + statType + "}";
    }

}
