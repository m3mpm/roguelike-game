package org.example.domain.model.level;

import org.example.domain.model.GameSession;
import org.example.domain.model.Position;
import org.example.domain.model.entity.actor.*;
import org.example.domain.model.entity.item.Item;
import org.example.domain.model.entity.item.ItemRandomFactoryWithChance;
import org.example.domain.model.utils.GameRandom;
import org.example.domain.model.utils.IRandom;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class LevelGenerator {

    private final int LEVEL_WIDTH = 90;
    private final int LEVEL_HEIGHT = 40;
    private final int START_COUNT_ENEMIES = 8;
    private final int STEP_LEVEL_ENEMIES = 1;
    private final int COUNT_ROOMS_WITH_ENEMY_AND_ITEMS = 8;
    private final int START_COUNT_ITEMS = 22;


    private final IRandom gameRandom = GameRandom.getInstance();
    private final ItemRandomFactoryWithChance itemFactory = new ItemRandomFactoryWithChance();
    private final EnemyRandomFactory enemyFacotry = new EnemyRandomFactory();

    public LevelGenerator() {
    }

    public void generateNewLevel(GameSession session) {

        // Хранилище уникальных занятых позиций на уровне
        Set<Position> occupiedPositions = new HashSet<>();

        int depth = session.getCurrentDepth();

        // 1. Создаем структуру уровня (комнаты, сетку)
        Level newLevel = new Level(depth, LEVEL_WIDTH, LEVEL_HEIGHT, false);

        // 2. Передаем пустой созданный уровень сессии
        session.setCurrentLevel(newLevel);

        // 3. Находим стартовую комнату на новом уровне
        Room startRoom = newLevel.getStartRoom();

        // 4. Позиционируем игрока в стартовой комнате
        Position playerPosition = getFreeRandomPositionInRoom(startRoom, occupiedPositions);
        occupiedPositions.add(playerPosition);
        session.getPlayer().setPosition(playerPosition);

        // 5. Позиционируем выход с текущего уровня игры
        Room endRoom = newLevel.getEndRoom();
        Position exitPosition = getFreeRandomPositionInRoom(endRoom, occupiedPositions);
        occupiedPositions.add(exitPosition);
        newLevel.placeExit(exitPosition);

        // 6. Генерируем предметы для этого уровня
        List<Item> items = placeAndCreateItems(newLevel, depth, occupiedPositions);
        newLevel.setItems(items);

        // 7. Генерируем врагов для этого уровня
        List<Enemy> enemies = placeAndCreateEnemies(newLevel, depth, occupiedPositions);
        newLevel.setEnemies(enemies);

    }

    private Position getFreeRandomPositionInRoom(Room room, Set<Position> occupiedPosition) {
        Position position;

        // Вычисляем чистую площадь пола (минус стены).
        int maxInnerCells = (room.getWidth() - 2) * (room.getHeight() - 2);
        int attempts = 0;

        do {
            int x = room.getX() + 1 + gameRandom.nextInt(room.getWidth() - 2);
            int y = room.getY() + 1 + gameRandom.nextInt(room.getHeight() - 2);
            position = new Position(x, y);

            attempts++;

            // Проверка: если перебрали кучу вариантов, значит комната переполнена.
            // Возвращаем null, чтобы спасти игру от зависания во время поиска свободного места
            if (attempts > maxInnerCells * 3) {
                return null;
            }

        } while (occupiedPosition.contains(position));

        // Если клетка успешно найдена, то помечаем ее как занятую
        occupiedPosition.add(position);

        return position;
    }

    private List<Item> placeAndCreateItems(Level level, int depth, Set<Position> occupiedPosition) {

        List<Item> items = new ArrayList<>();

        int countTotalItems = START_COUNT_ITEMS - (depth - 1);
        int baseInRoom = countTotalItems / COUNT_ROOMS_WITH_ENEMY_AND_ITEMS;
        int remainder = countTotalItems % COUNT_ROOMS_WITH_ENEMY_AND_ITEMS;

        int roomIndex = 0;
        for (Room room : level.getRooms()) {
            if (room != level.getStartRoom()) {
                int countItemsInTheCurrentRoom = baseInRoom;

                if (roomIndex < remainder) {
                    countItemsInTheCurrentRoom++;
                }

                for (int i = 0; i < countItemsInTheCurrentRoom; i++) {
                    Position itemPosition = getFreeRandomPositionInRoom(room, occupiedPosition);

                    if (itemPosition == null) continue; // Если комната забита, пропускаем предмет

                    Item createdItem = itemFactory.createRandomItem(itemPosition, depth);

                    items.add(createdItem);
                }

                roomIndex++;
            }
        }
        return items;
    }

    private List<Enemy> placeAndCreateEnemies(Level level, int depth, Set<Position> occupiedPosition) {
        List<Enemy> enemies = new ArrayList<>();
        int countTotalEnemies = START_COUNT_ENEMIES + (STEP_LEVEL_ENEMIES * (depth - 1));
        int baseInRoom = countTotalEnemies / COUNT_ROOMS_WITH_ENEMY_AND_ITEMS;
        int remainder = countTotalEnemies % COUNT_ROOMS_WITH_ENEMY_AND_ITEMS;

        int roomIndex = 0;
        for (Room room : level.getRooms()) {
            if (room != level.getStartRoom()) {
                int countEnemiesInTheCurrentRoom = baseInRoom;

                if (roomIndex < remainder) {
                    countEnemiesInTheCurrentRoom++;
                }

                for (int i = 0; i < countEnemiesInTheCurrentRoom; i++) {
                    Position enemyPosition = getFreeRandomPositionInRoom(room, occupiedPosition);

                    if (enemyPosition == null) continue; // Если комната забита, пропускаем врага

                    Enemy createdEnemy = enemyFacotry.createRandomEnemy(enemyPosition, depth);

                    enemies.add(createdEnemy);
                }

                roomIndex++;
            }
        }
        return enemies;
    }

}
