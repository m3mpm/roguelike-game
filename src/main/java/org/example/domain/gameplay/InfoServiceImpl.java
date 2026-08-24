package org.example.domain.gameplay;

import org.example.domain.model.GameSession;
import org.example.domain.model.entity.actor.Player;
import org.example.domain.model.entity.item.Item;

import java.util.ArrayList;
import java.util.List;

public class InfoServiceImpl implements InfoService {

    // Сколько строк лога хранить на экране
    private static final int MAX_LOG_SIZE = 10;
    // Хранилище для логов
    private final List<String> eventLog = new ArrayList<>();


    @Override
    public String getPlayerStatusInfo(GameSession session) {
        if (session == null) return "Сессия не активна";

        Player p = session.getPlayer();

        // Информация об игроке: значение жизни, значение макс.уровня жизни, сила, ловкость
        return String.format("Имя: %s | HP: %d/%d | Сила: %d | Ловкость: %d | Этаж: %d",
                p.getPlayerName(), p.getHp(), p.getMaxHp(), p.getStrength(), p.getAgility(), session.getCurrentDepth());
    }

    @Override
    public String getEquippedWeaponInfo(GameSession session) {
        if (session == null || session.getPlayer().getEquippedWeapon() == null) {
            return "Оружие: Только кулаки";
        }

        Item weapon = session.getPlayer().getEquippedWeapon();

        // Информация об экипированном оружии
        return String.format("Оружие: %s (+%d к атаке)", weapon.getType().getName(), weapon.getValue());
    }

    @Override
    public List<String> getActiveEffectsInfo(GameSession session) {
        List<String> effectsLines = new ArrayList<>();
        if (session == null) return effectsLines;

        // Временные эффекты эликсиров и сколько шагов осталось
        for (TemporaryEffect effect : session.getPlayer().getActiveEffects()) {
            effectsLines.add(String.format("[%s]: +%d (Осталось ходов: %d)",
                    effect.getName(), effect.getBonusValue(), effect.getDuration()));
        }
        return effectsLines;
    }

    @Override
    public String getTreasures(GameSession session) {
        if (session == null) return "Сессия не активна";

        Player p = session.getPlayer();
        // Информация об количестве сокровищь у игрока
        return String.format("Золота: %d", p.getTreasures());
    }

    @Override
    public boolean isPlayerVictorious(GameSession session) {
        // Победил или нет игрок
        return session != null && session.isVictory();
    }

    // --- Управление логом событий ---
    @Override
    public void addLogEvent(String message) {
        if (eventLog.size() >= MAX_LOG_SIZE) {
            eventLog.remove(0); // Удаляем старые записи, чтобы лог не бесконечно рос
        }
        eventLog.add(message);
    }

    @Override
    public List<String> getLatestEvents() {
        return new ArrayList<>(eventLog); // Возвращаем копию списка для UI
    }

}
