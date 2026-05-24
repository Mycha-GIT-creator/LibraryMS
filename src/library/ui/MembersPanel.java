package library.ui;

import library.dao.LibraryDAO;
import library.model.Member;
import library.util.Theme;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class MembersPanel extends JPanel {

    private LibraryDAO dao = LibraryDAO.getInstance();
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField searchField;

    private static final String[] COLUMNS = {"ID", "Name", "Email", "Phone", "Membership", "Since", "Status"};

    public MembersPanel() {
        setBackground(Theme.BG_PRIMARY);
        setLayout(new BorderLayout(0, 0));
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        build();
    }

    private void build() {
        JPanel header = new JPanel(new BorderLayout(16, 0));
        header.setBackground(Theme.BG_PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JLabel title = new JLabel("Members");
        title.setFont(Theme.FONT_TITLE);
        title.setForeground(Theme.ACCENT_GOLD);
        header.add(title, BorderLayout.WEST);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setBackground(Theme.BG_PRIMARY);

        searchField = Theme.createTextField();
        searchField.setPreferredSize(new Dimension(200, 36));

        JButton searchBtn  = Theme.createSecondaryButton("🔍 Search");
        JButton addBtn     = Theme.createPrimaryButton("+ Add Member");
        JButton editBtn    = Theme.createSecondaryButton("✏ Edit");
        JButton deleteBtn  = Theme.createDangerButton("🗑 Delete");
        JButton viewLoans  = Theme.createSecondaryButton("📋 View Loans");

        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { performSearch(); }
        });
        searchBtn.addActionListener(e -> performSearch());
        addBtn.addActionListener(e -> showAddDialog());
        editBtn.addActionListener(e -> showEditDialog());
        deleteBtn.addActionListener(e -> deleteMember());
        viewLoans.addActionListener(e -> viewMemberLoans());

        actions.add(searchField);
        actions.add(searchBtn);
        actions.add(Box.createHorizontalStrut(8));
        actions.add(addBtn);
        actions.add(editBtn);
        actions.add(deleteBtn);
        actions.add(viewLoans);
        header.add(actions, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(COLUMNS, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        Theme.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(160);
        table.getColumnModel().getColumn(2).setPreferredWidth(190);
        table.getColumnModel().getColumn(4).setPreferredWidth(100);

        // Status column color
        table.getColumnModel().getColumn(6).setCellRenderer(new Theme.StripedRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setForeground("Active".equals(v) ? Theme.SUCCESS : Theme.DANGER);
                return this;
            }
        });

        // Membership type color
        table.getColumnModel().getColumn(4).setCellRenderer(new Theme.StripedRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                String s = v != null ? v.toString() : "";
                setForeground(switch (s) {
                    case "PREMIUM" -> Theme.ACCENT_GOLD;
                    case "STUDENT" -> Theme.INFO;
                    case "SENIOR"  -> Theme.WARNING;
                    default        -> Theme.TEXT_PRIMARY;
                });
                return this;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBackground(Theme.BG_SECONDARY);
        scroll.getViewport().setBackground(Theme.BG_SECONDARY);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER, 1));
        add(scroll, BorderLayout.CENTER);

        loadMembers();
    }

    public void loadMembers() {
        tableModel.setRowCount(0);
        for (Member m : dao.getAllMembers()) {
            tableModel.addRow(new Object[]{
                m.getId(), m.getName(), m.getEmail(), m.getPhone(),
                m.getMembershipType().name(),
                m.getMembershipDate() != null ? m.getMembershipDate().toString() : "N/A",
                m.isActive() ? "Active" : "Inactive"
            });
        }
    }

    private void performSearch() {
        String q = searchField.getText().trim();
        tableModel.setRowCount(0);
        List<Member> results = q.isEmpty() ? dao.getAllMembers() : dao.searchMembers(q);
        for (Member m : results) {
            tableModel.addRow(new Object[]{
                m.getId(), m.getName(), m.getEmail(), m.getPhone(),
                m.getMembershipType().name(),
                m.getMembershipDate() != null ? m.getMembershipDate().toString() : "N/A",
                m.isActive() ? "Active" : "Inactive"
            });
        }
    }

    private Member getSelectedMember() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a member first.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        return dao.getMemberById((int) tableModel.getValueAt(row, 0));
    }

    private void showAddDialog() {
        MemberDialog dialog = new MemberDialog((Frame) SwingUtilities.getWindowAncestor(this), null);
        dialog.setVisible(true);
        if (dialog.isSaved()) { dao.addMember(dialog.getMember()); loadMembers(); }
    }

    private void showEditDialog() {
        Member m = getSelectedMember();
        if (m == null) return;
        MemberDialog dialog = new MemberDialog((Frame) SwingUtilities.getWindowAncestor(this), m);
        dialog.setVisible(true);
        if (dialog.isSaved()) { dao.updateMember(dialog.getMember()); loadMembers(); }
    }

    private void deleteMember() {
        Member m = getSelectedMember();
        if (m == null) return;
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete member \"" + m.getName() + "\"?",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) { dao.deleteMember(m.getId()); loadMembers(); }
    }

    private void viewMemberLoans() {
        Member m = getSelectedMember();
        if (m == null) return;
        var records = dao.getBorrowRecordsByMember(m.getId());
        if (records.isEmpty()) {
            JOptionPane.showMessageDialog(this, m.getName() + " has no borrow records.", "Loan History", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder("Loan History for " + m.getName() + ":\n\n");
        for (var r : records) {
            sb.append("• ").append(r.getBookTitle()).append("\n");
            sb.append("  Borrowed: ").append(r.getBorrowDate()).append(" | Due: ").append(r.getDueDate());
            sb.append(" | Status: ").append(r.getStatus().name()).append("\n\n");
        }
        JTextArea ta = new JTextArea(sb.toString());
        ta.setEditable(false);
        ta.setFont(Theme.FONT_BODY);
        ta.setBackground(Theme.BG_CARD);
        ta.setForeground(Theme.TEXT_PRIMARY);
        JScrollPane scroll = new JScrollPane(ta);
        scroll.setPreferredSize(new Dimension(500, 300));
        JOptionPane.showMessageDialog(this, scroll, "Loan History - " + m.getName(), JOptionPane.PLAIN_MESSAGE);
    }
}
