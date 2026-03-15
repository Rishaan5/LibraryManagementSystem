package library.ui;

import library.DatabaseManager;
import library.UITheme;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel statusLabel;
    private JButton loginButton;
    private String loggedInUser;
    private String loggedInRole;

    public LoginFrame() {
        initUI();
    }

    private void initUI() {
        setTitle("Library Management System – Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(880, 560);
        setLocationRelativeTo(null);
        setResizable(false);
        setUndecorated(true);
        setShape(new RoundRectangle2D.Double(0, 0, 880, 560, 20, 20));

        JPanel root = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth(), getHeight(), 20, 20));
                g2.dispose();
            }
        };
        root.setBackground(Color.WHITE);

        // ── Left decorative panel ──────────────────────────────────
        JPanel leftPanel = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, UITheme.PRIMARY_DARK, getWidth(), getHeight(), UITheme.PRIMARY_LIGHT);
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Double(0, 0, getWidth() + 20, getHeight(), 20, 20));
                g2.dispose();
            }
        };
        leftPanel.setOpaque(false);
        leftPanel.setPreferredSize(new Dimension(380, 560));

        JPanel leftContent = new JPanel();
        leftContent.setLayout(new BoxLayout(leftContent, BoxLayout.Y_AXIS));
        leftContent.setOpaque(false);

        // Big icon
        JLabel bookIcon = new JLabel("📚", SwingConstants.CENTER);
        bookIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        bookIcon.setAlignmentX(CENTER_ALIGNMENT);

        JLabel appName = new JLabel("LibraryPro");
        appName.setFont(new Font("Segoe UI", Font.BOLD, 30));
        appName.setForeground(Color.WHITE); appName.setAlignmentX(CENTER_ALIGNMENT);

        JLabel tagline = new JLabel("<html><div style='text-align:center'>Manage your library<br>with elegance</div></html>");
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tagline.setForeground(new Color(0xC5CAE9)); tagline.setAlignmentX(CENTER_ALIGNMENT);

        JSeparator sep = new JSeparator(SwingConstants.HORIZONTAL);
        sep.setForeground(new Color(0x5C6BC0)); sep.setMaximumSize(new Dimension(200, 1));
        sep.setAlignmentX(CENTER_ALIGNMENT);

        // Feature bullets
        String[] features = { "📖  Comprehensive Book Management",
                               "👥  Member & User Tracking",
                               "🔄  Issue & Return System",
                               "💰  Fine Calculation Engine",
                               "📊  Analytics Dashboard" };
        JPanel bullets = new JPanel();
        bullets.setLayout(new BoxLayout(bullets, BoxLayout.Y_AXIS));
        bullets.setOpaque(false); bullets.setAlignmentX(CENTER_ALIGNMENT);
        for (String f : features) {
            JLabel lbl = new JLabel(f);
            lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            lbl.setForeground(new Color(0xB0BEC5));
            lbl.setAlignmentX(CENTER_ALIGNMENT);
            lbl.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));
            bullets.add(lbl);
        }

        leftContent.add(Box.createVerticalStrut(40));
        leftContent.add(bookIcon);
        leftContent.add(Box.createVerticalStrut(12));
        leftContent.add(appName);
        leftContent.add(Box.createVerticalStrut(8));
        leftContent.add(tagline);
        leftContent.add(Box.createVerticalStrut(20));
        leftContent.add(sep);
        leftContent.add(Box.createVerticalStrut(20));
        leftContent.add(bullets);

        leftPanel.add(leftContent);

        // ── Right login panel ──────────────────────────────────────
        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setOpaque(false);
        formPanel.setMaximumSize(new Dimension(320, 500));

        // Close button
        JPanel topRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        topRow.setOpaque(false);
        JButton closeBtn = new JButton("✕");
        closeBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        closeBtn.setForeground(UITheme.TEXT_MUTED); closeBtn.setContentAreaFilled(false);
        closeBtn.setBorderPainted(false); closeBtn.setFocusPainted(false);
        closeBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        closeBtn.addActionListener(e -> System.exit(0));
        topRow.add(closeBtn);

        JLabel welcomeLbl = new JLabel("Welcome Back!");
        welcomeLbl.setFont(new Font("Segoe UI", Font.BOLD, 26));
        welcomeLbl.setForeground(UITheme.TEXT_PRIMARY);
        welcomeLbl.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subLbl = new JLabel("Sign in to your account");
        subLbl.setFont(UITheme.FONT_BODY); subLbl.setForeground(UITheme.TEXT_MUTED);
        subLbl.setAlignmentX(LEFT_ALIGNMENT);

        // Username field
        JLabel userLbl = new JLabel("Username");
        userLbl.setFont(UITheme.FONT_LABEL); userLbl.setForeground(UITheme.TEXT_SECONDARY);
        userLbl.setAlignmentX(LEFT_ALIGNMENT);
        usernameField = createLoginField("Enter your username");
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        usernameField.setAlignmentX(LEFT_ALIGNMENT);

        // Password field
        JLabel passLbl = new JLabel("Password");
        passLbl.setFont(UITheme.FONT_LABEL); passLbl.setForeground(UITheme.TEXT_SECONDARY);
        passLbl.setAlignmentX(LEFT_ALIGNMENT);
        passwordField = new JPasswordField();
        stylePasswordField(passwordField, "Enter your password");
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        passwordField.setAlignmentX(LEFT_ALIGNMENT);

        // Status label
        statusLabel = new JLabel(" ");
        statusLabel.setFont(UITheme.FONT_SMALL); statusLabel.setForeground(UITheme.ERROR);
        statusLabel.setAlignmentX(LEFT_ALIGNMENT);

        // Login button
        loginButton = new JButton("Sign In") {
            private boolean hovered = false;
            { addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
            });}
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0,
                    hovered ? UITheme.PRIMARY_DARK : UITheme.PRIMARY,
                    getWidth(), 0,
                    hovered ? UITheme.PRIMARY : UITheme.PRIMARY_LIGHT);
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.setColor(Color.WHITE); g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2,
                    (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
            @Override protected void paintBorder(Graphics g) {}
        };
        loginButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginButton.setForeground(Color.WHITE); loginButton.setFocusPainted(false);
        loginButton.setContentAreaFilled(false); loginButton.setBorderPainted(false);
        loginButton.setPreferredSize(new Dimension(100, 42));
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginButton.setAlignmentX(LEFT_ALIGNMENT);
        loginButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        loginButton.addActionListener(e -> doLogin());

        // Hint
        JLabel hintLbl = new JLabel("Default: admin / admin123  or  librarian / lib123");
        hintLbl.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hintLbl.setForeground(UITheme.TEXT_MUTED); hintLbl.setAlignmentX(LEFT_ALIGNMENT);

        // Enter key listener
        KeyAdapter enter = new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) doLogin();
            }
        };
        usernameField.addKeyListener(enter);
        passwordField.addKeyListener(enter);

        formPanel.add(topRow);
        formPanel.add(Box.createVerticalStrut(10));
        formPanel.add(welcomeLbl);
        formPanel.add(Box.createVerticalStrut(4));
        formPanel.add(subLbl);
        formPanel.add(Box.createVerticalStrut(28));
        formPanel.add(userLbl);
        formPanel.add(Box.createVerticalStrut(6));
        formPanel.add(usernameField);
        formPanel.add(Box.createVerticalStrut(16));
        formPanel.add(passLbl);
        formPanel.add(Box.createVerticalStrut(6));
        formPanel.add(passwordField);
        formPanel.add(Box.createVerticalStrut(8));
        formPanel.add(statusLabel);
        formPanel.add(Box.createVerticalStrut(16));
        formPanel.add(loginButton);
        formPanel.add(Box.createVerticalStrut(16));
        formPanel.add(hintLbl);

        rightPanel.add(formPanel);

        root.add(leftPanel, BorderLayout.WEST);
        root.add(rightPanel, BorderLayout.CENTER);
        setContentPane(root);

        // Drag support
        Point[] drag = {null};
        root.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { drag[0] = e.getPoint(); }
        });
        root.addMouseMotionListener(new MouseMotionAdapter() {
            public void mouseDragged(MouseEvent e) {
                if (drag[0] != null) {
                    Point loc = getLocation();
                    setLocation(loc.x + e.getX() - drag[0].x, loc.y + e.getY() - drag[0].y);
                }
            }
        });
    }

    private JTextField createLoginField(String placeholder) {
        JTextField f = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setColor(UITheme.TEXT_MUTED);
                    g2.setFont(UITheme.FONT_BODY.deriveFont(Font.ITALIC));
                    g2.drawString(placeholder, 10, getHeight()/2 + g2.getFontMetrics().getAscent()/2 - 2);
                }
            }
        };
        f.setFont(UITheme.FONT_BODY);
        f.setBackground(new Color(0xF5F7FF));
        f.setForeground(UITheme.TEXT_PRIMARY);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xC5CAE9), 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        return f;
    }

    private void stylePasswordField(JPasswordField f, String placeholder) {
        f.setFont(UITheme.FONT_BODY);
        f.setBackground(new Color(0xF5F7FF));
        f.setForeground(UITheme.TEXT_PRIMARY);
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xC5CAE9), 1, true),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)));
    }

    private void doLogin() {
        String user = usernameField.getText().trim();
        String pass = new String(passwordField.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            statusLabel.setText("⚠  Please enter username and password.");
            return;
        }
        loginButton.setEnabled(false);
        loginButton.setText("Signing in…");
        String[] result = DatabaseManager.getInstance().authenticate(user, pass);
        if (result != null) {
            loggedInUser = user;
            loggedInRole = result[0];
            statusLabel.setForeground(UITheme.SUCCESS);
            statusLabel.setText("✓  Login successful! Loading…");
            Timer t = new Timer(500, e -> {
                dispose();
                new MainFrame(loggedInUser, loggedInRole, result[1]).setVisible(true);
            });
            t.setRepeats(false); t.start();
        } else {
            statusLabel.setForeground(UITheme.ERROR);
            statusLabel.setText("✗  Invalid username or password.");
            loginButton.setEnabled(true);
            loginButton.setText("Sign In");
            passwordField.setText("");
        }
    }
}
