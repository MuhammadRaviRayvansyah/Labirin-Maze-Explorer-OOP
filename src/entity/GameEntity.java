package entity;

import java.awt.Graphics;

/**
 * Kelas abstrak untuk semua objek yang tampil di labirin
 * (Player, Start, Finish). Subclass wajib mengimplementasikan render().
 */
public abstract class GameEntity {
    private int row;
    private int col;

    public GameEntity(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() {
        return row;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public int getCol() {
        return col;
    }

    public void setCol(int col) {
        this.col = col;
    }

    public void setPosition(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public abstract void render(Graphics g, int cellSize);
}