package library.ui.panels;

import library.DatabaseManager;
import library.UITheme;
import library.models.Transaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class DashboardPanel extends JPanel {

    private final DatabaseManager db = DatabaseManager.getInstance();
    private JLabel booksVal, membersVal, issuedVal, overdueVal, finesVal;
    private JTable recentTable;
    private DefaultTableModel recentModel;

    public DashboardPanel() {
        setLayout(new BorderLayout(0, 0));
        setOpaque(false);
        buildUI();
    }

    private void buildUI() {
        // Top stats row
        JPanel statsPanel = new JPanel(new GridLayout(1, 5, 12, 0));
        statsPanel.setOpaque(false);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(18, 18, 10, 18));

        booksVal   = new JLabel("–");
        membersVal = new JLabel("–");
        issuedVal  = new JLabel("–");
        overdueVal = new JLabel("–");
        finesVal   = new JLabel("–");

        statsPanel.add(makeStatCard("Total Books",    booksVal,   UITheme.PRIMARY,  "📚"));
        statsPanel.add(makeStatCard("Active Members", membersVal, UITheme.SUCCESS,  "👥"));
        statsPanel.add(makeStatCard("Books Issued",   issuedVal,  UITheme.INFO,     "🔄"));
        statsPanel.add(makeStatCard("Overdue",        overdueVal, UITheme.WARNING,  "⏰"));
        statsPanel.add(makeStatCard("Fines Collected",finesVal,   UITheme.ACCENT_DARK,"💰"));

        // Middle row
        JPanel midPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        midPanel.setOpaque(false);
        midPanel.setBorder(BorderFactory.createEmptyBorder(0, 18, 10, 18));

        midPanel.add(buildOverdueAlert());
        midPanel.add(buildQuickStats());

        // Recent transactions
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setOpaque(false);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(0, 18, 18, 18));

        JPanel recentHeader = new JPanel(new BorderLayout());
        recentHeader.setOpaque(false);
        JLabel recentLbl = UITheme.sectionLabel("📋  Recent Transactions");
        recentHeader.add(recentLbl, BorderLayout.WEST);
        JButton refreshBtn = UITheme.secondaryButton("⟳ Refresh");
        refreshBtn.setPreferredSize(new Dimension(100, 30));
        refreshBtn.addActionListener(e -> refresh());
        recentHeader.add(refreshBtn, BorderLayout.EAST);
        recentHeader.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));

        String[] cols = {"Txn ID", "Member", "Book Title", "Issue Date", "Due Date", "Status"};
        recentModel = new DefaultTableModel(cols, 0);
        recentTable = UITheme.styledTable(recentModel);

        // Status column renderer
        recentTable.getColumnModel().getColumn(5).setCellRenderer((table, value, sel, foc, row, col) -> {
            String status = value == null ? "" : value.toString();
            JLabel lbl = UITheme.statusBadge(status);
            lbl.setOpaque(true);
            if (!sel) lbl.setBackground(row%2==0 ? Color.WHITE : UITheme.TABLE_ALT_ROW);
            return lbl;
        });
        recentTable.setColumnSelectionAllowed(false);
        recentTable.getColumnModel().getColumn(0).setPreferredWidth(130);
        recentTable.getColumnModel().getColumn(1).setPreferredWidth(160);
        recentTable.getColumnModel().getColumn(2).setPreferredWidth(220);
        recentTable.getColumnModel().getColumn(5).setPreferredWidth(90);

        JScrollPane sp = UITheme.scrollPane(recentTable);
        sp.setPreferredSize(new Dimension(0, 220));

        bottomPanel.add(recentHeader, BorderLayout.NORTH);
        bottomPanel.add(sp, BorderLayout.CENTER);

        add(statsPanel, BorderLayout.NORTH);
        JPanel center = new JPanel(new BorderLayout());
        center.setOpaque(false);
        center.add(midPanel, BorderLayout.NORTH);
        center.add(bottomPanel, BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        refresh();
    }

    private JPanel makeStatCard(String label, JLabel valueLabel, Color color, String icon) {
        JPanel card = new JPanel(new BorderLayout(10, 4)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fill(new java.awt.geom.RoundRectangle2D.Float(0,0,getWidth(),getHeight(),12,12));
                // left accent bar
                g2.setColor(color);
                g2.fill(new java.awt.geom.RoundRectangle2D.Float(0,0,4,getHeight(),4,4));
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createCompoundBorder(
            new UITheme.ShadowBorder(),
            BorderFactory.createEmptyBorder(14, 18, 14, 14)));

        JLabel iconLbl = new JLabel(icon);
        iconLbl.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 30));
        valueLabel.setForeground(UITheme.TEXT_PRIMARY);

        JLabel labelLbl = new JLabel(label);
        labelLbl.setFont(UITheme.FONT_SMALL); labelLbl.setForeground(UITheme.TEXT_MUTED);

        JPanel right = new JPanel(new GridLayout(2, 1, 0, 2));
        right.setOpaque(false);
        right.add(valueLabel); right.add(labelLbl);

        card.add(iconLbl, BorderLayout.WEST);
        card.add(right, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildOverdueAlert() {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.WARNING_BG);
                g2.fill(new java.awt.geom.RoundRectangle2D.Float(0,0,getWidth(),getHeight(),12,12));
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createCompoundBorder(
            new UITheme.ShadowBorder(),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)));

        JLabel header = new JLabel("⏰  Overdue Books Alert");
        header.setFont(UITheme.FONT_SUB); header.setForeground(UITheme.WARNING);
        header.setBorder(BorderFactory.createEmptyBorder(0,0,8,0));

        String[] cols = {"Member", "Book", "Due Date", "Days Late"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable table = UITheme.styledTable(model);
        table.setBackground(new Color(0xFFFDE7));
        table.setRowHeight(28);

        List<Transaction> overdue = db.getOverdueTransactions();
        for (Transaction t : overdue) {
            long days = java.time.temporal.ChronoUnit.DAYS.between(
                LocalDate.parse(t.getDueDate()), LocalDate.now());
            model.addRow(new Object[]{t.getMemberName(), t.getBookTitle(), t.getDueDate(), days + " days"});
        }
        if (overdue.isEmpty()) {
            model.addRow(new Object[]{"No overdue books", "", "", ""});
        }

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getViewport().setBackground(new Color(0xFFFDE7));
        sp.setPreferredSize(new Dimension(0, 130));

        panel.add(header, BorderLayout.NORTH);
        panel.add(sp, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildQuickStats() {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UITheme.SUCCESS_BG);
                g2.fill(new java.awt.geom.RoundRectangle2D.Float(0,0,getWidth(),getHeight(),12,12));
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createCompoundBorder(
            new UITheme.ShadowBorder(),
            BorderFactory.createEmptyBorder(14, 16, 14, 16)));

        JLabel header = new JLabel("✅  Library at a Glance");
        header.setFont(UITheme.FONT_SUB); header.setForeground(UITheme.SUCCESS);
        header.setBorder(BorderFactory.createEmptyBorder(0,0,12,0));

        JPanel stats = new JPanel(new GridLayout(0, 1, 0, 8));
        stats.setOpaque(false);

        String today = LocalDate.now().toString();
        stats.add(glanceLine("📅  Today", today));
        stats.add(glanceLine("📚  Total Books in Library", String.valueOf(db.getTotalBooks())));
        stats.add(glanceLine("👥  Active Members", String.valueOf(db.getTotalMembers())));
        stats.add(glanceLine("🔄  Currently Issued", String.valueOf(db.getBooksIssued())));
        stats.add(glanceLine("💰  Fines Collected", "₹" + String.format("%.2f", db.getTotalFinesCollected())));

        panel.add(header, BorderLayout.NORTH);
        panel.add(stats, BorderLayout.CENTER);
        return panel;
    }

    private JPanel glanceLine(String label, String value) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        JLabel lLbl = new JLabel(label);
        lLbl.setFont(UITheme.FONT_SMALL); lLbl.setForeground(UITheme.TEXT_SECONDARY);
        JLabel vLbl = new JLabel(value);
        vLbl.setFont(new Font("Segoe UI", Font.BOLD, 12)); vLbl.setForeground(UITheme.TEXT_PRIMARY);
        row.add(lLbl, BorderLayout.WEST); row.add(vLbl, BorderLayout.EAST);
        return row;
    }

    public void refresh() {
        booksVal.setText(String.valueOf(db.getTotalBooks()));
        membersVal.setText(String.valueOf(db.getTotalMembers()));
        issuedVal.setText(String.valueOf(db.getBooksIssued()));
        overdueVal.setText(String.valueOf(db.getOverdueCount()));
        finesVal.setText("₹" + String.format("%.0f", db.getTotalFinesCollected()));

        recentModel.setRowCount(0);
        List<Transaction> list = db.getAllTransactions();
        int count = Math.min(list.size(), 15);
        for (int i = 0; i < count; i++) {
            Transaction t = list.get(i);
            String status = t.isOverdue() ? "OVERDUE" : t.getStatus();
            recentModel.addRow(new Object[]{
                t.getTransactionId(), t.getMemberName(), t.getBookTitle(),
                t.getIssueDate(), t.getDueDate(), status
            });
        }
    }


}
