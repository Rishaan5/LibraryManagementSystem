package library.ui;

import library.UITheme;
import library.ui.panels.*;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class MainFrame extends JFrame {

    private final String username;
    private final String role;
    private final String fullName;

    private JPanel contentArea;
    private CardLayout cardLayout;
    private DashboardPanel dashboardPanel;
    private BooksPanel booksPanel;
    private MembersPanel membersPanel;
    private IssueReturnPanel issueReturnPanel;
    private FinesPanel finesPanel;
    private ReportsPanel reportsPanel;
    private SearchPanel searchPanel;

    private JLabel clockLabel;
    private final String[] navIds = {"Dashboard", "Books", "Members", "Issue/Return", "Fines", "Search", "Reports"};
    private final String[] navIcons = {"🏠", "📚", "👥", "🔄", "💰", "🔍", "📊"};
    private JButton[] navButtons;

    public MainFrame(String username, String role, String fullName) {
        this.username = username;
        this.role = role;
        this.fullName = fullName;
        UITheme.applyGlobalTheme();
        initUI();
        startClock();
    }

    private void initUI() {
        setTitle("LibraryPro – Library Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1280, 780);
        setMinimumSize(new Dimension(1100, 680));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UITheme.BG);

        // ── Sidebar ────────────────────────────────────────────────
        JPanel sidebar = buildSidebar();

        // ── Main content ───────────────────────────────────────────
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(UITheme.BG);

        // Top bar
        JPanel topBar = buildTopBar();
        main.add(topBar, BorderLayout.NORTH);

        // Card area
        cardLayout = new CardLayout();
        contentArea = new JPanel(cardLayout);
        contentArea.setBackground(UITheme.BG);

        dashboardPanel  = new DashboardPanel();
        booksPanel      = new BooksPanel();
        membersPanel    = new MembersPanel();
        issueReturnPanel = new IssueReturnPanel(username);
        finesPanel      = new FinesPanel();
        searchPanel     = new SearchPanel();
        reportsPanel    = new ReportsPanel();

        contentArea.add(wrapScrollable(dashboardPanel),  "Dashboard");
        contentArea.add(wrapScrollable(booksPanel),      "Books");
        contentArea.add(wrapScrollable(membersPanel),    "Members");
        contentArea.add(issueReturnPanel,                "Issue/Return");
        contentArea.add(wrapScrollable(finesPanel),      "Fines");
        contentArea.add(wrapScrollable(searchPanel),     "Search");
        contentArea.add(wrapScrollable(reportsPanel),    "Reports");

        main.add(contentArea, BorderLayout.CENTER);

        // Status bar
        JPanel statusBar = buildStatusBar();
        main.add(statusBar, BorderLayout.SOUTH);

        root.add(sidebar, BorderLayout.WEST);
        root.add(main, BorderLayout.CENTER);
        setContentPane(root);

        // Show dashboard by default
        navigate("Dashboard");
    }

    // ─────────────────────────────────────────────────────────────────
    // SIDEBAR
    // ─────────────────────────────────────────────────────────────────
    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                GradientPaint gp = new GradientPaint(0, 0, UITheme.PRIMARY_DARK, 0, getHeight(), UITheme.PRIMARY);
                g2.setPaint(gp); g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        sidebar.setPreferredSize(new Dimension(210, 0));
        sidebar.setOpaque(false);

        // Logo area
        JPanel logoPanel = new JPanel(new GridBagLayout());
        logoPanel.setOpaque(false);
        logoPanel.setPreferredSize(new Dimension(210, 90));
        logoPanel.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(0x3949AB)));

        JPanel logoContent = new JPanel();
        logoContent.setLayout(new BoxLayout(logoContent, BoxLayout.Y_AXIS));
        logoContent.setOpaque(false);
        JLabel icon = new JLabel("📚");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        icon.setAlignmentX(CENTER_ALIGNMENT);
        JLabel appName = new JLabel("LibraryPro");
        appName.setFont(new Font("Segoe UI", Font.BOLD, 18));
        appName.setForeground(Color.WHITE); appName.setAlignmentX(CENTER_ALIGNMENT);
        JLabel version = new JLabel("v1.0  •  2026");
        version.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        version.setForeground(new Color(0x9FA8DA)); version.setAlignmentX(CENTER_ALIGNMENT);
        logoContent.add(icon); logoContent.add(appName); logoContent.add(version);
        logoPanel.add(logoContent);

        // Nav items
        JPanel nav = new JPanel();
        nav.setLayout(new BoxLayout(nav, BoxLayout.Y_AXIS));
        nav.setOpaque(false);
        nav.setBorder(BorderFactory.createEmptyBorder(12, 0, 12, 0));
        navButtons = new JButton[navIds.length];

        for (int i = 0; i < navIds.length; i++) {
            final String id = navIds[i];
            final String icon2 = navIcons[i];
            JButton btn = createNavButton(icon2, id);
            navButtons[i] = btn;
            btn.addActionListener(e -> navigate(id));
            nav.add(btn);
            if (i == 3) nav.add(createSeparator());
        }

        // Bottom: user info + logout
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(0x3949AB)),
            BorderFactory.createEmptyBorder(12, 14, 12, 14)));

        JLabel userLbl = new JLabel("👤  " + fullName);
        userLbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        userLbl.setForeground(Color.WHITE);
        JLabel roleLbl = new JLabel("  " + role.toUpperCase());
        roleLbl.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        roleLbl.setForeground(UITheme.ACCENT);

        JButton logoutBtn = new JButton("⏻  Logout") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(0xC62828, true));
                g2.fill(new RoundRectangle2D.Float(0,0,getWidth(),getHeight(),6,6));
                g2.setColor(Color.WHITE); g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2,
                    (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
            @Override protected void paintBorder(Graphics g) {}
        };
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        logoutBtn.setForeground(Color.WHITE); logoutBtn.setFocusPainted(false);
        logoutBtn.setContentAreaFilled(false); logoutBtn.setPreferredSize(new Dimension(0, 32));
        logoutBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> {
            int c = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?",
                "Logout", JOptionPane.YES_NO_OPTION);
            if (c == JOptionPane.YES_OPTION) { dispose(); new LoginFrame().setVisible(true); }
        });

        JPanel userInfo = new JPanel();
        userInfo.setLayout(new BoxLayout(userInfo, BoxLayout.Y_AXIS));
        userInfo.setOpaque(false);
        userInfo.add(userLbl); userInfo.add(roleLbl);
        userInfo.add(Box.createVerticalStrut(10));
        userInfo.add(logoutBtn);
        bottom.add(userInfo);

        sidebar.add(logoPanel, BorderLayout.NORTH);
        sidebar.add(new JScrollPane(nav) {{
            setBorder(BorderFactory.createEmptyBorder());
            setOpaque(false); getViewport().setOpaque(false);
        }}, BorderLayout.CENTER);
        sidebar.add(bottom, BorderLayout.SOUTH);
        return sidebar;
    }

    private JButton createNavButton(String icon, String label) {
        JButton btn = new JButton() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean isActive = Boolean.TRUE.equals(getClientProperty("active"));
                // Active background highlight
                if (isActive) {
                    g2.setColor(new Color(255, 255, 255, 35));
                    g2.fillRoundRect(6, 2, getWidth()-12, getHeight()-4, 8, 8);
                    // Accent left bar
                    g2.setColor(UITheme.ACCENT);
                    g2.fillRoundRect(0, 0, 4, getHeight(), 2, 2);
                }
                // Hover highlight
                else if (getModel().isRollover()) {
                    g2.setColor(new Color(255, 255, 255, 18));
                    g2.fillRoundRect(6, 2, getWidth()-12, getHeight()-4, 8, 8);
                }
                // Icon
                Color textColor = isActive ? Color.WHITE : new Color(0xB0BEC5);
                g2.setColor(textColor);
                g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 15));
                FontMetrics fmI = g2.getFontMetrics();
                g2.drawString(icon, 18, (getHeight() + fmI.getAscent() - fmI.getDescent()) / 2);
                // Label
                g2.setFont(new Font("Segoe UI", isActive ? Font.BOLD : Font.PLAIN, 13));
                g2.setColor(textColor);
                FontMetrics fmL = g2.getFontMetrics();
                g2.drawString(label, 44, (getHeight() + fmL.getAscent() - fmL.getDescent()) / 2);
                g2.dispose();
            }
            @Override protected void paintBorder(Graphics g) {}
        };
        btn.setMaximumSize(new Dimension(210, 44));
        btn.setPreferredSize(new Dimension(210, 44));
        btn.setContentAreaFilled(false);
        btn.setFocusPainted(false);
        btn.setRolloverEnabled(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("id", label);
        btn.putClientProperty("active", false);
        return btn;
    }

    private JSeparator createSeparator() {
        JSeparator sep = new JSeparator();
        sep.setForeground(new Color(0x3949AB));
        sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        return sep;
    }

    // ─────────────────────────────────────────────────────────────────
    // TOP BAR
    // ─────────────────────────────────────────────────────────────────
    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, UITheme.DIVIDER),
            BorderFactory.createEmptyBorder(10, 18, 10, 18)));

        JLabel pageTitle = new JLabel("Dashboard");
        pageTitle.setFont(UITheme.FONT_HEADING); pageTitle.setForeground(UITheme.TEXT_PRIMARY);
        pageTitle.setName("pageTitle");

        clockLabel = new JLabel();
        clockLabel.setFont(UITheme.FONT_LABEL); clockLabel.setForeground(UITheme.TEXT_MUTED);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        right.add(clockLabel);

        bar.add(pageTitle, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        bar.putClientProperty("pageTitle", pageTitle);
        return bar;
    }

    // ─────────────────────────────────────────────────────────────────
    // STATUS BAR
    // ─────────────────────────────────────────────────────────────────
    private JPanel buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(UITheme.PRIMARY_DARK);
        bar.setPreferredSize(new Dimension(0, 26));
        bar.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 14));

        JLabel left = new JLabel("🟢  Connected  |  User: " + username + "  |  Role: " + role);
        left.setFont(UITheme.FONT_SMALL); left.setForeground(new Color(0x9FA8DA));

        JLabel right = new JLabel("Student Hackathon 2026 – Library Management System");
        right.setFont(UITheme.FONT_SMALL); right.setForeground(new Color(0x9FA8DA));

        bar.add(left, BorderLayout.WEST); bar.add(right, BorderLayout.EAST);
        return bar;
    }

    // ─────────────────────────────────────────────────────────────────
    // NAVIGATION
    // ─────────────────────────────────────────────────────────────────
    private void navigate(String id) {
        cardLayout.show(contentArea, id);
        for (JButton btn : navButtons) {
            String btnId = (String) btn.getClientProperty("id");
            // Use reflection-free active state via repaint trick
            btn.putClientProperty("active", id.equals(btnId));
            btn.repaint();
        }
        // Update page title
        Component topBar = ((BorderLayout) ((JPanel) getContentPane().getComponent(1)).getLayout())
            .getLayoutComponent(BorderLayout.NORTH);
        if (topBar instanceof JPanel) {
            for (Component c : ((JPanel) topBar).getComponents()) {
                if (c instanceof JLabel && "pageTitle".equals(c.getName())) {
                    ((JLabel) c).setText(getPageTitle(id));
                }
            }
        }
        // Refresh panel data
        switch (id) {
            case "Dashboard":   dashboardPanel.refresh();   break;
            case "Books":       booksPanel.loadBooks();     break;
            case "Members":     membersPanel.loadMembers(); break;
            case "Issue/Return": issueReturnPanel.loadActiveTransactions(); break;
            case "Fines":       finesPanel.refresh();       break;
            case "Reports":     reportsPanel.refresh();     break;
        }
    }

    private String getPageTitle(String id) {
        switch (id) {
            case "Dashboard":   return "🏠  Dashboard – Overview";
            case "Books":       return "📚  Book Management";
            case "Members":     return "👥  Member Management";
            case "Issue/Return": return "🔄  Issue & Return Books";
            case "Fines":       return "💰  Fines & Overdue Management";
            case "Search":      return "🔍  Search";
            case "Reports":     return "📊  Reports & Export";
            default:            return id;
        }
    }

    // ─────────────────────────────────────────────────────────────────
    // CLOCK
    // ─────────────────────────────────────────────────────────────────
    private void startClock() {
        Timer t = new Timer(1000, e -> {
            clockLabel.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy  •  HH:mm:ss")));
        });
        t.start();
        t.setInitialDelay(0);
    }

    // ─────────────────────────────────────────────────────────────────
    // HELPERS
    // ─────────────────────────────────────────────────────────────────
    private JPanel wrapScrollable(JPanel panel) {
        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UITheme.BG);
        JScrollPane sp = new JScrollPane(panel);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.setBackground(UITheme.BG);
        sp.getViewport().setBackground(UITheme.BG);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        wrapper.add(sp, BorderLayout.CENTER);
        return wrapper;
    }
}
