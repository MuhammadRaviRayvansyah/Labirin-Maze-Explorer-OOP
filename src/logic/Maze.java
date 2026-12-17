package logic;

/**
 * Representasi labirin berbentuk grid sel.
 * Titik start berada di pojok kiri atas (0, 0) dan finish di pojok kanan bawah
 * (rows - 1, cols - 1). Semua sel awalnya tertutup dinding di keempat sisinya.
 */
public class Maze {
    private final int rows;
    private final int cols;
    private final Cell[][] grid;

    public Maze(int rows, int cols) {
        if (rows <= 0 || cols <= 0) {
            throw new IllegalArgumentException("Ukuran labirin harus positif");
        }
        this.rows = rows;
        this.cols = cols;
        this.grid = new Cell[rows][cols];
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                grid[r][c] = new Cell(r, c);
            }
        }
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public Cell getCell(int row, int col) {
        return grid[row][col];
    }

    public Cell getStartCell() {
        return grid[0][0];
    }

    public Cell getFinishCell() {
        return grid[rows - 1][cols - 1];
    }

    /**
     * Membuka dinding di antara dua sel yang bertetangga (saling berbagi sisi).
     */
    public void removeWall(Cell cellA, Cell cellB) {
        if (cellA == null || cellB == null) {
            throw new IllegalArgumentException("Sel tidak boleh null");
        }
        int dr = cellB.getRow() - cellA.getRow();
        int dc = cellB.getCol() - cellA.getCol();

        if (dr == -1 && dc == 0) {
            cellA.setWall(Direction.UP, false);
            cellB.setWall(Direction.DOWN, false);
        } else if (dr == 1 && dc == 0) {
            cellA.setWall(Direction.DOWN, false);
            cellB.setWall(Direction.UP, false);
        } else if (dr == 0 && dc == -1) {
            cellA.setWall(Direction.LEFT, false);
            cellB.setWall(Direction.RIGHT, false);
        } else if (dr == 0 && dc == 1) {
            cellA.setWall(Direction.RIGHT, false);
            cellB.setWall(Direction.LEFT, false);
        } else {
            throw new IllegalArgumentException("Sel tidak bertetangga");
        }
    }

    /**
     * Mengecek apakah dari sel (row, col) bisa bergerak ke arah tertentu.
     * false bila di luar batas grid atau ada dinding pada arah tersebut.
     */
    public boolean canMove(int row, int col, Direction d) {
        if (row < 0 || row >= rows || col < 0 || col >= cols) {
            return false;
        }
        int nextRow = row + d.getDRow();
        int nextCol = col + d.getDCol();
        if (nextRow < 0 || nextRow >= rows || nextCol < 0 || nextCol >= cols) {
            return false;
        }
        return !grid[row][col].hasWall(d);
    }

    /** True bila (row, col) adalah titik finish (pojok kanan bawah). */
    public boolean isFinish(int row, int col) {
        return row == rows - 1 && col == cols - 1;
    }

    /** Reset status visited semua sel (dipakai generator / pengujian). */
    public void resetVisited() {
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                grid[r][c].setVisited(false);
            }
        }
    }
}
