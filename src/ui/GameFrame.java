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
import javax.swing.SwingWorker;
import javax.swing.Timer;

import audio.Sound;
import audio.SoundManager;
import db.ScoreCalculator;
import db.ScoreDAO;
import logic.Maze;
import logic.MazeCatalog;
import logic.MazeMap;
import logic.MazeParser;

/**
 * Jendela permainan Maze Explorer.
 *
 * Map yang dimainkan adalah map statis pilihan pemain ({@link MazeMap});
 * tidak ada pembentukan labirin saat runtime. Sebelum bermain, hitung mundur
 * 3-2-1 ditampilkan tanpa animasi, lalu kontrol dan timer aktif.
 *
 * Tombol di dalam permainan:
 *  - "Ulang"  : pemain kembali ke start dan langkah direset, waktu TIDAK direset.
 *  - "Keluar" : kembali ke menu utama.
 *
 * Setelah mencapai finish, modal hasil berisi:
 *  - "Main Lagi" : lanjut ke map berikutnya pada tingkat kesulitan yang sama.
 *  - "Ulang"     : ulangi map yang sama dengan timer baru.
 *  - "Keluar"    : kembali ke menu utama.
 */
public class GameFrame extends JFrame {
    private static final String CARD_COUNTDOWN = "countdown";
    private static final String CARD_GAME = "game";
    private static final int COUNTDOWN_FROM = 3;
    private static final int COUNTDOWN_DELAY_MS = 1000;

    private final String username;

    private MazeMap map;
    private Maze maze;
    private boolean roundFinished = false;

    private final JLabel lblTime = new JLabel("Waktu: 00:00.0");
    private final JLabel lblSteps = new JLabel("Langkah: 0");
    private final JLabel lblMap = new JLabel();

    private final GamePanel gamePanel;
    private final GameTimer timer;

    private final CardLayout centerCards = new CardLayout();
    private final JPanel centerPanel = new JPanel(centerCards);
    private final JLabel lblCountdown = new JLabel(String.valueOf(COUNTDOWN_FROM), SwingConstants.CENTER);
    private final Timer countdownTimer;
    private int countdownValue = COUNTDOWN_FROM;
    private boolean countingDown = false;

