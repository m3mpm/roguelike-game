package org.example.domain.model.level;

import org.example.domain.model.Position;
import org.example.domain.model.entity.actor.*;
import org.example.domain.model.entity.item.*;
import org.example.domain.model.utils.GameRandom;
import org.example.domain.model.utils.IRandom;

import java.awt.Rectangle;
import java.util.*;


/**
 * Класс Level представляет уровень подземелья с его структурой, объектами и характеристиками.
 * Содержит карту уровня, список комнат, врагов, предметов и методы для генерации структуры подземелья.
 *
 */
public class Level {

    private int depth;
    private int width;
    private int height;
    private final Map<Position, TileType> tiles = new HashMap<>();

    private final List<Room> rooms = new ArrayList<>();
    private final List<Corridor> corridors = new ArrayList<>();
    private final List<Enemy> enemies = new ArrayList<>();
    private final List<Item> items = new ArrayList<>();

    private Room startRoom;
    private Room endRoom;

    private static final int MIN_ROOM_SIZE = 6;
    private static final int SECTIONS = 9; // 3x3 = 9 секций

    // --- ТУМАН ВОЙНЫ ---
    private boolean[][] explored;
    private boolean[][] visibleNow;
    private final int VISION_RADIUS = 8; // Радиус обзора героя (5 клеток во все стороны)

    private final IRandom gameRandom = GameRandom.getInstance();

    public Level(int depth, int width, int height, boolean isEmpty) {

        this.depth = depth;
        this.width = width;
        this.height = height;

        // Инициализируем сетку тумана войны
        this.explored = new boolean[height][width];
        this.visibleNow = new boolean[height][width];

        if (!isEmpty)
            generate();
    }


    private void generate() {
        initializeWithWalls();

        BSPNode root = buildBSPTreeWith9Leaves();
        generateRoomsFromBSP(root);

        setStartAndEndRooms();
    }

