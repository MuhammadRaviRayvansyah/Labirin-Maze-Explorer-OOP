package logic;

import java.util.ArrayDeque;
import java.util.Queue;

/**
 * Mengubah layout ASCII dari {@link MazeMap} menjadi objek {@link Maze}
 * konkret (model dinding tipis). Layout divalidasi lebih dulu:
 *  - ukuran (2N + 1) x (2N + 1) dengan N = ukuran kesulitan,
 *  - hanya karakter '#' dan '.',
 *  - seluruh tepi luar dan pilar genap-genap adalah '#',
 *  - semua sel (2r + 1, 2c + 1) adalah '.',
 *  - seluruh sel dapat dijangkau dari start (0, 0) lewat lorong.
 */
public final class MazeParser {
    private static final char WALL = '#';
    private static final char OPEN = '.';

    private MazeParser() {
    }

    public static Maze toMaze(MazeMap map) {
        if (map == null) {
            throw new IllegalArgumentException("Map tidak boleh null");
        }
        String label = map.getDifficulty().name() + " " + map.getLabel();
        String[] layout = map.getLayout();
        int size = map.getSize();
        int panjang = 2 * size + 1;

        if (layout.length != panjang) {
            throw new IllegalArgumentException(label + ": jumlah baris " + layout.length
                    + ", seharusnya " + panjang);
        }
        for (int i = 0; i < panjang; i++) {
            String baris = layout[i];
            if (baris == null || baris.length() != panjang) {
                throw new IllegalArgumentException(label + ": baris " + i
                        + " harus sepanjang " + panjang);
            }
            for (int j = 0; j < panjang; j++) {
                char ch = baris.charAt(j);
                if (ch != WALL && ch != OPEN) {
                    throw new IllegalArgumentException(label + ": karakter tidak dikenal '"
                            + ch + "' di (" + i + "," + j + ")");
                }
                boolean tepi = i == 0 || j == 0 || i == panjang - 1 || j == panjang - 1;
                boolean pilar = i % 2 == 0 && j % 2 == 0;
                if ((tepi || pilar) && ch != WALL) {
                    throw new IllegalArgumentException(label + ": harus dinding '#' di ("
                            + i + "," + j + ")");
                }
                if (i % 2 == 1 && j % 2 == 1 && ch != OPEN) {
                    throw new IllegalArgumentException(label + ": sel harus '.', di ("
                            + i + "," + j + ")");
                }
            }
        }

        Maze maze = new Maze(size, size);
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                if (c + 1 < size && layout[2 * r + 1].charAt(2 * c + 2) == OPEN) {
                    maze.removeWall(maze.getCell(r, c), maze.getCell(r, c + 1));
                }
                if (r + 1 < size && layout[2 * r + 2].charAt(2 * c + 1) == OPEN) {
                    maze.removeWall(maze.getCell(r, c), maze.getCell(r + 1, c));
                }
            }
        }

        if (!semuaSelTerjangkau(maze)) {
            throw new IllegalArgumentException(label + ": ada sel yang tidak terhubung dari start");
        }
        return maze;
    }

    private static boolean semuaSelTerjangkau(Maze maze) {
        int rows = maze.getRows();
        int cols = maze.getCols();
        boolean[][] terlihat = new boolean[rows][cols];
        Queue<int[]> antrean = new ArrayDeque<>();
        antrean.add(new int[]{0, 0});
        terlihat[0][0] = true;
        int terjangkau = 1;

        while (!antrean.isEmpty()) {
            int[] cur = antrean.poll();
            for (Direction d : Direction.values()) {
                if (!maze.canMove(cur[0], cur[1], d)) {
                    continue;
                }
                int nr = cur[0] + d.getDRow();
                int nc = cur[1] + d.getDCol();
                if (!terlihat[nr][nc]) {
                    terlihat[nr][nc] = true;
                    terjangkau++;
                    antrean.add(new int[]{nr, nc});
                }
            }
        }
        return terjangkau == rows * cols;
    }
}
