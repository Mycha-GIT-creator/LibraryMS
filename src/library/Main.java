package library;

import library.ui.MainWindow;
import library.util.Theme;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Apply theme before anything renders
        Theme.apply();

        SwingUtilities.invokeLater(() -> {
            try {
                // Try to use system font rendering
                System.setProperty("awt.useSystemAAFontSettings", "on");
                System.setProperty("swing.aatext", "true");
            } catch (Exception ignored) {}

            new MainWindow();
        });
    }
}
