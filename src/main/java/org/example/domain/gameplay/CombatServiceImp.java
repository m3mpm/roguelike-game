package org.example.domain.gameplay;

import org.example.domain.model.entity.actor.*;
import org.example.domain.model.entity.actor.Character;
import org.example.domain.model.entity.item.Item;


/**
 * Сервис для расчёта боевых механик в игре.
 * Предоставляет методы для вычисления шанса попадания,
 * урона и других боевых параметров между персонажами.
 *
 */
public class CombatServiceImp implements CombatService {

    public static final double MIN_HIT_CHANCE = 0.05;
    public static final double MAX_HIT_CHANCE = 0.95;
    public static final int MIN_DAMAGE = 1;
    public static final int AGILITY_DIVISOR = 10;


    /**
     * Возвращает имя для любого игрового персонажа или монстра
     * Это нужно только для логов
     */
    private String getActorName(Character character) {
        // 1. Проверяем, является ли существо Игроком
        if (character instanceof Player) {
            return "Игрок";
        }

        // 2. Если это монстр, определяем его конкретный подтип
        if (character instanceof Zombie) return "Зомби";
        if (character instanceof Vampire) return "Вампир";
        if (character instanceof Ogre) return "Огр";
        if (character instanceof SnakeMage) return "Змей-маг";
        if (character instanceof Ghost) return "Привидение";

        // Безопасный дефолт на случай появления новых монстров
        return "Неизвестное существо";
    }

    /**
     * Рассчитывает шанс попадания атакующего персонажа по защищающемуся.
     * Формула расчёта: ловкость атакующего / (ловкость атакующего + ловкость защитника).
     *
     * @param attacker атакующий персонаж, который наносит удар.
     *                 Не может быть {@code null}.
     * @param defender защищающийся персонаж, по которому наносится удар.
     *                 Не может быть {@code null}.
     * @return шанс попадания в виде числа от 0.0 до 1.0,
     * где 0.0 означает 0% попадания, а 1.0 - 100% попадания.
     * Если оба персонажа имеют нулевую ловкость, возвращается 0.5.
     * @throws NullPointerException если любой из параметров {@code attacker}
     *                              или {@code defender} равен {@code null}
     */
    private double calculateHitChance(Character attacker, Character defender) {
        if (attacker == null || defender == null) {
            throw new NullPointerException("Attacker and defender cannot be null");
        }
        int attackerAg = attacker.getAgility();
        int defenderAg = defender.getAgility();
        if (attackerAg + defenderAg == 0) {
            return 0.5;
        }

        double chance = (double) attackerAg / (attackerAg + defenderAg);

        return Math.max(MIN_HIT_CHANCE, Math.min(MAX_HIT_CHANCE, chance));
    }

    /**
     * Рассчитывает физический урон, наносимый атакующим персонажем защитнику
     *
     * @param attacker атакующий персонаж, наносящий урон.
     * @param defender защищающийся персонаж, принимающий урон.
     * @return целочисленное значение нанесённого урона (всегда не менее 1).
     * @throws NullPointerException если любой из параметров {@code attacker}
     *                              или {@code defender} равен {@code null}
     */
    private int calculateDamage(Character attacker, Character defender) {
        if (attacker == null || defender == null) {
            throw new NullPointerException("Attacker and defender cannot be null");
        }

        int weaponBonus = 0;
        Item weapon = attacker.getEquippedWeapon();
        if (weapon != null) {
            weaponBonus += weapon.getValue();
        }

        int baseDamage = attacker.getStrength() + weaponBonus;
        int defenderAgility = defender.getAgility();
        int damage = baseDamage - (defenderAgility / AGILITY_DIVISOR);

        return Math.max(MIN_DAMAGE, damage);
    }

    /**
     * Выполняет полный цикл атаки между двумя персонажами.
     *
     * @param attacker атакующий персонаж.
     *                 Не может быть {@code null}.
     * @param defender защищающийся персонаж.
     *                 Не может быть {@code null}.
     * @return {@code true}, если атака попала и нанесла урон;
     * {@code false}, если атака промахнулась.
     * @throws NullPointerException если любой из параметров {@code attacker}
     *                              или {@code defender} равен {@code null}
     */
    @Override
    public boolean resolveAttack(Character attacker, Character defender, InfoService infoService) {
        if (attacker == null || defender == null) {
            throw new NullPointerException("Attacker and defender cannot be null");
        }

        String attackerName = getActorName(attacker);
        String defenderName = getActorName(defender);

        // 1. Проверка, может ли Огр ударить
        if (attacker instanceof Ogre ogre) {
            if (ogre.isNeedsRest()) {
                infoService.addLogEvent(String.format("%s восстанавливает силы после прошлого сокрушительного удара...",attackerName));
                ogre.setNeedsRest(false); // Отдохнул! В следующий раз сможет атаковать
                return false; // Удар отменяется, боевой такт пропущен
            }
            else {
                infoService.addLogEvent(String.format("%s устал после исполненного силой удара!",attackerName));
                ogre.setNeedsRest(true);
            }
        }

        // 2. Особая логика для вампира: Первый удар по нему — всегда промах
        if (defender instanceof Vampire v) {
            if (!v.isFirstHitTaken()) {
                v.setFirstHitTaken();
                infoService.addLogEvent(String.format("%s уклонился от первого удара!", defenderName));
                return false;
            }
        }

        // 3. ЭТАП 1: Проверка на попадание (Рандом на основе ловкости)
        double hitChance = calculateHitChance(attacker, defender);
        double randomValue = Math.random();
        if (randomValue > hitChance) {
            infoService.addLogEvent(String.format("%s промахнулся по %s", attackerName, defenderName));
            return false;
        }

        // 4. ЭТАП 2 и 3: Расчет и применение физического урона
        int damage = calculateDamage(attacker, defender);
        int newHp = defender.getHp() - damage;
        defender.setHp(Math.max(0, newHp)); // Ограничиваем нижнюю планку в 0 HP
        infoService.addLogEvent(String.format("%s наносит %d урона по %s!", attackerName, damage, defenderName));

        // 5. Особая логика для вампира (АТАКА): Снижает макс. HP цели навсегда
        if (attacker instanceof Vampire) {
            int oldMaxHp = defender.getMaxHp();
            int newMaxHp = oldMaxHp - 1;
            defender.setMaxHp(Math.max(1, newMaxHp)); // Макс. HP не может упасть ниже 1
            if (defender.getHp() > defender.getMaxHp()) {
                defender.setHp(defender.getMaxHp());
            }
            infoService.addLogEvent(String.format("%s укусил цель! Максимальное HP %s снижено на %s!", attackerName, defenderName, oldMaxHp - newMaxHp));
        }

        // 6. Особая логика для змея-мага (АТАКА): Шанс усыпить игрока
        if (attacker instanceof SnakeMage) {
            if (Math.random() < 0.2) { // 20% шанс усыпления при успешном контакте
                defender.applyEffect(Effect.SLEEP);
                infoService.addLogEvent(String.format("%s наложил заклятие сна на %s!", attackerName, defenderName));
            }
        }

        return true;
    }
}
