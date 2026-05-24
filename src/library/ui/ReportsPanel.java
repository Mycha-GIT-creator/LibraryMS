package library.ui;

import library.dao.LibraryDAO;
import library.model.Book;
import library.model.BorrowRecord;
import library.model.BorrowRecord.BorrowStatus;
import library.model.Member;
import library.util.Theme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.*;
import java.util.stream.Collectors;

public class ReportsPanel extends JPanel {

    private LibraryDAO dao = LibraryDAO.getInstance();

    public ReportsPanel() {
        setBackground(Theme.BG_PRIMARY);
        setLayout(new BorderLayout(0, 0));
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        build();
    }

    private void build() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Theme.BG_PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 24, 0));

        JLabel title = new JLabel("Reports & Analytics");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.ACCENT_GOLD);
        header.add(title, BorderLayout.WEST);
        add(header, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(Theme.BG_SECONDARY);
        tabs.setForeground(Theme.TEXT_PRIMARY);
        tabs.setFont(Theme.FONT_BOLD);
        tabs.setTabPlacement(JTabbedPane.TOP);

        tabs.addTab("📊 Overdue Books", buildOverduePanel());
        tabs.addTab("📚 Most Borrowed", buildMostBorrowedPanel());
        tabs.addTab("👥 Member Activity", buildMemberActivityPanel());
        tabs.addTab("📋 Inventory", buildInventoryPanel());

        UIManager.put("TabbedPane.selected", Theme.BG_CARD);
        UIManager.put("TabbedPane.background", Theme.BG_SECONDARY);
        UIManager.put("TabbedPane.foreground", Theme.TEXT_PRIMARY);

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel buildOverduePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Theme.BG_SECONDARY);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));

        String[] cols = {"Record ID", "Book Title", "Member", "Due Date", "Days Overdue", "Fine (PHP)"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        for (BorrowRecord r : dao.getAllBorrowRecords()) {
            if (r.getStatus() == BorrowStatus.OVERDUE) {
                long days = java.time.temporal.ChronoUnit.DAYS.between(r.getDueDate(), java.time.LocalDate.now());
                model.addRow(new Object[]{r.getId(), r.getBookTitle(), r.getMemberName(), r.getDueDate(), days, r.getFineAmount()});
            }
        }

        JTable table = new JTable(model);
        Theme.styleTable(table);

        // Fine column red
        table.getColumnModel().getColumn(5).setCellRenderer(new Theme.StripedRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setForeground(Theme.DANGER);
                if (v instanceof Double) setText(String.format("PHP %.2f", (Double)v));
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Theme.BG_SECONDARY);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));

        JLabel info = new JLabel("  " + model.getRowCount() + " overdue record(s)");
        info.setFont(Theme.FONT_SMALL);
        info.setForeground(model.getRowCount() > 0 ? Theme.DANGER : Theme.SUCCESS);

        panel.add(info, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildMostBorrowedPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Theme.BG_SECONDARY);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));

        Map<String, Long> counts = dao.getAllBorrowRecords().stream()
            .collect(Collectors.groupingBy(BorrowRecord::getBookTitle, Collectors.counting()));

        String[] cols = {"Book Title", "Times Borrowed"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        counts.entrySet().stream()
            .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
            .forEach(e -> model.addRow(new Object[]{e.getKey(), e.getValue()}));

        JTable table = new JTable(model);
        Theme.styleTable(table);

        table.getColumnModel().getColumn(1).setCellRenderer(new Theme.StripedRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                if (row == 0) setForeground(Theme.ACCENT_GOLD);
                else if (row == 1) setForeground(Theme.TEXT_PRIMARY);
                else setForeground(Theme.TEXT_SECONDARY);
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Theme.BG_SECONDARY);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildMemberActivityPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Theme.BG_SECONDARY);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));

        String[] cols = {"Member Name", "Email", "Total Borrows", "Active", "Returned", "Overdue"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        for (Member m : dao.getAllMembers()) {
            var records = dao.getBorrowRecordsByMember(m.getId());
            long active   = records.stream().filter(r -> r.getStatus() == BorrowStatus.BORROWED).count();
            long returned = records.stream().filter(r -> r.getStatus() == BorrowStatus.RETURNED).count();
            long overdue  = records.stream().filter(r -> r.getStatus() == BorrowStatus.OVERDUE).count();
            model.addRow(new Object[]{m.getName(), m.getEmail(), records.size(), active, returned, overdue});
        }

        JTable table = new JTable(model);
        Theme.styleTable(table);

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Theme.BG_SECONDARY);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildInventoryPanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(Theme.BG_SECONDARY);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 0, 0, 0));

        String[] cols = {"Book Title", "Author", "Genre", "Total Copies", "Available", "On Loan"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };

        for (Book b : dao.getAllBooks()) {
            int onLoan = b.getTotalCopies() - b.getAvailableCopies();
            model.addRow(new Object[]{b.getTitle(), b.getAuthor(), b.getGenre(), b.getTotalCopies(), b.getAvailableCopies(), onLoan});
        }

        JTable table = new JTable(model);
        Theme.styleTable(table);

        table.getColumnModel().getColumn(4).setCellRenderer(new Theme.StripedRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                int avail = v instanceof Integer ? (Integer)v : 0;
                setForeground(avail == 0 ? Theme.DANGER : avail <= 1 ? Theme.WARNING : Theme.SUCCESS);
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.getViewport().setBackground(Theme.BG_SECONDARY);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));

        // Summary row
        long totalBooks  = dao.getAllBooks().stream().mapToLong(Book::getTotalCopies).sum();
        long totalAvail  = dao.getAllBooks().stream().mapToLong(Book::getAvailableCopies).sum();

        JLabel summary = new JLabel("  Total copies: " + totalBooks + " | Available: " + totalAvail + " | On loan: " + (totalBooks - totalAvail));
        summary.setFont(Theme.FONT_SMALL);
        summary.setForeground(Theme.TEXT_SECONDARY);

        panel.add(summary, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }
}
