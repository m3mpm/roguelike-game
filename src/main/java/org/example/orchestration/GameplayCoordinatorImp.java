package org.example.orchestration;

import org.example.datalayer.GameRepository;
import org.example.domain.gameplay.*;
import org.example.domain.model.*;
import org.example.domain.model.entity.actor.Player;
import org.example.domain.model.entity.item.Item;
import org.example.domain.model.entity.item.ItemType;
import org.example.domain.model.level.LevelGenerator;

import java.util.*;

public class GameplayCoordinatorImp implements GameplayCoordinator {

    private final int FINAL_LEVEL = 21;

    private GameSession session;
    private final GameRepository repository;

    private final LevelGenerator generator;

    private final InfoService infoService;
    private final LootGenerationService lootService;
    private final CombatService combatService;

    private final PlayerMovementService playerMovementService;
    private final EnemyMovementService enemyMovementService;

    private final ItemEffectService itemEffectService;
    private final InventoryWeaponInteractionService weaponInteractionService;


    public GameplayCoordinatorImp(GameRepository repository) {
        this.session = null;  // При старте приложения сессии еще нет, она null
        this.repository = repository;

        this.generator = new LevelGenerator();

        this.infoService = new InfoServiceImpl();
        this.lootService = new LootGenerationServiceImpl();
        this.combatService = new CombatServiceImp();

        this.playerMovementService = new PlayerMovementServiceImp(combatService, lootService, infoService);
        this.enemyMovementService = new EnemyMovementServiceImp(combatService, infoService);

        this.itemEffectService = new ItemEffectServiceImpl(infoService);
        this.weaponInteractionService = new InventoryWeaponInteractionServiceImpl(infoService);

    }

    @Override
    public void createNewGame(String playerName, boolean enableFogOfWar) {
        // 1. Создаем игрока
        Player player = new Player(playerName, new Position(0, 0), 100, 10, 10);

        // 2. Создаем сессию и отдаем ей этого игрока
        this.session = new GameSession(player, enableFogOfWar); // Создаем СВЕЖУЮ сессию при каждом нажатии "Новая игра"

        // 3. Запускаем генератор — он построит уровень и сам переставит игрока в безопасную точку стартовой комнаты!
        // Запускаем генерацию подземелья внутри этой сессии
        generator.generateNewLevel(session);

        // Стартовый расчет тумана войны при появлении игрока
        if (enableFogOfWar)
            session.getCurrentLevel().updateFogOfWar(player.getPosition());
    }

    @Override
    public void move(Direction playerDir) {
        if (!session.isActive()) return;

        Player player = session.getPlayer();

        // 1. Фаза хода игрока (если он не усыплен змеем-магом)
        if (!player.isAsleep()) { // Если игрок не спит

            playerMovementService.handlePlayerMove(session, playerDir);

            if (session.isFogOfWarEnabled()) {
                // Игрок сделал шаг — мгновенно пересчитываем туман войны вокруг него!
                session.getCurrentLevel().updateFogOfWar(player.getPosition());
            }
        } else { // Если игрок спит
            // Сначала уменьшаем счетчик сна
            player.decrementSleepCount();
            infoService.addLogEvent(String.format("Игрок спит глубоким сном... (Осталось ходов: %d)", player.getSleepCount()));

            // Если сон закончился, будим игрока
            if (player.getSleepCount() <= 0) player.wakeUp();
        }

        // 2. Проверяем достиг ли игрок выхода на уровне или происходить движение монстров
        if (!session.isExit()) {
            // Движение всех монстров на уровне
            enemyMovementService.moveAllEnemies(session);

            // Все монстры походили, обновляем таймеры временных эффектов у игрока!
            itemEffectService.updateTemporaryEffects(player);

        }
    }

    @Override
    public void goToNextLevel() {
        if (session != null) {
            // Всего 21 уровень. Выход с 21-го — победа!
            if (session.getCurrentDepth() >= FINAL_LEVEL) {
                session.getPlayer().getStats().setDepthReached(session.getCurrentDepth());
                session.setVictory(session.getCurrentDepth() >= FINAL_LEVEL); // Включаем флаг победы для GameLoop
                return;
            }
            // Если уровень меньше 21
            session.incrementDepth();
            generator.generateNewLevel(session);

            // Стартовый расчет тумана на новом этаже
            if (session.isFogOfWarEnabled()) {
                // Игрок сделал шаг — мгновенно пересчитываем туман войны вокруг него!
                session.getCurrentLevel().updateFogOfWar(session.getPlayer().getPosition());
            }

            // Автосохранение прогресса после перехода на новый уровень
            saveGame();
        }
        session.setExit(false);
    }

