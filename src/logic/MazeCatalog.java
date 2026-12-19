package logic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Katalog 9 map statis: masing-masing tingkat kesulitan memiliki 3 map
 * (Map 1, Map 2, Map 3) yang berbeda. Tidak ada pembuatan map acak saat
 * runtime; layout berasal dari konstanta di {@link MazeLayouts}.
 */
public final class MazeCatalog {
    /** Jumlah map untuk setiap tingkat kesulitan. */
    public static final int COUNT_PER_DIFFICULTY = 3;

    private static final List<MazeMap> MAPS = buildCatalog();

    private MazeCatalog() {
    }

    private static List<MazeMap> buildCatalog() {
        List<MazeMap> maps = new ArrayList<>();
        addMaps(maps, Difficulty.MUDAH,
                MazeLayouts.MUDAH_1, MazeLayouts.MUDAH_2, MazeLayouts.MUDAH_3);
        addMaps(maps, Difficulty.SEDANG,
                MazeLayouts.SEDANG_1, MazeLayouts.SEDANG_2, MazeLayouts.SEDANG_3);
        addMaps(maps, Difficulty.SULIT,
                MazeLayouts.SULIT_1, MazeLayouts.SULIT_2, MazeLayouts.SULIT_3);
        return Collections.unmodifiableList(maps);
    }

    private static void addMaps(List<MazeMap> target, Difficulty difficulty, String[]... layouts) {
        for (int i = 0; i < layouts.length; i++) {
            target.add(new MazeMap(difficulty, i + 1, layouts[i]));
        }
    }

    /** Daftar 3 map untuk tingkat kesulitan tertentu (Map 1, 2, 3). */
    public static List<MazeMap> mapsFor(Difficulty difficulty) {
        if (difficulty == null) {
            throw new IllegalArgumentException("Difficulty tidak boleh null");
        }
        List<MazeMap> hasil = new ArrayList<>();
        for (MazeMap map : MAPS) {
            if (map.getDifficulty() == difficulty) {
                hasil.add(map);
            }
        }
        return Collections.unmodifiableList(hasil);
    }

    /** Ambil map berdasarkan tingkat kesulitan dan nomor (1..3). */
    public static MazeMap get(Difficulty difficulty, int number) {
        if (number < 1 || number > COUNT_PER_DIFFICULTY) {
            throw new IllegalArgumentException("Nomor map harus 1.." + COUNT_PER_DIFFICULTY);
        }
        return mapsFor(difficulty).get(number - 1);
    }

    /**
     * Map berikutnya pada tingkat kesulitan yang sama dengan siklus
     * 1 -> 2 -> 3 -> 1. Hasilnya selalu berbeda dari map saat ini.
     */
    public static MazeMap next(MazeMap current) {
        if (current == null) {
            throw new IllegalArgumentException("Map tidak boleh null");
        }
        int nextNumber = current.getNumber() % COUNT_PER_DIFFICULTY + 1;
        return get(current.getDifficulty(), nextNumber);
    }
}
