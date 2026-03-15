package library.ui.panels;

import library.DatabaseManager;
import library.UITheme;
import library.models.Book;
import library.models.Member;
import library.models.Transaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.*;
import java.time.LocalDate;
import java.util.List;

public class ReportsPanel extends JPanel {

    private final DatabaseManager db = DatabaseManager.getInstance();
    private JTabbedPane tabs;

    // All Transactions tab
    private DefaultTableModel allTxnModel;
    private JTable allTxnTable;
    private JComboBox<String> statusFilter;

    // Books report
    private DefaultTableModel booksModel;

    // Members report
    private DefaultTableModel membersModel;

    public ReportsPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(14, 18, 18, 18));
        buildUI();
    }

    private void buildUI() {
        tabs = new JTabbedPane();
        tabs.setFont(UITheme.FONT_SUB);
        tabs.setBackground(UITheme.BG);
        tabs.setOpaque(false);

        tabs.addTab("📋  All Transactions", buildTransactionsTab());
        tabs.addTab("📚  Books Report",     buildBooksTab());
        tabs.addTab("👥  Members Report",   buildMembersTab());

        add(tabs, BorderLayout.CENTER);
        refresh();
    }

    // ─────────────────────────────────────────────────────────────────
    // TAB 1 – Transactions
    // ─────────────────────────────────────────────────────────────────
    private JPanel buildTransactionsTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        statusFilter = UITheme.styledCombo(new String[]{"All", "ISSUED", "RETURNED", "OVERDUE"});
        statusFilter.setPreferredSize(new Dimension(130, 34));
        JButton filterBtn  = UITheme.primaryButton("Filter");
        JButton exportBtn  = UITheme.accentButton("📥  Export CSV");
        JButton refreshBtn = UITheme.secondaryButton("⟳ Refresh");
        filterBtn.setPreferredSize(new Dimension(80, 34));
        exportBtn.setPreferredSize(new Dimension(130, 34));
        refreshBtn.setPreferredSize(new Dimension(100, 34));

        toolbar.add(new JLabel("Filter by Status: "));
        toolbar.add(statusFilter); toolbar.add(filterBtn);
        toolbar.add(Box.createHorizontalStrut(20));
        toolbar.add(refreshBtn); toolbar.add(exportBtn);

        String[] cols = {"Txn ID","Member ID","Member Name","Book ISBN","Book Title","Issue Date","Due Date","Return Date","Fine (₹)","Fine Paid","Status"};
        allTxnModel = new DefaultTableModel(cols, 0);
        allTxnTable = UITheme.styledTable(allTxnModel);
        allTxnTable.getColumnModel().getColumn(4).setPreferredWidth(200);
        allTxnTable.getColumnModel().getColumn(2).setPreferredWidth(140);

        allTxnTable.getColumnModel().getColumn(10).setCellRenderer((t, val, sel, foc, row, col) -> {
            JLabel lbl = UITheme.statusBadge(val == null ? "" : val.toString());
            lbl.setOpaque(true);
            if (!sel) lbl.setBackground(row%2==0 ? Color.WHITE : UITheme.TABLE_ALT_ROW);
            return lbl;
        });

        JScrollPane sp = UITheme.scrollPane(allTxnTable);

        // Summary row at bottom
        JPanel summary = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 6));
        summary.setOpaque(false);
        JLabel rowCount = new JLabel(); rowCount.setFont(UITheme.FONT_SMALL); rowCount.setForeground(UITheme.TEXT_MUTED);
        summary.add(rowCount);
        allTxnModel.addTableModelListener(e -> rowCount.setText("Records: " + allTxnModel.getRowCount()));

        filterBtn.addActionListener(e  -> loadTransactions(statusFilter.getSelectedItem().toString()));
        refreshBtn.addActionListener(e -> loadTransactions("All"));
        exportBtn.addActionListener(e  -> exportTransactionsCSV());

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(sp, BorderLayout.CENTER);
        panel.add(summary, BorderLayout.SOUTH);
        return panel;
    }

    // ─────────────────────────────────────────────────────────────────
    // TAB 2 – Books
    // ─────────────────────────────────────────────────────────────────
    private JPanel buildBooksTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        JButton refreshBtn = UITheme.secondaryButton("⟳ Refresh");
        JButton exportBtn  = UITheme.accentButton("📥  Export CSV");
        refreshBtn.setPreferredSize(new Dimension(100, 34));
        exportBtn.setPreferredSize(new Dimension(130, 34));
        toolbar.add(refreshBtn); toolbar.add(exportBtn);

        String[] cols = {"ISBN","Title","Author","Category","Publisher","Year","Total","Available","Price (₹)","Status"};
        booksModel = new DefaultTableModel(cols, 0);
        JTable booksTable = UITheme.styledTable(booksModel);
        booksTable.getColumnModel().getColumn(1).setPreferredWidth(200);
        booksTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        booksTable.getColumnModel().getColumn(9).setCellRenderer((t, val, sel, foc, row, col) -> {
            String s = val == null ? "" : val.toString();
            JLabel lbl = new JLabel(s, SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lbl.setOpaque(true);
            if (!sel) {
                if ("Available".equals(s)) { lbl.setBackground(UITheme.SUCCESS_BG); lbl.setForeground(UITheme.SUCCESS); }
                else { lbl.setBackground(UITheme.ERROR_BG); lbl.setForeground(UITheme.ERROR); }
            } else lbl.setBackground(UITheme.TABLE_SELECTED);
            return lbl;
        });

        JScrollPane sp = UITheme.scrollPane(booksTable);
        refreshBtn.addActionListener(e -> loadBooksReport());
        exportBtn.addActionListener(e -> exportBooksCSV());

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(sp, BorderLayout.CENTER);
        return panel;
    }

    // ─────────────────────────────────────────────────────────────────
    // TAB 3 – Members
    // ─────────────────────────────────────────────────────────────────
    private JPanel buildMembersTab() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        JButton refreshBtn = UITheme.secondaryButton("⟳ Refresh");
        JButton exportBtn  = UITheme.accentButton("📥  Export CSV");
        refreshBtn.setPreferredSize(new Dimension(100, 34));
        exportBtn.setPreferredSize(new Dimension(130, 34));
        toolbar.add(refreshBtn); toolbar.add(exportBtn);

        String[] cols = {"Member ID","Name","Email","Phone","Department","Joined","Status","Books Borrowed"};
        membersModel = new DefaultTableModel(cols, 0);
        JTable membersTable = UITheme.styledTable(membersModel);
        membersTable.getColumnModel().getColumn(1).setPreferredWidth(160);
        membersTable.getColumnModel().getColumn(2).setPreferredWidth(180);

        JScrollPane sp = UITheme.scrollPane(membersTable);
        refreshBtn.addActionListener(e -> loadMembersReport());
        exportBtn.addActionListener(e -> exportMembersCSV());

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(sp, BorderLayout.CENTER);
        return panel;
    }

    // ─────────────────────────────────────────────────────────────────
    // DATA LOADERS
    // ─────────────────────────────────────────────────────────────────
    private void loadTransactions(String statusFilterStr) {
        allTxnModel.setRowCount(0);
        List<Transaction> all = db.getAllTransactions();
        for (Transaction t : all) {
            String status = t.isOverdue() ? "OVERDUE" : t.getStatus();
            if (!"All".equals(statusFilterStr) && !statusFilterStr.equals(status)) continue;
            allTxnModel.addRow(new Object[]{
                t.getTransactionId(), t.getMemberId(), t.getMemberName(),
                t.getBookIsbn(), t.getBookTitle(),
                t.getIssueDate(), t.getDueDate(),
                t.getReturnDate() != null ? t.getReturnDate() : "–",
                String.format("%.2f", t.getFineAmount()),
                t.isFinePaid() ? "Yes" : "No",
                status
            });
        }
    }

    private void loadBooksReport() {
        booksModel.setRowCount(0);
        for (Book b : db.getAllBooks()) {
            booksModel.addRow(new Object[]{
                b.getIsbn(), b.getTitle(), b.getAuthor(), b.getCategory(),
                b.getPublisher(), b.getYear(), b.getTotalCopies(), b.getAvailableCopies(),
                String.format("%.2f", b.getPrice()),
                b.isAvailable() ? "Available" : "All Issued"
            });
        }
    }

    private void loadMembersReport() {
        membersModel.setRowCount(0);
        for (Member m : db.getAllMembers()) {
            int borrowed = db.getTransactionsByMember(m.getMemberId()).size();
            membersModel.addRow(new Object[]{
                m.getMemberId(), m.getName(), m.getEmail(), m.getPhone(),
                m.getDepartment(), m.getMembershipDate(),
                m.isActive() ? "Active" : "Inactive", borrowed
            });
        }
    }

    // ─────────────────────────────────────────────────────────────────
    // CSV EXPORT
    // ─────────────────────────────────────────────────────────────────
    private void exportTransactionsCSV() {
        exportTableToCSV(allTxnTable, "transactions_report_" + LocalDate.now() + ".csv");
    }

    private void exportBooksCSV() {
        exportTableToCSV(booksModel, "books_report_" + LocalDate.now() + ".csv");
    }

    private void exportMembersCSV() {
        exportTableToCSV(membersModel, "members_report_" + LocalDate.now() + ".csv");
    }

    private void exportTableToCSV(JTable table, String defaultName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(defaultName));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
                DefaultTableModel m = (DefaultTableModel) table.getModel();
                // Headers
                StringBuilder header = new StringBuilder();
                for (int c = 0; c < m.getColumnCount(); c++) {
                    header.append("\"").append(m.getColumnName(c)).append("\"");
                    if (c < m.getColumnCount() - 1) header.append(",");
                }
                pw.println(header);
                // Rows
                for (int r = 0; r < m.getRowCount(); r++) {
                    StringBuilder row = new StringBuilder();
                    for (int c = 0; c < m.getColumnCount(); c++) {
                        Object val = m.getValueAt(r, c);
                        row.append("\"").append(val == null ? "" : val.toString().replace("\"", "\"\"")).append("\"");
                        if (c < m.getColumnCount() - 1) row.append(",");
                    }
                    pw.println(row);
                }
                JOptionPane.showMessageDialog(this, "Exported to:\n" + file.getAbsolutePath(), "Export Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportTableToCSV(DefaultTableModel model, String defaultName) {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File(defaultName));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            try (PrintWriter pw = new PrintWriter(new FileWriter(file))) {
                StringBuilder header = new StringBuilder();
                for (int c = 0; c < model.getColumnCount(); c++) {
                    header.append("\"").append(model.getColumnName(c)).append("\"");
                    if (c < model.getColumnCount() - 1) header.append(",");
                }
                pw.println(header);
                for (int r = 0; r < model.getRowCount(); r++) {
                    StringBuilder row = new StringBuilder();
                    for (int c = 0; c < model.getColumnCount(); c++) {
                        Object val = model.getValueAt(r, c);
                        row.append("\"").append(val == null ? "" : val.toString().replace("\"", "\"\"")).append("\"");
                        if (c < model.getColumnCount() - 1) row.append(",");
                    }
                    pw.println(row);
                }
                JOptionPane.showMessageDialog(this, "Exported to:\n" + file.getAbsolutePath());
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void refresh() {
        loadTransactions("All");
        loadBooksReport();
        loadMembersReport();
    }
}
