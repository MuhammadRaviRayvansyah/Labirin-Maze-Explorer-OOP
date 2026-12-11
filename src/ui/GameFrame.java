package ui;

import java.awt.FlowLayout;
import java.awt.GridBagLayout;
import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import logic.Maze;

public class GameFrame extends JFrame {
    private final String username;
    private final String levelName;

    private final JLabel lblTime = new JLabel("Waktu: 00:00.0");
    private final JLabel lblSteps = new JLabel("Langkah: 0");

    private final GamePanel gamePanel;
    private final GameTimer timer;
    private Runnable onBackToMenu;

    public GameFrame(String username, String levelName, Maze maze, int cellSize) {
        super("Maze Explorer - " + levelName);
        this.username = username;
        this.levelName = levelName;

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

        // --- tengah: panel permainan (dibungkus supaya tetap di tengah) ---
        JPanel center = new JPanel(new GridBagLayout());
        center.add(gamePanel);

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
        add(center, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                timer.stop();
            }
        });

        pack();
        setLocationRelativeTo(null);

        // Langkah 4 nanti: timer baru dijalankan setelah animasi pembentukan labirin selesai.
        timer.start();
    }

    /** Dipakai MainMenuFrame untuk kembali ke menu. */
    public void setOnBackToMenu(Runnable onBackToMenu) {
        this.onBackToMenu = onBackToMenu;
    }

    private void updateSteps() {
        lblSteps.setText("Langkah: " + gamePanel.getPlayer().getSteps());
    }

    private void restartGame() {
        gamePanel.resetGame();
        updateSteps();
        lblTime.setText("Waktu: 00:00.0");
        timer.start();
    }

    private void backToMenu() {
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

        // TODO Langkah 5: hitung skor (ScoreCalculator) dan simpan (ScoreDAO.save lewat SwingWorker)

        String msg = "Selamat, " + username + "!\n\n"
                + "Level   : " + levelName + "\n"
                + "Waktu   : " + formatTime(ms) + "\n"
                + "Langkah : " + steps;
        Object[] options = {"Main Lagi", "Kembali ke Menu"};
        int choice = JOptionPane.showOptionDialog(this, msg, "Hasil Permainan",
                JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE,
                null, options, options[0]);

        if (choice == 0) {
            restartGame();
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