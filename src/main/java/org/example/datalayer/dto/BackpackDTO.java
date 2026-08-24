package org.example.datalayer.dto;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class BackpackDTO {
    private Map<String, List<ItemDTO>> items;  // ключ - ItemType.name()
    private int treasures;

    public BackpackDTO() {
        items = new HashMap<>();
    }

    public Map<String, List<ItemDTO>> getItems() {
        return items;
    }

    public void setItems(Map<String, List<ItemDTO>> items) {
        this.items = items;
    }

    public int getTreasures() {
        return treasures;
    }

    public void setTreasures(int treasures) {
        this.treasures = treasures;
    }
}
