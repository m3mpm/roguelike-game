package org.example.domain.model.entity.actor;


import org.example.domain.model.Position;
import org.example.domain.model.entity.IEntity;
import org.example.domain.model.entity.item.Item;

/**
 * Абстрактный базовый класс с общими характеристиками для игрока и монстров.
 *
 */
public abstract class Character implements IEntity, IAffectable {

    private Position position;

    /**
     * Текущее здоровье персонажа
     */
    private int hp;
    /**
     * Максимальное здоровье персонажа (базовое значение)
     */
    private int maxHp;
    /**
     * Ловкость персонажа (базовое значение)
     */
    private int agility;
    /**
     * Сила персонажа (базовое значение)
     */
    private int strength;
    /**
     * Состояние сна: true, если в состоянии сна, иначе false.
     */
    private boolean isAsleep = false;
    private int sleepCount = 0;

    /**
     * Конструктор класса Character. Инициализирует основные характеристики персонажа.
     *
     * @param position позиция на карте, где появляется персонаж
     * @param maxHp    максимальное здоровье персонажа (также устанавливается как начальное)
     * @param agility  ловкость персонажа, влияющая на вероятность уклонения от атак
     * @param strength сила персонажа, влияющая на урон в ближнем бою
     */
    public Character(Position position, int maxHp, int agility, int strength) {
        this.position = position;
        this.hp = maxHp;
        this.maxHp = maxHp;
        this.agility = agility;
        this.strength = strength;
    }

    @Override
    public Position getPosition() {
        return position;
    }

    @Override
    public void setPosition(Position position) {
        this.position = position;
    }

    /**
     * Возвращает текущее здоровье персонажа.
     *
     * @return текущее здоровье
     */
    public int getHp() {
        return hp;
    }

    /**
     * Устанавливает новое значение текущего здоровья персонажа.
     * Ограничивает значение максимальным здоровьем персонажа.
     *
     * @param hp новое значение здоровья
     */
    public void setHp(int hp) {
        this.hp = Math.min(hp, maxHp);
    }

    /**
     * Возвращает максимальное здоровье персонажа с учётом временных бонусов от эликсиров.
     *
     * @return максимальное здоровье
     */
    public int getMaxHp() {
        return maxHp;
    }

    /**
     * Устанавливает новое максимальное здоровье персонажа.
     * Не влияет на текущее здоровье напрямую.
     *
     * @param maxHp новое значение максимального здоровья
     */
    public void setMaxHp(int maxHp) {
        this.maxHp = maxHp;
    }

    /**
     * Возвращает значение ловкости персонажа с учётом временного бонуса от эликсира.
     *
     * @return ловкость
     */
    public int getAgility() {
        return agility;
    }

    /**
     * Устанавливает новое значение ловкости персонажа.
     *
     * @param agility новое значение ловкости
     */
    public void setAgility(int agility) {
        this.agility = agility;
    }

    /**
     * Возвращает значение силы персонажа с учётом временного бонуса от эликсира.
     *
     * @return сила
     */
    public int getStrength() {
        return strength;
    }

    /**
     * Устанавливает новое значение силы персонажа.
     *
     * @param strength новое значение силы
     */
    public void setStrength(int strength) {
        this.strength = strength;
    }

    /**
     * Оружие
     */
    public Item getEquippedWeapon() {
        return null;
    }

    public boolean isAsleep() {
        return isAsleep;
    }

    public void wakeUp() {
        this.isAsleep = false;
    }

    @Override
    public void applyEffect(Effect effect) {
        if (effect == Effect.SLEEP) {
            this.isAsleep = true;
            sleepCount = 3;
        }
    }

    public void decrementSleepCount() {
        sleepCount--;
    }

    public int getSleepCount() {
        return sleepCount;
    }
}
