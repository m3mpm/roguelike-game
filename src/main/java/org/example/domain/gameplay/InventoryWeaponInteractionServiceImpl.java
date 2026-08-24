package org.example.domain.gameplay;

import org.example.domain.model.GameSession;
import org.example.domain.model.Position;
import org.example.domain.model.entity.actor.Player;
import org.example.domain.model.entity.item.Item;
import org.example.domain.model.level.Level;
import org.example.domain.model.level.TileType;

import java.util.Map;

public class InventoryWeaponInteractionServiceImpl implements InventoryWeaponInteractionService {

    private final InfoService infoService;

    public InventoryWeaponInteractionServiceImpl(InfoService infoService) {
        this.infoService = infoService;
    }

    /**
     * Снимает экипированное оружие из рук игрока и убирает его обратно в рюкзак.
     * Если рюкзак переполнен, выбрасывает оружие на пол.
     */
    @Override
    public void unequipWeaponToBackpackOrFloor(GameSession session, Player player) {
        Item equippedWeapon = player.getEquippedWeapon();
        if (equippedWeapon == null) return;

        boolean putBackSuccess = player.addItem(equippedWeapon);

        if (putBackSuccess) {
            player.setEquippedWeapon(null); // Освобождаем руки
            infoService.addLogEvent(String.format("Убрали в рюкзак: %s ( +%d )", equippedWeapon.getType().getName(), equippedWeapon.getValue()));
        } else {
            dropEquippedWeaponToFloor(session, equippedWeapon);
            player.setEquippedWeapon(null);
            infoService.addLogEvent(String.format("Выкинули: %s ( +%d ) на пол", equippedWeapon.getType().getName(), equippedWeapon.getValue()));
        }

    }

    /**
     * Экипирует новое оружие из рюкзака. Старое оружие автоматически падает на пол.
     */
    @Override
    public void equipNewWeapon(GameSession session, Player player, Item newWeapon) {
        // 1. Если в руках уже было оружие, оно падает на пол на соседнюю клетку
        if (player.getEquippedWeapon() != null && player.getEquippedWeapon() != newWeapon) {
            Item equippedWeapon = player.getEquippedWeapon();
            dropEquippedWeaponToFloor(session, equippedWeapon);
            infoService.addLogEvent(String.format("Выкинули: %s ( +%d ) на пол", equippedWeapon.getType().getName(), equippedWeapon.getValue()));
        }

        // 2. Берем новое оружие в руки
        player.setEquippedWeapon(newWeapon);
        infoService.addLogEvent(String.format("Вооружились: %s ( +%d )", newWeapon.getType().getName(), newWeapon.getValue()));

        // 3. Удаляем его из списка доступных в рюкзаке вещей
        player.removeItem(newWeapon);

    }

    /**
     * Находит свободную соседнюю клетку вокруг игрока и выбрасывает туда старое оружие
     * Либо выбрасываем на место игрока, если нет свободной клетки вокруг игрока
     */
    @Override
    public void dropEquippedWeaponToFloor(GameSession session, Item equippedWeapon) {
        Level currentLevel = session.getCurrentLevel();
        Position playerPos = session.getPlayer().getPosition();

        // Восемь направлений смещения вокруг игрока
        int[] dx = {0, 0, -1, 1, -1, 1, -1, 1};
        int[] dy = {-1, 1, 0, 0, -1, -1, 1, 1};
        Position dropPosition = null;

        Map<Position, TileType> tiles = currentLevel.getTiles();

        for (int i = 0; i < dx.length; i++) {
            Position targetPos = new Position(playerPos.getX() + dx[i], playerPos.getY() + dy[i]);

            // 1. Проверяем на стены
            TileType tile = tiles.get(targetPos);
            if (tile == null || tile == TileType.WALL) {
                continue; // Это стена и бросать нельзя, продолжаем цикл поиска свободного места
            }

            // 2 Проверяем на предметы и монстры
            boolean hasItem = currentLevel.getItems().stream().anyMatch(item -> item.getPosition().equals(targetPos));
            boolean hasEnemy = currentLevel.getEnemies().stream().anyMatch(enemy -> enemy.getPosition().equals(targetPos));

            if (!hasItem && !hasEnemy) {
                dropPosition = targetPos; // Место найдено
                break;
            }
        }

        // Если все соседние клетки заняты, то бросаем на место Игрока
        if (dropPosition == null) {
            dropPosition = new Position(playerPos.getX(), playerPos.getY());
        }

        // Присваиваем новые координаты предмету
        equippedWeapon.setPosition(dropPosition);

        // Добавляем предмет на карту
        currentLevel.addItem(equippedWeapon);
    }
}
