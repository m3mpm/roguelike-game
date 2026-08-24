package org.example.domain.model.utils;

import java.util.Random;


/**
 * Утилитарный класс для генерации случайных значений в игровых механиках.
 * Реализует интерфейс IRandom и предоставляет методы для генерации чисел, диапазонов, элементов Enum и проверки шанса.
 *
 */
public class GameRandom implements IRandom {

    private final Random random = new Random();

    // Единственный экземпляр рандома на всю игру
    private static final GameRandom INSTANCE = new GameRandom();

    // Приватный конструктор — никто извне не напишет new GameRandom()
    private GameRandom() {
    }

    // Глобальная точка доступа для обычного кода
    public static GameRandom getInstance() {
        return INSTANCE;
    }

    // --- Реализация методов интерфейса IRandom ---

    @Override
    public int nextInt(int bound) {
        return random.nextInt(bound);
    }

    @Override
    public boolean nextBoolean() {
        return random.nextBoolean();
    }

    @Override
    public int nextRange(int min, int max) {
        return min + random.nextInt(max - min + 1);
    }

    /**
     * Возвращает случайный элемент из переданного перечисления (Enum).
     *
     * @param <T>       тип перечисления
     * @param enumClass класс перечисления, из которого выбирается элемент. Для выбора случайного StatType или ItemTyp
     * @return случайная константа из указанного Enum
     */
    @Override
    public <T extends Enum<?>> T nextEnum(Class<T> enumClass) {
        T[] values = enumClass.getEnumConstants();
        return values[random.nextInt(values.length)];
    }

    /**
     * Проверяет, сработал ли случайный шанс в процентах.
     *
     * @param percentage (от 0 до 100) — вероятность успеха.
     * @return true, если шанс выпал, иначе false.
     */
    @Override
    public boolean chance(int percentage) {
        if (percentage <= 0) return false;
        if (percentage >= 100) return true;
        // nextInt(100) выдает числа от 0 до 99.
        // Если percentage = 15, то истиной будут числа 0-14
        return random.nextInt(100) < percentage;
    }

    /**
     * Продвинутый метод: возвращает true или false на основе дробного процента.
     * Полезен для очень редких событий (например, шанс 0.5% или 0.01%).
     *
     * @param percentage вероятность успеха в процентах (может быть дробным)
     * @return true, если шанс выпал, иначе false
     */
    @Override
    public boolean doubleChance(double percentage) {
        if (percentage <= 0.0) return false;
        if (percentage >= 100.0) return true;
        return random.nextDouble() * 100.0 < percentage;
    }

}
