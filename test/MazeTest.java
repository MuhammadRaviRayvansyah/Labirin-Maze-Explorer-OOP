import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

import logic.Difficulty;
import logic.Direction;
import logic.Maze;
import logic.MazeCatalog;
import logic.MazeMap;
import logic.MazeParser;

/**
 * Pengujian map statis (tanpa framework eksternal).
 *
 * Cara menjalankan (dari root proyek):
 *   javac -d out $(find src test -name "*.java")      // Linux/macOS
 *   javac -d out (Get-ChildItem src,test -Recurse -Filter *.java | % FullName)  // PowerShell
 *   java -cp out MazeTest
 *
 * Pemeriksaan:
 *  1. Setiap Difficulty punya tepat 3 map (nomor 1, 2, 3).
 *  2. Semua map valid menurut MazeParser dan ukurannya sesuai Difficulty.
 *  3. Dinding batas luar tertutup untuk semua map.
 *  4. Semua sel terjangkau dari start dan finish dapat dicapai (BFS).
 *  5. Ketiga map dalam satu difficulty saling berbeda.
 *  6. next() berputar 1 -> 2 -> 3 -> 1 dan selalu berbeda dari map sekarang.
 *  7. Layout tidak valid ditolak MazeParser.
 */
public class MazeTest {

    private static int total = 0;

    public static void main(String[] args) {
        try {
            // 1-2: jumlah map dan validitas konversi
            for (Difficulty level : Difficulty.values()) {
                List<MazeMap> maps = MazeCatalog.mapsFor(level);
                periksa("[" + level + "] memiliki 3 map", maps.size() == 3);

                Set<String> layouts = new HashSet<>();
                for (int i = 0; i < maps.size(); i++) {
                    MazeMap map = maps.get(i);
                    periksa("[" + level + "] nomor map " + (i + 1) + " = " + (i + 1),
                            map.getNumber() == i + 1);

                    Maze maze = MazeParser.toMaze(map);
                    periksa("[" + level + " " + map.getLabel() + "] ukuran grid sesuai difficulty",
                            maze.getRows() == level.getSize() && maze.getCols() == level.getSize());

                    periksa("[" + level + " " + map.getLabel() + "] dinding batas luar tertutup",
                            dindingBatasTertutup(maze));

                    periksa("[" + level + " " + map.getLabel() + "] semua sel terhubung dari start",
                            semuaSelTerjangkau(maze));

                    periksa("[" + level + " " + map.getLabel() + "] ada jalur start -> finish (BFS)",
                            adaJalurBFS(maze));

                    periksa("[" + level + " " + map.getLabel() + "] dinding Maze sesuai layout ASCII",
                            sesuaiLayout(maze, map.getLayout()));

                    layouts.add(String.join("\n", map.getLayout()));
                }
                periksa("[" + level + "] ketiga map saling berbeda", layouts.size() == 3);
            }

            // 6: next() berputar
            for (Difficulty level : Difficulty.values()) {
                MazeMap m1 = MazeCatalog.get(level, 1);
                MazeMap m2 = MazeCatalog.get(level, 2);
                MazeMap m3 = MazeCatalog.get(level, 3);
                periksa("[" + level + "] next(Map 1) = Map 2", MazeCatalog.next(m1) == m2);
                periksa("[" + level + "] next(Map 2) = Map 3", MazeCatalog.next(m2) == m3);
                periksa("[" + level + "] next(Map 3) = Map 1", MazeCatalog.next(m3) == m1);
                periksa("[" + level + "] next() selalu berbeda dari map sekarang",
                        MazeCatalog.next(m1) != m1
                                && MazeCatalog.next(m2) != m2
                                && MazeCatalog.next(m3) != m3);
            }

            // 7: layout tidak valid harus ditolak
            final MazeMap contoh = MazeCatalog.get(Difficulty.MUDAH, 1);

            harusGagal("dimensi salah ditolak", () ->
                    MazeParser.toMaze(new MazeMap(Difficulty.MUDAH, 1, new String[]{"###", "#.#", "###"})));

            harusGagal("tepi luar terbuka ditolak", () -> {
                String[] rusak = contoh.getLayout();
                rusak[0] = "." + rusak[0].substring(1);
                MazeParser.toMaze(new MazeMap(Difficulty.MUDAH, 1, rusak));
            });

            harusGagal("pilar genap-genap terbuka ditolak", () -> {
                String[] rusak = contoh.getLayout();
                rusak[2] = rusak[2].substring(0, 2) + "." + rusak[2].substring(3);
                MazeParser.toMaze(new MazeMap(Difficulty.MUDAH, 1, rusak));
            });

            harusGagal("sel yang bukan '.' ditolak", () -> {
                String[] rusak = contoh.getLayout();
                rusak[1] = rusak[1].substring(0, 1) + "#" + rusak[1].substring(2);
                MazeParser.toMaze(new MazeMap(Difficulty.MUDAH, 1, rusak));
            });

            harusGagal("karakter tidak dikenal ditolak", () -> {
                String[] rusak = contoh.getLayout();
                rusak[1] = rusak[1].substring(0, 2) + "X" + rusak[1].substring(3);
                MazeParser.toMaze(new MazeMap(Difficulty.MUDAH, 1, rusak));
            });

            harusGagal("map tanpa lorong (tidak terhubung) ditolak", () ->
                    MazeParser.toMaze(new MazeMap(Difficulty.MUDAH, 1, layoutTanpaLorong(10))));
        } catch (AssertionError e) {
            System.out.println("GAGAL: " + e.getMessage());
            System.out.println("ADA PENGUJIAN GAGAL.");
            System.exit(1);
        }

        System.out.println();
        System.out.println("SEMUA PENGUJIAN LULUS (" + total + " pemeriksaan).");
    }

