package org.example.mapper;

import org.example.datalayer.dto.PlayerStatsDTO;
import org.example.domain.model.PlayerStats;

public class PlayerStatsMapper {

    public PlayerStatsDTO toDTO(PlayerStats stats) {
        PlayerStatsDTO dto = new PlayerStatsDTO();
        dto.setName(stats.getName());
        dto.setTreasuresCollected(stats.getTreasuresCollected());
        dto.setDepthReached(stats.getDepthReached());
        dto.setEnemiesDefeated(stats.getEnemiesDefeated());
        dto.setFoodEaten(stats.getFoodEaten());
        dto.setPotionsDrunk(stats.getPotionsDrunk());
        dto.setScrollsRead(stats.getScrollsRead());
        dto.setHitsDealt(stats.getHitsDealt());
        dto.setHitsMissed(stats.getHitsMissed());
        dto.setCellsWalked(stats.getCellsWalked());
        return dto;
    }

    public PlayerStats toDomain(PlayerStatsDTO dto) {
        PlayerStats stats = new PlayerStats(dto.getName());
        stats.setTreasuresCollected(dto.getTreasuresCollected());
        stats.setDepthReached(dto.getDepthReached());
        stats.setEnemiesDefeated(dto.getEnemiesDefeated());
        stats.setFoodEaten(dto.getFoodEaten());
        stats.setPotionsDrunk(dto.getPotionsDrunk());
        stats.setScrollsRead(dto.getScrollsRead());
        stats.setHitsDealt(dto.getHitsDealt());
        stats.setHitsMissed(dto.getHitsMissed());
        stats.setCellsWalked(dto.getCellsWalked());
        return stats;
    }
}