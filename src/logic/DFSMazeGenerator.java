package logic;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Random;

/**
 * Pembangkit labirin dengan algoritma Depth-First Search (DFS) iteratif.
 *
 * Alur:
 *  - mulai dari sel awal (kiri atas), tandai visited, masukkan ke Stack
 *  - urutan arah diacak dengan Collections.shuffle
 *  - pilih tetangga yang belum dikunjungi, buka dinding di antaranya, lalu push
 *  - bila tidak ada tetangga, pop dari stack (backtracking)
 *  - berhenti saat stack kosong
 *
 * Setiap pemanggilan step() hanya mengerjakan satu langkah, sehingga bisa
 * dijalankan bertahap untuk animasi.
 */
public class DFSMazeGenerator implements MazeGenerator {

    /** Satu bingkai di stack: sel dan sisa arah yang belum dicoba. */
    private static final class Frame {
        final Cell cell;
        final Deque<Direction> remaining;

        Frame(Cell cell, Random random) {
            this.cell = cell;
            List<Direction> dirs = new ArrayList<>();
            for (Direction d : Direction.values()) {
                dirs.add(d);
            }
            Collections.shuffle(dirs, random);
            this.remaining = new ArrayDeque<>(dirs);
        }
    }

    private Maze maze;
    private Deque<Frame> stack;
    private boolean done;
    private final Random random;

    /** Buat generator dengan seed acak dari waktu sistem. */
    public DFSMazeGenerator() {
        this(System.nanoTime());
    }

    /**
     * Buat generator dengan seed tertentu. Seed yang sama selalu menghasilkan
     * urutan pembentukan labirin yang sama (berguna untuk pengujian).
     */
    public DFSMazeGenerator(long seed) {
        this.random = new Random(seed);
    }

    /**
     * Siapkan generator untuk maze tertentu agar bisa dijalankan bertahap
     * lewat step(). Maze belum dibentuk (masih kosong) sampai step() dipanggil.
     */
    public DFSMazeGenerator(Maze maze) {
        this(System.nanoTime());
        begin(maze);
    }

    /** Siapkan generator bertahap dengan seed tertentu. */
    public DFSMazeGenerator(Maze maze, long seed) {
        this(seed);
        begin(maze);
    }

    private void begin(Maze maze) {
        if (maze == null) {
            throw new IllegalArgumentException("Maze tidak boleh null");
        }
        this.maze = maze;
        maze.resetVisited();

        stack = new ArrayDeque<>();
        if (maze.getRows() > 0 && maze.getCols() > 0) {
            Cell start = maze.getCell(0, 0);
            start.setVisited(true);
            stack.push(new Frame(start, random));
            done = false;
        } else {
            done = true;
        }
    }

    @Override
    public void generate(Maze maze) {
        begin(maze);
        while (!step()) {
            // kerjakan sampai selesai
        }
    }

    @Override
    public boolean step() {
        if (done || maze == null) {
            return true;
        }
        if (stack.isEmpty()) {
            done = true;
            return true;
        }

        Frame frame = stack.peek();
        Cell current = frame.cell;

        while (!frame.remaining.isEmpty()) {
            Direction d = frame.remaining.poll();
            int nextRow = current.getRow() + d.getDRow();
            int nextCol = current.getCol() + d.getDCol();

            if (nextRow < 0 || nextRow >= maze.getRows()
                    || nextCol < 0 || nextCol >= maze.getCols()) {
                continue;
            }

            Cell neighbor = maze.getCell(nextRow, nextCol);
            if (neighbor.isVisited()) {
                continue;
            }

            // pilih tetangga yang belum dikunjungi: buka dinding, tandai, push
            maze.removeWall(current, neighbor);
            neighbor.setVisited(true);
            stack.push(new Frame(neighbor, random));
            return false;
        }

        // tidak ada tetangga yang belum dikunjungi: backtrack
        stack.pop();
        if (stack.isEmpty()) {
            done = true;
            return true;
        }
        return false;
    }

    /** True bila proses pembentukan sudah selesai. */
    public boolean isDone() {
        return done;
    }
}
