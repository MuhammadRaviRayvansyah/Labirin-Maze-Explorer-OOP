package ui;

import audio.Sound;
import audio.SoundManager;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridLayout;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import logic.Difficulty;
import logic.MazeCatalog;
import logic.MazeMap;

/**
 * Dialog modal untuk memilih salah satu dari 3 map statis pada tingkat
 * kesulitan tertentu. Setiap map ditampilkan sebagai kartu berisi pratinjau
 * layout ASCII dan label "Map 1/2/3".
 */
public class MapSelectionDialog extends JDialog {
    private static final int PREVIEW_SIZE = 170;

    private static final Color CARD_BORDER = new Color(160, 160, 160);
    private static final Color CARD_HOVER = new Color(40, 90, 200);

    private MazeMap selectedMap;

    public MapSelectionDialog(Window owner, Difficulty difficulty) {
        super(owner, "Pilih Map - " + difficulty.name(), ModalityType.APPLICATION_MODAL);

        List<MazeMap> maps = MazeCatalog.mapsFor(difficulty);

        JLabel title = new JLabel("Pilih map untuk level " + difficulty.name(), SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        title.setBorder(BorderFactory.createEmptyBorder(16, 16, 10, 16));

        JPanel cards = new JPanel(new GridLayout(1, maps.size(), 12, 12));
        cards.setBorder(BorderFactory.createEmptyBorder(6, 16, 10, 16));
        for (MazeMap map : maps) {
            cards.add(new MapCard(map));
        }

        JButton btnCancel = new JButton("Batal");
        SoundManager.getInstance().attachClick(btnCancel);
        btnCancel.addActionListener(e -> {
            selectedMap = null;
            dispose();
        });
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 10));
        bottom.add(btnCancel);

        setLayout(new BorderLayout());
        add(title, BorderLayout.NORTH);
        add(cards, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
    }

    /** Map yang dipilih pemain, atau null bila dialog dibatalkan. */
    public MazeMap getSelectedMap() {
        return selectedMap;
    }

    private void choose(MazeMap map) {
        SoundManager.getInstance().play(Sound.CLICK);
        selectedMap = map;
        dispose();
    }

    /** Satu kartu pilihan: pratinjau map dan labelnya. */
    private final class MapCard extends JPanel {
        private final MazeMap map;

        MapCard(MazeMap map) {
            this.map = map;
            setLayout(new BorderLayout(0, 8));
            setBackground(new Color(248, 248, 248));
            setBorder(cardBorder(CARD_BORDER, 1));

            JLabel label = new JLabel(map.getLabel(), SwingConstants.CENTER);
            label.setFont(label.getFont().deriveFont(Font.BOLD, 15f));

            JComponent preview = new MapPreview(map);
            Cursor hand = Cursor.getPredefinedCursor(Cursor.HAND_CURSOR);
            setCursor(hand);
            label.setCursor(hand);
            preview.setCursor(hand);

            add(preview, BorderLayout.CENTER);
            add(label, BorderLayout.SOUTH);

            MouseAdapter click = new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    choose(MapCard.this.map);
                }

                @Override
                public void mouseEntered(MouseEvent e) {
                    setBorder(cardBorder(CARD_HOVER, 2));
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    setBorder(cardBorder(CARD_BORDER, 1));
                }
            };
            addMouseListener(click);
            preview.addMouseListener(click);
            label.addMouseListener(click);
        }
    }

    private static javax.swing.border.Border cardBorder(Color color, int tebal) {
        int padding = 9 - tebal; // total padding + garis tetap 9 px agar kartu tidak bergeser
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color, tebal),
                BorderFactory.createEmptyBorder(padding, padding, padding, padding));
    }

    /** Menggambar layout ASCII map sebagai pratinjau persegi. */
    private static final class MapPreview extends JComponent {
        private final String[] layout;

        MapPreview(MazeMap map) {
            this.layout = map.getLayout();
            setPreferredSize(new Dimension(PREVIEW_SIZE, PREVIEW_SIZE));
            setOpaque(true);
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int rows = layout.length;
            int cols = rows == 0 ? 0 : layout[0].length();
            if (rows == 0 || cols == 0) {
                return;
            }
            int cell = Math.max(1, Math.min(getWidth() / cols, getHeight() / rows));
            int offsetX = (getWidth() - cols * cell) / 2;
            int offsetY = (getHeight() - rows * cell) / 2;
            g.setColor(new Color(25, 25, 25));
            for (int r = 0; r < rows; r++) {
                String line = layout[r];
                for (int c = 0; c < line.length(); c++) {
                    if (line.charAt(c) == '#') {
                        g.fillRect(offsetX + c * cell, offsetY + r * cell, cell, cell);
                    }
                }
            }
        }
    }
}
