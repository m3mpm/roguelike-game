package org.example.mapper;

import org.example.datalayer.dto.*;
import org.example.domain.model.level.Level;
import org.example.domain.model.level.Room;
import org.example.domain.model.level.TileType;
import org.example.domain.model.entity.actor.Enemy;
import org.example.domain.model.entity.item.Item;
import org.example.domain.model.Position;

import java.util.*;
import java.util.stream.Collectors;

public class LevelMapper {

    private final EnemyMapper enemyMapper = new EnemyMapper();
    private final ItemMapper itemMapper = new ItemMapper();
    private final RoomMapper roomMapper = new RoomMapper();

    public LevelDTO toDTO(Level level) {
        LevelDTO dto = new LevelDTO();
        dto.setDepth(level.getDepth());
        dto.setWidth(level.getWidth());
        dto.setHeight(level.getHeight());

        // Тайлы
        Map<String, String> tilesMap = new HashMap<>();
        for (Map.Entry<Position, TileType> entry : level.getTiles().entrySet()) {
            String key = entry.getKey().getX() + "," + entry.getKey().getY();
            tilesMap.put(key, entry.getValue().name());
        }
        dto.setTiles(tilesMap);

        // Комнаты
        List<RoomDTO> roomDTOs = level.getRooms().stream()
                .map(roomMapper::toDTO)
                .collect(Collectors.toList());
        dto.setRooms(roomDTOs);

        // Враги
        List<EnemyDTO> enemyDTOs = level.getEnemies().stream()
                .map(enemyMapper::toDTO)
                .collect(Collectors.toList());
        dto.setEnemies(enemyDTOs);

        // Предметы
        List<ItemDTO> itemDTOs = level.getItems().stream()
                .map(itemMapper::toDTO)
                .collect(Collectors.toList());
        dto.setItems(itemDTOs);

        // Стартовая и конечная комнаты
        if (level.getStartRoom() != null) {
            dto.setStartRoom(roomMapper.toDTO(level.getStartRoom()));
        }
        if (level.getEndRoom() != null) {
            dto.setEndRoom(roomMapper.toDTO(level.getEndRoom()));
        }

        // Копируем матрицу ТУМАНЫ ВОЙНЫ в DTO
        // Матрица, уже пройденного пути
        dto.setExplored(level.getExploredMatrix());

        return dto;
    }

    public Level toDomain(LevelDTO dto) {
        Level level = Level.createEmpty(dto.getDepth(), dto.getWidth(), dto.getHeight());

        // Восстановление тайлов
        if (dto.getTiles() != null) {
            for (Map.Entry<String, String> entry : dto.getTiles().entrySet()) {
                String[] coords = entry.getKey().split(",");
                int x = Integer.parseInt(coords[0]);
                int y = Integer.parseInt(coords[1]);
                level.addTile(new Position(x, y), TileType.valueOf(entry.getValue()));
            }
        }

        // Восстановление комнат
        if (dto.getRooms() != null) {
            for (RoomDTO roomDTO : dto.getRooms()) {
                level.addRoom(roomMapper.toDomain(roomDTO));
            }
        }

        // Восстановление врагов
        if (dto.getEnemies() != null) {
            for (EnemyDTO enemyDTO : dto.getEnemies()) {
                Enemy enemy = enemyMapper.toDomain(enemyDTO);
                if (enemy != null) {
                    level.addEnemy(enemy);
                }
            }
        }

        // Восстановление предметов
        if (dto.getItems() != null) {
            for (ItemDTO itemDTO : dto.getItems()) {
                Item item = itemMapper.toDomain(itemDTO);
                if (item != null) {
                    level.addItem(item);
                }
            }
        }

        // Восстановление стартовой и конечной комнат
        if (dto.getStartRoom() != null) {
            level.setStartRoom(findRoomByDTO(level.getRooms(), dto.getStartRoom()));
        }
        if (dto.getEndRoom() != null) {
            level.setEndRoom(findRoomByDTO(level.getRooms(), dto.getEndRoom()));
        }

        // Восстановление матрицы ТУМАНЫ ВОЙНЫ из DTO
        // Матрица, уже пройденного пути
        if (dto.getExplored() != null) {
            level.setExploredMatrix(dto.getExplored());
        }

        return level;
    }

    private Room findRoomByDTO(List<Room> rooms, RoomDTO dto) {
        return rooms.stream()
                .filter(r -> r.getX() == dto.getX() && r.getY() == dto.getY()
                        && r.getWidth() == dto.getWidth() && r.getHeight() == dto.getHeight())
                .findFirst()
                .orElse(null);
    }
}
