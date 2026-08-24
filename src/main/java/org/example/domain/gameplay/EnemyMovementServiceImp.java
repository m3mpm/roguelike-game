package org.example.domain.gameplay;

import org.example.domain.model.Direction;
import org.example.domain.model.GameSession;
import org.example.domain.model.Position;
import org.example.domain.model.entity.actor.Enemy;
import org.example.domain.model.entity.actor.SnakeMage;
import org.example.domain.model.level.Room;
import org.example.domain.model.utils.GameRandom;
import org.example.domain.model.utils.IRandom;

import java.util.*;

public class EnemyMovementServiceImp implements EnemyMovementService {

    private final CombatService combatService;
    private final InfoService infoService;

    private final IRandom gameRandom = GameRandom.getInstance();

    public EnemyMovementServiceImp(CombatService combatService, InfoService infoService) {
        this.combatService = combatService;
        this.infoService = infoService;
    }

    @Override
    public void moveAllEnemies(GameSession session) {
        char[][] grid = session.getCurrentLevel().getGrid();
        int rows = grid.length;
        int cols = grid[0].length;
        // Ходят монстры
        for (Enemy enemy : session.getCurrentLevel().getEnemies()) {
            Position start = enemy.getPosition();
            Position end = session.getPlayer().getPosition();

            List<Position> shortestPath = bfsShortestPath(grid, start, end, enemy.getHostility());

            if (shortestPath != null && shortestPath.size() > 2) {
                // Если игрок на расстоянии hostility от врага, то
                // перемещаемся на один шаг по пути (индекс 1 – следующий узел)
                Position nextPos = shortestPath.get(1);
                if (MovementValidator.isFreeByBounds(nextPos, cols, rows) &&
                        MovementValidator.isFreeByWalls(nextPos, grid) &&
                        MovementValidator.isFreeByEnemies(nextPos, session.getCurrentLevel().getEnemies())) {
                    enemy.getPosition().setX(nextPos.getX());
                    enemy.getPosition().setY(nextPos.getY());
                }
            } else if (shortestPath == null) {
                // Если путь не найден или превышает hostility, двигаемся по специальной логике
                switch (enemy.getType()) {
                    case ZOMBIE, VAMPIRE ->
                            zombieVampireMove(grid, rows, cols, session.getCurrentLevel().getEnemies(), enemy);
                    case GHOST ->
                            ghostMove(grid, rows, cols, session.getCurrentLevel().getEnemies(), session.getCurrentLevel().getRooms(), enemy);
                    case OGRE -> ogreMove(grid, rows, cols, session.getCurrentLevel().getEnemies(), enemy);
                    case SNAKE_MAGE ->
                            snakeMove(grid, rows, cols, session.getCurrentLevel().getEnemies(), (SnakeMage) enemy);
                }
            } else {
                // если shortestPath != null, но size <= 2, враг стоит вплотную и готов атаковать

                // Проведение стандартной атаки монстра
                boolean successful = combatService.resolveAttack(enemy, session.getPlayer(), infoService);
                if (successful){
                    session.getPlayer().incrementHitsMissed();
                }

                // Проверка на гибель игрока после удара
                if (session.getPlayer().getHp() <= 0) {
                    session.terminate();
                }
            }
        }
    }

