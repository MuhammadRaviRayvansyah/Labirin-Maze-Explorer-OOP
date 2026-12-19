package logic;

/**
 * Satu map statis: identitas (tingkat kesulitan dan nomor) serta gambar
 * layout ASCII-nya. Objek ini immutable; layout disalin saat disimpan dan
 * saat diambil agar tidak bisa diubah dari luar.
 */
public final class MazeMap {
    private final Difficulty difficulty;
    private final int number;
    private final String[] layout;

    public MazeMap(Difficulty difficulty, int number, String[] layout) {
        if (difficulty == null) {
            throw new IllegalArgumentException("Difficulty tidak boleh null");
        }
        if (number < 1 || number > MazeCatalog.COUNT_PER_DIFFICULTY) {
            throw new IllegalArgumentException("Nomor map harus 1.." + MazeCatalog.COUNT_PER_DIFFICULTY);
        }
        if (layout == null || layout.length == 0) {
            throw new IllegalArgumentException("Layout map tidak boleh kosong");
        }
        this.difficulty = difficulty;
        this.number = number;
        this.layout = layout.clone();
    }

    public Difficulty getDifficulty() {
        return difficulty;
    }

    /** Nomor map pada tingkat kesulitannya (1..3). */
    public int getNumber() {
        return number;
    }

    /** Label tampilan, misalnya "Map 1". */
    public String getLabel() {
        return "Map " + number;
    }

    /** Salinan layout ASCII map. */
    public String[] getLayout() {
        return layout.clone();
    }

    /** Ukuran sisi grid sel (N x N) sesuai tingkat kesulitan. */
    public int getSize() {
        return difficulty.getSize();
    }
}
