package library.ui.panels;

import library.DatabaseManager;
import library.UITheme;
import library.models.Book;
import library.models.Member;
import library.models.Transaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class IssueReturnPanel extends JPanel {

    private final DatabaseManager db = DatabaseManager.getInstance();
    private final String currentUser;

    // Issue panel fields
    private JTextField issueMemberIdF, issueBookIsbnF;
    private JLabel issueMemberInfoLbl, issueBookInfoLbl, issueDueDateLbl;
    private JSpinner issueDaysSpin;
    private Member selectedMember;
    private Book    selectedBook;

    // Return panel fields
    private JTextField returnTxnF, returnMemberF;
    private JTable activeTable;
    private DefaultTableModel activeModel;

    public IssueReturnPanel(String currentUser) {
        this.currentUser = currentUser;
        setLayout(new GridLayout(1, 2, 12, 0));
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(14, 18, 18, 18));
        buildIssuePanel();
        buildReturnPanel();
    }

    // ─────────────────────────────────────────────────────────────────
    // ISSUE BOOK PANEL
    // ─────────────────────────────────────────────────────────────────
    private void buildIssuePanel() {
        JPanel outer = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fill(new java.awt.geom.RoundRectangle2D.Float(0,0,getWidth(),getHeight(),12,12));
                g2.dispose();
            }
        };
        outer.setOpaque(false);
        outer.setBorder(new UITheme.ShadowBorder());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UITheme.PRIMARY);
        header.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        JLabel title = new JLabel("📥  Issue Book");
        title.setFont(UITheme.FONT_HEADING); title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        JPanel body = new JPanel(new GridBagLayout());
        body.setBackground(Color.WHITE);
        body.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.insets = new Insets(6, 4, 6, 4);

        // Member lookup
        issueMemberIdF = UITheme.styledField("Enter Member ID");
        issueMemberIdF.setPreferredSize(new Dimension(0, 36));
        JButton memberLookupBtn = UITheme.primaryButton("Lookup");
        memberLookupBtn.setPreferredSize(new Dimension(90, 36));
        issueMemberInfoLbl = infoLabel(" ");

        // Book lookup
        issueBookIsbnF = UITheme.styledField("Enter Book ISBN");
        issueBookIsbnF.setPreferredSize(new Dimension(0, 36));
        JButton bookLookupBtn = UITheme.primaryButton("Lookup");
        bookLookupBtn.setPreferredSize(new Dimension(90, 36));
        issueBookInfoLbl = infoLabel(" ");

        // Days
        issueDaysSpin = UITheme.styledSpinner(1, 60, 14);
        issueDueDateLbl = new JLabel("Due: " + LocalDate.now().plusDays(14));
        issueDueDateLbl.setFont(UITheme.FONT_LABEL); issueDueDateLbl.setForeground(UITheme.TEXT_SECONDARY);
        issueDaysSpin.addChangeListener(e -> {
            int days = (int) issueDaysSpin.getValue();
            issueDueDateLbl.setText("Due: " + LocalDate.now().plusDays(days));
        });

        // Layout
        addRow(body, gbc, 0, "Member ID *", issueMemberIdF, memberLookupBtn);
        addInfoRow(body, gbc, 1, issueMemberInfoLbl);
        addRow(body, gbc, 2, "Book ISBN *", issueBookIsbnF, bookLookupBtn);
        addInfoRow(body, gbc, 3, issueBookInfoLbl);
        addSpinnerRow(body, gbc, 4, "Loan Period (days)", issueDaysSpin, issueDueDateLbl);

        // Issue button
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 3; gbc.insets = new Insets(18, 4, 4, 4);
        JButton issueBtn = new JButton("📥  Issue Book") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0,0, UITheme.PRIMARY, getWidth(),0, UITheme.PRIMARY_LIGHT);
                g2.setPaint(gp);
                g2.fill(new java.awt.geom.RoundRectangle2D.Float(0,0,getWidth(),getHeight(),8,8));
                g2.setColor(Color.WHITE); g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2,
                    (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
            @Override protected void paintBorder(Graphics g) {}
        };
        issueBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        issueBtn.setForeground(Color.WHITE); issueBtn.setFocusPainted(false);
        issueBtn.setContentAreaFilled(false); issueBtn.setPreferredSize(new Dimension(0, 44));
        issueBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        body.add(issueBtn, gbc);

        // Listeners
        memberLookupBtn.addActionListener(e -> lookupMember());
        bookLookupBtn.addActionListener(e -> lookupBook());
        issueBookIsbnF.addActionListener(e -> lookupBook());
        issueMemberIdF.addActionListener(e -> lookupMember());
        issueBtn.addActionListener(e -> doIssue());

        outer.add(header, BorderLayout.NORTH);
        outer.add(body, BorderLayout.CENTER);
        add(outer);
    }

    // ─────────────────────────────────────────────────────────────────
    // RETURN BOOK PANEL
    // ─────────────────────────────────────────────────────────────────
    private void buildReturnPanel() {
        JPanel outer = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fill(new java.awt.geom.RoundRectangle2D.Float(0,0,getWidth(),getHeight(),12,12));
                g2.dispose();
            }
        };
        outer.setOpaque(false);
        outer.setBorder(new UITheme.ShadowBorder());

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(0x1B5E20));
        header.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));
        JLabel title = new JLabel("📤  Return Book");
        title.setFont(UITheme.FONT_HEADING); title.setForeground(Color.WHITE);
        header.add(title, BorderLayout.WEST);

        JPanel top = new JPanel(new BorderLayout(8, 0));
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createEmptyBorder(14, 14, 6, 14));
        returnMemberF = UITheme.styledField("Filter by Member ID or Name…");
        JButton filterBtn = UITheme.secondaryButton("Filter");
        JButton allBtn    = UITheme.secondaryButton("Show All");
        filterBtn.setPreferredSize(new Dimension(80, 36));
        allBtn.setPreferredSize(new Dimension(90, 36));
        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        filterRow.setOpaque(false);
        filterRow.add(returnMemberF); filterRow.add(filterBtn); filterRow.add(allBtn);
        top.add(new JLabel("  Active Issued Books:"), BorderLayout.NORTH);
        top.add(filterRow, BorderLayout.CENTER);

        // Active transactions table
        String[] cols = {"ID", "Member", "Book Title", "Issue Date", "Due Date", "Fine (₹)"};
        activeModel = new DefaultTableModel(cols, 0);
        activeTable = UITheme.styledTable(activeModel);
        activeTable.getColumnModel().getColumn(0).setPreferredWidth(50);
        activeTable.getColumnModel().getColumn(1).setPreferredWidth(130);
        activeTable.getColumnModel().getColumn(2).setPreferredWidth(200);
        activeTable.getColumnModel().getColumn(5).setPreferredWidth(70);

        // Colour rows: overdue = red
        activeTable.setDefaultRenderer(Object.class, (t, val, sel, foc, row, col) -> {
            JLabel lbl = new JLabel(val == null ? "" : val.toString());
            lbl.setFont(UITheme.FONT_TABLE); lbl.setOpaque(true);
            lbl.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
            try {
                String due = activeModel.getValueAt(row, 4).toString();
                boolean overdue = LocalDate.now().isAfter(LocalDate.parse(due));
                if (!sel) {
                    lbl.setBackground(overdue ? new Color(0xFFEBEE) : (row%2==0 ? Color.WHITE : UITheme.TABLE_ALT_ROW));
                    lbl.setForeground(overdue ? UITheme.ERROR : UITheme.TEXT_PRIMARY);
                } else { lbl.setBackground(UITheme.TABLE_SELECTED); lbl.setForeground(UITheme.TEXT_PRIMARY); }
            } catch (Exception ignored) {}
            return lbl;
        });

        JScrollPane sp = UITheme.scrollPane(activeTable);
        sp.setBorder(BorderFactory.createEmptyBorder(4, 14, 4, 14));

        // Return button
        JButton returnBtn = new JButton("📤  Process Return") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0,0, UITheme.SUCCESS, getWidth(),0, new Color(0x388E3C));
                g2.setPaint(gp);
                g2.fill(new java.awt.geom.RoundRectangle2D.Float(0,0,getWidth(),getHeight(),8,8));
                g2.setColor(Color.WHITE); g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(getText(), (getWidth()-fm.stringWidth(getText()))/2,
                    (getHeight()+fm.getAscent()-fm.getDescent())/2);
                g2.dispose();
            }
            @Override protected void paintBorder(Graphics g) {}
        };
        returnBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        returnBtn.setForeground(Color.WHITE); returnBtn.setFocusPainted(false);
        returnBtn.setContentAreaFilled(false); returnBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setBackground(new Color(0xF5F5F5));
        bottomBar.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1,0,0,0, UITheme.DIVIDER),
            BorderFactory.createEmptyBorder(10,14,10,14)));
        JLabel hint = new JLabel("Select a row then click Return to process");
        hint.setFont(UITheme.FONT_SMALL); hint.setForeground(UITheme.TEXT_MUTED);
        returnBtn.setPreferredSize(new Dimension(180, 40));
        bottomBar.add(hint, BorderLayout.WEST); bottomBar.add(returnBtn, BorderLayout.EAST);

        filterBtn.addActionListener(e -> filterActive(returnMemberF.getText().trim()));
        allBtn.addActionListener(e -> { returnMemberF.setText(""); loadActiveTransactions(); });
        returnBtn.addActionListener(e -> doReturn());

        outer.add(header, BorderLayout.NORTH);
        outer.add(top, BorderLayout.NORTH);
        JPanel mid = new JPanel(new BorderLayout());
        mid.setBackground(Color.WHITE);
        mid.add(top, BorderLayout.NORTH);
        mid.add(sp, BorderLayout.CENTER);
        outer.add(mid, BorderLayout.CENTER);
        outer.add(bottomBar, BorderLayout.SOUTH);
        add(outer);

        loadActiveTransactions();
    }

    // ─────────────────────────────────────────────────────────────────
    // LOGIC
    // ─────────────────────────────────────────────────────────────────
    private void lookupMember() {
        String id = issueMemberIdF.getText().trim();
        if (id.isEmpty()) return;
        selectedMember = db.getMemberById(id);
        if (selectedMember != null) {
            issueMemberInfoLbl.setText("✓  " + selectedMember.getName() + " | " + selectedMember.getDepartment());
            issueMemberInfoLbl.setForeground(UITheme.SUCCESS);
        } else {
            issueMemberInfoLbl.setText("✗  Member not found");
            issueMemberInfoLbl.setForeground(UITheme.ERROR);
            selectedMember = null;
        }
    }

    private void lookupBook() {
        String isbn = issueBookIsbnF.getText().trim();
        if (isbn.isEmpty()) return;
        selectedBook = db.getBookByIsbn(isbn);
        if (selectedBook != null) {
            String avail = selectedBook.isAvailable()
                ? "✓  " + selectedBook.getTitle() + " | Copies: " + selectedBook.getAvailableCopies()
                : "✗  " + selectedBook.getTitle() + " – No copies available";
            issueBookInfoLbl.setText(avail);
            issueBookInfoLbl.setForeground(selectedBook.isAvailable() ? UITheme.SUCCESS : UITheme.ERROR);
        } else {
            issueBookInfoLbl.setText("✗  Book not found");
            issueBookInfoLbl.setForeground(UITheme.ERROR);
            selectedBook = null;
        }
    }

    private void doIssue() {
        if (selectedMember == null) { alert("Please look up a valid member first."); return; }
        if (selectedBook == null)   { alert("Please look up a valid book first.");   return; }
        if (!selectedBook.isAvailable()) { alert("No copies available for this book."); return; }

        int days = (int) issueDaysSpin.getValue();
        int confirm = JOptionPane.showConfirmDialog(this,
            "Issue \"" + selectedBook.getTitle() + "\"\nTo: " + selectedMember.getName()
            + "\nDue: " + LocalDate.now().plusDays(days),
            "Confirm Issue", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        if (db.issueBook(selectedMember.getMemberId(), selectedBook.getIsbn(), currentUser)) {
            success("Book issued successfully!\nDue date: " + LocalDate.now().plusDays(days));
            resetIssueForm();
            loadActiveTransactions();
        } else {
            error("Failed to issue book. Please try again.");
        }
    }

    private void doReturn() {
        int row = activeTable.getSelectedRow();
        if (row < 0) { alert("Select a transaction from the list to return."); return; }

        int txnId = Integer.parseInt(activeModel.getValueAt(row, 0).toString());
        String memberName = activeModel.getValueAt(row, 1).toString();
        String bookTitle  = activeModel.getValueAt(row, 2).toString();
        String dueDate    = activeModel.getValueAt(row, 4).toString();

        double fine = 0;
        boolean overdue = false;
        try {
            LocalDate due = LocalDate.parse(dueDate);
            long daysLate = ChronoUnit.DAYS.between(due, LocalDate.now());
            if (daysLate > 0) {
                fine = daysLate * Transaction.FINE_PER_DAY;
                overdue = true;
            }
        } catch (Exception ignored) {}

        // Fine confirmation dialog
        String message = "Return \"" + bookTitle + "\"\nBorrowed by: " + memberName;
        boolean finePaid = false;
        if (overdue) {
            message += "\n\n⚠  OVERDUE – Fine: ₹" + String.format("%.2f", fine);
            int choice = JOptionPane.showOptionDialog(this, message + "\nCollect fine now?",
                "Process Return", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE,
                null, new String[]{"Collect & Return", "Return (Waive Fine)", "Cancel"}, "Collect & Return");
            if (choice == 2) return;
            finePaid = choice == 0;
        } else {
            int confirm = JOptionPane.showConfirmDialog(this, message + "\n\nNo fine due.", "Process Return", JOptionPane.YES_NO_OPTION);
            if (confirm != JOptionPane.YES_OPTION) return;
        }

        if (db.returnBook(txnId, overdue ? fine : 0, finePaid)) {
            String msg = "✅  Book returned successfully!";
            if (overdue) msg += "\nFine: ₹" + String.format("%.2f", fine) + (finePaid ? " (Collected)" : " (Waived)");
            success(msg);
            loadActiveTransactions();
        } else {
            error("Failed to process return.");
        }
    }

    public void loadActiveTransactions() {
        activeModel.setRowCount(0);
        List<Transaction> list = db.getActiveTransactions();
        for (Transaction t : list) {
            double fine = t.calculateFine();
            activeModel.addRow(new Object[]{
                t.getId(), t.getMemberName(), t.getBookTitle(),
                t.getIssueDate(), t.getDueDate(),
                fine > 0 ? String.format("%.2f", fine) : "0.00"
            });
        }
    }

    private void filterActive(String keyword) {
        if (keyword.isEmpty()) { loadActiveTransactions(); return; }
        activeModel.setRowCount(0);
        List<Transaction> list = db.getActiveTransactions();
        for (Transaction t : list) {
            if ((t.getMemberName() != null && t.getMemberName().toLowerCase().contains(keyword.toLowerCase()))
             || (t.getMemberId() != null && t.getMemberId().equalsIgnoreCase(keyword))) {
                double fine = t.calculateFine();
                activeModel.addRow(new Object[]{
                    t.getId(), t.getMemberName(), t.getBookTitle(),
                    t.getIssueDate(), t.getDueDate(),
                    fine > 0 ? String.format("%.2f", fine) : "0.00"
                });
            }
        }
    }

    private void resetIssueForm() {
        issueMemberIdF.setText(""); issueBookIsbnF.setText("");
        issueMemberInfoLbl.setText(" "); issueBookInfoLbl.setText(" ");
        selectedMember = null; selectedBook = null;
        issueDaysSpin.setValue(14);
    }

    // Helpers
    private JLabel infoLabel(String text) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.ITALIC, 11)); lbl.setForeground(UITheme.TEXT_MUTED);
        return lbl;
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field, JButton btn) {
        gbc.gridx = 0; gbc.gridy = row * 2; gbc.gridwidth = 1; gbc.weightx = 0.3; gbc.insets = new Insets(6,4,2,4);
        panel.add(UITheme.fieldLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 0.6;
        panel.add(field, gbc);
        gbc.gridx = 2; gbc.weightx = 0.1; gbc.insets = new Insets(6,2,2,4);
        panel.add(btn, gbc);
    }

    private void addInfoRow(JPanel panel, GridBagConstraints gbc, int row, JLabel infoLbl) {
        gbc.gridx = 1; gbc.gridy = row * 2 + 1; gbc.gridwidth = 2; gbc.weightx = 0.7;
        gbc.insets = new Insets(0,4,4,4);
        panel.add(infoLbl, gbc);
    }

    private void addSpinnerRow(JPanel panel, GridBagConstraints gbc, int row, String label, JSpinner sp, JLabel extra) {
        gbc.gridx = 0; gbc.gridy = row * 2; gbc.gridwidth = 1; gbc.weightx = 0.3; gbc.insets = new Insets(6,4,2,4);
        panel.add(UITheme.fieldLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 0.3;
        panel.add(sp, gbc);
        gbc.gridx = 2; gbc.weightx = 0.4;
        panel.add(extra, gbc);
    }

    private void alert(String msg)   { JOptionPane.showMessageDialog(this, msg, "Info",    JOptionPane.INFORMATION_MESSAGE); }
    private void success(String msg) { JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE); }
    private void error(String msg)   { JOptionPane.showMessageDialog(this, msg, "Error",   JOptionPane.ERROR_MESSAGE); }
}
