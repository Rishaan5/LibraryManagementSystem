package library;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

public class UITheme {

    // ── Colour Palette ──────────────────────────────────────────────
    public static final Color PRIMARY        = new Color(0x1A237E);
    public static final Color PRIMARY_DARK   = new Color(0x0D1757);
    public static final Color PRIMARY_LIGHT  = new Color(0x3949AB);
    public static final Color ACCENT         = new Color(0xFFD600);
    public static final Color ACCENT_DARK    = new Color(0xF9A825);
    public static final Color BG             = new Color(0xF0F2F8);
    public static final Color CARD_BG        = Color.WHITE;
    public static final Color TEXT_PRIMARY   = new Color(0x1A1A2E);
    public static final Color TEXT_SECONDARY = new Color(0x5C6BC0);
    public static final Color TEXT_MUTED     = new Color(0x9E9E9E);
    public static final Color SUCCESS        = new Color(0x2E7D32);
    public static final Color SUCCESS_BG     = new Color(0xE8F5E9);
    public static final Color WARNING        = new Color(0xE65100);
    public static final Color WARNING_BG     = new Color(0xFFF3E0);
    public static final Color ERROR          = new Color(0xC62828);
    public static final Color ERROR_BG       = new Color(0xFFEBEE);
    public static final Color INFO           = new Color(0x1565C0);
    public static final Color DIVIDER        = new Color(0xE8EAF6);
    public static final Color TABLE_HEADER   = new Color(0x3949AB);
    public static final Color TABLE_ALT_ROW  = new Color(0xF5F7FF);
    public static final Color TABLE_SELECTED = new Color(0xC5CAE9);

    // ── Fonts ────────────────────────────────────────────────────────
    public static final Font FONT_TITLE   = new Font("Segoe UI", Font.BOLD, 22);
    public static final Font FONT_HEADING = new Font("Segoe UI", Font.BOLD, 16);
    public static final Font FONT_SUB     = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_BODY    = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL   = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_LABEL   = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font FONT_TABLE   = new Font("Segoe UI", Font.PLAIN, 12);

    // ── Global Look-and-Feel setup ───────────────────────────────────
    public static void applyGlobalTheme() {
        // Use cross-platform L&F so our custom colours are never overridden
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception ignored) {}

