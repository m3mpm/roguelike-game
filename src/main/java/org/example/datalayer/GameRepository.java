package org.example.datalayer;

import org.example.domain.model.GameSession;
import org.example.domain.model.PlayerStats;

import java.io.IOException;
import java.util.List;

/**
 * Интерфейс репозитория для работы с игровыми данными.
 * Изолирует логику игры от деталей сохранения и загрузки данных,
 * (файловая система, база данных и т.д.).
 *
 */
public interface GameRepository {
    /**
     * Сохраняет текущую игровую сессию в постоянное хранилище.
     * Должен перезаписывать предыдущее сохранение с тем же идентификатором сессии.
     *
     * @param session объект {@link GameSession}, содержащий текущее состояние игры
     */
    void saveGame(GameSession session, String fileName);

    /**
     * Загружает состояние последней сохранённой игровой сессии.
     * Если сохранений нет, возвращает null или создаёт новую сессию по умолчанию.
     *
     * @return объект {@link GameSession} с восстановленным состоянием игры,
     * либо null, если сохранений не существует
     */
    GameSession loadGame(String fileName);

    void saveToLeaderboard(PlayerStats stats);

    /**
     * Получает отформатированный список лучших игроков из таблицы рекордов.
     * Элементы отсортированы по убыванию очков (сначала лучшие результаты).
     * Формат каждой строки: "Позиция. Имя — X золота (Y этаж)", например:
     * "1. Герой — 500 золота (3 этаж)"
     *
     * @return список строк с форматированными записями таблицы рекордов;
     * может быть пустым, если рекордов нет, но никогда не возвращает null
     */
    List<PlayerStats> getLeaderboard();
}
