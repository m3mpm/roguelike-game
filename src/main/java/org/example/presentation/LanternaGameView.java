package org.example.presentation;

import com.googlecode.lanterna.TerminalSize;
import com.googlecode.lanterna.TextColor;
import com.googlecode.lanterna.graphics.TextGraphics;
import com.googlecode.lanterna.input.KeyStroke;
import com.googlecode.lanterna.input.KeyType;
import com.googlecode.lanterna.screen.TerminalScreen;
import com.googlecode.lanterna.terminal.DefaultTerminalFactory;
import com.googlecode.lanterna.terminal.Terminal;
import org.example.domain.model.PlayerStats;
import org.example.domain.model.entity.item.Item;
import org.example.domain.model.entity.item.ItemType;
import org.example.domain.model.entity.item.Potion;
import org.example.domain.model.entity.item.Scroll;
import org.example.orchestration.GameplayCoordinator;

import java.io.IOException;
import java.util.List;

public class LanternaGameView implements GameView, AutoCloseable {

    private final Terminal terminal;
    private final TerminalScreen screen;
    private final TextGraphics tg;

    public LanternaGameView() throws IOException {
        DefaultTerminalFactory factory = new DefaultTerminalFactory();
        // Устанавливаем начальный размер
        factory.setInitialTerminalSize(new TerminalSize(250, 80));
        // Включаем изменение размера окна
        factory.setTerminalEmulatorTitle("Roguelike Game");
        terminal = factory.createTerminal();
        screen = new TerminalScreen(terminal);
        screen.startScreen();
        screen.setCursorPosition(null);
        tg = screen.newTextGraphics();
    }

    // ========== Реализация методов GameView ==========


