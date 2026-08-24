package org.example.mapper;

import org.example.datalayer.dto.ItemDTO;
import org.example.domain.model.entity.item.*;
import org.example.domain.model.Position;

public class ItemMapper {

    public ItemDTO toDTO(Item item) {
        ItemDTO dto = new ItemDTO();
        dto.setType(item.getType().name());
        dto.setX(item.getPosition().getX());
        dto.setY(item.getPosition().getY());
        dto.setValue(item.getValue());

        if (item instanceof Potion potion) {
            dto.setStatType(potion.getStatType().name());
        } else if (item instanceof Scroll scroll) {
            dto.setStatType(scroll.getStatType().name());
        }

        return dto;
    }

    public Item toDomain(ItemDTO dto) {
        Position pos = new Position(dto.getX(), dto.getY());
        ItemType type = ItemType.valueOf(dto.getType());

        return switch (type) {
            case FOOD -> Food.of(pos, dto.getValue());
            case POTION -> Potion.of(pos, StatType.valueOf(dto.getStatType()), dto.getValue());
            case SCROLL -> Scroll.of(pos, StatType.valueOf(dto.getStatType()), dto.getValue());
            case WEAPON -> Weapon.of(pos, dto.getValue());
            case TREASURE -> Treasure.of(pos, dto.getValue());
        };
    }
}