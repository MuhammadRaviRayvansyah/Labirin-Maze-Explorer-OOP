package logic;

/**
 * Kontrak pembangkit labirin.
 * step() mengerjakan satu langkah algoritma dan mengembalikan true bila
 * pembentukan labirin sudah selesai. Dipakai B untuk animasi pembentukan labirin.
 */
public interface MazeGenerator {

    /** Membentuk labirin utuh dari maze kosong secara langsung. */
    void generate(Maze maze);

    /**
     * Mengerjakan satu langkah pembentukan labirin.
     *
     * @return true bila pembentukan sudah selesai, false bila masih ada langkah lain
     */
    boolean step();
}