    @Override
    public void clear() {
        try {
            screen.clear();
            screen.refresh();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public String readInputKey() {
        try {
            KeyStroke key = screen.readInput();
            if (key != null) {
                if (key.getKeyType() == KeyType.Escape) {
                    return "q";
                }
                Character c = key.getCharacter();
                if (c != null) {
                    return String.valueOf(Character.toLowerCase(c));
                }
            }
            return "";
        } catch (IOException e) {
            e.printStackTrace();
            return "";
        }
    }

    @Override
    public void displayWelcomeSplashScreen() {
        try {
            screen.clear();
            TerminalSize termSize = screen.getTerminalSize();
            int centerX = termSize.getColumns() / 2;
            int centerY = termSize.getRows() / 2;

            int boxWidth = 60;
            int boxStartX = centerX - boxWidth / 2;
            int boxStartY = centerY - 6;

            // Рисуем рамку заставки (Фиолетовая / Маджента)
            tg.setForegroundColor(TextColor.ANSI.CYAN_BRIGHT);
            tg.putString(boxStartX, boxStartY,     "⚔" + "═".repeat(boxWidth - 2) + "⚔");
            for (int i = 1; i <= 8; i++) {
                tg.putString(boxStartX, boxStartY + i, "║" + " ".repeat(boxWidth - 2) + "║");
            }
            tg.putString(boxStartX, boxStartY + 9, "⚔" + "═".repeat(boxWidth - 2) + "⚔");

            // Крупное название игры
            tg.setForegroundColor(TextColor.ANSI.MAGENTA_BRIGHT);
            String title1 = "R O G U E L I K E   J A V A   E D I T I O N";
            String title2 = "ЛЕГЕНДА О 21 ЭТАЖЕ";
            tg.putString(centerX - title1.length() / 2, boxStartY + 2, title1);
            tg.putString(centerX - title2.length() / 2, boxStartY + 3, title2);

            // Авторство или описание
            tg.setForegroundColor(TextColor.ANSI.WHITE);
            String version = "v1.0.0";
            tg.putString(centerX - version.length() / 2, boxStartY + 6, version);

            // Подсказка
            tg.setForegroundColor(TextColor.ANSI.YELLOW_BRIGHT);
            String hint = "Нажмите ENTER, чтобы войти в Главное Меню";
            tg.putString(centerX - hint.length() / 2, boxStartY + 8, hint);

            screen.refresh();

            // Ждем строго Enter
            while (true) {
                KeyStroke key = screen.readInput();
                if (key != null && key.getKeyType() == com.googlecode.lanterna.input.KeyType.Enter) {
                    break;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void displayStartMenu() {
        try {
            screen.clear();

            // Получаем текущий размер окна (динамически)
            TerminalSize termSize = screen.getTerminalSize();
            int termWidth = termSize.getColumns();
            int termHeight = termSize.getRows();

            int centerX = termWidth / 2;
            int centerY = termHeight / 2;

            // Увеличили ширину до 56 и высоту до 16 строк, чтобы всё влезло
            int boxWidth = 56;
            int boxStartX = centerX - boxWidth / 2;
            int boxStartY = centerY - 8;
            int boxHeight = 15; // Высота контента внутри рамки

            // Отрисовка рамки
            tg.setForegroundColor(TextColor.ANSI.CYAN_BRIGHT);
            String topLine = "╔" + "═".repeat(boxWidth - 2) + "╗";
            String middleLine = "║" + " ".repeat(boxWidth - 2) + "║";
            String bottomLine = "╚" + "═".repeat(boxWidth - 2) + "╝";

            tg.putString(boxStartX, boxStartY, topLine);
            for (int i = 1; i <= boxHeight; i++) {
                tg.putString(boxStartX, boxStartY + i, middleLine);
            }
            tg.putString(boxStartX, boxStartY + boxHeight + 1, bottomLine);

            // Заголовок
            String title = "ДОБРО ПОЖАЛОВАТЬ В ИГРУ ROGUELIKE!";
            tg.setForegroundColor(TextColor.ANSI.MAGENTA_BRIGHT);
            tg.putString(centerX - title.length() / 2, boxStartY + 2, title);

            // Подзаголовок (декоративная линия)
            tg.setForegroundColor(TextColor.ANSI.WHITE);
            String subLine = "═".repeat(Math.min(title.length() + 6, boxWidth - 4));
            tg.putString(centerX - subLine.length() / 2, boxStartY + 3, subLine);

            // Пункты меню
            String[] menuItems = {
                    "1. Новая игра (С туманом войны)",
                    "2. Новая игра (Без тумана войны)",
                    "3. Загрузить сохранение",
                    "4. Таблица рекордов",
                    "5. Выход из игры"
            };

            tg.setForegroundColor(TextColor.ANSI.WHITE);
            // Сдвинули меню чуть выше (на 5-ю строку), чтобы освободить место снизу
            int menuStartY = boxStartY + 5;
            for (int i = 0; i < menuItems.length; i++) {
                String item = menuItems[i];

                // Сдвигаем влево на 16 символов от центра, чтобы длинные строки не резались рамкой
                tg.putString(centerX - 16, menuStartY + i * 2, item);
            }

            // Сдвинули подсказку на 15-ю строку и обновили текст (1-5)
            tg.setForegroundColor(TextColor.ANSI.YELLOW_BRIGHT);
            String hint = "Выберите пункт меню (1-5)";
            tg.putString(centerX - hint.length() / 2, boxStartY + 15, hint);

            screen.refresh();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    @Override
    public String displayPlayerNameInput() {
        try {
            screen.clear();
            TerminalSize termSize = screen.getTerminalSize();
            int centerX = termSize.getColumns() / 2;
            int centerY = termSize.getRows() / 2;

            int boxWidth = 46;
            int boxStartX = centerX - boxWidth / 2;
            int boxStartY = centerY - 4;

            StringBuilder nameBuilder = new StringBuilder();
            boolean inputStringDone = false;

            while (!inputStringDone) {
                screen.clear();

                // Рисуем рамку окна ввода
                tg.setForegroundColor(TextColor.ANSI.CYAN_BRIGHT);
                tg.putString(boxStartX, boxStartY,     "╔" + "═".repeat(boxWidth - 2) + "╗");
                tg.putString(boxStartX, boxStartY + 1, "║" + " ".repeat(boxWidth - 2) + "║");
                tg.putString(boxStartX, boxStartY + 2, "║" + " ".repeat(boxWidth - 2) + "║");
                tg.putString(boxStartX, boxStartY + 3, "║" + " ".repeat(boxWidth - 2) + "║");
                tg.putString(boxStartX, boxStartY + 4, "╚" + "═".repeat(boxWidth - 2) + "╝");

                // Выводим текст приглашения
                tg.setForegroundColor(TextColor.ANSI.MAGENTA_BRIGHT);
                String title = "ВВЕДИТЕ ИМЯ ВАШЕГО ГЕРОЯ:";
                tg.putString(centerX - title.length() / 2, boxStartY + 1, title);

                // Выводим то, что пользователь уже успел ввести
                String currentName = nameBuilder.toString();
                tg.setForegroundColor(TextColor.ANSI.WHITE);
                // Если имя пустое, выводим мерцающий маркер, иначе само имя
                String displayName = currentName.isEmpty() ? "_" : currentName + "_";
                tg.putString(centerX - 10, boxStartY + 2, String.format("%-20s", displayName));

                tg.setForegroundColor(TextColor.ANSI.YELLOW_BRIGHT);
                String hint = "Нажмите ENTER для подтверждения";
                tg.putString(centerX - hint.length() / 2, boxStartY + 3, hint);

                screen.refresh();

                // Читаем нажатие клавиши
                KeyStroke key = screen.readInput();
                if (key != null) {
                    if (key.getKeyType() == KeyType.Enter) {
                        // Если ничего не ввели, даем дефолтное имя, чтобы не ломать игру
                        if (nameBuilder.toString().trim().isEmpty()) {
                            nameBuilder.append("Player");
                        }
                        inputStringDone = true;
                    } else if (key.getKeyType() == KeyType.Backspace) {
                        if (nameBuilder.length() > 0) {
                            nameBuilder.deleteCharAt(nameBuilder.length() - 1);
                        }
                    } else if (key.getKeyType() == KeyType.Character) {
                        // Ограничим длину имени в 14 символов, чтобы красиво влезало в таблицы
                        if (nameBuilder.length() < 14) {
                            nameBuilder.append(key.getCharacter());
                        }
                    }
                }
            }

            return nameBuilder.toString().trim();
        } catch (IOException e) {
            e.printStackTrace();
            return "Player";
        }
    }

    @Override
    public void displayPauseMenu() {
        try {
            screen.clear();

            TerminalSize termSize = screen.getTerminalSize();
            int centerX = termSize.getColumns() / 2;
            int centerY = termSize.getRows() / 2;

            tg.setForegroundColor(TextColor.ANSI.CYAN_BRIGHT);
            String title = "╔══════════════════════════════╗";
            tg.putString(centerX - title.length() / 2, centerY - 5, title);
            tg.putString(centerX - title.length() / 2, centerY - 4, "║            ПАУЗА             ║");
            tg.putString(centerX - title.length() / 2, centerY - 3, "╚══════════════════════════════╝");

            tg.setForegroundColor(TextColor.ANSI.WHITE);
            tg.putString(centerX - 10, centerY, "1. Продолжить игру");
            tg.putString(centerX - 10, centerY + 2, "2. Сохранить игру");
            tg.putString(centerX - 10, centerY + 4, "3. Загрузить игру");
            tg.putString(centerX - 10, centerY + 6, "4. Статистика");
            tg.putString(centerX - 10, centerY + 8, "5. Выход в главное меню");

            tg.setForegroundColor(TextColor.ANSI.YELLOW_BRIGHT);
            String hint = "Нажмите 1-5 для выбора пункта меню или Q для возврата";
            tg.putString(centerX - hint.length() / 2, centerY + 11, hint);

            screen.refresh();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void displayInventory(GameplayCoordinator coordinator, ItemType type) {
        try {
            screen.clear();
            TerminalSize termSize = screen.getTerminalSize();
            int centerX = termSize.getColumns() / 2;
            int centerY = termSize.getRows() / 2;

            // Рисуем красивую рамку подзаголовка
            tg.setForegroundColor(TextColor.ANSI.CYAN_BRIGHT);
            String titleBox = "╔══════════════════════════════════════╗";
            tg.putString(centerX - titleBox.length() / 2, centerY - 8, titleBox);
            tg.putString(centerX - titleBox.length() / 2, centerY - 7, "║            РЮКЗАК: " + String.format("%-17s", type) + "\t║");
            tg.putString(centerX - titleBox.length() / 2, centerY - 6, "╚══════════════════════════════════════╝");

            tg.setForegroundColor(TextColor.ANSI.WHITE);

            // Фильтруем предметы в рюкзаке игрока по выбранному типу
            List<Item> itemsInBag = coordinator.getItemsByType(type);

            int yOffset = centerY - 3;
            if (itemsInBag.isEmpty()) {
                tg.putString(centerX - 14, yOffset, "У вас нет предметов этого типа.");
            } else {
                // Выводим пронумерованный список от 1 до 9 (ТЗ)
                for (int i = 0; i < Math.min(itemsInBag.size(), 9); i++) {
                    Item item = itemsInBag.get(i);
                    String itemLine;

                    // Проверяем, какой тип предмета отбражаем
                    if (item instanceof Potion) {
                        // Приводим к классу Potion, чтобы достать тип характеристики
                        Potion potion = (Potion) item;
                        itemLine = String.format("%d. %s [%s] (Эффект: +%d)",
                                i + 1,
                                item.getType().getName(),
                                potion.getStatType().getName(), // Для вывода STRENGTH, AGILITY или MAX_HP
                                item.getValue()
                        );
                    } else if (item instanceof Scroll) {
                        // Приводим к классу Scroll, чтобы достать тип характеристики
                        Scroll scroll = (Scroll) item;
                        itemLine = String.format("%d. %s [%s] (Эффект: +%d)",
                                i + 1,
                                item.getType().getName(),
                                scroll.getStatType().getName(), // Для вывода STRENGTH, AGILITY или MAX_HP
                                item.getValue()
                        );
                    } else {
                        // Для еды и оружия оставляем стандартный вывод, так как у них нет statType
                        itemLine = String.format("%d. %s (Эффект: +%d)",
                                i + 1,
                                item.getType().getName(),
                                item.getValue()
                        );
                    }

                    tg.putString(centerX - 15, yOffset + i, itemLine);
                }
            }

            tg.setForegroundColor(TextColor.ANSI.YELLOW_BRIGHT);
            String hint;
            if (type == ItemType.WEAPON) {
                hint = "Нажмите 1-9 для выбора оружия, 0 для снятия оружия, Q для возврата";
            } else {
                hint = "Нажмите 1-9 для использования или Q для возврата";
            }
            tg.putString(centerX - hint.length() / 2, centerY + 8, hint);

            screen.refresh();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void displayLeaderBoard(List<PlayerStats> leaders) {
        try {
            screen.clear();

            TerminalSize termSize = screen.getTerminalSize();
            int centerX = termSize.getColumns() / 2;
            int centerY = termSize.getRows() / 2;

            tg.setForegroundColor(TextColor.ANSI.CYAN_BRIGHT);
            String title = "╔═══════════════════════════════════════════════════════════╗";
            tg.putString(centerX - title.length() / 2, centerY - 8, title);
            tg.putString(centerX - title.length() / 2, centerY - 7, "║                   ТАБЛИЦА РЕКОРДОВ                        ║");
            tg.putString(centerX - title.length() / 2, centerY - 6, "╚═══════════════════════════════════════════════════════════╝");

            tg.setForegroundColor(TextColor.ANSI.WHITE);
            int y = centerY - 3;

            if (leaders.isEmpty()) {
                tg.putString(centerX - 15, y, "Нет записей в таблице рекордов");
            } else {
                // Заголовки столбцов
                tg.setForegroundColor(TextColor.ANSI.MAGENTA_BRIGHT);
                String header = "#  Имя               Золото   Этаж  ";
                tg.putString(centerX - header.length() / 2, y, header);

                tg.setForegroundColor(TextColor.ANSI.WHITE);
                for (int i = 0; i < Math.min(leaders.size(), 15); i++) {
                    PlayerStats leader = leaders.get(i);
                    String name = leader.getName() != null ? leader.getName() : "Неизвестный";
                    String line = String.format("%-2d %-18s %-6d %-4d",
                            i + 1,
                            name.length() > 18 ? name.substring(0, 18) : name,
                            leader.getTreasuresCollected(),
                            leader.getDepthReached());
                    tg.putString(centerX - 18, y + i * 2 + 2, line);
                }
            }

            tg.setForegroundColor(TextColor.ANSI.YELLOW_BRIGHT);
            String hint = "Нажмите Q для выхода, 1-0 для просмотра подробной статистики";
            tg.putString(centerX - hint.length() / 2, centerY + Math.min(leaders.size(), 15) * 2, hint);

            screen.refresh();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void displayPlayerStats(PlayerStats stats) {
        try {
            screen.clear();

            TerminalSize termSize = screen.getTerminalSize();
            int centerX = termSize.getColumns() / 2;
            int centerY = termSize.getRows() / 2;
            tg.setForegroundColor(TextColor.ANSI.CYAN_BRIGHT);
            String title = "╔═══════════════════════════════════════════════════════════╗";
            tg.putString(centerX - title.length() / 2, centerY - 8, title);
            tg.putString(centerX - title.length() / 2, centerY - 7, String.format("║                 СТАТИСТИКА ИГРОКА %-20s    ║", stats.getName()));
            tg.putString(centerX - title.length() / 2, centerY - 6, "╚═══════════════════════════════════════════════════════════╝");

            tg.setForegroundColor(TextColor.ANSI.WHITE);
            tg.putString(centerX - title.length() / 3, centerY - 2, String.format("Собрано золота --------------------- %d", stats.getTreasuresCollected()));
            tg.putString(centerX - title.length() / 3, centerY - 1, String.format("Достигнут уровень подземелья ------- %d", stats.getDepthReached()));
            tg.putString(centerX - title.length() / 3, centerY, String.format("Убито монстров --------------------- %d", stats.getEnemiesDefeated()));
            tg.putString(centerX - title.length() / 3, centerY + 1, String.format("Съедено еды ------------------------ %d", stats.getFoodEaten()));
            tg.putString(centerX - title.length() / 3, centerY + 2, String.format("Выпито зелий ----------------------- %d", stats.getPotionsDrunk()));
            tg.putString(centerX - title.length() / 3, centerY + 3, String.format("Свитков прочитано ------------------ %d", stats.getScrollsRead()));
            tg.putString(centerX - title.length() / 3, centerY + 4, String.format("Ударов нанесено -------------------- %d", stats.getHitsDealt()));
            tg.putString(centerX - title.length() / 3, centerY + 5, String.format("Ударов пропущенно ------------------ %d", stats.getHitsMissed()));
            tg.putString(centerX - title.length() / 3, centerY + 6, String.format("Клеток пройдено -------------------- %d", stats.getCellsWalked()));

            tg.setForegroundColor(TextColor.ANSI.YELLOW_BRIGHT);
            String hint = "Нажмите Q для выхода";
            tg.putString(centerX - hint.length() / 2, centerY + 10, hint);
            screen.refresh();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void renderGame(GameplayCoordinator coordinator) {
        try {

            // Принудительно обновляем размер терминала
            terminal.getTerminalSize();

            // 1. Очищаем экран перед каждым новым кадром
            screen.clear();

            // Извлекаем актуальную сетку уровня(пол + стены), предметов и врагов
            char[][] grid = coordinator.getGridWithItemAndEnemies();

            // Размеры уровня (90 на 40)
            int viewWidth = 90;
            int viewHeight = 40;

            // Центрируем камеру вокруг игрока
            int playerX = coordinator.getPlayerPosition().getX();
            int playerY = coordinator.getPlayerPosition().getY();

            int offsetX = playerX - viewWidth / 2;
            int offsetY = playerY - viewHeight / 2;

            final int screenOffsetX = 3;
            final int screenOffsetY = 2;

            // Жестко зажимаем камеру в рамки массива уровня, чтобы избежать вылетов
            offsetX = Math.max(0, Math.min(offsetX, grid[0].length - viewWidth));
            offsetY = Math.max(0, Math.min(offsetY, grid.length - viewHeight));


            // --- 2. ЦИКЛ ОТРИСОВКИ КАРТЫ ---
            // Вытаскиваем матрицу текущей прямой видимости из домена
            boolean[][] visibleNow = coordinator.getVisibleNowMatrix();

            tg.setForegroundColor(new TextColor.RGB(100, 20, 100));
            tg.putString(screenOffsetX - 1, screenOffsetY - 1, "╔" + "═".repeat(viewWidth) + "╗");

            for (int i = 0; i < viewHeight; i++) {
                tg.putString(screenOffsetX - 1, screenOffsetY + i, "║");
                tg.putString(screenOffsetX + viewWidth, screenOffsetY + i, "║");
            }

            tg.putString(screenOffsetX - 1, screenOffsetY + viewHeight, "╚" + "═".repeat(viewWidth) + "╝");

            for (int y = 0; y < viewHeight; y++) {
                for (int x = 0; x < viewWidth; x++) {
                    int mapX = offsetX + x;
                    int mapY = offsetY + y;

                    // Вытаскиваем символ из массива уровня для текущей координаты
                    // Клетки, которые скрыты туманом войны (их массив заполнил символом ' ')
                    char symbol = grid[mapY][mapX];
                    if (symbol == ' ') {
                        tg.setCharacter(x + screenOffsetX, y + screenOffsetY, ' ');
                        continue; // Идем к следующей клетке
                    }

                    // Если текущие координаты карты совпадают с позицией игрока
                    if (mapX == playerX && mapY == playerY) {
                        tg.setForegroundColor(TextColor.ANSI.YELLOW_BRIGHT); // Выбираем яркий цвет для героя
                        tg.setCharacter(x + screenOffsetX, y + screenOffsetY, '@'); // Рисуем символ игрока
                        continue; // Пропускаем отрисовку пола/стены под ним на этом кадре
                    }

                    // ТУМАНА ВОЙНЫ: Определяем цвет тайла
                    TextColor color;
                    if (!coordinator.isFogOfWarEnabled() || visibleNow[mapY][mapX]) {
                        // Если клетка находится в зоне прямого обзора — красим в стандартный яркий цвет
                        color = getColorForSymbol(symbol);
                    } else if (grid[mapY][mapX] == '*') {
                        color = new TextColor.RGB(80, 80, 40);
                    }
                    else {
                        color = new TextColor.RGB(40, 40, 40);
                    }

                    // Выводим символ на экран с нужным цветом
                    tg.setForegroundColor(color);
                    tg.setCharacter(x + screenOffsetX, y + screenOffsetY, symbol);
                }
            }


            // --- 3. ДИНАМИЧЕСКАЯ ОТРИСОВКА БОКОВОЙ ПАНЕЛИ (СПРАВА ОТ КАРТЫ) ---
            // [ФИКС]:sidebarX вычисляется автоматически. Карта занимает от 0 до 89. Панель начнется с 92.
            int sidebarX = viewWidth + screenOffsetX + 2;
            int sidebarY = 1;

            tg.setForegroundColor(TextColor.ANSI.CYAN_BRIGHT);
            tg.putString(sidebarX, sidebarY++, "╔═════════════════════════════╗");
            tg.putString(sidebarX, sidebarY++, "║      СТАТУС ПЕРСОНАЖА       ║");
            tg.putString(sidebarX, sidebarY++, "╚═════════════════════════════╝");
            sidebarY++;

            // Запрашиваем готовые строки у InfoService через координатор
            String status = coordinator.getPlayerHUDStatus();
            String weapon = coordinator.getPlayerWeaponInfo();
            String treasures = coordinator.getPlayerTreasuresInfo();

            // Разбиваем строку характеристик Игрока на аккуратные строчки
            String[] statusParts = status.split("\\|");
            tg.setForegroundColor(TextColor.ANSI.WHITE);
            for (String part : statusParts) {
                tg.putString(sidebarX + 2, sidebarY++, part.trim());
            }
            sidebarY++;

            tg.setForegroundColor(TextColor.ANSI.WHITE);
            tg.putString(sidebarX + 2, sidebarY++, weapon);
            sidebarY++;

            tg.setForegroundColor(TextColor.ANSI.YELLOW_BRIGHT);
            tg.putString(sidebarX + 2, sidebarY++, treasures);
            sidebarY += 2;


            // Вывод активных баффов эликсиров
            List<String> activeEffects = coordinator.getPlayerActiveEffectsInfo();
            if (!activeEffects.isEmpty()) {
                tg.setForegroundColor(TextColor.ANSI.WHITE);
                tg.putString(sidebarX + 2, sidebarY++, "Активные эликсиры:");
                for (String effectStr : activeEffects) {
                    tg.putString(sidebarX + 4, sidebarY++, effectStr);
                }
            }


            // --- 4. ДИНАМИЧЕСКАЯ ОТРИСОВКА ЛОГА СОБЫТИЙ (СНИЗУ ПОД ИНФОРМАЦИОННОЙ ПАНЕЛЮ) ---
            sidebarY += 2;

            tg.setForegroundColor(TextColor.ANSI.YELLOW_BRIGHT);
            tg.putString(sidebarX + 2, sidebarY++, "═════════ ЖУРНАЛ СОБЫТИЙ ═════════ ");
            sidebarY++;

            List<String> latestEvents = coordinator.getLatestGameEvents();
            if (latestEvents.isEmpty()) {
                tg.setForegroundColor(TextColor.ANSI.WHITE);
                tg.putString(sidebarX + 4, sidebarY, "В подземелье пока всё спокойно...");
            } else {
                for (int i = 0; i < latestEvents.size(); i++) {
                    String logLine = latestEvents.get(i);
                    if (logLine.equals(latestEvents.getLast())) {
                        tg.setForegroundColor(TextColor.ANSI.YELLOW_BRIGHT); // Свежий лог ярче
                    } else {
                        tg.setForegroundColor(TextColor.ANSI.WHITE);
                    }
                    tg.putString(sidebarX + 4, sidebarY + i, "> " + logLine);
                }
            }

//            tg.setForegroundColor(TextColor.ANSI.MAGENTA_BRIGHT);
//            tg.putString(screenOffsetX * 2, screenOffsetY * 2 + viewHeight, "УПРАВЛЕНИЕ: ");
//            tg.setForegroundColor(TextColor.ANSI.YELLOW_BRIGHT);
//            String[] hint = {"wasd - передвижение", "пробел - бездейсвие", "h - выбор оружия", "j - выбор еды", "k - выбор зелья", "e - выбор свитка", "p - пауза"};
//            int writtenSpace = screenOffsetX * 2;
//            for (String s : hint) {
//                tg.putString(writtenSpace, screenOffsetY * 2 + viewHeight + 2, s);
//                writtenSpace += s.length() + 3;
//            }
//            screen.refresh();

            // =========================================================================
            // 5. КРАСИВАЯ СТРУКТУРИРОВАННАЯ КНОПОЧНАЯ ПАНЕЛЬ УПРАВЛЕНИЯ
            // =========================================================================
            int controlsStartY = screenOffsetY + viewHeight + 2;
            tg.setForegroundColor(TextColor.ANSI.MAGENTA_BRIGHT);
            tg.putString(screenOffsetX, controlsStartY, "ДОСТУПНЫЕ КОМАНДЫ ГЕРОЯ: ");

            // Оформляем кнопки в виде красивых ярких квадратных блоков [клавиша]
            String[][] controls = {
                    {"[W,A,S,D]", "Шаг / Атака"},
                    {"[ПРОБЕЛ]", "Пропустить ход"},
                    {"[H]", "Оружие"},
                    {"[J]", "Еда"},
                    {"[K]", "Зелья"},
                    {"[E]", "Свитки"},
                    {"[P]", "Пауза игры"}
            };

            int currentX = screenOffsetX;
            int rowOffsetY = controlsStartY + 2;

            for (String[] control : controls) {
                // Если строка кнопок начинает вылезать за ширину карты, переносим на новую строку
                if (currentX + control[0].length() + control[1].length() + 5 > viewWidth) {
                    currentX = screenOffsetX;
                    rowOffsetY += 2;
                }

                // Красим саму «клавишу» в ярко-желтый цвет
                tg.setForegroundColor(TextColor.ANSI.YELLOW_BRIGHT);
                tg.putString(currentX, rowOffsetY, control[0]);
                currentX += control[0].length() + 1;

                // Красим подпись к клавише в белый цвет
                tg.setForegroundColor(TextColor.ANSI.WHITE);
                tg.putString(currentX, rowOffsetY, control[1]);
                currentX += control[1].length() + 4; // Делаем отступ между блоками кнопок
            }

            // =========================================================================
            // 6. ПОСТОЯННАЯ ЛЕГЕНДА ПРЕДМЕТОВ И ОБЪЕКТОВ НА КАРТЕ
            // =========================================================================
            int itemsStartY = rowOffsetY + 3; // Делаем красивый отступ вниз от кнопок управления
            tg.setForegroundColor(TextColor.ANSI.CYAN_BRIGHT);
            tg.putString(screenOffsetX, itemsStartY, "ОБОЗНАЧЕНИЯ ПРЕДМЕТОВ НА КАРТЕ: ");

            String[][] itemLegend = {
                    {"[ $ ]", "Сокровище (Золото)"},
                    {"[ ) ]", "Оружие"},
                    {"[ ! ]", "Зелье"},
                    {"[ ? ]", "Свиток"},
                    {"[ % ]", "Походная еда"},
                    {"[ * ]", "Лестница на следующий этаж"}
            };

            currentX = screenOffsetX;
            int itemRowOffsetY = itemsStartY + 2;

            for (String[] itemInfo : itemLegend) {
                // Если блоки начинают вылезать за ширину игрового поля, переносим на новую строку
                if (currentX + itemInfo[0].length() + itemInfo[1].length() + 5 > viewWidth) {
                    currentX = screenOffsetX;
                    itemRowOffsetY += 2;
                }

                // Подсвечиваем символ предмета его законным цветом для лучшей узнаваемости!
                char rawSymbol = itemInfo[0].charAt(2); // Вытаскиваем чистый символ из строки "[ X ]"
                tg.setForegroundColor(getColorForSymbol(rawSymbol));
                tg.putString(currentX, itemRowOffsetY, itemInfo[0]);
                currentX += itemInfo[0].length() + 1;

                // Название и описание пишем обычным белым цветом
                tg.setForegroundColor(TextColor.ANSI.WHITE);
                tg.putString(currentX, itemRowOffsetY, itemInfo[1]);
                currentX += itemInfo[1].length() + 5; // Отступ между элементами легенды
            }

            // =========================================================================
            // 7. ПОСТОЯННАЯ ЛЕГЕНДА МОНСТРОВ (БЕСТИАРИЙ)
            // =========================================================================
            int monstersStartY = itemRowOffsetY + 3; // Отступаем вниз от предметов
            tg.setForegroundColor(TextColor.ANSI.RED_BRIGHT);
            tg.putString(screenOffsetX, monstersStartY, "ВРАГИ ПОДЗЕМЕЛЬЯ (БЕСТИАРИЙ): ");

            String[][] monsterLegend = {
                    {"[ z ]", "Зомби"},
                    {"[ v ]", "Вампир (Крадет Макс. HP)"},
                    {"[ g ]", "Привидение (Высокая ловкость)"},
                    {"[ O ]", "Огр (Гигантский урон)"},
                    {"[ s ]", "Змей-маг (Усыпляет)"}
            };

            currentX = screenOffsetX;
            int monsterRowOffsetY = monstersStartY + 2;

            for (String[] monsterInfo : monsterLegend) {
                // Контроль переноса строки под ширину экрана
                if (currentX + monsterInfo[0].length() + monsterInfo[1].length() + 5 > viewWidth) {
                    currentX = screenOffsetX;
                    monsterRowOffsetY += 2;
                }

                // Подсвечиваем символ монстра его персональным цветом!
                char rawMonsterSymbol = monsterInfo[0].charAt(2);
                tg.setForegroundColor(getColorForSymbol(rawMonsterSymbol));
                tg.putString(currentX, monsterRowOffsetY, monsterInfo[0]);
                currentX += monsterInfo[0].length() + 1;

                // Выводим имя и описание монстра
                tg.setForegroundColor(TextColor.ANSI.WHITE);
                tg.putString(currentX, monsterRowOffsetY, monsterInfo[1]);
                currentX += monsterInfo[1].length() + 5;
            }


            screen.refresh();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private TextColor getColorForSymbol(char symbol) {
        return switch (symbol) {
            case 'z' -> TextColor.ANSI.GREEN;                           // Зомби
            case 'v' -> TextColor.ANSI.RED;                             // Вампир
            case 'g' -> TextColor.ANSI.WHITE_BRIGHT;                    // Привидение
            case 'O' -> TextColor.ANSI.YELLOW;                           // Огр
            case 's' -> TextColor.ANSI.CYAN;                            // Змей-маг
            case '#' -> new TextColor.RGB(40,  100,  40);       // Стена
            case '.' -> new TextColor.RGB(60,  60,  60);        // Пол
            case '+' -> TextColor.ANSI.YELLOW;                          // Дверь
            case '!' -> TextColor.ANSI.RED;                             // Зелье
            case '?' -> TextColor.ANSI.BLUE_BRIGHT;                     // Свиток
            case '%' -> TextColor.ANSI.MAGENTA;                         // Еда
            case ')' -> TextColor.ANSI.CYAN;                            // Оружие
            case '$' -> TextColor.ANSI.YELLOW;                          // Сокровище
            case '*' -> TextColor.ANSI.YELLOW_BRIGHT;                   // Выход
            default -> TextColor.ANSI.DEFAULT;
        };
    }

    @Override
    public void close() throws Exception {
        if (screen != null) {
            screen.stopScreen();
        }
    }

    @Override
    public void displayGameOverScreen(int depthReached, int goldCollected) {
        try {
            screen.clear();
            TerminalSize termSize = screen.getTerminalSize();
            int centerX = termSize.getColumns() / 2;
            int centerY = termSize.getRows() / 2;

            int boxWidth = 50;
            int boxStartX = centerX - boxWidth / 2;
            int boxStartY = centerY - 5;

            // Рисуем рамку экрана смерти (Красная)
            tg.setForegroundColor(TextColor.ANSI.RED);
            tg.putString(boxStartX, boxStartY,     "☠ " + "═".repeat(boxWidth - 4) + " ☠");
            for (int i = 1; i <= 6; i++) {
                tg.putString(boxStartX, boxStartY + i, "║" + " ".repeat(boxWidth - 2) + "║");
            }
            tg.putString(boxStartX, boxStartY + 7, "☠ " + "═".repeat(boxWidth - 4) + " ☠");

            // Текст поражения
            String title = "ВЫ ПОГИБЛИ В ГЛУБИНАХ ПОДЗЕМЕЛЬЯ";
            tg.putString(centerX - title.length() / 2, boxStartY + 2, title);

            // Статистика
            tg.setForegroundColor(TextColor.ANSI.WHITE);
            String depthText = "Достигнутый этаж: " + depthReached;
            String goldText = "Собрано золота: " + goldCollected;
            tg.putString(centerX - depthText.length() / 2, boxStartY + 4, depthText);
            tg.putString(centerX - goldText.length() / 2, boxStartY + 5, goldText);

            // Подсказка
            tg.setForegroundColor(TextColor.ANSI.RED_BRIGHT);
            String hint = "Нажмите ENTER для возврата в меню";
            tg.putString(centerX - hint.length() / 2, boxStartY + 7, hint);

            screen.refresh();

            // Цикл ожидания конкретно клавиши ENTER
            while (true) {
                KeyStroke key = screen.readInput();
                if (key != null && key.getKeyType() == com.googlecode.lanterna.input.KeyType.Enter) {
                    break; // Выходим из цикла только если нажат Enter
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void displayVictoryScreen(int goldCollected) {
        try {
            screen.clear();
            TerminalSize termSize = screen.getTerminalSize();
            int centerX = termSize.getColumns() / 2;
            int centerY = termSize.getRows() / 2;

            int boxWidth = 52;
            int boxStartX = centerX - boxWidth / 2;
            int boxStartY = centerY - 5;

            // Рисуем рамку экрана победы
            tg.setForegroundColor(TextColor.ANSI.YELLOW_BRIGHT);
            tg.putString(boxStartX, boxStartY,     "✨" + "═".repeat(boxWidth - 2) + "✨");
            for (int i = 1; i <= 6; i++) {
                tg.putString(boxStartX, boxStartY + i, "║" + " ".repeat(boxWidth - 2) + "║");
            }
            tg.putString(boxStartX, boxStartY + 7, "✨" + "═".repeat(boxWidth - 2) + "✨");

            // Текст триумфа
            tg.setForegroundColor(TextColor.ANSI.MAGENTA_BRIGHT);
            String title = "★ ПОЗДРАВЛЯЕМ С ВЕЛИКОЙ ПОБЕДОЙ! ★";
            tg.putString(centerX - title.length() / 2, boxStartY + 2, title);

            tg.setForegroundColor(TextColor.ANSI.CYAN_BRIGHT);
            String desc = "Вы успешно прошли все 21 уровень подземелья!";
            String goldText = "Итоговое богатство: " + goldCollected + " золотых";
            tg.putString(centerX - desc.length() / 2, boxStartY + 4, desc);
            tg.putString(centerX - goldText.length() / 2, boxStartY + 5, goldText);

            // Подсказка
            tg.setForegroundColor(TextColor.ANSI.YELLOW_BRIGHT);
            String hint = " Нажмите ENTER для возврата в меню ";
            tg.putString(centerX - hint.length() / 2, boxStartY + 7, hint);

            screen.refresh();

            // Цикл ожидания конкретно клавиши ENTER
            while (true) {
                KeyStroke key = screen.readInput();
                if (key != null && key.getKeyType() == com.googlecode.lanterna.input.KeyType.Enter) {
                    break; // Выходим из цикла только если нажат Enter
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void displayLevelTransitionScreen(int nextLevelNumber) {
        try {
            screen.clear();
            TerminalSize termSize = screen.getTerminalSize();
            int centerX = termSize.getColumns() / 2;
            int centerY = termSize.getRows() / 2;

            int boxWidth = 46;
            int boxStartX = centerX - boxWidth / 2;
            int boxStartY = centerY - 4;

            tg.setForegroundColor(TextColor.ANSI.CYAN_BRIGHT);
            tg.putString(boxStartX, boxStartY,     "╔" + "═".repeat(boxWidth - 2) + "╗");
            for (int i = 1; i <= 6; i++) {
                tg.putString(boxStartX, boxStartY + i, "║" + " ".repeat(boxWidth - 2) + "║");
            }
            tg.putString(boxStartX, boxStartY + 6, "╚" + "═".repeat(boxWidth - 2) + "╝");

            // Текст перехода
            tg.setForegroundColor(TextColor.ANSI.WHITE);
            String title = "ВЫ НАШЛИ СПУСК ВНИЗ...";
            tg.putString(centerX - title.length() / 2, boxStartY + 1, title);

            // Информационное сообщение
            tg.setForegroundColor(TextColor.ANSI.MAGENTA_BRIGHT);
            String levelText = "Подготовка к спуску на " + nextLevelNumber + "-й этаж";
            tg.putString(centerX - levelText.length() / 2, boxStartY + 3, levelText);

            // Подсказка для продолжения
            tg.setForegroundColor(TextColor.ANSI.YELLOW_BRIGHT);
            String hint = "Нажмите ENTER, чтобы сделать шаг в темноту";
            tg.putString(centerX - hint.length() / 2, boxStartY + 5, hint);

            screen.refresh();

            // Блокирующий цикл ожидания клавиши ENTER
            while (true) {
                KeyStroke key = screen.readInput();
                if (key != null && key.getKeyType() == com.googlecode.lanterna.input.KeyType.Enter) {
                    break;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void displayExitGoodbyeScreen() {
        try {
            screen.clear();
            TerminalSize termSize = screen.getTerminalSize();
            int centerX = termSize.getColumns() / 2;
            int centerY = termSize.getRows() / 2;

            int boxWidth = 56;
            int boxStartX = centerX - boxWidth / 2;
            int boxStartY = centerY - 5;

            tg.setForegroundColor(TextColor.ANSI.CYAN_BRIGHT);
            tg.putString(boxStartX, boxStartY,     "╔" + "═".repeat(boxWidth - 2) + "╗");
            for (int i = 1; i <= 8; i++) {
                tg.putString(boxStartX, boxStartY + i, "║" + " ".repeat(boxWidth - 2) + "║");
            }
            tg.putString(boxStartX, boxStartY + 9, "╚" + "═".repeat(boxWidth - 2) + "╝");

            // Прощальный текст
            tg.setForegroundColor(TextColor.ANSI.MAGENTA_BRIGHT);
            String line1 = "СПАСИБО ЗА ТВОЁ ПУТЕШЕСТВИЕ,ГЕРОЙ!";
            String line2 = "Тьма подземелья временно отступила...";
            tg.putString(centerX - line1.length() / 2, boxStartY + 2, line1);
            tg.putString(centerX - line2.length() / 2, boxStartY + 3, line2);

            // Слова надежды на возвращение
            tg.setForegroundColor(TextColor.ANSI.WHITE);
            String hope1 = "Возвращайся скорее, подземелье не забудет тебя!";
            tg.putString(centerX - hope1.length() / 2, boxStartY + 5, hope1);

            // Инструкция для закрытия
            tg.setForegroundColor(TextColor.ANSI.YELLOW_BRIGHT);
            String hint = "Нажмите ENTER для выхода из приложения";
            tg.putString(centerX - hint.length() / 2, boxStartY + 7, hint);

            screen.refresh();

            // Блокирующий цикл ожидания клавиши ENTER
            while (true) {
                KeyStroke key = screen.readInput();
                if (key != null && key.getKeyType() == com.googlecode.lanterna.input.KeyType.Enter) {
                    break;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void displayErrorMessage(String message) {
        try {
            screen.clear();
            TerminalSize termSize = screen.getTerminalSize();
            int centerX = termSize.getColumns() / 2;
            int centerY = termSize.getRows() / 2;

            int boxWidth = Math.max(message.length() + 6, 40);
            int boxStartX = centerX - boxWidth / 2;
            int boxStartY = centerY - 3;

            // Рисуем рамку ошибки (Ярко-красная)
            tg.setForegroundColor(TextColor.ANSI.RED_BRIGHT);
            tg.putString(boxStartX, boxStartY,     "╔" + "═".repeat(boxWidth - 2) + "╗");
            tg.putString(boxStartX, boxStartY + 1, "║" + " ".repeat(boxWidth - 2) + "║");
            tg.putString(boxStartX, boxStartY + 2, "║" + " ".repeat(boxWidth - 2) + "║");
            tg.putString(boxStartX, boxStartY + 3, "╚" + "═".repeat(boxWidth - 2) + "╝");

            // Выводим текст ошибки
            tg.setForegroundColor(TextColor.ANSI.WHITE);
            tg.putString(centerX - message.length() / 2, boxStartY + 1, message);

            // Подсказка
            tg.setForegroundColor(TextColor.ANSI.YELLOW_BRIGHT);
            String hint = "⚠ Нажмите ENTER для возврата в меню ⚠";
            tg.putString(centerX - hint.length() / 2, boxStartY + 2, hint);

            screen.refresh();

            // Ждем нажатия Enter
            while (true) {
                KeyStroke key = screen.readInput();
                if (key != null && key.getKeyType() == com.googlecode.lanterna.input.KeyType.Enter) {
                    break;
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}