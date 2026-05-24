package library.ui;

import library.dao.LibraryDAO;
import library.model.BorrowRecord;
import library.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class DashboardPanel extends JPanel {

    private LibraryDAO dao = LibraryDAO.getInstance();
    private JLabel totalBooksVal, totalMembersVal, activeBorrowsVal, overdueVal, availableVal;

    public DashboardPanel() {
        setBackground(Theme.BG_PRIMARY);
        setLayout(new BorderLayout(0, 24));
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        build();
    }

    private void build() {
        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BG_PRIMARY);

        JLabel title = new JLabel("Library Dashboard");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.ACCENT_GOLD);

        JLabel subtitle = new JLabel("Welcome back, Librarian · " + java.time.LocalDate.now().toString());
        subtitle.setFont(Theme.FONT_BODY);
        subtitle.setForeground(Theme.TEXT_SECONDARY);

        JPanel titlePanel = new JPanel();
        titlePanel.setBackground(Theme.BG_PRIMARY);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(4));
        titlePanel.add(subtitle);
        header.add(titlePanel, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        // Stats Row
        JPanel statsRow = new JPanel(new GridLayout(1, 5, 16, 0));
        statsRow.setBackground(Theme.BG_PRIMARY);

        totalBooksVal    = new JLabel("0");
        totalMembersVal  = new JLabel("0");
        activeBorrowsVal = new JLabel("0");
        overdueVal       = new JLabel("0");
        availableVal     = new JLabel("0");

        statsRow.add(createStatCard("📚", "Total Books", totalBooksVal, Theme.ACCENT_GOLD));
        statsRow.add(createStatCard("👥", "Members", totalMembersVal, Theme.INFO));
        statsRow.add(createStatCard("📖", "Active Borrows", activeBorrowsVal, Theme.SUCCESS));
        statsRow.add(createStatCard("⚠️", "Overdue", overdueVal, Theme.DANGER));
        statsRow.add(createStatCard("✅", "Available", availableVal, Theme.SUCCESS));

        add(statsRow, BorderLayout.CENTER);

        // Bottom section: recent activity
        JPanel bottom = new JPanel(new GridLayout(1, 2, 16, 0));
        bottom.setBackground(Theme.BG_PRIMARY);
        bottom.add(buildRecentBorrows());
        bottom.add(buildGenreBreakdown());
        add(bottom, BorderLayout.SOUTH);

        refresh();
    }

    private JPanel createStatCard(String icon, String label, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel();
        card.setBackground(Theme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        iconLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        valueLabel.setFont(new Font("Georgia", Font.BOLD, 36));
        valueLabel.setForeground(accentColor);
        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(label);
        lbl.setFont(Theme.FONT_SMALL);
        lbl.setForeground(Theme.TEXT_MUTED);
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(iconLabel);
        card.add(Box.createVerticalStrut(8));
        card.add(valueLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(lbl);
        return card;
    }

    private JPanel buildRecentBorrows() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Theme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        JLabel heading = new JLabel("Recent Borrow Activity");
        heading.setFont(Theme.FONT_HEADING);
        heading.setForeground(Theme.TEXT_PRIMARY);
        card.add(heading, BorderLayout.NORTH);

        JPanel list = new JPanel();
        list.setBackground(Theme.BG_CARD);
        list.setLayout(new BoxLayout(list, BoxLayout.Y_AXIS));

        List<BorrowRecord> records = dao.getAllBorrowRecords();
        int start = Math.max(0, records.size() - 6);
        for (int i = records.size() - 1; i >= start; i--) {
            BorrowRecord r = records.get(i);
            JPanel row = new JPanel(new BorderLayout());
            row.setBackground(i % 2 == 0 ? Theme.BG_CARD : new Color(25, 32, 54));
            row.setBorder(BorderFactory.createEmptyBorder(8, 0, 8, 0));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

            JLabel bookLabel = new JLabel(r.getBookTitle().length() > 25 ? r.getBookTitle().substring(0, 22) + "..." : r.getBookTitle());
            bookLabel.setFont(Theme.FONT_BODY);
            bookLabel.setForeground(Theme.TEXT_PRIMARY);

            JLabel statusLabel = new JLabel(r.getStatus().name());
            Color sc = switch (r.getStatus()) {
                case RETURNED -> Theme.SUCCESS;
                case OVERDUE -> Theme.DANGER;
                default -> Theme.WARNING;
            };
            statusLabel.setFont(Theme.FONT_SMALL);
            statusLabel.setForeground(sc);

            row.add(bookLabel, BorderLayout.WEST);
            row.add(statusLabel, BorderLayout.EAST);
            list.add(row);

            JSeparator sep = new JSeparator();
            sep.setBackground(Theme.BORDER);
            sep.setForeground(Theme.BORDER);
            list.add(sep);
        }

        card.add(list, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildGenreBreakdown() {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Theme.BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Theme.BORDER, 1),
            BorderFactory.createEmptyBorder(20, 20, 20, 20)));

        JLabel heading = new JLabel("Quick Info");
        heading.setFont(Theme.FONT_HEADING);
        heading.setForeground(Theme.TEXT_PRIMARY);
        card.add(heading, BorderLayout.NORTH);

        JPanel info = new JPanel();
        info.setBackground(Theme.BG_CARD);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));

        String[][] items = {
            {"📅", "Loan Duration", "14 days"},
            {"💰", "Fine per Day", "PHP 5.00"},
            {"📌", "Max Borrows", "5 per member"},
            {"🔄", "Renewals", "1 renewal allowed"},
            {"📞", "Library Hours", "Mon-Sat 8AM–6PM"},
        };

        for (String[] item : items) {
            JPanel row = new JPanel(new BorderLayout());
            row.setBackground(Theme.BG_CARD);
            row.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));

            JLabel iconLabel = new JLabel(item[0] + " " + item[1]);
            iconLabel.setFont(Theme.FONT_BODY);
            iconLabel.setForeground(Theme.TEXT_SECONDARY);

            JLabel valLabel = new JLabel(item[2]);
            valLabel.setFont(Theme.FONT_BOLD);
            valLabel.setForeground(Theme.ACCENT_GOLD);

            row.add(iconLabel, BorderLayout.WEST);
            row.add(valLabel, BorderLayout.EAST);
            info.add(row);

            JSeparator sep = new JSeparator();
            sep.setBackground(Theme.BORDER);
            sep.setForeground(Theme.BORDER);
            info.add(sep);
        }

        card.add(info, BorderLayout.CENTER);
        return card;
    }

    public void refresh() {
        totalBooksVal.setText(String.valueOf(dao.getTotalBooks()));
        totalMembersVal.setText(String.valueOf(dao.getTotalMembers()));
        activeBorrowsVal.setText(String.valueOf(dao.getActiveBorrows()));
        overdueVal.setText(String.valueOf(dao.getOverdueCount()));
        availableVal.setText(String.valueOf(dao.getAvailableBooks()));
    }
}
