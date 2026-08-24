package org.example.domain.model.entity.actor;

import org.example.domain.gameplay.TemporaryEffect;
import org.example.domain.model.PlayerStats;
import org.example.domain.model.Position;
import org.example.domain.model.entity.Color;
import org.example.domain.model.entity.IEntity;
import org.example.domain.model.inventory.Backpack;
import org.example.domain.model.inventory.Inventory;
import org.example.domain.model.entity.item.*;

import java.util.ArrayList;
import java.util.List;


/**
 * Главный персонаж игры.
 * Класс Player представляет игрока в игре. Наследует от класса {@link Character}.
 * Управляет инвентарём, экипировкой и боевой системой игрока.
 *
 */
public class Player extends Character {

    /**
     * Символ, отображаемый на карте для игрока.
     * Традиционно используется символ '@' для обозначения игрока в roguelike‑играх.
     *
     * @see IEntity#getSymbol()
     */
    private final char symbol = '@';

    /**
     * Цвет, используемый для отображения игрока на карте.
     * Красный цвет помогает выделить игрока среди других сущностей.
     *
     * @see IEntity#getColor()
     */
    private final Color color = Color.RED;


    private String playerName;

    /**
     * Флаг, указывающий, может ли игрок перемещаться. Всегда true.
     */
    private final boolean moving = true;

    /**
     * Рюкзак игрока: карта, группирующая списки предметов по их категориям ({@link Backpack}).
     * Инициализируется при создании игрока — для каждой категории создаётся пустой список.
     */
    private final Inventory backpack = new Backpack();

    /**
     * Текущее оружие игрока, используемое в бою.
     * Может быть null, если оружие не экипировано.
     */
    private Item equippedWeapon = null;

    /**
     * Статитика игрока: количество золота, число убитых врагов,
     * число нанесенных ударов и т.д.
     */
    private PlayerStats stats;

    private List<TemporaryEffect> activeEffects = new ArrayList<>();

    /**
     * Конструктор игрока. Устанавливает начальную позицию и базовые характеристики.
     * Инициализирует рюкзак, создавая пустые списки для всех категорий предметов.
     *
     * @param position начальная позиция игрока на карте
     */
    public Player(String playerName, Position position, int maxHp, int agility, int strength) {
        super(position, maxHp, agility, strength);
        this.playerName = playerName;
        stats = new PlayerStats(playerName);
    }

    /**
     * Получает символ, отображаемый на карте для игрока.
     *
     * @return символ '@', представляющий игрока на игровой карте
     */
    @Override
    public char getSymbol() {
        return symbol;
    }

    /**
     * Получает цвет, используемый для отображения игрока на карте.
     *
     * @return объект Color.RED, задающий красный цвет отображения
     */
    @Override
    public Color getColor() {
        return color;
    }


    public String getPlayerName() {
        return playerName;
    }

    /**
     * Определяет, может ли игрок перемещаться по игровому полю.
     * Игрок всегда может двигаться.
     *
     * @return true, так как игрок является подвижной сущностью
     */
    @Override
    public boolean isMoveable() {
        return moving;
    }

    /**
     * Добавляет предмет в рюкзак игрока.
     * Предмет будет помещён в соответствующую категорию ({@link ItemType}) в рюкзаке.
     *
     * @param item предмет, который нужно добавить в рюкзак
     * @return true, если предмет успешно добавлен, иначе false (например, при переполнении)
     */
    public boolean addItem(Item item) {
        return backpack.addItem(item);
    }

    /**
     * Возвращает список предметов указанной категории из рюкзака игрока.
     * Список может быть пустым, если в рюкзаке нет предметов данной категории,
     * но никогда не возвращает null.
     *
     * @param type категория предметов ({@link ItemType}), которую нужно получить
     * @return список предметов данной категории (может быть пустым, но не null)
     */
    public List<Item> getItemsByType(ItemType type) {
        return backpack.getItems(type);
    }

    /**
     * Возвращает общее количество сокровищ в рюкзаке игрока.
     * Сокровища учитываются отдельно от других предметов.
     *
     * @return целое число, представляющее количество сокровищ
     */
    public int getTreasures() {
        return backpack.getTreasures();
    }


    public List<TemporaryEffect> getActiveEffects() {
        return activeEffects;
    }

    public boolean removeItem(Item item) {
        return backpack.removeItem(item);
    }

    /**
     * Добавляет указанное количество сокровищ в рюкзак игрока.
     * Увеличивает счётчик сокровищ на заданную величину.
     *
     * @param count количество сокровищ, которое нужно добавить (должно быть положительным)
     */
    public void addTreasures(int count) {
        backpack.addTreasures(count);
        stats.addTreasures(count);
    }

    public void incrementEnemiesDefeated() {
        stats.incrementEnemiesDefeated();
    }

    public void incrementFoodEaten() {
        stats.incrementFoodEaten();
    }

    public void incrementPotionsDrunk() {
        stats.incrementPotionsDrunk();
    }

    public void incrementScrollsRead() {
        stats.incrementScrollsRead();
    }

    public void incrementHitsDealt() {
        stats.incrementHitsDealt();
    }

    public void incrementHitsMissed() {
        stats.incrementHitsMissed();
    }

    public void incrementCellsWalked() {
        stats.incrementCellsWalked();
    }

    public void updateDepthReached(int depth) {
        stats.setDepthReached(depth);
    }

    /**
     * Возвращает текущее оружие игрока, экипированное для боя.
     * Оружие может быть не экипировано — в этом случае возвращается null.
     *
     * @return объект {@link Item}, представляющий оружие, или null, если оружие не экипировано
     */
    @Override
    public Item getEquippedWeapon() {
        return equippedWeapon;
    }

    public PlayerStats getStats() {
        return stats;
    }

    public void setStats(PlayerStats stats) {
        this.stats = stats;
    }

    public void setEquippedWeapon(Item weapon) {
        equippedWeapon = weapon;
    }

    public void setActiveEffects(List<TemporaryEffect> effects) {
        activeEffects = effects;
    }
}
