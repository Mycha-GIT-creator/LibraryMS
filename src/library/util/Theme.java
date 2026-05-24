package library.util;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

public class Theme {

    // Color Palette - Deep Navy / Gold Luxury theme
    public static final Color BG_PRIMARY     = new Color(13, 17, 31);
    public static final Color BG_SECONDARY   = new Color(22, 28, 48);
    public static final Color BG_CARD        = new Color(28, 36, 60);
    public static final Color BG_HOVER       = new Color(38, 50, 80);
    public static final Color ACCENT_GOLD    = new Color(212, 175, 55);
    public static final Color ACCENT_LIGHT   = new Color(240, 210, 100);
    public static final Color TEXT_PRIMARY   = new Color(230, 235, 255);
    public static final Color TEXT_SECONDARY = new Color(150, 165, 200);
    public static final Color TEXT_MUTED     = new Color(90, 105, 140);
    public static final Color SUCCESS        = new Color(72, 199, 142);
    public static final Color DANGER         = new Color(255, 99, 99);
    public static final Color WARNING        = new Color(255, 185, 50);
    public static final Color INFO           = new Color(99, 179, 237);
    public static final Color BORDER         = new Color(45, 58, 90);

    // Fonts
    public static final Font FONT_TITLE   = new Font("Georgia", Font.BOLD, 28);
    public static final Font FONT_HEADING = new Font("Georgia", Font.BOLD, 16);
    public static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_BOLD    = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_LABEL   = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_MONO    = new Font("Consolas", Font.PLAIN, 12);

    public static void apply() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        UIManager.put("Panel.background", BG_PRIMARY);
        UIManager.put("Label.foreground", TEXT_PRIMARY);
        UIManager.put("Label.background", BG_PRIMARY);
        UIManager.put("Button.background", ACCENT_GOLD);
        UIManager.put("Button.foreground", BG_PRIMARY);
        UIManager.put("TextField.background", BG_CARD);
        UIManager.put("TextField.foreground", TEXT_PRIMARY);
        UIManager.put("TextField.caretForeground", ACCENT_GOLD);
        UIManager.put("TextField.border", BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)));
        UIManager.put("ComboBox.background", BG_CARD);
        UIManager.put("ComboBox.foreground", TEXT_PRIMARY);
        UIManager.put("Table.background", BG_SECONDARY);
        UIManager.put("Table.foreground", TEXT_PRIMARY);
        UIManager.put("Table.gridColor", BORDER);
        UIManager.put("Table.selectionBackground", BG_HOVER);
        UIManager.put("Table.selectionForeground", ACCENT_GOLD);
        UIManager.put("TableHeader.background", BG_CARD);
        UIManager.put("TableHeader.foreground", ACCENT_GOLD);
        UIManager.put("ScrollPane.background", BG_PRIMARY);
        UIManager.put("ScrollBar.background", BG_SECONDARY);
        UIManager.put("ScrollBar.thumb", BG_HOVER);
        UIManager.put("ScrollBar.thumbHighlight", ACCENT_GOLD);
        UIManager.put("OptionPane.background", BG_SECONDARY);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
    }

    public static JButton createPrimaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(ACCENT_GOLD);
        btn.setForeground(BG_PRIMARY);
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent e) { btn.setBackground(ACCENT_LIGHT); }
            public void mouseExited(java.awt.event.MouseEvent e)  { btn.setBackground(ACCENT_GOLD); }
        });
        return btn;
    }

    public static JButton createDangerButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(DANGER);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        return btn;
    }

    public static JButton createSecondaryButton(String text) {
        JButton btn = new JButton(text);
        btn.setBackground(BG_HOVER);
        btn.setForeground(TEXT_PRIMARY);
        btn.setFont(FONT_BOLD);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        return btn;
    }

    public static JTextField createTextField() {
        JTextField tf = new JTextField();
        tf.setBackground(BG_CARD);
        tf.setForeground(TEXT_PRIMARY);
        tf.setCaretColor(ACCENT_GOLD);
        tf.setFont(FONT_BODY);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        return tf;
    }

    public static JComboBox<String> createComboBox(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setBackground(BG_CARD);
        cb.setForeground(TEXT_PRIMARY);
        cb.setFont(FONT_BODY);
        cb.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        return cb;
    }

    public static JLabel createLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setForeground(TEXT_SECONDARY);
        lbl.setFont(FONT_LABEL);
        return lbl;
    }

    public static JTextArea createTextArea() {
        JTextArea ta = new JTextArea();
        ta.setBackground(BG_CARD);
        ta.setForeground(TEXT_PRIMARY);
        ta.setCaretColor(ACCENT_GOLD);
        ta.setFont(FONT_BODY);
        ta.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        ta.setLineWrap(true);
        ta.setWrapStyleWord(true);
        return ta;
    }

    public static void styleTable(JTable table) {
        table.setBackground(BG_SECONDARY);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(BORDER);
        table.setSelectionBackground(BG_HOVER);
        table.setSelectionForeground(ACCENT_GOLD);
        table.setFont(FONT_BODY);
        table.setRowHeight(36);
        table.setShowGrid(true);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);
        table.getTableHeader().setFont(FONT_BOLD);
        table.getTableHeader().setBackground(BG_CARD);
        table.getTableHeader().setForeground(ACCENT_GOLD);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0,0,2,0,ACCENT_GOLD));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.LEFT);
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(new StripedRenderer());
        }
    }

    public static class StripedRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
            super.getTableCellRendererComponent(t, v, sel, foc, row, col);
            setFont(FONT_BODY);
            setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            if (sel) {
                setBackground(BG_HOVER);
                setForeground(ACCENT_GOLD);
            } else {
                setBackground(row % 2 == 0 ? BG_SECONDARY : new Color(25, 32, 54));
                setForeground(TEXT_PRIMARY);
            }
            return this;
        }
    }

    public static JPanel createCard(String title) {
        JPanel card = new JPanel();
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER, 1),
            BorderFactory.createEmptyBorder(16, 16, 16, 16)));
        return card;
    }
}
