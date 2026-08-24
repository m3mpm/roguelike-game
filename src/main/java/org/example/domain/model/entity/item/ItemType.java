package org.example.domain.model.entity.item;


/**
 * Перечисление типов игровых предметов.
 * Определяет категории предметов, которые могут встречаться в игре,
 * и влиять на геймплей различными способами.
 *
 */
public enum ItemType {
    FOOD("Еда"),
    POTION("Эликсир"),
    SCROLL("Свиток"),
    WEAPON("Оружие"),
    TREASURE("Сокровище");

    private final String name;

    // Конструктор перечисления (всегда приватный)
    ItemType(String name) {
        this.name = name;
    }

    // Геттер для получения красивого имени
    public String getName() {
        return name;
    }
}
