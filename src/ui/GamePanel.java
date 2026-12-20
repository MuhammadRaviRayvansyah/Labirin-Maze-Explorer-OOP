package ui;

import entity.Finish;
import entity.GameEntity;
import entity.Player;
import entity.Start;
import logic.Cell;
import logic.Direction;
import logic.Maze;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.KeyStroke;

public class GamePanel extends JPanel {
    private static final int MARGIN = 10;

    private Maze maze;
    private final int cellSize;

    private Player player;
    private final List<GameEntity> entities = new ArrayList<>();

    private boolean controlsEnabled = true;
    private Runnable onFinish;
    private Runnable onMove;
    private Runnable onStep;

    public GamePanel(Maze maze, int cellSize) {
        this.cellSize = cellSize;
        setBackground(Color.WHITE);
        setFocusable(true);
        setupKeyBindings();
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentShown(ComponentEvent e) {
                requestFocusInWindow();
            }
        });
        setMaze(maze);
    }

    /** Pasang maze baru (dipakai saat mulai game / ganti level). */
    public void setMaze(Maze maze) {
        this.maze = maze;

        Start start = new Start(0, 0);
        Finish finish = new Finish(maze.getRows() - 1, maze.getCols() - 1);
        player = new Player(0, 0);

        entities.clear();
        entities.add(start);
        entities.add(finish);
        entities.add(player);

        controlsEnabled = true;
        setPreferredSize(new Dimension(
                maze.getCols() * cellSize + 2 * MARGIN,
                maze.getRows() * cellSize + 2 * MARGIN));
        revalidate();
        repaint();
    }

    /** Tombol Ulang: pemain kembali ke start, langkah jadi nol, kontrol aktif lagi. */
    public void resetGame() {
        player.reset(0, 0);
        controlsEnabled = true;
        repaint();
    }

    public Player getPlayer() {
        return player;
    }

    public void setControlsEnabled(boolean enabled) {
        this.controlsEnabled = enabled;
    }

    /** Dipanggil sekali saat pemain mencapai finish (GameFrame akan memakainya). */
    public void setOnFinish(Runnable onFinish) {
        this.onFinish = onFinish;
    }

    /** Dipanggil setiap kali pemain berhasil melangkah (untuk update label langkah). */
    public void setOnMove(Runnable onMove) {
        this.onMove = onMove;
    }

    /** Dipanggil setiap kali pemain bergerak tapi belum mencapai finish (untuk suara langkah). */
    public void setOnStep(Runnable onStep) {
        this.onStep = onStep;
    }

    // ---------- kontrol ----------

    private void setupKeyBindings() {
        bind(KeyEvent.VK_UP, Direction.UP);
        bind(KeyEvent.VK_W, Direction.UP);
        bind(KeyEvent.VK_DOWN, Direction.DOWN);
        bind(KeyEvent.VK_S, Direction.DOWN);
        bind(KeyEvent.VK_LEFT, Direction.LEFT);
        bind(KeyEvent.VK_A, Direction.LEFT);
        bind(KeyEvent.VK_RIGHT, Direction.RIGHT);
        bind(KeyEvent.VK_D, Direction.RIGHT);
    }

    private void bind(int keyCode, Direction d) {
        String name = "move-" + d.name() + "-" + keyCode;
        getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(keyCode, 0), name);
        getActionMap().put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                tryMove(d);
            }
        });
    }

    private void tryMove(Direction d) {
        if (!controlsEnabled) {
            return;
        }
        if (player.move(d, maze)) {
            repaint();
            boolean reachedFinish = maze.isFinish(player.getRow(), player.getCol());
            if (onMove != null) {
                onMove.run();
            }
            if (reachedFinish) {
                controlsEnabled = false;
                if (onFinish != null) {
                    onFinish.run();
                }
            } else if (onStep != null) {
                // suara langkah tidak diputar pada langkah terakhir agar tidak
                // bertabrakan dengan suara kemenangan
                onStep.run();
            }
        }
    }

    // ---------- gambar ----------

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.translate(MARGIN, MARGIN);

        drawWalls(g2);

        // polymorphism: satu perulangan, tiap entitas menggambar dirinya sendiri
        for (GameEntity e : entities) {
            e.render(g2, cellSize);
        }

        g2.dispose();
    }

    private void drawWalls(Graphics2D g2) {
        int tebal = Math.max(2, Math.min(4, cellSize / 12));
        g2.setColor(new Color(20, 20, 20));
        g2.setStroke(new BasicStroke(tebal, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

        // Gambar tiap dinding sekali saja supaya garis tidak dobel:
        // dinding atas & kiri tiap sel, plus sisi kanan/bawah hanya di kolom/baris terakhir.
        int rows = maze.getRows();
        int cols = maze.getCols();
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Cell cell = maze.getCell(r, c);
                int x = c * cellSize;
                int y = r * cellSize;

                if (cell.hasWall(Direction.UP)) {
                    g2.drawLine(x, y, x + cellSize, y);
                }
                if (cell.hasWall(Direction.LEFT)) {
                    g2.drawLine(x, y, x, y + cellSize);
                }
                if (c == cols - 1 && cell.hasWall(Direction.RIGHT)) {
                    g2.drawLine(x + cellSize, y, x + cellSize, y + cellSize);
                }
                if (r == rows - 1 && cell.hasWall(Direction.DOWN)) {
                    g2.drawLine(x, y + cellSize, x + cellSize, y + cellSize);
                }
            }
        }
    }
}