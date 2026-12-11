package app;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import ui.MainMenuFrame;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // pakai tampilan bawaan Swing kalau gagal
        }
        SwingUtilities.invokeLater(() -> new MainMenuFrame().setVisible(true));
    }
}