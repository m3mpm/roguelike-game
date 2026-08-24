package org.example.domain.gameplay;

import org.example.domain.model.entity.item.StatType;

public class TemporaryEffect {
    private final String name;
    private final StatType statType;
    private final int bonusValue;
    private int duration;

    public TemporaryEffect(String name, StatType statType, int bonusValue, int duration) {
        this.name = name;
        this.statType = statType;
        this.bonusValue = bonusValue;
        this.duration = duration;
    }

    public String getName() {
        return name;
    }

    public StatType getStatType() {
        return statType;
    }

    public int getBonusValue() {
        return bonusValue;
    }

    public int getDuration() {
        return duration;
    }

    /**
     * Тиканье таймера. Уменьшает ходы на 1.
     *
     * @return true, если эффект продолжает действовать; false, если он закончился.
     */
    public boolean tick() {
        if (duration > 0) {
            duration--;
        }
        return duration > 0;
    }
}
