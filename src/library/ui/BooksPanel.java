package library.ui;

import library.dao.LibraryDAO;
import library.model.Book;
import library.util.Theme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class BooksPanel extends JPanel {

    private LibraryDAO dao = LibraryDAO.getInstance();
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    private static final String[] COLUMNS = {"ID", "Title", "Author", "ISBN", "Genre", "Year", "Total", "Available", "Status"};

    public BooksPanel() {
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

        JLabel title = new JLabel("Book Catalog");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.ACCENT_GOLD);
        header.add(title, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setBackground(Theme.BG_PRIMARY);

        searchField = Theme.createTextField();
        searchField.setPreferredSize(new Dimension(220, 36));
        searchField.putClientProperty("JTextField.placeholderText", "Search books...");

        JButton searchBtn = Theme.createSecondaryButton("🔍 Search");
        JButton addBtn    = Theme.createPrimaryButton("+ Add Book");
        JButton editBtn   = Theme.createSecondaryButton("✏ Edit");
        JButton deleteBtn = Theme.createDangerButton("🗑 Delete");
        JButton refreshBtn = Theme.createSecondaryButton("↻ Refresh");

        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { performSearch(); }
        });
        searchBtn.addActionListener(e -> performSearch());
        addBtn.addActionListener(e -> showAddDialog());
        editBtn.addActionListener(e -> showEditDialog());
        deleteBtn.addActionListener(e -> deleteBook());
        refreshBtn.addActionListener(e -> loadBooks());

        actions.add(searchField);
        actions.add(searchBtn);
        actions.add(Box.createHorizontalStrut(8));
        actions.add(addBtn);
        actions.add(editBtn);
        actions.add(deleteBtn);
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
        table.getColumnModel().getColumn(2).setPreferredWidth(150);
        table.getColumnModel().getColumn(3).setPreferredWidth(130);
        table.getColumnModel().getColumn(4).setPreferredWidth(90);
        table.getColumnModel().getColumn(8).setPreferredWidth(90);

        // Status column renderer
        table.getColumnModel().getColumn(8).setCellRenderer(new Theme.StripedRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                String s = v != null ? v.toString() : "";
                if ("Available".equals(s)) setForeground(Theme.SUCCESS);
                else setForeground(Theme.DANGER);
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBackground(Theme.BG_SECONDARY);
        scroll.getViewport().setBackground(Theme.BG_SECONDARY);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        add(scroll, BorderLayout.CENTER);

        loadBooks();
    }

    public void loadBooks() {
        tableModel.setRowCount(0);
        for (Book b : dao.getAllBooks()) {
            tableModel.addRow(new Object[]{
                b.getId(), b.getTitle(), b.getAuthor(), b.getIsbn(), b.getGenre(),
                b.getYear(), b.getTotalCopies(), b.getAvailableCopies(),
                b.isAvailable() ? "Available" : "Unavailable"
            });
        }
    }

    private void performSearch() {
        String q = searchField.getText().trim();
        tableModel.setRowCount(0);
        List<Book> results = q.isEmpty() ? dao.getAllBooks() : dao.searchBooks(q);
        for (Book b : results) {
            tableModel.addRow(new Object[]{
                b.getId(), b.getTitle(), b.getAuthor(), b.getIsbn(), b.getGenre(),
                b.getYear(), b.getTotalCopies(), b.getAvailableCopies(),
                b.isAvailable() ? "Available" : "Unavailable"
            });
        }
    }

    private Book getSelectedBook() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a book first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        return dao.getBookById(id);
    }

    private void showAddDialog() {
        BookDialog dialog = new BookDialog((Frame) SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            dao.addBook(dialog.getBook());
            loadBooks();
        }
    }

    private void showEditDialog() {
        Book book = getSelectedBook();
        if (book == null) return;
        BookDialog dialog = new BookDialog((Frame) SwingUtilities.getWindowAncestor(this), book);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            dao.updateBook(dialog.getBook());
            loadBooks();
        }
    }

    private void deleteBook() {
        Book book = getSelectedBook();
        if (book == null) return;
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete \"" + book.getTitle() + "\"?\nThis cannot be undone.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            dao.deleteBook(book.getId());
            loadBooks();
        }
    }
}
