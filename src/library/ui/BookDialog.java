package library.ui;

import library.model.Book;
import library.util.Theme;

import javax.swing.*;
import java.awt.*;

public class BookDialog extends JDialog {

    private boolean saved = false;
    private Book book;

    private JTextField titleField, authorField, isbnField, yearField, copiesField;
    private JComboBox<String> genreBox;
    private JTextArea descArea;

    private static final String[] GENRES = {
        "Fiction", "Non-Fiction", "Science Fiction", "Fantasy", "Mystery", "Thriller",
        "Romance", "Biography", "History", "Science", "Technology", "Classic",
        "Dystopian", "Horror", "Poetry", "Self-Help", "Other"
    };

    public BookDialog(Frame parent, Book existingBook) {
        super(parent, existingBook == null ? "Add New Book" : "Edit Book", true);
        this.book = existingBook != null ? existingBook : new Book();
        buildUI();
        if (existingBook != null) populateFields();
        setPreferredSize(new Dimension(520, 560));
        pack();
        setLocationRelativeTo(parent);
    }

    private void buildUI() {
        JPanel main = new JPanel(new BorderLayout(0, 0));
        main.setBackground(Theme.BG_SECONDARY);

        // Title bar
        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setBackground(Theme.BG_CARD);
        titleBar.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        JLabel title = new JLabel(book.getId() == 0 ? "📚 Add New Book" : "✏️ Edit Book");
        title.setFont(Theme.FONT_HEADING);
        title.setForeground(Theme.ACCENT_GOLD);
        titleBar.add(title, BorderLayout.WEST);
        main.add(titleBar, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.BG_SECONDARY);
        form.setBorder(BorderFactory.createEmptyBorder(24, 28, 16, 28));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);

        titleField  = Theme.createTextField();
        authorField = Theme.createTextField();
        isbnField   = Theme.createTextField();
        yearField   = Theme.createTextField();
        copiesField = Theme.createTextField();
        genreBox    = Theme.createComboBox(GENRES);
        genreBox.setBackground(Theme.BG_CARD);
        genreBox.setForeground(Theme.TEXT_PRIMARY);
        genreBox.setFont(Theme.FONT_BODY);
        descArea    = Theme.createTextArea();
        descArea.setRows(3);

        addFormRow(form, gbc, 0, "Title *", titleField);
        addFormRow(form, gbc, 1, "Author *", authorField);
        addFormRow(form, gbc, 2, "ISBN", isbnField);
        addFormRow(form, gbc, 3, "Genre", genreBox);
        addFormRow(form, gbc, 4, "Publication Year", yearField);
        addFormRow(form, gbc, 5, "Total Copies *", copiesField);

        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 1; gbc.weightx = 0.3;
        JLabel descLabel = Theme.createLabel("Description");
        descLabel.setVerticalAlignment(JLabel.TOP);
        form.add(descLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        JScrollPane descScroll = new JScrollPane(descArea);
        descScroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        descScroll.setBackground(Theme.BG_CARD);
        descScroll.getViewport().setBackground(Theme.BG_CARD);
        form.add(descScroll, gbc);

        main.add(form, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setBackground(Theme.BG_SECONDARY);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(0, 24, 20, 28));

        JButton cancelBtn = Theme.createSecondaryButton("Cancel");
        JButton saveBtn   = Theme.createPrimaryButton("Save Book");

        cancelBtn.addActionListener(e -> dispose());
        saveBtn.addActionListener(e -> save());

        btnPanel.add(cancelBtn);
        btnPanel.add(saveBtn);
        main.add(btnPanel, BorderLayout.SOUTH);

        setContentPane(main);
        getContentPane().setBackground(Theme.BG_SECONDARY);
    }

    private void addFormRow(JPanel form, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; gbc.weightx = 0.3;
        form.add(Theme.createLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        form.add(field, gbc);
    }

    private void populateFields() {
        titleField.setText(book.getTitle());
        authorField.setText(book.getAuthor());
        isbnField.setText(book.getIsbn());
        yearField.setText(String.valueOf(book.getYear()));
        copiesField.setText(String.valueOf(book.getTotalCopies()));
        genreBox.setSelectedItem(book.getGenre());
        if (book.getDescription() != null) descArea.setText(book.getDescription());
    }

    private void save() {
        String title  = titleField.getText().trim();
        String author = authorField.getText().trim();
        String copies = copiesField.getText().trim();

        if (title.isEmpty() || author.isEmpty() || copies.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Title, Author, and Copies are required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int c = Integer.parseInt(copies);
            if (c < 1) throw new NumberFormatException();

            int prevTotal = book.getTotalCopies();
            int prevAvail = book.getAvailableCopies();

            book.setTitle(title);
            book.setAuthor(author);
            book.setIsbn(isbnField.getText().trim());
            book.setGenre((String) genreBox.getSelectedItem());
            book.setDescription(descArea.getText().trim());
            book.setTotalCopies(c);

            String yearText = yearField.getText().trim();
            if (!yearText.isEmpty()) book.setYear(Integer.parseInt(yearText));

            if (prevTotal == 0) {
                book.setAvailableCopies(c);
            } else {
                int borrowed = prevTotal - prevAvail;
                book.setAvailableCopies(Math.max(0, c - borrowed));
            }

            saved = true;
            dispose();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter valid numbers for Year and Copies.", "Validation Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSaved() { return saved; }
    public Book getBook()    { return book; }
}
