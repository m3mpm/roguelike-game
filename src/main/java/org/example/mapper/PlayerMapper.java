package org.example.mapper;

import org.example.datalayer.dto.*;
import org.example.domain.gameplay.TemporaryEffect;
import org.example.domain.model.entity.actor.Player;
import org.example.domain.model.entity.actor.Effect;
import org.example.domain.model.entity.item.*;
import org.example.domain.model.Position;

import java.util.*;
import java.util.stream.Collectors;

public class PlayerMapper {

    private final ItemMapper itemMapper = new ItemMapper();
    private final PlayerStatsMapper statsMapper = new PlayerStatsMapper();

    public PlayerDTO toDTO(Player player) {
        PlayerDTO dto = new PlayerDTO();
        dto.setName(player.getStats().getName());
        dto.setX(player.getPosition().getX());
        dto.setY(player.getPosition().getY());
        dto.setHp(player.getHp());
        dto.setMaxHp(player.getMaxHp());
        dto.setAgility(player.getAgility());
        dto.setStrength(player.getStrength());
        dto.setAsleep(player.isAsleep());

        // Инвентарь
        BackpackDTO backpackDTO = new BackpackDTO();
        backpackDTO.setTreasures(player.getTreasures());

        Map<String, List<ItemDTO>> itemsMap = new HashMap<>();
        for (ItemType type : ItemType.values()) {
            if (type != ItemType.TREASURE) {
                List<Item> items = player.getItemsByType(type);
                List<ItemDTO> itemDTOs = items.stream()
                        .map(itemMapper::toDTO)
                        .collect(Collectors.toList());
                itemsMap.put(type.name(), itemDTOs);
            }
        }
        backpackDTO.setItems(itemsMap);
        dto.setInventory(backpackDTO);

        // Оружие
        if (player.getEquippedWeapon() != null) {
            dto.setCurrentWeapon(itemMapper.toDTO(player.getEquippedWeapon()));
        }

        // Статистика
        dto.setStats(statsMapper.toDTO(player.getStats()));

        // Эффекты
        List<EffectDTO> effects = new ArrayList<>();
        for (TemporaryEffect e : player.getActiveEffects()) {
            EffectDTO effectDTO = new EffectDTO();
            effectDTO.setName(e.getName());
            effectDTO.setStatType(fromStringToStatType(e.getStatType()));
            effectDTO.setBonusValue(e.getBonusValue());
            effectDTO.setDuration(e.getDuration());
            effects.add(effectDTO);
        }
        dto.setEffects(effects);

        return dto;
    }

    public Player toDomain(PlayerDTO dto) {
        Player player = new Player(
                dto.getName(),
                new Position(dto.getX(), dto.getY()),
                dto.getMaxHp(),
                dto.getAgility(),
                dto.getStrength()
        );

        player.setHp(dto.getHp());

        if (dto.isAsleep()) {
            player.applyEffect(Effect.SLEEP);
        }

        // Восстановление статистики
        if (dto.getStats() != null) {
            player.setStats(statsMapper.toDomain(dto.getStats()));
        }

        // Восстановление инвентаря
        if (dto.getInventory() != null) {
            if (dto.getInventory().getItems() != null) {
                for (Map.Entry<String, List<ItemDTO>> entry : dto.getInventory().getItems().entrySet()) {
                    ItemType type = ItemType.valueOf(entry.getKey());
                    for (ItemDTO itemDTO : entry.getValue()) {
                        Item item = itemMapper.toDomain(itemDTO);
                        if (item != null) {
                            player.addItem(item);
                        }
                    }
                }
            }
        }

        // Восстановление золота
        player.addTreasures(dto.getInventory().getTreasures());

        // Восстановление оружия
        if (dto.getCurrentWeapon() != null) {
            Item weapon = itemMapper.toDomain(dto.getCurrentWeapon());
            if (weapon != null) {
                player.setEquippedWeapon(weapon);
            }
        }

        // Восстановление эффектов зелий
        List<TemporaryEffect> effects = new ArrayList<>();
        for (EffectDTO effectDTO : dto.getEffects()) {
            TemporaryEffect effect = new TemporaryEffect(effectDTO.getName(), fromStatTypeToString(effectDTO.getStatType()), effectDTO.getBonusValue(), effectDTO.getDuration());
            effects.add(effect);
        }
        player.setActiveEffects(effects);

        return player;
    }

    private String fromStringToStatType(StatType statType) {
        return switch (statType) {
            case STRENGTH -> "Strength";
            case AGILITY -> "Agility";
            case MAX_HP -> "Max_hp";
        };
    }

    private StatType fromStatTypeToString(String string) {
        if (string.equals("Strength"))
            return StatType.STRENGTH;
        else if (string.equals("Agility"))
            return StatType.AGILITY;
        else
            return StatType.MAX_HP;
    }
}
