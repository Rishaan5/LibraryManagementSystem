package library.ui.panels;

import library.DatabaseManager;
import library.UITheme;
import library.models.Member;
import library.models.Transaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MembersPanel extends JPanel {

    private final DatabaseManager db = DatabaseManager.getInstance();
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;

    public MembersPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        buildUI();
    }

    private void buildUI() {
        // Toolbar
        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createEmptyBorder(14, 18, 10, 18));

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchBar.setOpaque(false);
        searchField = UITheme.styledField("Search members…");
        searchField.setPreferredSize(new Dimension(280, 36));
        JButton searchBtn = UITheme.primaryButton("🔍  Search");
        JButton clearBtn  = UITheme.secondaryButton("Clear");
        searchBtn.setPreferredSize(new Dimension(110, 36));
        clearBtn.setPreferredSize(new Dimension(80, 36));
        searchBar.add(new JLabel("Search:")); searchBar.add(searchField);
        searchBar.add(searchBtn); searchBar.add(clearBtn);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton addBtn    = UITheme.accentButton("➕  Add Member");
        JButton editBtn   = UITheme.primaryButton("✏️  Edit");
        JButton deleteBtn = UITheme.dangerButton("🗑  Delete");
        JButton viewBtn   = UITheme.secondaryButton("📋  History");
        addBtn.setPreferredSize(new Dimension(130, 36));
        editBtn.setPreferredSize(new Dimension(100, 36));
        deleteBtn.setPreferredSize(new Dimension(100, 36));
        viewBtn.setPreferredSize(new Dimension(110, 36));
        actions.add(viewBtn); actions.add(deleteBtn); actions.add(editBtn); actions.add(addBtn);

        toolbar.add(searchBar, BorderLayout.WEST);
        toolbar.add(actions, BorderLayout.EAST);

        // Table
        String[] cols = {"#", "Member ID", "Name", "Email", "Phone", "Department", "Joined", "Status"};
        tableModel = new DefaultTableModel(cols, 0);
        table = UITheme.styledTable(tableModel);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(90);
        table.getColumnModel().getColumn(2).setPreferredWidth(180);
        table.getColumnModel().getColumn(3).setPreferredWidth(180);
        table.getColumnModel().getColumn(4).setPreferredWidth(120);
        table.getColumnModel().getColumn(5).setPreferredWidth(140);
        table.getColumnModel().getColumn(6).setPreferredWidth(100);
        table.getColumnModel().getColumn(7).setPreferredWidth(80);

        table.getColumnModel().getColumn(7).setCellRenderer((t, val, sel, foc, row, col) -> {
            String status = val == null ? "" : val.toString();
            JLabel lbl = new JLabel(status, SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11));
            lbl.setOpaque(true);
            if (!sel) {
                if ("Active".equals(status)) { lbl.setBackground(UITheme.SUCCESS_BG); lbl.setForeground(UITheme.SUCCESS); }
                else { lbl.setBackground(UITheme.ERROR_BG); lbl.setForeground(UITheme.ERROR); }
            } else lbl.setBackground(UITheme.TABLE_SELECTED);
            return lbl;
        });

        JScrollPane sp = UITheme.scrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder(0, 18, 18, 18));

        // Status bar
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusBar.setOpaque(false);
        statusBar.setBorder(BorderFactory.createEmptyBorder(0, 18, 4, 18));
        JLabel countLbl = new JLabel();
        countLbl.setFont(UITheme.FONT_SMALL); countLbl.setForeground(UITheme.TEXT_MUTED);
        statusBar.add(countLbl);

        add(toolbar, BorderLayout.NORTH);
        add(sp, BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);

        // Listeners
        searchBtn.addActionListener(e -> doSearch());
        clearBtn.addActionListener(e -> { searchField.setText(""); loadMembers(); });
        addBtn.addActionListener(e -> showMemberDialog(null));
        editBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { alert("Select a member to edit."); return; }
            showMemberDialog(db.getMemberById(tableModel.getValueAt(row, 1).toString()));
        });
        deleteBtn.addActionListener(e -> deleteMember());
        viewBtn.addActionListener(e -> viewHistory());
        searchField.addActionListener(e -> doSearch());
        tableModel.addTableModelListener(ev ->
            countLbl.setText("Showing " + tableModel.getRowCount() + " member(s)"));

        loadMembers();
    }

    public void loadMembers() {
        tableModel.setRowCount(0);
        List<Member> list = db.getAllMembers();
        int i = 1;
        for (Member m : list) {
            tableModel.addRow(new Object[]{
                i++, m.getMemberId(), m.getName(), m.getEmail(), m.getPhone(),
                m.getDepartment(), m.getMembershipDate(), m.isActive() ? "Active" : "Inactive"
            });
        }
    }

    private void doSearch() {
        String kw = searchField.getText().trim();
        if (kw.isEmpty()) { loadMembers(); return; }
        tableModel.setRowCount(0);
        List<Member> list = db.searchMembers(kw);
        int i = 1;
        for (Member m : list) {
            tableModel.addRow(new Object[]{
                i++, m.getMemberId(), m.getName(), m.getEmail(), m.getPhone(),
                m.getDepartment(), m.getMembershipDate(), m.isActive() ? "Active" : "Inactive"
            });
        }
    }

    private void deleteMember() {
        int row = table.getSelectedRow();
        if (row < 0) { alert("Select a member to delete."); return; }
        String name = tableModel.getValueAt(row, 2).toString();
        String id   = tableModel.getValueAt(row, 1).toString();
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete member \"" + name + "\" (" + id + ")?\nThis cannot be undone.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            if (db.deleteMember(id)) { loadMembers(); success("Member deleted."); }
            else error("Could not delete member. Active loans may exist.");
        }
    }

    private void viewHistory() {
        int row = table.getSelectedRow();
        if (row < 0) { alert("Select a member to view history."); return; }
        String id   = tableModel.getValueAt(row, 1).toString();
        String name = tableModel.getValueAt(row, 2).toString();

        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            "Transaction History – " + name, true);
        dlg.setSize(760, 440);
        dlg.setLocationRelativeTo(this);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Color.WHITE);
        content.add(UITheme.createGradientHeader("📋  " + name, "Complete transaction history"), BorderLayout.NORTH);

        String[] cols = {"Txn ID", "Book", "Issue Date", "Due Date", "Return Date", "Fine (₹)", "Status"};
        DefaultTableModel model = new DefaultTableModel(cols, 0);
        JTable histTable = UITheme.styledTable(model);
        histTable.getColumnModel().getColumn(1).setPreferredWidth(220);

        List<Transaction> txns = db.getTransactionsByMember(id);
        for (Transaction t : txns) {
            String status = t.isOverdue() ? "OVERDUE" : t.getStatus();
            model.addRow(new Object[]{
                t.getTransactionId(), t.getBookTitle(),
                t.getIssueDate(), t.getDueDate(),
                t.getReturnDate() != null ? t.getReturnDate() : "–",
                String.format("%.2f", t.getFineAmount()), status
            });
        }

        JScrollPane sp = UITheme.scrollPane(histTable);
        sp.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        content.add(sp, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.setBackground(new Color(0xF5F5F5));
        JButton close = UITheme.primaryButton("Close");
        close.addActionListener(e -> dlg.dispose());
        btnPanel.add(close);
        content.add(btnPanel, BorderLayout.SOUTH);

        dlg.setContentPane(content);
        dlg.setVisible(true);
    }

    private void showMemberDialog(Member existing) {
        boolean isEdit = existing != null;
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            isEdit ? "Edit Member" : "Add New Member", true);
        dlg.setSize(500, 520);
        dlg.setLocationRelativeTo(this);
        dlg.setResizable(false);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Color.WHITE);
        content.add(UITheme.createGradientHeader(
            isEdit ? "✏️  Edit Member" : "➕  Add New Member",
            isEdit ? "Update member details" : "Register a new library member"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setOpaque(true);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 10, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.insets = new Insets(7, 0, 7, 12);

        JTextField memberIdF = UITheme.styledField("Auto-generated");
        JTextField nameF     = UITheme.styledField("Full name");
        JTextField emailF    = UITheme.styledField("email@example.com");
        JTextField phoneF    = UITheme.styledField("10-digit mobile");
        JTextField addressF  = UITheme.styledField("Room / Block");
        String[] depts = {"Computer Science", "Electronics", "Mechanical", "Civil",
                          "Information Technology", "Physics", "Chemistry", "Mathematics", "Other"};
        JComboBox<String> deptCombo = UITheme.styledCombo(depts);
        JCheckBox activeCheck = new JCheckBox("Active Member", true);
        activeCheck.setOpaque(false); activeCheck.setFont(UITheme.FONT_BODY);

        if (isEdit) {
            memberIdF.setText(existing.getMemberId()); memberIdF.setEditable(false);
            memberIdF.setBackground(new Color(0xF5F5F5));
            nameF.setText(existing.getName()); emailF.setText(existing.getEmail());
            phoneF.setText(existing.getPhone()); addressF.setText(existing.getAddress());
            String dept = existing.getDepartment();
            for (int i = 0; i < depts.length; i++) {
                if (depts[i].equalsIgnoreCase(dept)) { deptCombo.setSelectedIndex(i); break; }
            }
            activeCheck.setSelected(existing.isActive());
        } else {
            memberIdF.setText(db.generateNextMemberId());
            memberIdF.setEditable(false);
            memberIdF.setBackground(new Color(0xF5F5F5));
        }

        Object[][] fields = {
            {"Member ID", memberIdF}, {"Full Name *", nameF},
            {"Email", emailF}, {"Phone", phoneF},
            {"Address", addressF}, {"Department", deptCombo},
            {"Status", activeCheck}
        };
        int row = 0;
        for (Object[] f : fields) {
            gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
            form.add(UITheme.fieldLabel(f[0].toString()), gbc);
            gbc.gridx = 1; gbc.weightx = 0.65;
            form.add((Component) f[1], gbc);
            row++;
        }
        content.add(form, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.setBackground(new Color(0xF5F5F5));
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.DIVIDER));
        JButton cancelBtn = UITheme.secondaryButton("Cancel");
        JButton saveBtn   = isEdit ? UITheme.primaryButton("💾  Update") : UITheme.accentButton("➕  Add");
        cancelBtn.addActionListener(e -> dlg.dispose());
        saveBtn.addActionListener(e -> {
            String name = nameF.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "Name is required.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            Member m = new Member(
                memberIdF.getText().trim(), name, emailF.getText().trim(),
                phoneF.getText().trim(), addressF.getText().trim(),
                deptCombo.getSelectedItem().toString());
            m.setActive(activeCheck.isSelected());
            if (isEdit) {
                if (db.updateMember(m)) { success("Member updated!"); loadMembers(); dlg.dispose(); }
                else error("Update failed.");
            } else {
                if (db.addMember(m)) { success("Member added!"); loadMembers(); dlg.dispose(); }
                else error("Failed – ID may already exist.");
            }
        });
        btnPanel.add(cancelBtn); btnPanel.add(saveBtn);
        content.add(btnPanel, BorderLayout.SOUTH);

        dlg.setContentPane(content);
        dlg.setVisible(true);
    }

    private void alert(String msg)   { JOptionPane.showMessageDialog(this, msg, "Info",    JOptionPane.INFORMATION_MESSAGE); }
    private void success(String msg) { JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE); }
    private void error(String msg)   { JOptionPane.showMessageDialog(this, msg, "Error",   JOptionPane.ERROR_MESSAGE); }
}