    public GameFrame(String username, MazeMap map, int cellSize) {
        if (username == null || map == null) {
            throw new IllegalArgumentException("Username dan map tidak boleh null");
        }
        this.username = username;
        this.map = map;
        this.maze = MazeParser.toMaze(map);

        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        gamePanel = new GamePanel(maze, cellSize);
        gamePanel.setOnMove(this::updateSteps);
        gamePanel.setOnStep(() -> SoundManager.getInstance().playStep());
        gamePanel.setOnFinish(this::handleFinish);

        timer = new GameTimer(ms -> lblTime.setText("Waktu: " + formatTime(ms)));
        countdownTimer = new Timer(COUNTDOWN_DELAY_MS, e -> tickCountdown());

        updateHeader();

        // --- bar atas ---
        JPanel top = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 6));
        top.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
        top.add(new JLabel("Pemain: " + username));
        top.add(new JLabel("Level: " + map.getDifficulty().name()));
        top.add(lblMap);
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
        JButton btnExit = new JButton("Keluar");
        btnRestart.setFocusable(false);
        btnExit.setFocusable(false);
        SoundManager.getInstance().attachClick(btnRestart);
        SoundManager.getInstance().attachClick(btnExit);
        btnRestart.addActionListener(e -> restartPressed());
        btnExit.addActionListener(e -> backToMenu());

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        bottom.add(btnRestart);
        bottom.add(btnExit);

        add(top, BorderLayout.NORTH);
        add(centerPanel, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                stopCountdown();
                timer.stop();
                SoundManager.getInstance().stopMusicAndVictory();
            }
        });

        setResizable(false);
        pack();
        setLocationRelativeTo(null);

        startCountdown();
    }

    private void updateHeader() {
        setTitle("Maze Explorer - " + map.getDifficulty().name() + " - " + map.getLabel());
        lblMap.setText("Map: " + map.getLabel());
    }

    // ---------- hitung mundur 3-2-1 ----------

    /** Tampilkan kartu hitung mundur 3-2-1 (tanpa animasi labirin), lalu mulai bermain. */
    private void startCountdown() {
        stopCountdown();
        countingDown = true;
        countdownValue = COUNTDOWN_FROM;
        lblCountdown.setText(String.valueOf(countdownValue));
        SoundManager.getInstance().play(Sound.COUNTDOWN);
        gamePanel.setControlsEnabled(false);
        centerCards.show(centerPanel, CARD_COUNTDOWN);
        countdownTimer.start();
    }

    private void tickCountdown() {
        countdownValue--;
        if (countdownValue > 0) {
            lblCountdown.setText(String.valueOf(countdownValue));
            SoundManager.getInstance().play(Sound.COUNTDOWN);
            return;
        }
        stopCountdown();
        SoundManager.getInstance().play(Sound.COUNTDOWN_GO);
        centerCards.show(centerPanel, CARD_GAME);
        gamePanel.repaint();
        gamePanel.setControlsEnabled(true);
        gamePanel.requestFocusInWindow();
        timer.start();
        SoundManager.getInstance().playMusic(Sound.BGM_GAMEPLAY);
    }

    private void stopCountdown() {
        countingDown = false;
        countdownTimer.stop();
    }

    // ---------- ronde & tombol ----------

    /** Mulai ronde baru pada map tertentu dengan timer dari nol dan hitung mundur. */
    private void startRound(MazeMap newMap) {
        stopCountdown();
        timer.stop();
        SoundManager.getInstance().stopMusicAndVictory();
        roundFinished = false;
        lblTime.setText("Waktu: 00:00.0");
        lblSteps.setText("Langkah: 0");

        map = newMap;
        maze = MazeParser.toMaze(newMap);
        updateHeader();
        gamePanel.setMaze(maze);
        startCountdown();
    }

    /**
     * Tombol "Ulang" di bar bawah.
     * Saat permainan berjalan: reset pemain ke start dan langkah ke 0, waktu
     * tetap berjalan (timer tidak disentuh). Saat ronde sudah selesai (modal
     * ditutup tanpa memilih): ulangi map yang sama dari awal.
     */
    private void restartPressed() {
        if (countingDown) {
            return;
        }
        if (roundFinished) {
            startRound(map);
        } else {
            gamePanel.resetGame();
            updateSteps();
            gamePanel.requestFocusInWindow();
        }
    }

    private void backToMenu() {
        stopCountdown();
        timer.stop();
        SoundManager.getInstance().stopMusicAndVictory();
        dispose(); // MainMenuFrame mendengarkan windowClosed lalu menampilkan menu lagi
    }

    private void updateSteps() {
        lblSteps.setText("Langkah: " + gamePanel.getPlayer().getSteps());
    }

    private void handleFinish() {
        roundFinished = true;
        long ms = timer.stop();
        SoundManager sounds = SoundManager.getInstance();
        sounds.stopMusic();
        sounds.play(Sound.VICTORY);
        lblTime.setText("Waktu: " + formatTime(ms));
        int steps = gamePanel.getPlayer().getSteps();
        final int skor = ScoreCalculator.hitung(maze.getRows(), ms, steps);
        final int waktu = (int) ms;
        final int langkah = steps;
        final int nomorMap = map.getNumber();
    final String level = map.getDifficulty().name();

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                new ScoreDAO().save(username, level, nomorMap, waktu, langkah, skor);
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
                + "Level   : " + map.getDifficulty().name() + "\n"
                + "Map     : " + map.getLabel() + "\n"
                + "Waktu   : " + formatTime(ms) + "\n"
                + "Langkah : " + steps;
        int choice = ResultDialog.show(this, "Hasil Permainan", msg,
                "Main Lagi", "Ulang", "Keluar");

        if (choice == 0) {
            startRound(MazeCatalog.next(map));
        } else if (choice == 1) {
            startRound(map);
        } else if (choice == 2) {
            backToMenu();
        }
        // choice == -1 (dialog ditutup): tetap di layar hasil; tombol "Ulang" mengulang map ini.
    }

    /** Format milidetik menjadi mm:ss.t */
    static String formatTime(long ms) {
        long minutes = ms / 60000;
        long seconds = (ms / 1000) % 60;
        long tenths = (ms / 100) % 10;
        return String.format("%02d:%02d.%d", minutes, seconds, tenths);
    }
}
