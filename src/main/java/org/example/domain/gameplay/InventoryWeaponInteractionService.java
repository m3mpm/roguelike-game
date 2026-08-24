package org.example.domain.gameplay;

import org.example.domain.model.GameSession;
import org.example.domain.model.entity.actor.Player;
import org.example.domain.model.entity.item.Item;

public interface InventoryWeaponInteractionService {

    /**
     * Снимает экипированное оружие из рук игрока и убирает его обратно в рюкзак.
     * Если рюкзак переполнен, выбрасывает оружие на пол.
     */
    void unequipWeaponToBackpackOrFloor(GameSession session, Player player);

    /**
     * Экипирует новое оружие из рюкзака. Старое оружие автоматически падает на пол.
     */
    void equipNewWeapon(GameSession session, Player player, Item newWeapon);

    /**
     * Ищет свободную клетку вокруг игрока и выбрасывает туда предмет.
     */
    void dropEquippedWeaponToFloor(GameSession session, Item equippedWeapon);

}
