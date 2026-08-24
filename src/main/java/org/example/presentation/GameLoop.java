package org.example.presentation;

import org.example.domain.model.entity.item.*;
import org.example.orchestration.GameplayCoordinator;
import org.example.domain.model.Direction;


public class GameLoop {

    private final GameView presentation;
    private final GameplayCoordinator coordinator;

    private GameState gameState;

    private ItemType currentInventoryType;

    private boolean running = true;

    private boolean winPlayer = false;
    private boolean deadPlayer = false;

    public GameLoop(GameView presentation, GameplayCoordinator coordinator) {
        this.presentation = presentation;
        this.coordinator = coordinator;
        gameState = GameState.START;
    }

    public void runGame() {

        presentation.displayWelcomeSplashScreen();

        while (running) {
            if (deadPlayer) {
                // 1. Сохраняем результат в таблицу лидеров, пока сессия доступна
                coordinator.saveToLeaders();

                // 2. Достаем статистику через координатор для отображения на экране
                int depth = coordinator.getCurrentDepth();
                int gold = coordinator.getTreasures();

                // 3. Показываем экран проигрыша (он заблокирует цикл, пока игрок не нажмет кнопку)
                presentation.displayGameOverScreen(depth, gold);

                // 4. Сбрасываем состояние на главное меню
                gameState = GameState.START;
                deadPlayer = false;

            } else if (winPlayer) {
                // 1. Сохраняем результат победы в таблицу лидеров
                coordinator.saveToLeaders();

                // 2. Достаем финальное значение золото
                int gold = coordinator.getTreasures();

                // 3. Показываем экран победы
                presentation.displayVictoryScreen(gold);

                // 4. Сбрасываем состояние на главное меню
                gameState = GameState.START;
                winPlayer = false;
            }

            processingGameStatus();

            String key = presentation.readInputKey();

            // Если игрок ничего не ввел (пустая строка), просто пропускаем такт, не делая ход
            if (key.isEmpty()) continue;

            processingKeyInput(key);

        }

        presentation.displayExitGoodbyeScreen();

    }

    private void processingGameStatus() {
        switch (gameState) {
            case START:
                presentation.clear();
                presentation.displayStartMenu();
                break;
            case PAUSE:
                presentation.clear();
                presentation.displayPauseMenu();
                break;
            case GAME:
                presentation.clear();
                presentation.renderGame(coordinator);
                break;
            case INVENTORY:
                presentation.clear();
                presentation.displayInventory(coordinator, currentInventoryType);
                break;
            case LEADERS:
                presentation.clear();
                presentation.displayLeaderBoard(coordinator.loadLeaders());
                break;
        }
    }

    private void processingKeyInput(String key) {
        switch (gameState) {
            case START:
                handleStartInput(key);
                break;
            case PAUSE:
                handlePauseInput(key);
                break;
            case GAME:
                handleGameInput(key);
                break;
            case INVENTORY:
                handleInventoryInput(key);
                break;
            case LEADERS:
                handleLeadersInput(key);
                break;
            default:
                handleDefaultInput(key);
                break;
        }
    }

    private void handleStartInput(String key) {
        String playerName;
        int nextDepth;
        switch (key) {
            case "1":
                // 1. Запрашиваем имя игрока у UI слоя
                playerName = presentation.displayPlayerNameInput();

                // 2. Показываем экран подготовки к спуску на 1-й этаж!
                // Этот вызов заблокирует экран, пока игрок не нажмет Enter
                nextDepth = 1;
                presentation.displayLevelTransitionScreen(nextDepth);

                // 3. Создаем игру и генерируем первый уровень
                coordinator.createNewGame(playerName, true);
                gameState = GameState.GAME;
                break;
            case "2":
                // 1. Запрашиваем имя игрока у UI слоя
                playerName = presentation.displayPlayerNameInput();

                // 2. Показываем экран подготовки к спуску на 1-й этаж!
                // Этот вызов заблокирует экран, пока игрок не нажмет Enter
                nextDepth = 1;
                presentation.displayLevelTransitionScreen(nextDepth);

                // 3. Создаем игру и генерируем первый уровень
                coordinator.createNewGame(playerName, false);
                gameState = GameState.GAME;
                break;
            case "3":
                boolean isLoaded = coordinator.loadGame();
                if (isLoaded) {
                    gameState = GameState.GAME; // Сохранение есть, запускаем игру
                } else {
                    // Сохранения нет — выводим сообщение и остаемся в меню
                    presentation.displayErrorMessage("Файл сохранения не найден или поврежден!");
                    gameState = GameState.START;
                }
                break;
            case "4":
                gameState = GameState.LEADERS;
                break;
            case "5":
                running = false;
                break;
            default:
                handleDefaultInput(key);
                break;
        }
    }

