package library.ui;

import library.util.Theme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class MainWindow extends JFrame {

    private JPanel contentPanel;
    private CardLayout cardLayout;
    private DashboardPanel dashboardPanel;
    private BooksPanel booksPanel;
    private MembersPanel membersPanel;
    private TransactionsPanel transactionsPanel;
    private ReportsPanel reportsPanel;

    private JButton[] navButtons;
    private String[] NAV_LABELS = {"Dashboard", "Books", "Members", "Transactions", "Reports"};
    private String[] NAV_ICONS  = {"⊞", "📚", "👥", "📋", "📊"};
    private String[] CARD_KEYS  = {"DASHBOARD", "BOOKS", "MEMBERS", "TRANSACTIONS", "REPORTS"};

    public MainWindow() {
        super("Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1200, 750));
        setSize(1300, 820);
        setLocationRelativeTo(null);

        buildUI();
        showCard("DASHBOARD", 0);
        setVisible(true);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(Theme.BG_PRIMARY);

        // Sidebar
        JPanel sidebar = buildSidebar();
        root.add(sidebar, BorderLayout.WEST);

        // Content area
        cardLayout    = new CardLayout();
        contentPanel  = new JPanel(cardLayout);
        contentPanel.setBackground(Theme.BG_PRIMARY);

        dashboardPanel     = new DashboardPanel();
        booksPanel         = new BooksPanel();
        membersPanel       = new MembersPanel();
        transactionsPanel  = new TransactionsPanel();
        reportsPanel       = new ReportsPanel();

        contentPanel.add(dashboardPanel,    "DASHBOARD");
        contentPanel.add(booksPanel,        "BOOKS");
        contentPanel.add(membersPanel,      "MEMBERS");
        contentPanel.add(transactionsPanel, "TRANSACTIONS");
        contentPanel.add(reportsPanel,      "REPORTS");

        root.add(contentPanel, BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(Theme.BG_SECONDARY);
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Theme.BORDER));

        // Logo area
        JPanel logoArea = new JPanel();
        logoArea.setBackground(Theme.BG_CARD);
        logoArea.setLayout(new BoxLayout(logoArea, BoxLayout.Y_AXIS));
        logoArea.setBorder(BorderFactory.createEmptyBorder(28, 20, 24, 20));
        logoArea.setMaximumSize(new Dimension(220, 120));
        logoArea.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel logoIcon = new JLabel("📖");
        logoIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        logoIcon.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel logoTitle = new JLabel("LibraryMS");
        logoTitle.setFont(new Font("Georgia", Font.BOLD, 20));
        logoTitle.setForeground(Theme.ACCENT_GOLD);
        logoTitle.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel logoSub = new JLabel("Management System");
        logoSub.setFont(Theme.FONT_SMALL);
        logoSub.setForeground(Theme.TEXT_MUTED);
        logoSub.setAlignmentX(Component.LEFT_ALIGNMENT);

        logoArea.add(logoIcon);
        logoArea.add(Box.createVerticalStrut(6));
        logoArea.add(logoTitle);
        logoArea.add(logoSub);
        sidebar.add(logoArea);

        // Separator
        sidebar.add(Box.createVerticalStrut(8));

        JLabel menuLabel = new JLabel("  NAVIGATION");
        menuLabel.setFont(new Font("Segoe UI", Font.BOLD, 10));
        menuLabel.setForeground(Theme.TEXT_MUTED);
        menuLabel.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 0));
        menuLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(menuLabel);

        // Nav buttons
        navButtons = new JButton[NAV_LABELS.length];
        for (int i = 0; i < NAV_LABELS.length; i++) {
            navButtons[i] = createNavButton(NAV_ICONS[i], NAV_LABELS[i], i);
            sidebar.add(navButtons[i]);
        }

        sidebar.add(Box.createVerticalGlue());

        // Bottom info
        JPanel bottomInfo = new JPanel();
        bottomInfo.setBackground(Theme.BG_CARD);
        bottomInfo.setLayout(new BoxLayout(bottomInfo, BoxLayout.Y_AXIS));
        bottomInfo.setBorder(BorderFactory.createEmptyBorder(12, 20, 16, 20));
        bottomInfo.setMaximumSize(new Dimension(220, 80));
        bottomInfo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel version = new JLabel("Version 1.0.0");
        version.setFont(Theme.FONT_SMALL);
        version.setForeground(Theme.TEXT_MUTED);
        version.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel dateLabel = new JLabel(java.time.LocalDate.now().toString());
        dateLabel.setFont(Theme.FONT_SMALL);
        dateLabel.setForeground(Theme.TEXT_MUTED);
        dateLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        bottomInfo.add(version);
        bottomInfo.add(Box.createVerticalStrut(4));
        bottomInfo.add(dateLabel);
        sidebar.add(bottomInfo);

        return sidebar;
    }

    private JButton createNavButton(String icon, String label, int index) {
        JButton btn = new JButton(icon + "  " + label);
        btn.setFont(Theme.FONT_BODY);
        btn.setForeground(Theme.TEXT_SECONDARY);
        btn.setBackground(Theme.BG_SECONDARY);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(220, 48));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);

        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) {
                if (!btn.getBackground().equals(Theme.BG_HOVER)) {
                    btn.setBackground(new Color(32, 42, 68));
                    btn.setForeground(Theme.TEXT_PRIMARY);
                }
            }
            public void mouseExited(MouseEvent e) {
                if (!btn.getBackground().equals(Theme.BG_HOVER)) {
                    btn.setBackground(Theme.BG_SECONDARY);
                    btn.setForeground(Theme.TEXT_SECONDARY);
                }
            }
        });

        btn.addActionListener(e -> {
            showCard(CARD_KEYS[index], index);
        });

        return btn;
    }

    private void showCard(String key, int activeIndex) {
        cardLayout.show(contentPanel, key);

        for (int i = 0; i < navButtons.length; i++) {
            if (i == activeIndex) {
                navButtons[i].setBackground(Theme.BG_HOVER);
                navButtons[i].setForeground(Theme.ACCENT_GOLD);
                navButtons[i].setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 3, 0, 0, Theme.ACCENT_GOLD),
                    BorderFactory.createEmptyBorder(12, 17, 12, 20)));
            } else {
                navButtons[i].setBackground(Theme.BG_SECONDARY);
                navButtons[i].setForeground(Theme.TEXT_SECONDARY);
                navButtons[i].setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
            }
        }

        // Refresh relevant panels
        switch (key) {
            case "DASHBOARD"    -> dashboardPanel.refresh();
            case "BOOKS"        -> booksPanel.loadBooks();
            case "MEMBERS"      -> membersPanel.loadMembers();
            case "TRANSACTIONS" -> transactionsPanel.loadRecords();
        }
    }
}
