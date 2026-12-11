package entity;

import java.awt.Color;
import java.awt.Graphics;

import logic.Direction;
import logic.Maze;

public class Player extends GameEntity implements Movable {
    private int steps;

    public Player(int row, int col) {
        super(row, col);
        this.steps = 0;
    }

    @Override
    public boolean move(Direction d, Maze maze) {
        if (!maze.canMove(getRow(), getCol(), d)) {
            return false;
        }
        setPosition(getRow() + d.getDRow(), getCol() + d.getDCol());
        steps++;
        return true;
    }

    public int getSteps() {
        return steps;
    }

    public void reset(int startRow, int startCol) {
        setPosition(startRow, startCol);
        steps = 0;
    }

    @Override
    public void render(Graphics g, int cellSize) {
        int pad = Math.max(2, cellSize / 5);
        int x = getCol() * cellSize + pad;
        int y = getRow() * cellSize + pad;
        int size = cellSize - 2 * pad;

        g.setColor(new Color(33, 150, 243));
        g.fillOval(x, y, size, size);
        g.setColor(Color.WHITE);
        g.drawOval(x, y, size, size);
    }
}