package org.example.domain.model.level;

import org.example.domain.model.utils.GameRandom;
import org.example.domain.model.utils.IRandom;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

public class BSPNode {
    private final Rectangle bounds;
    private BSPNode left;
    private BSPNode right;
    private Room room;

    private static final int MIN_ROOM_SIZE = 8;
    private static final int MAX_ROOM_SIZE = 12;

    private final IRandom gameRandom = GameRandom.getInstance();

    public BSPNode(Rectangle bounds) {
        this.bounds = bounds;
    }

    public boolean split() {
        if (left != null || right != null) return false;

        boolean canSplitHorizontal = bounds.height >= MIN_ROOM_SIZE * 2;
        boolean canSplitVertical = bounds.width >= MIN_ROOM_SIZE * 2;

        if (!canSplitHorizontal && !canSplitVertical) {
            return false;
        }

        boolean splitHorizontal;

        if (canSplitHorizontal && canSplitVertical) {
            // Если ширина больше высоты с коэффициентом, режем по вертикали (линия разреза идет сверху вниз, уменьшая ширину)
            if (bounds.width > bounds.height * 1.25) {
                splitHorizontal = false;
            }
            // Если высота больше ширины, режем по горизонтали (линия разреза идет слева направо)
            else if (bounds.height > bounds.width * 1.25) {
                splitHorizontal = true;
            }
            // Если секция близка к квадрату, выбираем случайное направление
            else {
                splitHorizontal = gameRandom.nextBoolean();
            }
        } else if (canSplitHorizontal) {
            splitHorizontal = true;
        } else {
            splitHorizontal = false;
        }

        if (splitHorizontal) {
            int range = bounds.height - MIN_ROOM_SIZE * 2;
            int splitOffset = (range > 0) ? gameRandom.nextInt(range) : 0;
            int splitY = bounds.y + MIN_ROOM_SIZE + splitOffset;

            Rectangle bounds1 = new Rectangle(bounds.x, bounds.y, bounds.width, splitY - bounds.y);
            Rectangle bounds2 = new Rectangle(bounds.x, splitY, bounds.width, bounds.y + bounds.height - splitY);

            left = new BSPNode(bounds1);
            right = new BSPNode(bounds2);
        } else {
            int range = bounds.width - MIN_ROOM_SIZE * 2;
            int splitOffset = (range > 0) ? gameRandom.nextInt(range) : 0;
            int splitX = bounds.x + MIN_ROOM_SIZE + splitOffset;

            Rectangle bounds1 = new Rectangle(bounds.x, bounds.y, splitX - bounds.x, bounds.height);
            Rectangle bounds2 = new Rectangle(splitX, bounds.y, bounds.x + bounds.width - splitX, bounds.height);

            left = new BSPNode(bounds1);
            right = new BSPNode(bounds2);
        }

        return true;
    }

    public void createRoom() {
        if (left != null || right != null) return;

        int roomWidth = (int) (bounds.width * 0.8);
        int roomHeight = (int) (bounds.height * 0.8);

        roomWidth = Math.max(roomWidth, MIN_ROOM_SIZE);
        roomHeight = Math.max(roomHeight, MIN_ROOM_SIZE);

        roomWidth = Math.min(roomWidth, MAX_ROOM_SIZE);
        roomHeight = Math.min(roomHeight, MAX_ROOM_SIZE);

        int maxX = bounds.width - roomWidth - 1;
        int maxY = bounds.height - roomHeight - 1;

        int roomX, roomY;
        if (maxX <= 0 || maxY <= 0) {
            roomX = bounds.x + (bounds.width - roomWidth) / 2;
            roomY = bounds.y + (bounds.height - roomHeight) / 2;
        } else {
            roomX = bounds.x + 1 + gameRandom.nextInt(maxX);
            roomY = bounds.y + 1 + gameRandom.nextInt(maxY);
        }

        room = new Room(roomX, roomY, roomWidth, roomHeight);
    }

    public List<BSPNode> getLeaves() {
        List<BSPNode> leaves = new ArrayList<>();
        if (isLeaf()) {
            leaves.add(this);
        } else {
            if (left != null) leaves.addAll(left.getLeaves());
            if (right != null) leaves.addAll(right.getLeaves());
        }
        return leaves;
    }

    public boolean isLeaf() {
        return left == null && right == null;
    }

    public Rectangle getBounds() {
        return bounds;
    }

    public BSPNode getLeft() {
        return left;
    }

    public BSPNode getRight() {
        return right;
    }

    public Room getRoom() {
        return room;
    }
}