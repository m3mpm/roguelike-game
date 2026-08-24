package org.example.domain.gameplay;

import org.example.domain.model.Position;
import org.example.domain.model.entity.actor.Enemy;

import java.util.List;

public class MovementValidator {

    private MovementValidator() {
    }

    public static boolean isFreeByBounds(Position pos, int cols, int rows) {
        return pos.getX() >= 0 && pos.getX() < cols &&
                pos.getY() >= 0 && pos.getY() < rows;
    }

    public static boolean isFreeByWalls(Position pos, char[][] grid) {
        return grid[pos.getY()][pos.getX()] == '.';
    }

    public static boolean isFreeByEnemies(Position pos, List<Enemy> enemies) {
        for (Enemy enemy : enemies) {
            if (enemy.getPosition().getX() == pos.getX() && enemy.getPosition().getY() == pos.getY()) {
                return false;
            }
        }
        return true;
    }

}
