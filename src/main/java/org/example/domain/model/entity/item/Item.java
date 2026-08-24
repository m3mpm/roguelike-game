package org.example.domain.model.entity.item;

import org.example.domain.model.Position;
import org.example.domain.model.entity.IEntity;

import java.util.Objects;

/**
 * Класс, описывающий любой игровой предмет (сокровище, еда, эликсир, свиток, оружие).
 * Содержит бонусы, которые предмет даёт персонажу при использовании, а также метаданные (тип, название, стоимость).
 *
 */
public abstract class Item implements IEntity {

    /**
     * Позиция предмета на игровом поле.
     */
    private Position position;

    /**
     * Тип предмета (например, оружие, еда, свиток).
     */
    private ItemType type;

    /**
     * Значение, на которое предмет влияет на персонажа при использовании.
     * Может представлять собой бонус к характеристикам (здоровье, сила, ловкость и т. п.).
     * Либо стоимость для сокровищ
     */
    private int value;


    /**
     * Конструктор класса Item.
     *
     * @param position позиция предмета на игровом поле
     * @param type     тип предмета
     * @param value    значение бонуса, который предмет даёт при использовании (например, к здоровью, силе или ловкости)
     *                 либо стоимость сокровища
     */
    public Item(Position position, ItemType type, int value) {
        this.position = position;
        this.type = type;
        this.value = value;
    }

    /**
     * Возвращает позицию предмета на игровом поле.
     *
     * @return объект Position с координатами предмета
     */
    @Override
    public Position getPosition() {
        return position;
    }


    @Override
    public void setPosition(Position position) {
        this.position = position;
    }

    /**
     * Возвращает тип предмета.
     *
     * @return объект ItemType, описывающий тип предмета
     */
    public ItemType getType() {
        return type;
    }

    /**
     * Устанавливает тип предмета.
     *
     * @param type новый тип предмета
     */
    public void setType(ItemType type) {
        this.type = type;
    }

    /**
     * Возвращает значение бонуса, которое предмет даёт персонажу при использовании.
     * Например, это может быть прирост к здоровью, силе, ловкости или другому параметру.
     *
     * @return значение бонуса в игровой системе
     */
    public int getValue() {
        return value;
    }

    /**
     * Сравнивает текущий объект Item с другим объектом.
     *
     * @param o объект для сравнения
     * @return true, если объекты равны, иначе false
     */
    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Item item = (Item) o;
        return value == item.value && Objects.equals(position, item.position) && type == item.type;
    }

    /**
     * Возвращает хеш-код для объекта Item.
     *
     * @return хеш-код, основанный на полях position, type и value
     */
    @Override
    public int hashCode() {
        return Objects.hash(position, type, value);
    }

    /**
     * Возвращает строковое представление объекта Item.
     *
     * @return строка с описанием полей объекта (position, type, value)
     */
    @Override
    public String toString() {
        return "position=" + position + ", type=" + type + ", value=" + value;
    }
}