    /**
     * BFS поиск кратчайшего пути. hostility ограничивает максимальную длину пути.
     *
     * @param start     начальная позиция
     * @param end       целевая позиция
     * @param hostility максимальная дальность преследования
     * @return список позиций от start до end или null
     */
    private List<Position> bfsShortestPath(char[][] grid, Position start, Position end, int hostility) {
        if (grid == null || grid.length == 0) return null;

        int rows = grid.length;
        int cols = grid[0].length;

        Queue<Position> queue = new LinkedList<>();
        Set<Position> visited = new HashSet<>();
        Map<Position, Position> parent = new HashMap<>();
        Map<Position, Integer> distances = new HashMap<>();

        queue.add(start);
        visited.add(start);
        parent.put(start, null);
        distances.put(start, 0);

        // Используем направления из Direction (4 штуки)
        Direction[] dirs = Arrays.copyOfRange(Direction.values(), 0, 4);

        while (!queue.isEmpty()) {
            Position current = queue.poll();
            int curDist = distances.get(current);

            if (curDist > hostility) continue;   // путь длиннее допустимого

            if (current.equals(end)) {
                // Восстановление пути
                List<Position> path = new ArrayList<>();
                Position step = current;
                while (step != null) {
                    path.add(step);
                    step = parent.get(step);
                }
                Collections.reverse(path);
                return path;
            }

            for (Direction d : dirs) {
                int newX = current.getX() + d.dx();   // dx к столбцу
                int newY = current.getY() + d.dy();   // dy к строке
                Position neighbor = new Position(newX, newY);
                int newDist = curDist + 1;

                if (newDist > hostility) continue;

                if (!MovementValidator.isFreeByBounds(neighbor, cols, rows) ||
                        !MovementValidator.isFreeByWalls(neighbor, grid) ||
                        visited.contains(neighbor)) {
                    continue;
                }

                visited.add(neighbor);
                distances.put(neighbor, newDist);
                parent.put(neighbor, current);
                queue.add(neighbor);
            }
        }
        return null;
    }

    private void zombieVampireMove(char[][] grid, int rows, int cols, List<Enemy> enemies, Enemy enemy) {
        Direction dir = Direction.values()[gameRandom.nextInt(4)];
        moveToNextPos(grid, rows, cols, enemies, enemy, dir);
    }

    private void ghostMove(char[][] grid, int rows, int cols, List<Enemy> enemies, List<Room> rooms, Enemy enemy) {
        Room ghostesRoom = null;
        for (Room room : rooms) {
            if ((room.getX() <= enemy.getPosition().getX()) &&
                    (room.getWidth() + room.getX() > enemy.getPosition().getX()) &&
                    (room.getY() <= enemy.getPosition().getY()) &&
                    (room.getHeight() + room.getY() > enemy.getPosition().getY())) {
                ghostesRoom = room;
                break;
            }
        }

        // случайная позиция в пределах комнаты
        if (ghostesRoom != null) {
            int newX = gameRandom.nextInt(ghostesRoom.getWidth()) + ghostesRoom.getX();   // столбец
            int newY = gameRandom.nextInt(ghostesRoom.getHeight()) + ghostesRoom.getY();   // строка
            Position newPos = new Position(newX, newY);

            if (MovementValidator.isFreeByBounds(newPos, cols, rows) &&
                    MovementValidator.isFreeByWalls(newPos, grid) &&
                    MovementValidator.isFreeByEnemies(newPos, enemies)) {
                enemy.getPosition().setX(newPos.getX());
                enemy.getPosition().setY(newPos.getY());
            }
        }
    }

    private void ogreMove(char[][] grid, int rows, int cols, List<Enemy> enemies, Enemy enemy) {
        Direction dir = Direction.values()[gameRandom.nextInt(4)];
        // Огр пытается пройти две клетки в одном направлении
        moveToNextPos(grid, rows, cols, enemies, enemy, dir);
        moveToNextPos(grid, rows, cols, enemies, enemy, dir);
    }

    private void snakeMove(char[][] grid, int rows, int cols, List<Enemy> enemies, SnakeMage enemy) {
        Direction[] allDirs = Direction.values();
        Direction lastDir = enemy.getLastDir();
        List<Direction> allowed = new ArrayList<>();
        for (Direction d : allDirs) {
            if (d != lastDir) allowed.add(d);
        }
        Direction newDir = allowed.get(gameRandom.nextInt(allowed.size()));
        enemy.setLastDir(newDir);
        moveToNextPos(grid, rows, cols, enemies, enemy, newDir);
    }

    private void moveToNextPos(char[][] grid, int rows, int cols, List<Enemy> enemies,
                               Enemy enemy, Direction dir) {
        int nextX = enemy.getPosition().getX() + dir.dx();
        int nextY = enemy.getPosition().getY() + dir.dy();
        Position nextPos = new Position(nextX, nextY);

        if (MovementValidator.isFreeByBounds(nextPos, cols, rows) &&
                MovementValidator.isFreeByWalls(nextPos, grid) &&
                MovementValidator.isFreeByEnemies(nextPos, enemies)) {
            enemy.getPosition().setX(nextPos.getX());
            enemy.getPosition().setY(nextPos.getY());
        }
    }

}
