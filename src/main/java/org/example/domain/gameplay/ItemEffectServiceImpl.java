package org.example.domain.gameplay;

import org.example.domain.model.entity.actor.Player;
import org.example.domain.model.entity.item.Item;
import org.example.domain.model.entity.item.Potion;
import org.example.domain.model.entity.item.Scroll;
import org.example.domain.model.entity.item.StatType;

import java.util.Iterator;

public class ItemEffectServiceImpl implements ItemEffectService {

    private final int POTION_DURATION = 60; // Длительность воздействия эликсиров в шагах

    private final InfoService infoService;

    public ItemEffectServiceImpl(InfoService infoService) {
        this.infoService = infoService;
    }

    @Override
    public void applyItemEffectsToPlayer(Player player, Item item) {
        int bonus = item.getValue(); // Значение на которое измениться характеристика сила

        switch (item.getType()) {
            case FOOD -> {
                // Еда: повышение hp (setHp сам ограничит по maxHp)
                player.setHp(player.getHp() + bonus);

                player.incrementFoodEaten(); // Инкремент статистики

                infoService.addLogEvent(String.format("Съедено: %s ( +%d )", item.getType().getName(), bonus));
            }
            case SCROLL -> {
                // Свитки: повышение характеристики навсегда
                Scroll scroll = (Scroll) item;
                StatType stat = scroll.getStatType();

                applyStat(player, stat, bonus);

                player.incrementScrollsRead(); // Инкремент статистики

                infoService.addLogEvent(String.format("Прочитан: %s ( %s +%d )", scroll.getType().getName(), scroll.getStatType().getName(), bonus));
            }
            case POTION -> {
                // Эликсиры: временное повышение характеристики
                Potion potion = (Potion) item;
                StatType stat = potion.getStatType();

                // Собираем имя для вывода на экран, к примеру Эликсир Силы +5
                String effectName = potion.getType().getName() + " " + stat.getName();

                // Создаем временный эффект
                TemporaryEffect effect = new TemporaryEffect(effectName, stat, bonus, POTION_DURATION);

                // Добавляем в список активных эффектов игрока
                player.getActiveEffects().add(effect);

                // Накладывает временный эффект на игрока.
                applyStat(player, stat, bonus);

                player.incrementPotionsDrunk(); // Инкремент статистики

                infoService.addLogEvent(String.format("Выпит: %s ( %s  +%d ) временно", potion.getType().getName(), potion.getStatType().getName(), bonus));

            }
            default -> {
            }
        }
        // Удаляем предмет из инвентаря, после того как использовали предмет
        player.removeItem(item);

    }

    @Override
    public void updateTemporaryEffects(Player player) {
        Iterator<TemporaryEffect> iterator = player.getActiveEffects().iterator();

        while (iterator.hasNext()) {
            TemporaryEffect effect = iterator.next();

            // Если эффект закончился (tick() вернул false)
            if (!effect.tick()) {
                iterator.remove(); // Удаляем из списка активных эффектов

                // Вычитаем бонус назад
                removeTemporaryStat(player, effect.getStatType(), effect.getBonusValue());
            }
        }

    }

    /**
     * Вспомогательный метод для начисления характеристик
     */
    private void applyStat(Player player, StatType stat, int bonus) {
        switch (stat) {
            case STRENGTH -> player.setStrength(player.getStrength() + bonus);
            case AGILITY -> player.setAgility(player.getAgility() + bonus);
            case MAX_HP -> {
                player.setMaxHp(player.getMaxHp() + bonus);
                player.setHp(player.getHp() + bonus); // ТЗ: растет макс HP -> растет текущее
            }
        }
    }

    /**
     * Вспомогательный метод для снятия временных характеристик с защитой 1 HP
     */
    private void removeTemporaryStat(Player player, StatType stat, int value) {
        switch (stat) {
            case STRENGTH -> player.setStrength(player.getStrength() - value);
            case AGILITY -> player.setAgility(player.getAgility() - value);
            case MAX_HP -> {
                // Рассчитываем новые значения здоровья после отката
                int oldMaxHp = player.getMaxHp();
                int oldHp = player.getHp();

                int newMaxHp = Math.max(1, oldMaxHp - value);
                int newHp = oldHp - value; // Прямое вычитание бонуса из текущего здоровья

                // Если после окончания действия эликсира здоровье становится <= 0,
                // необходимо установить минимально возможную величину здоровья (1 HP) для продолжения игры.
                if (newHp <= 0) {
                    newHp = 1;
                }

                player.setMaxHp(newMaxHp);
                player.setHp(newHp);
            }
        }
    }
}
