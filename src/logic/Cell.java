package logic;

/**
 * Satu sel pada grid labirin.
 * Menyimpan posisi (row, col) dan status empat dinding.
 * Semua atribut private, diakses lewat getter/setter (encapsulation).
 */
public class Cell {
    private final int row;
    private final int col;

    private boolean wallUp = true;
    private boolean wallDown = true;
    private boolean wallLeft = true;
    private boolean wallRight = true;

    public Cell(int row, int col) {
        this.row = row;
        this.col = col;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    /** Cek apakah sel ini punya dinding pada arah tertentu. */
    public boolean hasWall(Direction d) {
        switch (d) {
            case UP:    return wallUp;
            case DOWN:  return wallDown;
            case LEFT:  return wallLeft;
            default:    return wallRight;
        }
    }

    /** Pasang atau buka dinding sel ini pada arah tertentu. true = ada dinding. */
    public void setWall(Direction d, boolean wall) {
        switch (d) {
            case UP:    wallUp = wall;
                break;
            case DOWN:  wallDown = wall;
                break;
            case LEFT:  wallLeft = wall;
                break;
            case RIGHT: wallRight = wall;
                break;
        }
    }
}
