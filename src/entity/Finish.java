package entity;

import java.awt.Color;
import java.awt.Graphics;

public class Finish extends GameEntity {

    public Finish(int row, int col) {
        super(row, col);
    }

    @Override
    public void render(Graphics g, int cellSize) {
        int pad = Math.max(2, cellSize / 6);
        int x = getCol() * cellSize + pad;
        int y = getRow() * cellSize + pad;
        int size = cellSize - 2 * pad;

        g.setColor(new Color(244, 67, 54));
        g.fillRect(x, y, size, size);
    }
}