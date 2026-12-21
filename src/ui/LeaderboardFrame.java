package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import java.awt.*;
import audio.Sound;
import audio.SoundManager;
import db.ScoreDAO;
import java.util.List;

public class LeaderboardFrame extends JFrame{
    private static final int LIMIT = 10;
    private ScoreDAO scoreDAO = new ScoreDAO();
    private JComboBox<String> cbLevel = new JComboBox<>(
        new String[]{"MUDAH", "SEDANG", "SULIT"}
    );
    private JComboBox<String> cbMap = new JComboBox<>(new String[]{"1", "2", "3"});
    private JTextField txtUsername = new JTextField(14);
    private JButton btnFilter = new JButton("Terapkan");
    private JButton btnHistory = new JButton("Riwayat Pemain");
    private JButton btnRefresh = new JButton("Refresh");
    private JButton btnClose = new JButton("Tutup");
    private String[] column = {
        "Peringkat / No", "Nama", "Level", "Map", "Waktu", "Langkah", "Skor"
    };

    private DefaultTableModel model = new DefaultTableModel(column, 0){
        @Override
        public boolean isCellEditable(int row, int col){
            return false;
        }
    };
    private JTable table = new JTable(model);
    private JLabel labelStatus = new JLabel(" ", SwingConstants.CENTER);
    private boolean modeRiwayat = false;
    private int requestId = 0;

    public LeaderboardFrame() {
        super("Maze Explorer - Leaderboard");

        //atas
        JPanel top = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        top.add(new JLabel("Level:"));
        top.add(cbLevel);
        top.add(new JLabel("Map:"));
        top.add(cbMap);
        top.add(btnFilter);
        top.add(new JLabel("Username: "));
        top.add(txtUsername);
        top.add(btnHistory);

        //tabel tengah
        table.setRowHeight(24);
        table.setFillsViewportHeight(true);
        table.getTableHeader().setReorderingAllowed(false);
        DefaultTableCellRenderer tengah = new DefaultTableCellRenderer();
        tengah.setHorizontalAlignment(SwingConstants.CENTER);
        for (int i : new int[]{0, 2, 3, 4, 5, 6}) {
            table.getColumnModel().getColumn(i).setCellRenderer(tengah);
        }
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));

        //bawah
        JPanel btn = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        btn.add(btnRefresh);
        btn.add(btnClose);
        JPanel bottom = new JPanel(new BorderLayout());
        labelStatus.setBorder(BorderFactory.createEmptyBorder(6, 8, 0, 8));
        bottom.add(labelStatus, BorderLayout.NORTH);
        bottom.add(btn, BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        //actionlistener
        SoundManager sounds = SoundManager.getInstance();
        sounds.attachTyping(txtUsername);
        sounds.attachClick(btnFilter);
        sounds.attachClick(btnHistory);
        sounds.attachClick(btnRefresh);
        sounds.attachClick(btnClose);
        btnFilter.addActionListener(e -> { modeRiwayat = false; muatData(); });
        cbMap.addActionListener(e -> { sounds.play(Sound.CLICK); modeRiwayat = false; muatData(); });
        cbLevel.addActionListener(e -> {
            sounds.play(Sound.CLICK);
            modeRiwayat = false;
            muatData();
        });
        btnHistory.addActionListener(e -> { modeRiwayat = true; muatData(); });
        btnRefresh.addActionListener(e -> muatData());
        btnClose.addActionListener(e -> dispose());
        txtUsername.addActionListener(e -> {
            sounds.play(Sound.CLICK);
            modeRiwayat = true;
            muatData();
        });

        setResizable(false);
        setSize(780, 440);
        setLocationRelativeTo(null);
        muatData();
    }

    private void muatData() {
        final boolean riwayat = modeRiwayat;
        final String level = (String) cbLevel.getSelectedItem();
        final String nama = txtUsername.getText().trim();
        final int nomorMap = cbMap.getSelectedIndex() + 1;

        if (riwayat && nama.isEmpty()) {
            model.setRowCount(0);
            labelStatus.setText("Isi username untuk melihat riwayat.");
            return;
        }

        final int id = ++requestId;
        labelStatus.setText("Memuat data...");

        new SwingWorker<List<Object[]>, Void>() {
            @Override
            protected List<Object[]> doInBackground() throws Exception {
                return riwayat ? scoreDAO.getHistory(nama)
                               : scoreDAO.getTopScores(level, nomorMap, LIMIT);
            }

            @Override
            protected void done() {
                if (id != requestId) {
                    return;
                }
                try {
                    isiTabel(get());
                    if (model.getRowCount() == 0) {
                        labelStatus.setText(riwayat
                                ? "Belum ada riwayat untuk \"" + nama + "\"."
                                : "Belum ada skor.");
                    } else {
                        labelStatus.setText(riwayat ? "Riwayat: " + nama
                                                  : "Top " + LIMIT + " - " + level + " - Map " + nomorMap);
                    }
                } catch (Exception ex) {
                    model.setRowCount(0);
                    labelStatus.setText("Tidak dapat terhubung ke database.");
                }
            }
        }.execute();
    }

    private void isiTabel(List<Object[]> data) {
        model.setRowCount(0);
        for (Object[] r : data) {
            model.addRow(new Object[]{
                r[0],
                r[1],
                r[2],
                r[3] == null ? "-" : r[3],
                GameFrame.formatTime((Integer) r[4]),
                r[5],
                r[6]
            });
        }
    }
}
