package org.example.domain.model.level;

public enum TileType {
    WALL('#'),
    FLOOR('.'),
    DOOR('+'),
    EXIT('*');

    private final char symbol;

    TileType(char symbol) {
        this.symbol = symbol;
    }

    public char getSymbol() {
        return symbol;
    }
}