import java.util.ArrayDeque;
import java.util.Queue;

import logic.DFSMazeGenerator;
import logic.Difficulty;
import logic.Direction;
import logic.Maze;
import logic.MazeGenerator;

/**
 * Pengujian bagian A (logika inti dan algoritma DFS) tanpa framework eksternal.
 *
 * Cara menjalankan (dari root proyek):
 *   javac -d out $(find src test -name "*.java")      // Linux/macOS
 *   javac -d out (Get-ChildItem src,test -Recurse -Filter *.java | % FullName)  // PowerShell
 *   java -cp out MazeTest
 *
 * Pemeriksaan:
 *  1. Semua sel visited setelah generate().
 *  2. Jumlah dinding yang dibuka = jumlah sel - 1 (perfect maze).
 *  3. Ada jalur dari start ke finish (dicek dengan BFS).
 *  4. step() bekerja bertahap dan selesai dengan hasil yang sama.
 *  5. Dinding batas luar tetap tertutup dan sel tidak bisa keluar grid.
 *  6. Pengacakan: seed sama menghasilkan labirin sama; seed berbeda berbeda.
 */
public class MazeTest {

    private static int total = 0;

    public static void main(String[] args) {
        try {
            // 1-3: generate penuh untuk setiap tingkat kesulitan
            for (Difficulty level : Difficulty.values()) {
                int size = level.getSize();
                Maze maze = new Maze(size, size);
                MazeGenerator generator = new DFSMazeGenerator();
                generator.generate(maze);

                periksa("[" + level + "] semua sel visited", semuaSelVisited(maze));
                int dibuka = hitungDindingTerbuka(maze);
                int target = size * size - 1;
                periksa("[" + level + "] dinding terbuka = sel - 1 (" + dibuka + " == " + target + ")",
                        dibuka == target);
                periksa("[" + level + "] ada jalur start -> finish (BFS)", adaJalurBFS(maze));
                periksa("[" + level + "] dinding batas luar tertutup", dindingBatasTertutup(maze));

                // 4: step() bertahap
                Maze maze2 = new Maze(size, size);
                DFSMazeGenerator stepGen = new DFSMazeGenerator(maze2);
                int langkah = 0;
                while (!stepGen.step()) {
                    langkah++;
                }
                periksa("[" + level + "] step() bertahap selesai (" + langkah + " langkah)",
                        stepGen.isDone() && langkah > 0);
                periksa("[" + level + "] hasil step() = properti labirin valid",
                        semuaSelVisited(maze2)
                                && hitungDindingTerbuka(maze2) == target
                                && adaJalurBFS(maze2));
                periksa("[" + level + "] step() setelah selesai tetap true", stepGen.step());
            }

            // 5: pengacakan dengan seed
            Maze acak1 = new Maze(10, 10);
            new DFSMazeGenerator(12345L).generate(acak1);
            Maze acak2 = new Maze(10, 10);
            new DFSMazeGenerator(12345L).generate(acak2);
            Maze acak3 = new Maze(10, 10);
            new DFSMazeGenerator(54321L).generate(acak3);

            periksa("seed sama -> susunan dinding sama",
                    snapshot(acak1).equals(snapshot(acak2)));
            periksa("seed berbeda -> susunan dinding berbeda",
                    !snapshot(acak1).equals(snapshot(acak3)));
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

    private static boolean semuaSelVisited(Maze maze) {
        for (int r = 0; r < maze.getRows(); r++) {
            for (int c = 0; c < maze.getCols(); c++) {
                if (!maze.getCell(r, c).isVisited()) {
                    return false;
                }
            }
        }
        return true;
    }

    /** Rekam susunan dinding labirin sebagai string untuk membandingkan dua hasil. */
    private static String snapshot(Maze maze) {
        StringBuilder sb = new StringBuilder();
        for (int r = 0; r < maze.getRows(); r++) {
            for (int c = 0; c < maze.getCols(); c++) {
                for (Direction d : Direction.values()) {
                    sb.append(maze.canMove(r, c, d) ? '1' : '0');
                }
            }
        }
        return sb.toString();
    }

    /** Hitung dinding internal yang dibuka (pasangan kanan dan bawah tiap sel). */
    private static int hitungDindingTerbuka(Maze maze) {
        int count = 0;
        for (int r = 0; r < maze.getRows(); r++) {
            for (int c = 0; c < maze.getCols(); c++) {
                if (c + 1 < maze.getCols() && maze.canMove(r, c, Direction.RIGHT)) {
                    count++;
                }
                if (r + 1 < maze.getRows() && maze.canMove(r, c, Direction.DOWN)) {
                    count++;
                }
            }
        }
        return count;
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

    /** Pastikan tidak ada gerakan keluar grid dan sel pojok tidak punya dinding keluar. */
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
        // keluar grid dari mana pun harus false
        return !maze.canMove(-1, 0, Direction.UP)
                && !maze.canMove(0, lastCol + 1, Direction.RIGHT);
    }
}
