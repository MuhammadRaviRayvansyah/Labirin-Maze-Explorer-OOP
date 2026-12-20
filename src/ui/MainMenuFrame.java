package ui;

import audio.Sound;
import audio.SoundManager;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import logic.Difficulty;
import logic.MazeMap;

public class MainMenuFrame extends JFrame {
    private final JTextField txtUsername = new JTextField(16);
    private final JComboBox<Difficulty> cbLevel = new JComboBox<>(Difficulty.values());

    public MainMenuFrame() {
        super("Maze Explorer");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        // tampilkan "MUDAH (10 x 10)" di combo box
        cbLevel.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Difficulty) {
                    Difficulty d = (Difficulty) value;
                    setText(d.name() + " (" + d.getSize() + " x " + d.getSize() + ")");
                }
                return this;
            }
        });

        JLabel title = new JLabel("MAZE EXPLORER", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 26f));

        cbLevel.addActionListener(e -> SoundManager.getInstance().play(Sound.CLICK));

        JButton btnStart = new JButton("Mulai");
        JButton btnLeaderboard = new JButton("Leaderboard");
        JButton btnExit = new JButton("Keluar");
        SoundManager sounds = SoundManager.getInstance();
        sounds.attachTyping(txtUsername);
        sounds.attachClick(btnStart);
        sounds.attachClick(btnLeaderboard);
        btnStart.addActionListener(e -> startGame());
        btnLeaderboard.addActionListener(e -> showLeaderboard());
        btnExit.addActionListener(e -> exitApplication());

        JPanel buttons = new JPanel(new GridLayout(3, 1, 0, 8));
        buttons.add(btnStart);
        buttons.add(btnLeaderboard);
        buttons.add(btnExit);

        JPanel content = new JPanel(new GridBagLayout());
        content.setBorder(BorderFactory.createEmptyBorder(24, 32, 24, 32));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 6, 6, 6);
        gc.fill = GridBagConstraints.HORIZONTAL;

        gc.gridx = 0; gc.gridy = 0; gc.gridwidth = 2;
        gc.insets = new Insets(0, 6, 18, 6);
        content.add(title, gc);

        gc.insets = new Insets(6, 6, 6, 6);
        gc.gridwidth = 1;
        gc.gridx = 0; gc.gridy = 1;
        content.add(new JLabel("Username"), gc);
        gc.gridx = 1;
        content.add(txtUsername, gc);

        gc.gridx = 0; gc.gridy = 2;
        content.add(new JLabel("Level"), gc);
        gc.gridx = 1;
        content.add(cbLevel, gc);

        gc.gridx = 0; gc.gridy = 3; gc.gridwidth = 2;
        gc.insets = new Insets(18, 6, 0, 6);
        content.add(buttons, gc);

        setContentPane(content);
        getRootPane().setDefaultButton(btnStart); // Enter = Mulai

        pack();
        setLocationRelativeTo(null);
    }

    private void startGame() {
        String username = txtUsername.getText().trim();
        if (username.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username tidak boleh kosong.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            txtUsername.requestFocusInWindow();
            return;
        }

        Difficulty level = (Difficulty) cbLevel.getSelectedItem();

        // Pilih tingkat kesulitan -> muncul pilihan 3 map statis untuk level tersebut.
        MapSelectionDialog mapDialog = new MapSelectionDialog(this, level);
        mapDialog.setVisible(true);
        MazeMap selectedMap = mapDialog.getSelectedMap();
        if (selectedMap == null) {
            return; // dibatalkan: tetap di menu utama
        }

        int cellSize = Math.max(12, 520 / level.getSize());

        GameFrame game = new GameFrame(username, selectedMap, cellSize);
        // menu muncul lagi saat jendela game ditutup (tombol Keluar atau tombol X)
        game.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                setVisible(true);
            }
        });

        setVisible(false);
        game.setVisible(true);
    }

    private void showLeaderboard() {
        new LeaderboardFrame().setVisible(true);
    }

    /** Putar bunyi klik dulu, beri jeda singkat agar terdengar, lalu keluar. */
    private void exitApplication() {
        SoundManager.getInstance().play(Sound.CLICK);
        Timer exitTimer = new Timer(140, e -> System.exit(0));
        exitTimer.setRepeats(false);
        exitTimer.start();
    }
}