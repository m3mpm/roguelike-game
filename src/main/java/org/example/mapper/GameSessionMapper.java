package org.example.mapper;

import org.example.datalayer.dto.GameSessionDTO;
import org.example.domain.model.GameSession;

public class GameSessionMapper {

    private final PlayerMapper playerMapper = new PlayerMapper();
    private final LevelMapper levelMapper = new LevelMapper();

    public GameSessionDTO toDTO(GameSession session) {
        GameSessionDTO dto = new GameSessionDTO();
        dto.setPlayer(playerMapper.toDTO(session.getPlayer()));
        dto.setCurrentLevel(levelMapper.toDTO(session.getCurrentLevel()));
        dto.setCurrentDepth(session.getCurrentDepth());
        dto.setActive(session.isActive());
        dto.setFogOfWarEnabled(session.isFogOfWarEnabled());
        return dto;
    }

    public GameSession toDomain(GameSessionDTO dto) {
        GameSession session = new GameSession();
        session.setPlayer(playerMapper.toDomain(dto.getPlayer()));
        session.setCurrentLevel(levelMapper.toDomain(dto.getCurrentLevel()));
        session.setCurrentDepth(dto.getCurrentDepth());
        session.activate();
        session.setFogOfWarEnabled(dto.isFogOfWarEnabled());
        return session;
    }
}