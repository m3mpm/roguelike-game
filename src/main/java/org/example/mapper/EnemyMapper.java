package org.example.mapper;

import org.example.datalayer.dto.EnemyDTO;
import org.example.domain.model.Position;
import org.example.domain.model.entity.actor.*;
import org.example.domain.model.Direction;

public class EnemyMapper {

    public EnemyDTO toDTO(Enemy enemy) {
        EnemyDTO dto = new EnemyDTO();
        dto.setType(enemy.getType().name());
        dto.setX(enemy.getPosition().getX());
        dto.setY(enemy.getPosition().getY());
        dto.setHp(enemy.getHp());
        dto.setMaxHp(enemy.getMaxHp());
        dto.setAgility(enemy.getAgility());
        dto.setStrength(enemy.getStrength());
        dto.setHostility(enemy.getHostility());

        // Особые поля для конкретных типов врагов
        if (enemy instanceof Ogre ogre) {
            dto.setNeedsRest(ogre.isNeedsRest());
        } else if (enemy instanceof Ghost ghost) {
            dto.setIsVisible(ghost.isVisible());
            dto.setInCombat(ghost.inCombat());
        } else if (enemy instanceof SnakeMage mage) {
            if (mage.getLastDir() != null) {
                dto.setLastDir(mage.getLastDir().name());
            }
        }

        return dto;
    }

    public Enemy toDomain(EnemyDTO dto) {
        EnemyType type = EnemyType.valueOf(dto.getType());

        Enemy enemy = switch (type) {
            case ZOMBIE -> new Zombie(new Position(dto.getX(), dto.getY()), dto.getMaxHp(),
                    dto.getAgility(), dto.getStrength(), dto.getHostility());
            case VAMPIRE -> new Vampire(new Position(dto.getX(), dto.getY()), dto.getMaxHp(),
                    dto.getAgility(), dto.getStrength(), dto.getHostility());
            case GHOST -> {
                Ghost ghost = new Ghost(new Position(dto.getX(), dto.getY()), dto.getMaxHp(),
                        dto.getAgility(), dto.getStrength(), dto.getHostility());
                if (dto.getIsVisible() != null) ghost.setVisible(dto.getIsVisible());
                if (dto.getInCombat() != null) ghost.setInCombat(dto.getInCombat());
                yield ghost;
            }
            case OGRE -> new Ogre(new Position(dto.getX(), dto.getY()), dto.getMaxHp(),
                    dto.getAgility(), dto.getStrength(), dto.getHostility(),
                    dto.getNeedsRest() != null ? dto.getNeedsRest() : false);
            case SNAKE_MAGE -> {
                SnakeMage mage = new SnakeMage(new Position(dto.getX(), dto.getY()), dto.getMaxHp(),
                        dto.getAgility(), dto.getStrength(), dto.getHostility());
                if (dto.getLastDir() != null) {
                    mage.setLastDir(Direction.valueOf(dto.getLastDir()));
                }
                yield mage;
            }
        };

        enemy.setHp(dto.getHp());
        return enemy;
    }
}