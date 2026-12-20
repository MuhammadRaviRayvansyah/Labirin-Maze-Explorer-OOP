package ui;

import audio.SoundManager;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.UIManager;

/**
 * Dialog modal hasil permainan dengan tombol pilihan.
 *
 * Dipakai sebagai pengganti JOptionPane.showOptionDialog agar bunyi klik
 * terdengar saat tombol ditekan (sebelum dialog ditutup).
 */
public class ResultDialog extends JDialog {
    private int choice = -1;

    public ResultDialog(Window owner, String title, String message, String... options) {
        super(owner, title, ModalityType.APPLICATION_MODAL);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JTextArea area = new JTextArea(message);
        area.setEditable(false);
        area.setFocusable(false);
        area.setOpaque(false);
        area.setBorder(BorderFactory.createEmptyBorder(14, 20, 10, 20));
        Font font = UIManager.getFont("Label.font");
        if (font != null) {
            area.setFont(font);
        }

        SoundManager sounds = SoundManager.getInstance();
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        JButton first = null;
        for (int i = 0; i < options.length; i++) {
            final int index = i;
            JButton button = new JButton(options[i]);
            sounds.attachClick(button);
            button.addActionListener(e -> {
                choice = index;
                dispose();
            });
            buttons.add(button);
            if (first == null) {
                first = button;
            }
        }

        setLayout(new BorderLayout());
        add(area, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        if (first != null) {
            getRootPane().setDefaultButton(first);
        }
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    /** Indeks tombol yang ditekan (mulai 0), atau -1 bila dialog ditutup. */
    public int getChoice() {
        return choice;
    }

    /** Tampilkan dialog secara modal dan kembalikan indeks tombol yang dipilih. */
    public static int show(Window owner, String title, String message, String... options) {
        ResultDialog dialog = new ResultDialog(owner, title, message, options);
        dialog.setVisible(true);
        return dialog.getChoice();
    }
}