    private void initializeWithWalls() {
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                tiles.put(new Position(x, y), TileType.WALL);
            }
        }
    }

    private BSPNode buildBSPTreeWith9Leaves() {
        BSPNode root = new BSPNode(new Rectangle(0, 0, width, height));
        List<BSPNode> leaves = new ArrayList<>();
        leaves.add(root);

        while (leaves.size() < SECTIONS) {
            BSPNode toSplit = null;
            int maxArea = 0;

            for (BSPNode leaf : leaves) {
                // Уменьшаем требования: достаточно MIN_ROOM_SIZE + 2 для коридоров
                if (leaf.getBounds().width >= MIN_ROOM_SIZE + 2
                        && leaf.getBounds().height >= MIN_ROOM_SIZE + 2) {
                    int area = leaf.getBounds().width * leaf.getBounds().height;
                    if (area > maxArea) {
                        maxArea = area;
                        toSplit = leaf;
                    }
                }
            }

            if (toSplit == null) break;

            if (toSplit.split()) {
                leaves.remove(toSplit);
                leaves.add(toSplit.getLeft());
                leaves.add(toSplit.getRight());
            } else {
                break;
            }
        }

        return root;
    }

    private void generateRoomsFromBSP(BSPNode root) {
        for (BSPNode leaf : root.getLeaves()) {
            leaf.createRoom();
            if (leaf.getRoom() != null) {
                rooms.add(leaf.getRoom());

                Room room = leaf.getRoom();
                for (int y = room.getY(); y < room.getY() + room.getHeight(); y++) {
                    for (int x = room.getX(); x < room.getX() + room.getWidth(); x++) {
                        tiles.put(new Position(x, y), TileType.FLOOR);
                    }
                }
            }
        }

        if (rooms.isEmpty()) {
            throw new IllegalStateException("Не удалось сгенерировать ни одной комнаты!");
        }

        connectRoomsBSP(root);
    }

    private void connectRoomsBSP(BSPNode node) {
        if (node.isLeaf()) return;

        connectRoomsBSP(node.getLeft());
        connectRoomsBSP(node.getRight());

        Room leftRoom = findRoomInSubtree(node.getLeft());
        Room rightRoom = findRoomInSubtree(node.getRight());

        if (leftRoom != null && rightRoom != null) {
            connectTwoRooms(leftRoom, rightRoom);
        }
    }

    private Room findRoomInSubtree(BSPNode node) {
        if (node.isLeaf()) {
            return node.getRoom();
        }

        Room leftRoom = findRoomInSubtree(node.getLeft());
        if (leftRoom != null) return leftRoom;

        return findRoomInSubtree(node.getRight());
    }

    private void connectTwoRooms(Room room1, Room room2) {
        int x1 = room1.getX() + room1.getWidth() / 2;
        int y1 = room1.getY() + room1.getHeight() / 2;
        int x2 = room2.getX() + room2.getWidth() / 2;
        int y2 = room2.getY() + room2.getHeight() / 2;

        createHorizontalCorridor(x1, x2, y1);
        createVerticalCorridor(y1, y2, x2);

        corridors.add(new Corridor(new Position(x1, y1), new Position(x2, y2), 1));
    }


    private void createHorizontalCorridor(int fromX, int toX, int y) {
        int startX = Math.min(fromX, toX);
        int endX = Math.max(fromX, toX);

        for (int x = startX; x <= endX; x++) {
            Position pos = new Position(x, y);
            if (tiles.get(pos) != TileType.FLOOR) {
                tiles.put(pos, TileType.FLOOR);
            }
        }
    }

    private void createVerticalCorridor(int fromY, int toY, int x) {
        int startY = Math.min(fromY, toY);
        int endY = Math.max(fromY, toY);

        for (int y = startY; y <= endY; y++) {
            Position pos = new Position(x, y);
            if (tiles.get(pos) != TileType.FLOOR) {
                tiles.put(pos, TileType.FLOOR);
            }
        }
    }

    private void setStartAndEndRooms() {
        if (!rooms.isEmpty()) {
            startRoom = rooms.get(gameRandom.nextInt(rooms.size()));

            if (rooms.size() == 1) {
                endRoom = startRoom;
            } else {
                int attempts = 0;
                do {
                    endRoom = rooms.get(gameRandom.nextInt(rooms.size()));
                    attempts++;
                    if (attempts > 100) {
                        break;
                    }
                } while (endRoom == startRoom);
            }
        }
    }

    public int getDepth() {
        return depth;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public Map<Position, TileType> getTiles() {
        return Collections.unmodifiableMap(tiles);
    }

    public List<Room> getRooms() {
        return Collections.unmodifiableList(rooms);
    }

    public List<Corridor> getCorridors() {
        return Collections.unmodifiableList(corridors);
    }

    public List<Enemy> getEnemies() {
        return Collections.unmodifiableList(enemies);
    }

    public List<Item> getItems() {
        return Collections.unmodifiableList(items);
    }

    public Room getStartRoom() {
        return startRoom;
    }

    public Room getEndRoom() {
        return endRoom;
    }

    public void placeExit(Position exitPosition) {

        this.tiles.put(exitPosition, TileType.EXIT);

    }

    public boolean isExit(Position position) {
        return tiles.get(position) == TileType.EXIT;
    }

    public char[][] getGrid() {
        char[][] grid = new char[height][width];
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                grid[y][x] = tiles.getOrDefault(new Position(x, y), TileType.WALL).getSymbol();
            }
        }
        return grid;
    }

    /**
     * Создает временный снимок карты уровня для отрисовки, совмещая базовую сетку
     * (стены, пол) с текущим расположением предметов и противников.
     * Метод не изменяет оригинальную карту уровня, а работает со свежей копией сетки.
     * Отрисовка происходит послойно: предметы и противники накладываются поверх пола,
     *
     * @return двумерный массив символов {@code char[][]}, готовый для передачи в слой представления (Presentation)
     */
    public char[][] getGridWithItemAndEnemies(boolean fogOfWarEnabled) {

        // 1. Получаем новый чистый массив стен и полов
        char[][] baseGrid = getGrid();
        char[][] displayGrid = new char[height][width];

        // --- ЕСЛИ ТУМАН ВОЙНЫ ВЫКЛЮЧЕН ---
        if (!fogOfWarEnabled) {
            for (int y = 0; y < height; y++) {
                System.arraycopy(baseGrid[y], 0, displayGrid[y], 0, width);
            }
            for (Item item : items) {
                drawEntity(displayGrid, item.getPosition().getX(), item.getPosition().getY(), item.getSymbol());
            }
            for (Enemy enemy : enemies) {
                drawEntity(displayGrid, enemy.getPosition().getX(), enemy.getPosition().getY(), enemy.getSymbol());
            }
            return displayGrid;
        }

        // --- ЕСЛИ ТУМАН ВОЙНЫ ВКЛЮЧЕН ---
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                if (visibleNow[y][x]) {
                    // Вариант 1: Клетка освещена фонариком прямо сейчас.
                    // Берем символ из оригинальной карты (стену '#' или пол '.')
                    displayGrid[y][x] = baseGrid[y][x];

                } else if (explored[y][x]) {
                    // Вариант 2: Клетка в темноте, но игрок ТАМ УЖЕ БЫЛ раньше.
                    // Мы тоже берем стену или пол из оригинальной карты.
                    displayGrid[y][x] = baseGrid[y][x];

                } else {
                    // Вариант 3: Игрок здесь ЕЩЕ НИ РАЗУ НЕ БЫЛ.
                    // Рисуем полную темноту (пробел)
                    displayGrid[y][x] = ' ';
                }
            }
        }

        // 2. Отрисовываем предметы на карте
        // Предметы накладываем ТОЛЬКО на клетки, которые видны прямо сейчас
        for (Item item : items) {
            int ix = item.getPosition().getX();
            int iy = item.getPosition().getY();
            if (visibleNow[iy][ix]) {
                drawEntity(displayGrid, ix, iy, item.getSymbol());
            }
        }

        // 3. Отрисовываем врагов на карте
        // Врагов накладываем ТОЛЬКО на клетки, которые видны прямо сейчас
        for (Enemy enemy : enemies) {
            int ex = enemy.getPosition().getX();
            int ey = enemy.getPosition().getY();
            if (visibleNow[ey][ex]) {
                drawEntity(displayGrid, ex, ey, enemy.getSymbol());
            }
        }

        return displayGrid;
    }

    private void drawEntity(char[][] grid, int x, int y, char symbol) {
        if (x >= 0 && x < width && y >= 0 && y < height) {
            grid[y][x] = symbol;
        }
    }

    void setItems(List<Item> generatedItems) {
        items.clear();
        items.addAll(generatedItems);
    }

    public void setEnemies(List<Enemy> enemies) {
        this.enemies.clear();
        this.enemies.addAll(enemies);
    }

    public void killEnemy(Enemy enemy) {
        enemies.remove(enemy);
    }

    public void removeItem(Item item) {
        items.remove(item);
    }

    public static Level createEmpty(int depth, int width, int height) {
        return new Level(depth, width, height, true);
    }

    public void addTile(Position pos, TileType tile) {
        tiles.put(pos, tile);
    }

    public void addEnemy(Enemy enemy) {
        enemies.add(enemy);
    }

    public void addRoom(Room room) {
        rooms.add(room);
    }

    public void setStartRoom(Room room) {
        startRoom = room;
    }

    public void setEndRoom(Room room) {
        endRoom = room;
    }

    public void addItem(Item item) {
        items.add(item);
    }

      // --- ТУМАН ВОЙНЫ получение области видимости ---
    public void updateFogOfWar(Position playerPos) {
        // 1. Сбрасываем видимость текущего кадра (каждый ход обзор считается заново)
        for (int y = 0; y < height; y++) {
            Arrays.fill(visibleNow[y], false);
        }

        int px = playerPos.getX();
        int py = playerPos.getY();

        // 2. Простой алгоритм обзора в радиусе (Ray Casting по квадрату/кругу радиуса обзора)
        int startX = Math.max(0, px - VISION_RADIUS);
        int endX = Math.min(width - 1, px + VISION_RADIUS);
        int startY = Math.max(0, py - VISION_RADIUS);
        int endY = Math.min(height - 1, py + VISION_RADIUS);

        for (int y = startY; y <= endY; y++) {
            for (int x = startX; x <= endX; x++) {
                // Математическая проверка на окружность обзора, чтобы углы не были квадратными
                if ((x - px) * (x - px) + (y - py) * (y - py) <= VISION_RADIUS * VISION_RADIUS) {
                    visibleNow[y][x] = true;
                    explored[y][x] = true; // Запоминаем, что клетка исследована
                }
            }
        }
    }

    public boolean[][] getVisibleNowMatrix() {
        return visibleNow;
    }

    // --- ТУМАН ВОЙНЫ для сохранения игры ---
    public boolean[][] getExploredMatrix() {
        return explored;
    }

    // --- ТУМАН ВОЙНЫ для восстановления игры ---
    public void setExploredMatrix(boolean[][] explored) {
        this.explored = explored;
    }
}
