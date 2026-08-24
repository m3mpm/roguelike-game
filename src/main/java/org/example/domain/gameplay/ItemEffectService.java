package org.example.domain.gameplay;

import org.example.domain.model.entity.actor.Player;
import org.example.domain.model.entity.item.Item;

public interface ItemEffectService {
    /**
     * Применяет эффекты любого предмета (постоянного или временного) к игроку
     */
    void applyItemEffectsToPlayer(Player player, Item item);

    /**
     * Метод обновления временных эффектов за один такт времени(шага)
     */
    void updateTemporaryEffects(Player player);
}
