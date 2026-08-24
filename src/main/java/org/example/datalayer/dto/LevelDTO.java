package org.example.datalayer.dto;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LevelDTO {
    private int depth;
    private int width, height;
    private List<RoomDTO> rooms;
    private List<EnemyDTO> enemies;
    private List<ItemDTO> items;
    private Map<String, String> tiles;
    private RoomDTO startRoom;
    private RoomDTO endRoom;
    private boolean[][] explored;

    public LevelDTO() {
        tiles = new HashMap<>();
        rooms = new ArrayList<>();
        enemies = new ArrayList<>();
        items = new ArrayList<>();
    }

    public Map<String, String> getTiles() {
        return tiles;
    }

    public void setTiles(Map<String, String> tiles) {
        this.tiles = tiles;
    }

    public RoomDTO getEndRoom() {
        return endRoom;
    }

    public void setEndRoom(RoomDTO endRoom) {
        this.endRoom = endRoom;
    }

    public RoomDTO getStartRoom() {
        return startRoom;
    }

    public void setStartRoom(RoomDTO startRoom) {
        this.startRoom = startRoom;
    }

    public List<ItemDTO> getItems() {
        return items;
    }

    public List<EnemyDTO> getEnemies() {
        return enemies;
    }

    public List<RoomDTO> getRooms() {
        return rooms;
    }

    public int getHeight() {
        return height;
    }

    public int getWidth() {
        return width;
    }

    public int getDepth() {
        return depth;
    }

    public void setItems(List<ItemDTO> items) {
        this.items = items;
    }

    public void setEnemies(List<EnemyDTO> enemies) {
        this.enemies = enemies;
    }

    public void setRooms(List<RoomDTO> rooms) {
        this.rooms = rooms;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public void setDepth(int depth) {
        this.depth = depth;
    }

    public boolean[][] getExplored() {
        return explored;
    }

    public void setExplored(boolean[][] explored) {
        this.explored = explored;
    }
}
