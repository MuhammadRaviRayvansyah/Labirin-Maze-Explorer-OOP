package logic;

/**
 * Tingkat kesulitan permainan, menentukan ukuran grid (sisi x sisi).
 * Ukuran ini usulan dan bisa diubah.
 */
public enum Difficulty {
    MUDAH(10),
    SEDANG(20),
    SULIT(30);

    private final int size;

    Difficulty(int size) {
        this.size = size;
    }

    /** Ukuran sisi grid (size x size). */
    public int getSize() {
        return size;
    }
}
