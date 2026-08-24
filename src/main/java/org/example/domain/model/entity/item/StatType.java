package org.example.domain.model.entity.item;

/**
 * Перечисление типов характеристик персонажа.
 * Определяет виды игровых характеристик, к которым могут применяться бонусы
 * от предметов (эликсиров, свитков и т.д.).
 *
 */
public enum StatType {
    STRENGTH("Сила"),
    AGILITY("Ловкость"),
    MAX_HP("Макс. Здоровье");

    private final String name;

    // Конструктор перечисления (всегда приватный)
    StatType(String name) {
        this.name = name;
    }

    // Геттер для получения красивого имени
    public String getName() {
        return name;
    }
}
