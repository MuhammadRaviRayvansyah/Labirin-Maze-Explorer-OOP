package logic;

/**
 * DIFFICULTY SEMENTARA milik B untuk tes MainMenuFrame.
 * Nanti DITIMPA oleh Difficulty.java asli dari A.
 * Kontrak yang dipakai B: nilai MUDAH, SEDANG, SULIT dan getSize() (ukuran grid sisi x sisi).
 */
public enum Difficulty {
    MUDAH(10),
    SEDANG(20),
    SULIT(30);

    private final int size;

    Difficulty(int size) {
        this.size = size;
    }

    public int getSize() {
        return size;
    }
}