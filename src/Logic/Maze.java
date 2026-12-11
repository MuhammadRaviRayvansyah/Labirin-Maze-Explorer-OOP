package logic;

import java.util.Arrays;

/**
 * MAZE SEMENTARA (dummy) milik B untuk tes GamePanel.
 * Nanti DITIMPA oleh Maze.java asli dari A.
 * Kontrak yang dipakai B: getRows(), getCols(), canMove(row, col, Direction), isFinish(row, col).
 * Labirin ini berbentuk ular (serpentine): perfect maze, start kiri atas, finish kanan bawah.
 */
public class Maze {
    private final int rows;
    private final int cols;
    // walls[row][col][direction.ordinal()] = true -> ada dinding
    private final boolean[][][] walls;

    public Maze(int rows, int cols) {
        this.rows = rows;
        this.cols = cols;
        this.walls = new boolean[rows][cols][4];

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Arrays.fill(walls[r][c], true);
            }
        }

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols - 1; c++) {
                carve(r, c, Direction.RIGHT);
            }
            if (r < rows - 1) {
                int edge = (r % 2 == 0) ? cols - 1 : 0;
                carve(r, edge, Direction.DOWN);
            }
        }
    }

    private void carve(int r, int c, Direction d) {
        int nr = r + d.getDRow();
        int nc = c + d.getDCol();
        walls[r][c][d.ordinal()] = false;
        walls[nr][nc][d.opposite().ordinal()] = false;
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public boolean canMove(int row, int col, Direction d) {
        if (row < 0 || row >= rows || col < 0 || col >= cols) {
            return false;
        }
        return !walls[row][col][d.ordinal()];
    }

    public boolean isFinish(int row, int col) {
        return row == rows - 1 && col == cols - 1;
    }
}