        UIManager.put("Panel.background",           BG);
        UIManager.put("Table.font",                 FONT_TABLE);
        UIManager.put("Table.background",           Color.WHITE);
        UIManager.put("Table.foreground",           TEXT_PRIMARY);
        UIManager.put("Table.selectionBackground",  TABLE_SELECTED);
        UIManager.put("Table.selectionForeground",  TEXT_PRIMARY);
        UIManager.put("Table.gridColor",            DIVIDER);
        UIManager.put("TableHeader.font",           new Font("Segoe UI", Font.BOLD, 12));
        UIManager.put("TableHeader.background",     TABLE_HEADER);
        UIManager.put("TableHeader.foreground",     Color.WHITE);
        UIManager.put("TableHeader.cellBorder",     BorderFactory.createEmptyBorder(0, 12, 0, 12));
        UIManager.put("TextField.font",             FONT_BODY);
        UIManager.put("TextField.background",       Color.WHITE);
        UIManager.put("TextField.foreground",       TEXT_PRIMARY);
        UIManager.put("TextField.caretForeground",  PRIMARY);
        UIManager.put("ComboBox.font",              FONT_BODY);
        UIManager.put("ComboBox.background",        Color.WHITE);
        UIManager.put("ComboBox.foreground",        TEXT_PRIMARY);
        UIManager.put("Label.font",                 FONT_BODY);
        UIManager.put("Label.foreground",           TEXT_PRIMARY);
        UIManager.put("Button.font",                FONT_BODY);
        UIManager.put("TabbedPane.font",            FONT_SUB);
        UIManager.put("TabbedPane.background",      BG);
        UIManager.put("TabbedPane.foreground",      TEXT_PRIMARY);
        UIManager.put("TabbedPane.selected",        Color.WHITE);
        UIManager.put("TabbedPane.selectedForeground", PRIMARY);
        UIManager.put("ScrollPane.background",      BG);
        UIManager.put("Viewport.background",        Color.WHITE);
        UIManager.put("OptionPane.background",      Color.WHITE);
        UIManager.put("OptionPane.messageForeground", TEXT_PRIMARY);
        UIManager.put("OptionPane.messageFont",     FONT_BODY);
        UIManager.put("OptionPane.buttonFont",      FONT_BODY);
        UIManager.put("ToolTip.font",               FONT_SMALL);
        UIManager.put("ToolTip.background",         new Color(0x1A237E));
        UIManager.put("ToolTip.foreground",         Color.WHITE);
        UIManager.put("Spinner.background",         Color.WHITE);
        UIManager.put("Spinner.foreground",         TEXT_PRIMARY);
        UIManager.put("CheckBox.foreground",        TEXT_PRIMARY);
        UIManager.put("CheckBox.background",        Color.WHITE);
    }

    // ── Gradient Header Panel ─────────────────────────────────────────
    public static JPanel createGradientHeader(String title, String subtitle) {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, PRIMARY, getWidth(), getHeight(), PRIMARY_LIGHT);
                g2.setPaint(gp); g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JLabel titleLbl = new JLabel(title);
        titleLbl.setFont(FONT_TITLE); titleLbl.setForeground(Color.WHITE);

        JLabel subLbl = new JLabel(subtitle);
        subLbl.setFont(FONT_SMALL); subLbl.setForeground(new Color(0xC5CAE9));

        JPanel text = new JPanel(new GridLayout(2, 1, 0, 2));
        text.setOpaque(false); text.add(titleLbl); text.add(subLbl);
        panel.add(text, BorderLayout.WEST);
        return panel;
    }

    // ── Card Panel ────────────────────────────────────────────────────
    public static JPanel createCard(Color bgColor) {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bgColor);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 12, 12));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        return card;
    }

    // ── Stat Card ────────────────────────────────────────────────────
    public static JPanel createStatCard(String label, String value, Color color, String icon) {
        JPanel card = createCard(CARD_BG);
        card.setLayout(new BorderLayout(8, 8));

        // Top: icon box
        JPanel iconBox = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 30));
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.dispose();
            }
        };
        iconBox.setPreferredSize(new Dimension(48, 48));
        iconBox.setOpaque(false);
        iconBox.setLayout(new GridBagLayout());
        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        iconLbl.setForeground(color);
        iconBox.add(iconLbl);

        JLabel valueLbl = new JLabel(value);
        valueLbl.setFont(new Font("Segoe UI", Font.BOLD, 28));
        valueLbl.setForeground(TEXT_PRIMARY);

        JLabel labelLbl = new JLabel(label);
        labelLbl.setFont(FONT_SMALL); labelLbl.setForeground(TEXT_MUTED);

        JPanel info = new JPanel(new GridLayout(2, 1, 0, 2));
        info.setOpaque(false); info.add(valueLbl); info.add(labelLbl);

        card.add(iconBox, BorderLayout.WEST);
        card.add(info, BorderLayout.CENTER);

        // Subtle shadow
        card.setBorder(BorderFactory.createCompoundBorder(
            new ShadowBorder(), BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        return card;
    }

    // ── Buttons ───────────────────────────────────────────────────────
    public static JButton primaryButton(String text) {
        return styledButton(text, PRIMARY, Color.WHITE, PRIMARY_DARK);
    }

    public static JButton accentButton(String text) {
        return styledButton(text, ACCENT, TEXT_PRIMARY, ACCENT_DARK);
    }

    public static JButton successButton(String text) {
        return styledButton(text, SUCCESS, Color.WHITE, new Color(0x1B5E20));
    }

    public static JButton dangerButton(String text) {
        return styledButton(text, ERROR, Color.WHITE, new Color(0x7F0000));
    }

    public static JButton secondaryButton(String text) {
        return styledButton(text, new Color(0xE8EAF6), TEXT_PRIMARY, new Color(0xC5CAE9));
    }

    private static JButton styledButton(String text, Color bg, Color fg, Color hover) {
        JButton btn = new JButton(text) {
            private boolean hovered = false;
            { addMouseListener(new MouseAdapter() {
                public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                public void mouseExited(MouseEvent e)  { hovered = false; repaint(); }
            });}
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(hovered ? hover : bg);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));
                g2.setColor(getForeground());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
            @Override protected void paintBorder(Graphics g) {}
        };
        btn.setForeground(fg);
        btn.setFont(FONT_LABEL);
        btn.setFocusPainted(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(120, 36));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    // ── Styled Text Field ─────────────────────────────────────────────
    public static JTextField styledField(String placeholder) {
        JTextField field = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setColor(TEXT_MUTED);
                    g2.setFont(FONT_BODY.deriveFont(Font.ITALIC));
                    g2.drawString(placeholder, 8, getHeight() / 2 + g2.getFontMetrics().getAscent() / 2 - 2);
                }
            }
        };
        field.setFont(FONT_BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(0xC5CAE9), 1, true),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        field.setBackground(Color.WHITE);
        field.setForeground(TEXT_PRIMARY);
        return field;
    }

    // ── Styled Label ─────────────────────────────────────────────────
    public static JLabel sectionLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_HEADING); lbl.setForeground(PRIMARY);
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        return lbl;
    }

    public static JLabel fieldLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_LABEL); lbl.setForeground(TEXT_SECONDARY);
        return lbl;
    }

    // ── Styled Table ─────────────────────────────────────────────────
    public static JTable styledTable(DefaultTableModel model) {
        JTable table = new JTable(model) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table.setFont(FONT_TABLE);
        table.setRowHeight(34);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setSelectionBackground(TABLE_SELECTED);
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setFillsViewportHeight(true);
        table.setBackground(Color.WHITE);
        table.setForeground(TEXT_PRIMARY);

        // Force header colours (overrides system L&F)
        table.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                JLabel lbl = new JLabel(v == null ? "" : v.toString()) {
                    @Override protected void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setColor(TABLE_HEADER);
                        g2.fillRect(0, 0, getWidth(), getHeight());
                        g2.setColor(new Color(0x5C6BC0));
                        g2.drawLine(getWidth()-1, 4, getWidth()-1, getHeight()-4);
                        g2.dispose();
                        super.paintComponent(g);
                    }
                };
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                lbl.setForeground(Color.WHITE);
                lbl.setOpaque(false);
                lbl.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                return lbl;
            }
        });
        table.getTableHeader().setPreferredSize(new Dimension(0, 38));
        table.getTableHeader().setBackground(TABLE_HEADER);
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setReorderingAllowed(false);

        // Cell renderer
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override public Component getTableCellRendererComponent(
                    JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, v, sel, foc, row, col);
                setFont(FONT_TABLE);
                setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
                setForeground(TEXT_PRIMARY);
                if (sel) {
                    setBackground(TABLE_SELECTED);
                    setForeground(TEXT_PRIMARY);
                } else {
                    setBackground(row % 2 == 0 ? Color.WHITE : TABLE_ALT_ROW);
                }
                return this;
            }
        });
        return table;
    }

    public static JScrollPane scrollPane(Component comp) {
        JScrollPane sp = new JScrollPane(comp);
        sp.setBorder(BorderFactory.createLineBorder(DIVIDER, 1, true));
        sp.getViewport().setBackground(Color.WHITE);
        return sp;
    }

    // ── Styled ComboBox ───────────────────────────────────────────────
    public static <T> JComboBox<T> styledCombo(T[] items) {
        JComboBox<T> combo = new JComboBox<>(items);
        combo.setFont(FONT_BODY);
        combo.setBackground(Color.WHITE);
        combo.setBorder(BorderFactory.createLineBorder(new Color(0xC5CAE9), 1));
        return combo;
    }

    // ── Panel with title ─────────────────────────────────────────────
    public static JPanel titledSection(String title) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(BorderFactory.createCompoundBorder(
            new RoundedBorder(DIVIDER, 1, 10),
            BorderFactory.createEmptyBorder(12, 14, 12, 14)));
        if (title != null) {
            JLabel lbl = new JLabel("  " + title + "  ");
            lbl.setFont(FONT_LABEL); lbl.setForeground(PRIMARY_LIGHT);
            p.setBorder(BorderFactory.createTitledBorder(
                new RoundedBorder(DIVIDER, 1, 10), "  " + title + "  ",
                TitledBorder.LEFT, TitledBorder.TOP, FONT_LABEL, PRIMARY_LIGHT));
        }
        return p;
    }

    // ── Inner Border classes ──────────────────────────────────────────
    public static class RoundedBorder extends AbstractBorder {
        private final Color color; private final int thickness, radius;
        public RoundedBorder(Color c, int t, int r) { color=c; thickness=t; radius=r; }
        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color); g2.setStroke(new BasicStroke(thickness));
            g2.draw(new RoundRectangle2D.Float(x, y, w-1, h-1, radius, radius));
            g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets(radius/2,radius/2,radius/2,radius/2); }
    }

    public static class ShadowBorder extends AbstractBorder {
        @Override public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            for (int i = 0; i < 3; i++) {
                g2.setColor(new Color(0, 0, 0, 15 - i * 4));
                g2.draw(new RoundRectangle2D.Float(x+i, y+i, w-2*i-1, h-2*i-1, 12, 12));
            }
            g2.dispose();
        }
        @Override public Insets getBorderInsets(Component c) { return new Insets(3, 3, 5, 5); }
    }

    // ── Status Badge ─────────────────────────────────────────────────
    public static JLabel statusBadge(String status) {
        JLabel badge = new JLabel(status, SwingConstants.CENTER);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        badge.setOpaque(true);
        badge.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
        switch (status.toUpperCase()) {
            case "ISSUED":
                badge.setBackground(new Color(0xBBDEFB));
                badge.setForeground(new Color(0x0D47A1));
                break;
            case "RETURNED":
                badge.setBackground(new Color(0xC8E6C9));
                badge.setForeground(new Color(0x1B5E20));
                break;
            case "OVERDUE":
                badge.setBackground(new Color(0xFFCDD2));
                badge.setForeground(new Color(0xB71C1C));
                break;
            default:
                badge.setBackground(new Color(0xEEEEEE));
                badge.setForeground(new Color(0x616161));
        }
        return badge;
    }


    public static JSpinner styledSpinner(int min, int max, int val) {
        JSpinner sp = new JSpinner(new SpinnerNumberModel(val, min, max, 1));
        sp.setFont(FONT_BODY);
        return sp;
    }
}