    private void handlePauseInput(String key) {
        switch (key) {
            case "1":
                gameState = GameState.GAME;
                break;
            case "2":
                coordinator.saveGame();
                gameState = GameState.GAME;
                break;
            case "3":
                boolean isLoaded = coordinator.loadGame();
                if (isLoaded) {
                    gameState = GameState.GAME; // Сохранение есть, запускаем игру
                } else {
                    // Сохранения нет — выводим сообщение и остаемся в меню
                    presentation.displayErrorMessage("Файл сохранения не найден или поврежден!");
                    gameState = GameState.START;
                }
                break;
            case "4":
                presentation.displayPlayerStats(coordinator.getPlayerStats());
                handlePlayerStatsInput();
                break;
            case "5":
                coordinator.saveGame();
                gameState = GameState.START;
                break;
            default:
                handleDefaultInput(key);
                break;
        }
    }

    private void handleGameInput(String key) {
        switch (key) {
            case "w" -> coordinator.move(Direction.UP);
            case "s" -> coordinator.move(Direction.DOWN);
            case "a" -> coordinator.move(Direction.LEFT);
            case "d" -> coordinator.move(Direction.RIGHT);
            case " " -> coordinator.move(Direction.STOP);
            case "p" -> gameState = GameState.PAUSE;
            case "h" -> {
                currentInventoryType = ItemType.WEAPON;
                gameState = GameState.INVENTORY;
            }
            case "j" -> {
                currentInventoryType = ItemType.FOOD;
                gameState = GameState.INVENTORY;
            }
            case "k" -> {
                currentInventoryType = ItemType.POTION;
                gameState = GameState.INVENTORY;
            }
            case "e" -> {
                currentInventoryType = ItemType.SCROLL;
                gameState = GameState.INVENTORY;
            }
            default -> handleDefaultInput(key);
        }

        // Проверяем состояние сессии после совершенного хода
        boolean activeSession = coordinator.isGameActive();

        // Проверяем, не погиб ли игрок
        // если isActive == true, тогда игрок жив, но true должно стать false
        // так как в deadPlayer == false - игрок еще жив
        deadPlayer = !activeSession;

        // Если игрок остался жив
        // 2. Проверяем не достиг ли персонаж перехода на следующий уровень
        if (activeSession && coordinator.isPlayerOnExit()) {
            // Берем номер следующего уровня
            int nextDepth = coordinator.getCurrentDepth() + 1;

            // Проверяем нужно ли показывать окно перехода на следующий уровень
            if (nextDepth <= 21) {
                presentation.displayLevelTransitionScreen(nextDepth);
            }

            // в goToNextLevel() проверяется прошел ли игрок все 21 уровень
            // если он прошел все 21 уровень, то устанавливается флаг isVictory = true
            coordinator.goToNextLevel();

            // если игрок прошел все 21 уровень, то он выиграл
            // и устанавливаем флаг winPlayer = true
            winPlayer = coordinator.isPlayerVictorious();
        }

    }

    private void handleInventoryInput(String key) {
        if (key.equalsIgnoreCase("q")) {
            gameState = GameState.GAME;
            return;
        }

        // Кнопка "0" убирает оружие из рук в рюкзак, не выбрасывая из инвентаря
        // Или если рюкзал полон, то выкидываем на пол
        if (key.equals("0") && currentInventoryType == ItemType.WEAPON) {
            coordinator.unequipCurrentWeapon();
            gameState = GameState.GAME;
            return;
        }

        // Обработка стандартного выбора цифр 1-9
        if (key.matches("[1-9]")) {
            int choiceIndex = Integer.parseInt(key) - 1; // Уменьшаем индекс для обращения в List
            coordinator.useItemFromInventory(choiceIndex, currentInventoryType);
            gameState = GameState.GAME;
            return;
        }

        handleDefaultInput(key);
    }

    private void handleLeadersInput(String key) {
        if (key.matches("[0-9]")) {
            if (key.equals("0"))
                presentation.displayPlayerStats(coordinator.loadLeaders().get(9));
            else
                presentation.displayPlayerStats(coordinator.loadLeaders().get(Integer.parseInt(key) - 1));
            handlePlayerStatsInput();
        } else if (key.equals("q"))
            gameState = GameState.START;
        else handleDefaultInput(key);
    }

    private void handlePlayerStatsInput() {
        String exitKey = presentation.readInputKey();
        while (!exitKey.equals("q")) {
            exitKey = presentation.readInputKey();
        }
    }

    private void handleDefaultInput(String key) {
        coordinator.handleDefaultInput(key);
    }

}
