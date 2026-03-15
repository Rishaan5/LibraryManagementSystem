package library.ui.panels;

import library.DatabaseManager;
import library.UITheme;
import library.models.Transaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class FinesPanel extends JPanel {

    private final DatabaseManager db = DatabaseManager.getInstance();
    private DefaultTableModel overdueModel;
    private JTable overdueTable;
    private JLabel totalFinesLbl, collectedLbl, pendingLbl;
    // Calculator
    private JTextField calcIssueDateF, calcDueDateF, calcReturnDateF;
    private JLabel calcResultLbl;

    public FinesPanel() {
        setLayout(new BorderLayout(12, 0));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(14, 18, 18, 18));
        buildUI();
    }

    private void buildUI() {
        // Left: overdue table
        JPanel left = new JPanel(new BorderLayout());
        left.setOpaque(false);

        // Summary cards
        JPanel summary = new JPanel(new GridLayout(1, 3, 10, 0));
        summary.setOpaque(false);
        summary.setBorder(BorderFactory.createEmptyBorder(0, 0, 12, 0));

        totalFinesLbl   = bigLabel("₹0.00");
        collectedLbl    = bigLabel("₹0.00");
        pendingLbl      = bigLabel("₹0.00");

        summary.add(summaryCard("Total Fines Due",  totalFinesLbl,  UITheme.WARNING));
        summary.add(summaryCard("Fines Collected",  collectedLbl,   UITheme.SUCCESS));
        summary.add(summaryCard("Pending Fines",    pendingLbl,     UITheme.ERROR));

        JPanel tableHeader = new JPanel(new BorderLayout());
        tableHeader.setOpaque(false);
        tableHeader.setBorder(BorderFactory.createEmptyBorder(0, 0, 8, 0));
        JLabel tableLbl = UITheme.sectionLabel("⏰  Overdue & Pending Fines");
        JButton refreshBtn = UITheme.secondaryButton("⟳ Refresh");
        refreshBtn.setPreferredSize(new Dimension(100, 30));
        tableHeader.add(tableLbl, BorderLayout.WEST);
        tableHeader.add(refreshBtn, BorderLayout.EAST);

        String[] cols = {"Txn ID", "Member", "Book Title", "Issue Date", "Due Date", "Days Late", "Fine (₹)", "Status"};
        overdueModel = new DefaultTableModel(cols, 0);
        overdueTable = UITheme.styledTable(overdueModel);
        overdueTable.getColumnModel().getColumn(0).setPreferredWidth(110);
        overdueTable.getColumnModel().getColumn(1).setPreferredWidth(140);
        overdueTable.getColumnModel().getColumn(2).setPreferredWidth(200);
        overdueTable.getColumnModel().getColumn(5).setPreferredWidth(80);
        overdueTable.getColumnModel().getColumn(6).setPreferredWidth(80);
        overdueTable.getColumnModel().getColumn(7).setPreferredWidth(80);

        overdueTable.getColumnModel().getColumn(7).setCellRenderer((t, val, sel, foc, row, col) -> {
            JLabel lbl = UITheme.statusBadge(val == null ? "" : val.toString());
            lbl.setOpaque(true);
            if (!sel) lbl.setBackground(row%2==0 ? Color.WHITE : UITheme.TABLE_ALT_ROW);
            return lbl;
        });

        JScrollPane sp = UITheme.scrollPane(overdueTable);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        btnRow.setOpaque(false);
        JButton collectBtn = UITheme.successButton("💰  Mark Fine Paid");
        JButton waiveBtn   = UITheme.secondaryButton("🔓  Waive Fine");
        collectBtn.setPreferredSize(new Dimension(160, 36));
        waiveBtn.setPreferredSize(new Dimension(120, 36));
        btnRow.add(waiveBtn); btnRow.add(collectBtn);

        left.add(summary, BorderLayout.NORTH);
        JPanel tableSection = new JPanel(new BorderLayout());
        tableSection.setOpaque(false);
        tableSection.add(tableHeader, BorderLayout.NORTH);
        tableSection.add(sp, BorderLayout.CENTER);
        tableSection.add(btnRow, BorderLayout.SOUTH);
        left.add(tableSection, BorderLayout.CENTER);

        // Right: calculator + fine rate info
        JPanel right = new JPanel(new BorderLayout(0, 12));
        right.setOpaque(false);
        right.setPreferredSize(new Dimension(280, 0));
        right.add(buildCalculatorPanel(), BorderLayout.NORTH);
        right.add(buildFineRateInfo(), BorderLayout.CENTER);

        add(left, BorderLayout.CENTER);
        add(right, BorderLayout.EAST);

        // Listeners
        refreshBtn.addActionListener(e -> refresh());
        collectBtn.addActionListener(e -> markFinePaid(true));
        waiveBtn.addActionListener(e -> markFinePaid(false));

        refresh();
    }

    // ─────────────────────────────────────────────────────────────────
    // Fine Calculator Panel
    // ─────────────────────────────────────────────────────────────────
    private JPanel buildCalculatorPanel() {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fill(new java.awt.geom.RoundRectangle2D.Float(0,0,getWidth(),getHeight(),12,12));
                g2.dispose();
            }
        };
        panel.setOpaque(false);
        panel.setBorder(new UITheme.ShadowBorder());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.ACCENT_DARK);
        header.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        JLabel title = new JLabel("🧮  Fine Calculator");
        title.setFont(UITheme.FONT_SUB); title.setForeground(UITheme.TEXT_PRIMARY);
        header.add(title);

        JPanel body = new JPanel(new GridBagLayout());
        body.setBackground(Color.WHITE);
        body.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.insets = new Insets(5, 2, 5, 2);
        gbc.anchor = GridBagConstraints.WEST;

        calcIssueDateF  = UITheme.styledField(LocalDate.now().toString());
        calcDueDateF    = UITheme.styledField(LocalDate.now().plusDays(14).toString());
        calcReturnDateF = UITheme.styledField("YYYY-MM-DD or blank=today");
        calcResultLbl   = new JLabel("Fine: ₹0.00");
        calcResultLbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        calcResultLbl.setForeground(UITheme.ERROR);
        calcResultLbl.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridx=0; gbc.gridy=0; gbc.weightx=0.4; body.add(UITheme.fieldLabel("Issue Date"), gbc);
        gbc.gridx=1; gbc.weightx=0.6; body.add(calcIssueDateF, gbc);
        gbc.gridx=0; gbc.gridy=1; gbc.weightx=0.4; body.add(UITheme.fieldLabel("Due Date"), gbc);
        gbc.gridx=1; gbc.weightx=0.6; body.add(calcDueDateF, gbc);
        gbc.gridx=0; gbc.gridy=2; gbc.weightx=0.4; body.add(UITheme.fieldLabel("Return Date"), gbc);
        gbc.gridx=1; gbc.weightx=0.6; body.add(calcReturnDateF, gbc);

        JButton calcBtn = UITheme.accentButton("Calculate");
        calcBtn.setPreferredSize(new Dimension(0, 36));
        gbc.gridx=0; gbc.gridy=3; gbc.gridwidth=2; gbc.insets=new Insets(10,2,6,2);
        body.add(calcBtn, gbc);
        gbc.gridy=4; gbc.insets=new Insets(4,2,4,2);
        body.add(calcResultLbl, gbc);

        calcBtn.addActionListener(e -> calculateFine());
        // Auto-fill today's date on click
        calcReturnDateF.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (calcReturnDateF.getText().isEmpty()) calcReturnDateF.setText(LocalDate.now().toString());
            }
        });

        panel.add(header, BorderLayout.NORTH);
        panel.add(body, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildFineRateInfo() {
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
        panel.setBorder(new UITheme.ShadowBorder());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.SUCCESS);
        header.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        JLabel title = new JLabel("📋  Fine Policy");
        title.setFont(UITheme.FONT_SUB); title.setForeground(Color.WHITE);
        header.add(title);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setOpaque(false);
        body.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        String[][] rules = {
            {"📚 Loan Period", "14 days (default)"},
            {"💰 Fine Rate", "₹2.00 per day"},
            {"🕐 Grace Period", "None"},
            {"📅 Calculation", "Issue Date → Due Date"},
            {"⚠  Overdue", "Fine = Days Late × ₹2"}
        };
        for (String[] r : rules) {
            JPanel row = new JPanel(new BorderLayout());
            row.setOpaque(false);
            row.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
            JLabel lbl = new JLabel(r[0]); lbl.setFont(UITheme.FONT_SMALL); lbl.setForeground(UITheme.TEXT_SECONDARY);
            JLabel val = new JLabel(r[1]); val.setFont(new Font("Segoe UI", Font.BOLD, 11)); val.setForeground(UITheme.TEXT_PRIMARY);
            row.add(lbl, BorderLayout.WEST); row.add(val, BorderLayout.EAST);
            body.add(row);
            body.add(new JSeparator() {{ setForeground(UITheme.DIVIDER); setMaximumSize(new Dimension(Integer.MAX_VALUE, 1)); }});
        }

        panel.add(header, BorderLayout.NORTH);
        panel.add(body, BorderLayout.CENTER);
        return panel;
    }

    // ─────────────────────────────────────────────────────────────────
    // LOGIC
    // ─────────────────────────────────────────────────────────────────
    private void calculateFine() {
        try {
            LocalDate due    = LocalDate.parse(calcDueDateF.getText().trim());
            String retStr    = calcReturnDateF.getText().trim();
            LocalDate retDate = retStr.isEmpty() ? LocalDate.now() : LocalDate.parse(retStr);
            long daysLate    = ChronoUnit.DAYS.between(due, retDate);
            double fine      = Math.max(0, daysLate * Transaction.FINE_PER_DAY);
            calcResultLbl.setText(daysLate <= 0 ? "No Fine Due ✓" : "Fine: ₹" + String.format("%.2f", fine));
            calcResultLbl.setForeground(daysLate <= 0 ? UITheme.SUCCESS : UITheme.ERROR);
        } catch (Exception e) {
            calcResultLbl.setText("Invalid date format");
            calcResultLbl.setForeground(UITheme.ERROR);
        }
    }

    private void markFinePaid(boolean paid) {
        // In this version we just process a return from the overdue list
        int row = overdueTable.getSelectedRow();
        if (row < 0) { alert("Select a transaction first."); return; }
        String txnId = overdueModel.getValueAt(row, 0).toString();
        String member = overdueModel.getValueAt(row, 1).toString();
        String fine   = overdueModel.getValueAt(row, 6).toString();

        String action = paid ? "Collect ₹" + fine + " fine from " + member + "?" :
                               "Waive fine for " + member + "?";
        int confirm = JOptionPane.showConfirmDialog(this, action, paid ? "Collect Fine" : "Waive Fine", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            // Find the DB transaction by txnId and process return
            List<Transaction> active = db.getActiveTransactions();
            for (Transaction t : active) {
                if (t.getTransactionId().equals(txnId)) {
                    double fineAmt = paid ? Double.parseDouble(fine.replace(",","")) : 0;
                    db.returnBook(t.getId(), fineAmt, paid);
                    break;
                }
            }
            success(paid ? "Fine collected and book returned." : "Fine waived and book returned.");
            refresh();
        }
    }

    public void refresh() {
        overdueModel.setRowCount(0);
        List<Transaction> overdue = db.getOverdueTransactions();
        double totalFine = 0;
        for (Transaction t : overdue) {
            double fine = t.calculateFine();
            totalFine += fine;
            long daysLate = ChronoUnit.DAYS.between(LocalDate.parse(t.getDueDate()), LocalDate.now());
            overdueModel.addRow(new Object[]{
                t.getTransactionId(), t.getMemberName(), t.getBookTitle(),
                t.getIssueDate(), t.getDueDate(), daysLate,
                String.format("%.2f", fine), "OVERDUE"
            });
        }
        totalFinesLbl.setText("₹" + String.format("%.2f", totalFine));
        double collected = db.getTotalFinesCollected();
        collectedLbl.setText("₹" + String.format("%.2f", collected));
        pendingLbl.setText("₹" + String.format("%.2f", totalFine));
    }

    // Helpers
    private JPanel summaryCard(String label, JLabel valueLabel, Color color) {
        JPanel card = new JPanel(new BorderLayout(0, 4)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fill(new java.awt.geom.RoundRectangle2D.Float(0,0,getWidth(),getHeight(),10,10));
                g2.setColor(color); g2.setStroke(new java.awt.BasicStroke(3));
                g2.drawLine(0, getHeight()-3, getWidth(), getHeight()-3);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createCompoundBorder(
            new UITheme.ShadowBorder(), BorderFactory.createEmptyBorder(10,12,10,12)));
        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.FONT_SMALL); lbl.setForeground(UITheme.TEXT_MUTED);
        valueLabel.setForeground(color);
        card.add(lbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JLabel bigLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        return lbl;
    }

    private void alert(String msg)   { JOptionPane.showMessageDialog(this, msg, "Info",    JOptionPane.INFORMATION_MESSAGE); }
    private void success(String msg) { JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE); }
}
