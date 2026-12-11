package entity;

import java.awt.Color;
import java.awt.Graphics;

public class Start extends GameEntity {

    public Start(int row, int col) {
        super(row, col);
    }

    @Override
    public void render(Graphics g, int cellSize) {
        int pad = Math.max(2, cellSize / 6);
        int x = getCol() * cellSize + pad;
        int y = getRow() * cellSize + pad;
        int size = cellSize - 2 * pad;

        g.setColor(new Color(76, 175, 80));
        g.fillRect(x, y, size, size);
    }
}