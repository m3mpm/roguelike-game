package org.example.domain.model.level;

import org.example.domain.model.Position;

public class Corridor {
    private final Position start;
    private final Position end;
    private final boolean isHorizontal;
    private final int width;

    public Corridor(Position start, Position end, int width) {
        this.start = start;
        this.end = end;
        this.width = width;
        this.isHorizontal = start.getY() == end.getY();
    }

    public Position getStart() {
        return start;
    }

    public Position getEnd() {
        return end;
    }

    public boolean isHorizontal() {
        return isHorizontal;
    }

    public int getWidth() {
        return width;
    }

    public int getLength() {
        return isHorizontal
                ? Math.abs(end.getX() - start.getX())
                : Math.abs(end.getY() - start.getY());
    }
}
