package library.ui;

import library.model.Member;
import library.model.Member.MembershipType;
import library.util.Theme;

import javax.swing.*;
import java.awt.*;

public class MemberDialog extends JDialog {

    private boolean saved = false;
    private Member member;
    private JTextField nameField, emailField, phoneField, addressField;
    private JComboBox<String> typeBox;
    private JCheckBox activeCheck;

    public MemberDialog(Frame parent, Member existing) {
        super(parent, existing == null ? "Add New Member" : "Edit Member", true);
        this.member = existing != null ? existing : new Member();
        buildUI();
        if (existing != null) populateFields();
        setPreferredSize(new Dimension(480, 460));
        pack();
        setLocationRelativeTo(parent);
    }

    private void buildUI() {
        JPanel main = new JPanel(new BorderLayout(0, 0));
        main.setBackground(Theme.BG_SECONDARY);

        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setBackground(Theme.BG_CARD);
        titleBar.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));
        JLabel title = new JLabel(member.getId() == 0 ? "👤 Add New Member" : "✏️ Edit Member");
        title.setFont(Theme.FONT_HEADING);
        title.setForeground(Theme.ACCENT_GOLD);
        titleBar.add(title, BorderLayout.WEST);
        main.add(titleBar, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.BG_SECONDARY);
        form.setBorder(BorderFactory.createEmptyBorder(24, 28, 16, 28));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(7, 0, 7, 0);

        nameField    = Theme.createTextField();
        emailField   = Theme.createTextField();
        phoneField   = Theme.createTextField();
        addressField = Theme.createTextField();
        typeBox      = Theme.createComboBox(new String[]{"STANDARD", "PREMIUM", "STUDENT", "SENIOR"});
        activeCheck  = new JCheckBox("Active Member");
        activeCheck.setBackground(Theme.BG_SECONDARY);
        activeCheck.setForeground(Theme.TEXT_PRIMARY);
        activeCheck.setFont(Theme.FONT_BODY);
        activeCheck.setSelected(true);

        addFormRow(form, gbc, 0, "Full Name *", nameField);
        addFormRow(form, gbc, 1, "Email *", emailField);
        addFormRow(form, gbc, 2, "Phone", phoneField);
        addFormRow(form, gbc, 3, "Address", addressField);
        addFormRow(form, gbc, 4, "Membership Type", typeBox);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2; gbc.weightx = 1.0;
        form.add(activeCheck, gbc);

        main.add(form, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnPanel.setBackground(Theme.BG_SECONDARY);
        btnPanel.setBorder(BorderFactory.createEmptyBorder(0, 24, 20, 28));

        JButton cancel = Theme.createSecondaryButton("Cancel");
        JButton save   = Theme.createPrimaryButton("Save Member");

        cancel.addActionListener(e -> dispose());
        save.addActionListener(e -> save());

        btnPanel.add(cancel);
        btnPanel.add(save);
        main.add(btnPanel, BorderLayout.SOUTH);

        setContentPane(main);
    }

    private void addFormRow(JPanel form, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0; gbc.gridy = row; gbc.gridwidth = 1; gbc.weightx = 0.3;
        form.add(Theme.createLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        form.add(field, gbc);
    }

    private void populateFields() {
        nameField.setText(member.getName());
        emailField.setText(member.getEmail());
        phoneField.setText(member.getPhone());
        if (member.getAddress() != null) addressField.setText(member.getAddress());
        typeBox.setSelectedItem(member.getMembershipType().name());
        activeCheck.setSelected(member.isActive());
    }

    private void save() {
        String name  = nameField.getText().trim();
        String email = emailField.getText().trim();

        if (name.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and Email are required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        member.setName(name);
        member.setEmail(email);
        member.setPhone(phoneField.getText().trim());
        member.setAddress(addressField.getText().trim());
        member.setMembershipType(MembershipType.valueOf((String) typeBox.getSelectedItem()));
        member.setActive(activeCheck.isSelected());
        if (member.getMembershipDate() == null) member.setMembershipDate(java.time.LocalDate.now());

        saved = true;
        dispose();
    }

    public boolean isSaved()    { return saved; }
    public Member getMember()   { return member; }
}