    private static void periksa(String nama, boolean kondisi) {
        if (!kondisi) {
            throw new AssertionError(nama);
        }
        total++;
        System.out.println("OK  - " + nama);
    }

    private static void harusGagal(String nama, Runnable aksi) {
        boolean ditolak = false;
        try {
            aksi.run();
        } catch (IllegalArgumentException e) {
            ditolak = true;
        }
        periksa(nama, ditolak);
    }

    /** Layout berukuran benar tetapi semua dinding tertutup (tidak ada jalur). */
    private static String[] layoutTanpaLorong(int size) {
        int panjang = 2 * size + 1;
        String[] layout = new String[panjang];
        StringBuilder baris = new StringBuilder();
        for (int i = 0; i < panjang; i++) {
            baris.append('#');
        }
        for (int r = 0; r < panjang; r++) {
            layout[r] = baris.toString();
        }
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                int i = 2 * r + 1;
                layout[i] = layout[i].substring(0, 2 * c + 1) + "."
                        + layout[i].substring(2 * c + 2);
            }
        }
        return layout;
    }

    /** Bandingkan bukaan dinding pada Maze dengan karakter di antara sel pada layout. */
    private static boolean sesuaiLayout(Maze maze, String[] layout) {
        int size = maze.getRows();
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                if (c + 1 < size) {
                    boolean terbuka = layout[2 * r + 1].charAt(2 * c + 2) == '.';
                    if (maze.canMove(r, c, Direction.RIGHT) != terbuka
                            || maze.canMove(r, c + 1, Direction.LEFT) != terbuka) {
                        return false;
                    }
                }
                if (r + 1 < size) {
                    boolean terbuka = layout[2 * r + 2].charAt(2 * c + 1) == '.';
                    if (maze.canMove(r, c, Direction.DOWN) != terbuka
                            || maze.canMove(r + 1, c, Direction.UP) != terbuka) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    /** BFS dari (0,0) memakai canMove; true bila semua sel terjangkau. */
    private static boolean semuaSelTerjangkau(Maze maze) {
        int rows = maze.getRows();
        int cols = maze.getCols();
        boolean[][] seen = new boolean[rows][cols];
        Queue<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{0, 0});
        seen[0][0] = true;
        int terjangkau = 1;

        while (!queue.isEmpty()) {
            int[] cur = queue.poll();
            for (Direction d : Direction.values()) {
                if (!maze.canMove(cur[0], cur[1], d)) {
                    continue;
                }
                int nr = cur[0] + d.getDRow();
                int nc = cur[1] + d.getDCol();
                if (!seen[nr][nc]) {
                    seen[nr][nc] = true;
                    terjangkau++;
                    queue.add(new int[]{nr, nc});
                }
            }
        }
        return terjangkau == rows * cols;
    }

    /** BFS dari (0,0) ke finish memakai canMove. */
    private static boolean adaJalurBFS(Maze maze) {
        boolean[][] seen = new boolean[maze.getRows()][maze.getCols()];
        Queue<int[]> queue = new ArrayDeque<>();
        queue.add(new int[]{0, 0});
        seen[0][0] = true;

        while (!queue.isEmpty()) {
            int[] cur = queue.poll();
            int r = cur[0];
            int c = cur[1];
            if (maze.isFinish(r, c)) {
                return true;
            }
            for (Direction d : Direction.values()) {
                if (!maze.canMove(r, c, d)) {
                    continue;
                }
                int nr = r + d.getDRow();
                int nc = c + d.getDCol();
                if (!seen[nr][nc]) {
                    seen[nr][nc] = true;
                    queue.add(new int[]{nr, nc});
                }
            }
        }
        return false;
    }

    /** Pastikan tidak ada gerakan keluar grid dan dinding batas luar tertutup. */
    private static boolean dindingBatasTertutup(Maze maze) {
        int lastRow = maze.getRows() - 1;
        int lastCol = maze.getCols() - 1;
        for (int r = 0; r < maze.getRows(); r++) {
            if (maze.canMove(r, 0, Direction.LEFT) || maze.canMove(r, lastCol, Direction.RIGHT)) {
                return false;
            }
        }
        for (int c = 0; c < maze.getCols(); c++) {
            if (maze.canMove(0, c, Direction.UP) || maze.canMove(lastRow, c, Direction.DOWN)) {
                return false;
            }
        }
        return !maze.canMove(-1, 0, Direction.UP)
                && !maze.canMove(0, lastCol + 1, Direction.RIGHT);
    }
}
