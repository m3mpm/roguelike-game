package org.example.domain.model.entity.actor;


import org.example.domain.model.Position;

/**
 * Абстрактный класс Enemy, представляющий врага в игре.
 * Наследует общие характеристики от класса {@link Character}.
 *
 */
public abstract class Enemy extends Character {

    /**
     * Тип врага. Определяет вид и характеристики противника.
     *
     * @see EnemyType
     */
    private final EnemyType type;

    /**
     * Уровень враждебности врага. Влияет на вероятность атаки и агрессивность поведения.
     */
    private final int hostility;

    /**
     * Конструктор для создания экземпляра врага.
     * Инициализирует базовые характеристики персонажа и специфические параметры врага.
     *
     * @param type      тип врага (определяет его вид и особенности)
     * @param position  начальная позиция врага на игровом поле
     * @param maxHp     максимальное количество очков здоровья врага
     * @param agility   показатель ловкости врага, влияет на уклонение и скорость действий
     * @param strength  показатель силы врага, определяет мощность атак
     * @param hostility уровень враждебности врага, влияет на поведение и вероятность атаки
     */
    public Enemy(EnemyType type, Position position, int maxHp, int agility, int strength, int hostility) {
        super(position, maxHp, agility, strength);
        this.type = type;
        this.hostility = hostility;
    }

    /**
     * Получает тип врага.
     *
     * @return объект типа EnemyType, описывающий вид и особенности врага
     */
    public EnemyType getType() {
        return type;
    }

    /**
     * Получает уровень враждебности врага.
     *
     * @return целочисленное значение уровня враждебности (чем выше, тем агрессивнее враг)
     */
    public int getHostility() {
        return hostility;
    }
}
