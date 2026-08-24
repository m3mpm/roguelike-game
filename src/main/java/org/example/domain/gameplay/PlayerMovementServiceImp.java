package org.example.domain.gameplay;

import org.example.domain.model.Direction;
import org.example.domain.model.GameSession;
import org.example.domain.model.Position;
import org.example.domain.model.entity.actor.Enemy;
import org.example.domain.model.entity.item.*;
import org.example.domain.model.level.Level;

import java.util.Optional;

public class PlayerMovementServiceImp implements PlayerMovementService {

    private final CombatService combatService;
    private final LootGenerationService lootService;
    private final InfoService infoService;

    public PlayerMovementServiceImp(CombatService combatService, LootGenerationService lootService, InfoService infoService) {
        this.combatService = combatService;
        this.lootService = lootService;
        this.infoService = infoService;
    }

    @Override
    public void handlePlayerMove(GameSession session, Direction dir) {

        Level currentLevel = session.getCurrentLevel();
        char[][] grid = session.getCurrentLevel().getGrid();
        int rows = grid.length;
        int cols = grid[0].length;

        // 1. Рассчитываем следующую позицию
        int nextX = session.getPlayer().getPosition().getX() + dir.dx();   // dx – изменение по столбцу
        int nextY = session.getPlayer().getPosition().getY() + dir.dy();   // dy – изменение по строке
        Position nextPosition = new Position(nextX, nextY);

        // 2. Проверка выхода за границы карты
        if (!MovementValidator.isFreeByBounds(nextPosition, cols, rows)) {
            return;
        }

        // 3. Проверка столкновения с врагом (Фаза Боя)
        Optional<Enemy> enemyInTargetPosition = currentLevel.getEnemies().stream()
                .filter(enemy -> enemy.getPosition().equals(nextPosition))
                .findFirst();

        if (enemyInTargetPosition.isPresent()) {
            executeCombat(session, enemyInTargetPosition.get(), infoService);
            return;
        }

        // 4. Проверка на выход с уровня (до проверки обычных стен)
        if (currentLevel.isExit(nextPosition)) {
            movePlayerToPosition(session, nextPosition);
            session.setExit(currentLevel.isExit(nextPosition));
            return;
        }

        // 5. Проверка столкновения со стенами
        if (!MovementValidator.isFreeByWalls(nextPosition, grid)) {
            return; // Уперлись в стену
        }

        // 6. Движение разрешено — перемещаем игрока
        movePlayerToPosition(session, nextPosition);

        // 7. Проверка, наступил ли игрок на предмет (Фаза взаимодействия с предметами на карте)
        checkAndPickUpItem(session, nextPosition);

    }

    /**
     * Физически перемещаем игрока на новую позицию и увеличиваем счётчик шагов
     */
    private void movePlayerToPosition(GameSession session, Position nextPosition) {
        session.getPlayer().getPosition().setX(nextPosition.getX());
        session.getPlayer().getPosition().setY(nextPosition.getY());
        session.getPlayer().incrementCellsWalked();
    }

    /**
     * Логика проведения боя с противником
     */
    private void executeCombat(GameSession session, Enemy enemy, InfoService infoService) {
        if (combatService.resolveAttack(session.getPlayer(), enemy, infoService)) {
            session.getPlayer().incrementHitsDealt();
        }

        if (enemy.getHp() <= 0) {
            session.getCurrentLevel().killEnemy(enemy);
            session.getPlayer().incrementEnemiesDefeated();

            // Вычисляем золото которое получить персонаж
            int goldReward = lootService.calculateTreasureLoot(enemy, session.getCurrentDepth());

            // Вызываем ваш метод addTreasures, который обновит и рюкзак, и статистику для JSON
            session.getPlayer().addTreasures(goldReward);

            infoService.addLogEvent(String.format("Враг повержен! Игрок получил золота: %d", goldReward));
        }
    }

    /**
     * Логика проверки и автоматического подбора предметов с пола
     */
    private void checkAndPickUpItem(GameSession session, Position playerPosition) {
        Level currentLevel = session.getCurrentLevel();

        // Ищем, лежит ли какой-то предмет на текущей координате игрока
        Optional<Item> itemOnFloor = currentLevel.getItems().stream()
                .filter(item -> item.getPosition().equals(playerPosition))
                .findFirst();

        if (itemOnFloor.isPresent()) {
            Item item = itemOnFloor.get();

            // Пытаемся положить предмет в рюкзак игрока
            boolean pickedUp = session.getPlayer().addItem(item);

            if (pickedUp) {
                // Если рюкзак принял предмет (или это золото), удаляем его с пола уровня
                currentLevel.removeItem(item);

                switch (item.getType()) {
                    case FOOD -> {
                        Food food = (Food) item;
                        infoService.addLogEvent(String.format("Подобрали: %s ( +%d )", food.getType().getName(), food.getValue()));
                    }
                    case SCROLL -> {
                        Scroll scroll = (Scroll) item;
                        infoService.addLogEvent(String.format("Подобрали: %s ( %s +%d )", scroll.getType().getName(), scroll.getStatType().getName(), scroll.getValue()));
                    }
                    case POTION -> {
                        Potion potion = (Potion) item;
                        infoService.addLogEvent(String.format("Подобрали: %s ( %s  +%d )", potion.getType().getName(), potion.getStatType().getName(), potion.getValue()));
                    }
                    case WEAPON -> {
                        Weapon weapon = (Weapon) item;
                        infoService.addLogEvent(String.format("Подобрали: %s ( +%d )", weapon.getType().getName(), weapon.getValue()));
                    }
                }
            } else {
                infoService.addLogEvent(String.format("Инвентарь переполнен для предметов типа %s", item.getType().getName()));
            }
        }
    }

}
