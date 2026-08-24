package org.example.mapper;

import org.example.datalayer.dto.RoomDTO;
import org.example.domain.model.level.Room;

public class RoomMapper {

    public RoomDTO toDTO(Room room) {
        return new RoomDTO(room.getX(), room.getY(), room.getWidth(), room.getHeight());
    }

    public Room toDomain(RoomDTO dto) {
        return new Room(dto.getX(), dto.getY(), dto.getWidth(), dto.getHeight());
    }
}