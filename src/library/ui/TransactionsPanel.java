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
import java.util.List;

public class TransactionsPanel extends JPanel {

    private LibraryDAO dao = LibraryDAO.getInstance();
    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<String> filterBox;

    private static final String[] COLUMNS = {"ID", "Book Title", "Member", "Borrowed", "Due Date", "Returned", "Status", "Fine (PHP)"};

    public TransactionsPanel() {
        setBackground(Theme.BG_PRIMARY);
        setLayout(new BorderLayout(0, 0));
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        build();
    }

    private void build() {
        // Header
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(Theme.BG_PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JLabel title = new JLabel("Transactions");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.ACCENT_GOLD);
        header.add(title, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setBackground(Theme.BG_PRIMARY);

        filterBox = Theme.createComboBox(new String[]{"All Records", "Active Borrows", "Returned", "Overdue"});
        filterBox.setPreferredSize(new Dimension(160, 36));
        filterBox.addActionListener(e -> loadRecords());

        JButton borrowBtn = Theme.createPrimaryButton("📤 Borrow Book");
        JButton returnBtn = Theme.createSecondaryButton("📥 Return Book");
        JButton refreshBtn = Theme.createSecondaryButton("↻ Refresh");

        borrowBtn.addActionListener(e -> showBorrowDialog());
        returnBtn.addActionListener(e -> returnSelectedBook());
        refreshBtn.addActionListener(e -> loadRecords());

        actions.add(new JLabel("Filter: ") {{ setForeground(Theme.TEXT_SECONDARY); setFont(Theme.FONT_LABEL); }});
        actions.add(filterBox);
        actions.add(Box.createHorizontalStrut(8));
        actions.add(borrowBtn);
        actions.add(returnBtn);
        actions.add(refreshBtn);
        header.add(actions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(COLUMNS, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        Theme.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(220);
        table.getColumnModel().getColumn(2).setPreferredWidth(140);
        table.getColumnModel().getColumn(6).setPreferredWidth(90);
        table.getColumnModel().getColumn(7).setPreferredWidth(90);

        // Status renderer
        table.getColumnModel().getColumn(6).setCellRenderer(new Theme.StripedRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                String s = v != null ? v.toString() : "";
                setForeground(switch (s) {
                    case "RETURNED" -> Theme.SUCCESS;
                    case "OVERDUE"  -> Theme.DANGER;
                    default         -> Theme.WARNING;
                });
                return this;
            }
        });

        // Fine renderer
        table.getColumnModel().getColumn(7).setCellRenderer(new Theme.StripedRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                double fine = v instanceof Double ? (Double) v : 0.0;
                setForeground(fine > 0 ? Theme.DANGER : Theme.TEXT_MUTED);
                setText(fine > 0 ? String.format("%.2f", fine) : "-");
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBackground(Theme.BG_SECONDARY);
        scroll.getViewport().setBackground(Theme.BG_SECONDARY);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        add(scroll, BorderLayout.CENTER);

        // Summary bar
        JPanel summary = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 8));
        summary.setBackground(Theme.BG_CARD);
        summary.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER));
        JLabel summaryLabel = new JLabel("Tip: Select a record and click Return Book to process a return");
        summaryLabel.setFont(Theme.FONT_SMALL);
        summaryLabel.setForeground(Theme.TEXT_MUTED);
        summary.add(summaryLabel);
        add(summary, BorderLayout.SOUTH);

        loadRecords();
    }

    public void loadRecords() {
        tableModel.setRowCount(0);
        List<BorrowRecord> records;
        int filter = filterBox.getSelectedIndex();
        records = switch (filter) {
            case 1 -> dao.getActiveBorrowRecords();
            case 2 -> dao.getAllBorrowRecords().stream()
                    .filter(r -> r.getStatus() == BorrowStatus.RETURNED).toList();
            case 3 -> dao.getAllBorrowRecords().stream()
                    .filter(r -> r.getStatus() == BorrowStatus.OVERDUE).toList();
            default -> dao.getAllBorrowRecords();
        };

        for (BorrowRecord r : records) {
            r.calculateFine();
            tableModel.addRow(new Object[]{
                r.getId(), r.getBookTitle(), r.getMemberName(),
                r.getBorrowDate(), r.getDueDate(),
                r.getReturnDate() != null ? r.getReturnDate().toString() : "-",
                r.getStatus().name(), r.getFineAmount()
            });
        }
    }

    private void showBorrowDialog() {
        // Book selection
        List<Book> availableBooks = dao.getAllBooks().stream().filter(Book::isAvailable).toList();
        List<Member> members = dao.getAllMembers().stream().filter(Member::isActive).toList();

        if (availableBooks.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No books are currently available.", "No Books Available", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (members.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No active members registered.", "No Members", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.BG_SECONDARY);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 4, 8, 4);

        String[] bookItems = availableBooks.stream()
            .map(b -> "[" + b.getId() + "] " + b.getTitle() + " (" + b.getAvailableCopies() + " avail)")
            .toArray(String[]::new);
        String[] memberItems = members.stream()
            .map(m -> "[" + m.getId() + "] " + m.getName())
            .toArray(String[]::new);

        JComboBox<String> bookBox   = Theme.createComboBox(bookItems);
        JComboBox<String> memberBox = Theme.createComboBox(memberItems);
        bookBox.setPreferredSize(new Dimension(350, 36));

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(Theme.createLabel("Select Book:"), gbc);
        gbc.gridx = 1;
        panel.add(bookBox, gbc);
        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(Theme.createLabel("Select Member:"), gbc);
        gbc.gridx = 1;
        panel.add(memberBox, gbc);

        JLabel noteLabel = new JLabel("Loan period: 14 days | Fine: PHP 5/day overdue");
        noteLabel.setFont(Theme.FONT_SMALL);
        noteLabel.setForeground(Theme.TEXT_MUTED);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        panel.add(noteLabel, gbc);

        int result = JOptionPane.showConfirmDialog(this, panel, "📤 Borrow Book",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            int bookIdx   = bookBox.getSelectedIndex();
            int memberIdx = memberBox.getSelectedIndex();
            int bookId    = availableBooks.get(bookIdx).getId();
            int memberId  = members.get(memberIdx).getId();

            BorrowRecord record = dao.borrowBook(bookId, memberId);
            if (record != null) {
                JOptionPane.showMessageDialog(this,
                    "✅ Book borrowed successfully!\nDue date: " + record.getDueDate(),
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                loadRecords();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to process borrow.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void returnSelectedBook() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a borrow record to return.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int recordId = (int) tableModel.getValueAt(row, 0);
        String status = tableModel.getValueAt(row, 6).toString();

        if ("RETURNED".equals(status)) {
            JOptionPane.showMessageDialog(this, "This book has already been returned.", "Already Returned", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String bookTitle = tableModel.getValueAt(row, 1).toString();
        int confirm = JOptionPane.showConfirmDialog(this,
            "Return \"" + bookTitle + "\"?", "Confirm Return", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            boolean ok = dao.returnBook(recordId);
            if (ok) {
                // Re-fetch to check fine
                dao.getAllBorrowRecords().stream()
                    .filter(r -> r.getId() == recordId)
                    .findFirst()
                    .ifPresent(r -> {
                        if (r.getFineAmount() > 0) {
                            JOptionPane.showMessageDialog(this,
                                "✅ Book returned!\n⚠ Fine charged: PHP " + String.format("%.2f", r.getFineAmount()),
                                "Returned with Fine", JOptionPane.WARNING_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(this, "✅ Book returned successfully!", "Returned", JOptionPane.INFORMATION_MESSAGE);
                        }
                    });
                loadRecords();
            }
        }
    }
}