    @Override
    public boolean loadGame() {
        GameSession loadedSession = repository.loadGame("game");
        // Обрабатываем ситуацию, когда файла физически нет (репозиторий вернул null)
        if (loadedSession == null) {
            return false;
        }
        session = loadedSession;
        if (session.isFogOfWarEnabled()) {
            session.getCurrentLevel().updateFogOfWar(session.getPlayer().getPosition());
        }
        return true;
    }

    @Override
    public void saveGame() {

        repository.saveGame(session, "game");
    }

    @Override
    public void saveToLeaders() {

        repository.saveToLeaderboard(session.getPlayer().getStats());
    }

    @Override
    public List<PlayerStats> loadLeaders() {

        return repository.getLeaderboard();
    }

    @Override
    public List<Item> getItemsByType(ItemType type) {
        if (session == null || !session.isActive())
            return new ArrayList<>();

        return session.getPlayer().getItemsByType(type);
    }

    @Override
    public char[][] getGridWithItemAndEnemies() {
        boolean isFogEnabled = session != null && session.isFogOfWarEnabled();
        return session.getCurrentLevel().getGridWithItemAndEnemies(isFogEnabled);
    }

    @Override
    public Position getPlayerPosition() {
        return session.getPlayer().getPosition();
    }

    @Override
    public void unequipCurrentWeapon() {
        if (session == null || !session.isActive()) return;

        // Снимает экипированное оружие из рук игрока и убирает его обратно в рюкзак.
        // Если рюкзак переполнен, выбрасывает оружие на пол.
        weaponInteractionService.unequipWeaponToBackpackOrFloor(session, session.getPlayer());
    }

    @Override
    public void useItemFromInventory(int choiceIndex, ItemType itemType) {
        if (session == null || !session.isActive()) return;

        Player player = session.getPlayer();
        // Получаем список предметов определенного типа из инвентаря
        List<Item> items = player.getItemsByType(itemType);

        if (choiceIndex >= 0 && choiceIndex < items.size()) {
            // Получаем выбранный предмет
            Item selectedItem = items.get(choiceIndex);

            // Если выбрали ОРУЖИЕ
            if (itemType == ItemType.WEAPON) {
                // Экипируем выбранным оружием персонажа и удаляем из инвентаря
                weaponInteractionService.equipNewWeapon(session, player, selectedItem);
            }
            // Если выбрали ЕДУ, СВИТОК или ЗЕЛЬЕ
            else {
                // Используем предмет для изменения характеристики персонажа и удаляем из инвентаря
                itemEffectService.applyItemEffectsToPlayer(player, selectedItem);
            }
        }
    }

    // =========================================================================
    //  МЕТОДЫ-ФАСАДЫ ДЛЯ СЛОЯ ПРЕЗЕНТАЦИИ (ОТРИСОВКА ИНТЕРФЕЙСА)
    // =========================================================================

    @Override
    public String getPlayerHUDStatus() {
        return infoService.getPlayerStatusInfo(session);
    }

    @Override
    public String getPlayerWeaponInfo() {
        return infoService.getEquippedWeaponInfo(session);
    }

    @Override
    public String getPlayerTreasuresInfo() {
        return infoService.getTreasures(session);
    }

    @Override
    public List<String> getPlayerActiveEffectsInfo() {
        return infoService.getActiveEffectsInfo(session);
    }

    @Override
    public List<String> getLatestGameEvents() {
        return infoService.getLatestEvents();
    }

    @Override
    public int getCurrentDepth() {
        return session.getCurrentDepth();
    }

    @Override
    public int getTreasures() {
        return session.getPlayer().getTreasures();
    }

    @Override
    public boolean isGameActive() {
        return session != null && session.isActive();
    }

    @Override
    public boolean isPlayerOnExit() {
        return session.isExit();
    }

    @Override
    public boolean isPlayerVictorious() {
        return session.isVictory();
    }

    @Override
    public PlayerStats getPlayerStats() {
        return session.getPlayer().getStats();
    }

    // --- ТУМАН ВОЙНЫ ---
    @Override
    public boolean[][] getVisibleNowMatrix() {
        return session.getCurrentLevel().getVisibleNowMatrix();
    }

    @Override
    public boolean isFogOfWarEnabled() {
        return session != null && session.isFogOfWarEnabled();
    }

    @Override
    public void handleDefaultInput(String key) {
        infoService.addLogEvent(String.format("Неизвестная команда: %s", key));
    }
}