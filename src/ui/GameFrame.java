package ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

import db.ScoreCalculator;
import db.ScoreDAO;
import logic.DFSMazeGenerator;
import logic.Maze;

public class GameFrame extends JFrame {
    private static final String CARD_COUNTDOWN = "countdown";
    private static final String CARD_GAME = "game";

    private final String username;
    private final String levelName;
    private final int gridRows;
    private final int gridCols;
    private final int cellSize;

    private final JLabel lblTime = new JLabel("Waktu: 00:00.0");
    private final JLabel lblSteps = new JLabel("Langkah: 0");

    private final GamePanel gamePanel;
    private final GameTimer timer;
    private Runnable onBackToMenu;

    private final CardLayout centerCards = new CardLayout();
    private final JPanel centerPanel = new JPanel(centerCards);
    private final JLabel lblCountdown = new JLabel("3", SwingConstants.CENTER);

    private volatile boolean animating = true;
    private volatile boolean windowClosed = false;
    private volatile int roundId = 0;
    private Thread animationThread;

    public GameFrame(String username, String levelName, Maze maze, int cellSize) {
        super("Maze Explorer - " + levelName);
        this.username = username;
        this.levelName = levelName;
        this.gridRows = maze.getRows();
        this.gridCols = maze.getCols();
        this.cellSize = cellSize;

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        gamePanel = new GamePanel(maze, cellSize);
        gamePanel.setOnMove(this::updateSteps);
        gamePanel.setOnFinish(this::handleFinish);

        timer = new GameTimer(ms -> lblTime.setText("Waktu: " + formatTime(ms)));

        // --- bar atas ---
        JPanel top = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 6));
        top.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        top.add(new JLabel("Pemain: " + username));
        top.add(new JLabel("Level: " + levelName));
        top.add(lblTime);
        top.add(lblSteps);

        // --- tengah: kartu hitung mundur & panel permainan ---
        lblCountdown.setFont(lblCountdown.getFont().deriveFont(Font.BOLD, 72f));
        JPanel countdownPanel = new JPanel(new GridBagLayout());
        countdownPanel.add(lblCountdown);
        centerPanel.add(countdownPanel, CARD_COUNTDOWN);
        centerPanel.add(gamePanel, CARD_GAME);

        // --- bar bawah: tombol ---
        JButton btnRestart = new JButton("Ulang");
        JButton btnMenu = new JButton("Kembali ke Menu");
        btnRestart.setFocusable(false);
        btnMenu.setFocusable(false);
        btnRestart.addActionListener(e -> restartGame());
        btnMenu.addActionListener(e -> backToMenu());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        bottom.add(btnRestart);
        bottom.add(btnMenu);

        add(top, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                windowClosed = true;
                stopAnimation();
                timer.stop();
            }
        });

        pack();
        setLocationRelativeTo(null);

        // Maze masih kosong (semua dinding tertutup). Bentuk labirin lewat
        // animasi thread; timer & kontrol baru aktif setelah selesai.
        startMazeAnimation(maze);
    }

    /**
     * Jalankan hitung mundur 3-2-1 sambil membentuk labirin secara tersembunyi
     * di thread terpisah. Labirin baru ditampilkan setelah hitung mundur selesai.
     */
    private void startMazeAnimation(Maze maze) {
        animating = true;
        final int myRound = ++roundId;
        gamePanel.setControlsEnabled(false);
        lblCountdown.setText("3");
        centerCards.show(centerPanel, CARD_COUNTDOWN);

        final DFSMazeGenerator generator = new DFSMazeGenerator(maze);

        animationThread = new Thread(() -> {
            try {
                for (int detik = 3; detik >= 1; detik--) {
                    final int angka = detik;
                    SwingUtilities.invokeLater(() -> {
                        if (!windowClosed && myRound == roundId) {
                            lblCountdown.setText(String.valueOf(angka));
                        }
                    });

                    // Pakai waktu satu detik ini untuk menjalankan step() diam-diam.
                    long batas = System.nanoTime() + 1_000_000_000L;
                    while (!generator.isDone() && System.nanoTime() < batas) {
                        generator.step();
                        Thread.sleep(5);
                    }
                    long sisaMs = (batas - System.nanoTime()) / 1_000_000L;
                    if (sisaMs > 0) {
                        Thread.sleep(sisaMs);
                    }
                }

                // Pastikan labirin selesai dibentuk sebelum ditampilkan.
                while (!generator.step()) {
                    // lanjut sampai selesai (tetap tersembunyi)
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }

            SwingUtilities.invokeLater(() -> {
                if (windowClosed || myRound != roundId) {
                    return;
                }
                animating = false;
                centerCards.show(centerPanel, CARD_GAME);
                gamePanel.repaint();
                gamePanel.setControlsEnabled(true);
                gamePanel.requestFocusInWindow();
                timer.start();
            });
        }, "maze-animation");
        animationThread.setDaemon(true);
        animationThread.start();
    }

    private void stopAnimation() {
        roundId++;
        animating = false;
        Thread t = animationThread;
        if (t != null) {
            t.interrupt();
            animationThread = null;
        }
    }

    /** Ronde baru: buat labirin acak baru lalu jalankan countdown + pembentukannya. */
    private void startNewRound() {
        stopAnimation();
        timer.stop();
        lblTime.setText("Waktu: 00:00.0");
        lblSteps.setText("Langkah: 0");

        Maze mazeBaru = new Maze(gridRows, gridCols);
        gamePanel.setMaze(mazeBaru);
        startMazeAnimation(mazeBaru);
    }

    /** Dipakai MainMenuFrame untuk kembali ke menu. */
    public void setOnBackToMenu(Runnable onBackToMenu) {
        this.onBackToMenu = onBackToMenu;
    }

    private void updateSteps() {
        lblSteps.setText("Langkah: " + gamePanel.getPlayer().getSteps());
    }

    private void restartGame() {
        if (animating) {
            return;
        }
        gamePanel.resetGame();
        updateSteps();
        lblTime.setText("Waktu: 00:00.0");
        timer.start();
    }

    private void backToMenu() {
        stopAnimation();
        timer.stop();
        dispose();
        if (onBackToMenu != null) {
            onBackToMenu.run();
        }
    }

    private void handleFinish() {
        long ms = timer.stop();
        lblTime.setText("Waktu: " + formatTime(ms));
        int steps = gamePanel.getPlayer().getSteps();
        final int skor = ScoreCalculator.hitung(gridRows, ms, steps);
        final int waktu = (int) ms;
        final int langkah = steps;

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                new ScoreDAO().save(username, levelName, waktu, langkah, skor);
                return null;
            }

            @Override
            protected void done() {
                try {
                    get();
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(GameFrame.this,
                            "Skor tidak tersimpan: database tidak dapat dihubungi.",
                            "Peringatan", JOptionPane.WARNING_MESSAGE);
                }
            }
        }.execute();

        String msg = "Selamat, " + username + "!\n\n"
                + "Level   : " + levelName + "\n"
                + "Waktu   : " + formatTime(ms) + "\n"
                + "Langkah : " + steps;
        Object[] options = {"Main Lagi", "Kembali ke Menu"};
        int choice = JOptionPane.showOptionDialog(this, msg, "Hasil Permainan",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
                null, options, options[0]);

        if (choice == 0) {
            startNewRound();
        } else if (choice == 1) {
            backToMenu();
        }
        // choice == -1 (dialog ditutup): diam di layar hasil, pemain bisa pakai tombol Ulang
    }

    /** Format milidetik menjadi mm:ss.t */
    static String formatTime(long ms) {
        long minutes = ms / 60000;
        long seconds = (ms / 1000) % 60;
        long tenths = (ms / 100) % 10;
        return String.format("%02d:%02d.%d", minutes, seconds, tenths);
    }
}