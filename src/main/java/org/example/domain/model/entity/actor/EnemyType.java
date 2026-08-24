package org.example.domain.model.entity.actor;


/**
 * Перечисление типов монстров
 * (Зомби, Вампир, Призрак, Орг, Змей-маг)
 *
 */
public enum EnemyType {
    ZOMBIE("Зомби"),
    VAMPIRE("Вампир"),
    GHOST("Привидение"),
    OGRE("Огр"),
    SNAKE_MAGE("Змей-маг");

    private final String name;

    EnemyType(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }
}
