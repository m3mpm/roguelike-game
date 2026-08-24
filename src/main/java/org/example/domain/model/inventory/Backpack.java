package org.example.domain.model.inventory;

import org.example.domain.model.entity.item.Item;
import org.example.domain.model.entity.item.ItemType;

import java.util.*;

/**
 * Класс Backpack представляет собой инвентарь персонажа в игре.
 * Хранит предметы, сгруппированные по типам, и количество собранных сокровищ.
 */
public class Backpack implements Inventory {

    /**
     * Максимальное количество предметов для каждого типа в рюкзаке (9 предметов).
     */
    private static final int MAX_ITEMS_PER_TYPE = 9;

    /**
     * Словарь, группирующий списки предметов по их типам.
     * Ключи — значения перечисления ItemType (кроме ItemType.TREASURE),
     * значения — списки предметов соответствующего типа.
     */
    private final Map<ItemType, List<Item>> items = new HashMap<>();

    /**
     * Количество собранных сокровищ. Сокровища не занимают слотов в рюкзаке,
     * а накапливаются как общее количество.
     */
    private int treasures = 0;

    /**
     * Конструктор класса Backpack. Инициализирует списки для всех типов предметов
     * (кроме сокровищ) в словаре items.
     */
    public Backpack() {
        // Инициализируем списки для всех типов предметов (кроме сокровищ)
        for (ItemType type : ItemType.values()) {
            if (type != ItemType.TREASURE) {
                items.put(type, new ArrayList<>());
            }
        }
    }

    /**
     * Добавляет предмет в рюкзак.
     * Если предмет — сокровище, увеличивает счётчик сокровищ.
     * Для других типов проверяет наличие свободного места (максимум 9 предметов на тип).
     *
     * @param item предмет, который нужно добавить в рюкзак
     * @return true, если предмет успешно добавлен; false, если рюкзак для этого типа предметов переполнен
     */
    public boolean addItem(Item item) {
        if (item.getType() == ItemType.TREASURE) {
            treasures += item.getValue();
            return true;
        }

        List<Item> itemList = items.get(item.getType());
        if (itemList.size() < MAX_ITEMS_PER_TYPE) {
            itemList.add(item);
            return true;
        }
        return false;
    }

    /**
     * Удаляет указанный предмет из рюкзака.
     *
     * @param item предмет, который нужно удалить
     * @return true, если предмет был найден и удалён; false, если предмет не найден
     * или список для данного типа предметов отсутствует
     */
    public boolean removeItem(Item item) {
        List<Item> itemList = items.get(item.getType());
        return itemList != null && itemList.remove(item);
    }

    /**
     * Возвращает неизменяемый список предметов указанного типа.
     * Предотвращает прямое изменение внутреннего состояния рюкзака.
     *
     * @param type тип предметов, которые нужно получить (ItemType)
     * @return неизменяемый список предметов заданного типа
     */
    public List<Item> getItems(ItemType type) {
        return List.copyOf(items.get(type));
    }

    /**
     * Возвращает текущее количество сокровищ, собранных персонажем.
     *
     * @return целое число — количество сокровищ
     */
    public int getTreasures() {
        return treasures;
    }

    /**
     * Добавляет указанное количество сокровищ к текущему счёту.
     * Используется при получении сокровищ от победы над противниками.
     *
     * @param amount количество сокровищ, которое нужно добавить (должно быть положительным)
     */
    public void addTreasures(int amount) {
        treasures += amount;
    }

}
