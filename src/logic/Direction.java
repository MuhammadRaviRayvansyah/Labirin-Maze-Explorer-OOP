package logic;

/**
 * Arah gerak di grid labirin.
 * Dipakai bersama oleh A (Maze.canMove) dan B (Movable.move).
 * Sebaiknya file ini dimiliki A di package logic.
 */
public enum Direction {
    UP(-1, 0),
    DOWN(1, 0),
    LEFT(0, -1),
    RIGHT(0, 1);

    private final int dRow;
    private final int dCol;

    Direction(int dRow, int dCol) {
        this.dRow = dRow;
        this.dCol = dCol;
    }

    public int getDRow() {
        return dRow;
    }

    public int getDCol() {
        return dCol;
    }

    public Direction opposite() {
        switch (this) {
            case UP:    return DOWN;
            case DOWN:  return UP;
            case LEFT:  return RIGHT;
            default:    return LEFT;
        }
    }
}