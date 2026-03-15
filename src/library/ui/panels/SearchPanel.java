package library.ui.panels;

import library.DatabaseManager;
import library.UITheme;
import library.models.Book;
import library.models.Member;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class SearchPanel extends JPanel {

    private final DatabaseManager db = DatabaseManager.getInstance();
    private JTextField searchField;
    private JComboBox<String> searchType;
    private JTabbedPane resultTabs;
    private DefaultTableModel booksModel, membersModel;

    public SearchPanel() {
        setLayout(new BorderLayout());
        setOpaque(false);
        setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        buildUI();
    }

    private void buildUI() {
        // Search bar
        JPanel searchBar = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fill(new java.awt.geom.RoundRectangle2D.Float(0,0,getWidth(),getHeight(),12,12));
                g2.dispose();
            }
        };
        searchBar.setOpaque(false);
        searchBar.setLayout(new BorderLayout(12, 0));
        searchBar.setBorder(BorderFactory.createCompoundBorder(
            new UITheme.ShadowBorder(),
            BorderFactory.createEmptyBorder(14, 20, 14, 20)));

        JLabel searchIcon = new JLabel("🔍");
        searchIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 24));

        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        searchField.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        searchField.setOpaque(false);

        String[] types = {"All", "Books by Title", "Books by Author", "Books by ISBN",
                          "Books by Category", "Members by Name", "Members by ID"};
        searchType = UITheme.styledCombo(types);
        searchType.setPreferredSize(new Dimension(180, 40));

        JButton searchBtn = new JButton("Search") {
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
        searchBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        searchBtn.setForeground(Color.WHITE); searchBtn.setFocusPainted(false);
        searchBtn.setContentAreaFilled(false); searchBtn.setBorderPainted(false);
        searchBtn.setPreferredSize(new Dimension(100, 40));
        searchBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel inputRow = new JPanel(new BorderLayout(8, 0));
        inputRow.setOpaque(false);
        inputRow.add(searchIcon, BorderLayout.WEST);
        inputRow.add(searchField, BorderLayout.CENTER);

        searchBar.add(inputRow, BorderLayout.CENTER);
        searchBar.add(searchType, BorderLayout.EAST);

        JPanel topRow = new JPanel(new BorderLayout(10, 0));
        topRow.setOpaque(false);
        topRow.setBorder(BorderFactory.createEmptyBorder(0, 0, 14, 0));
        topRow.add(searchBar, BorderLayout.CENTER);
        topRow.add(searchBtn, BorderLayout.EAST);

        // Results tabs
        resultTabs = new JTabbedPane();
        resultTabs.setFont(UITheme.FONT_SUB);

        String[] bookCols = {"ISBN", "Title", "Author", "Category", "Publisher", "Year", "Available"};
        booksModel = new DefaultTableModel(bookCols, 0);
        JTable booksTable = UITheme.styledTable(booksModel);
        booksTable.getColumnModel().getColumn(1).setPreferredWidth(220);
        booksTable.getColumnModel().getColumn(2).setPreferredWidth(160);
        booksTable.getColumnModel().getColumn(6).setCellRenderer((t, val, sel, foc, row, col) -> {
            int avail = 0;
            try { avail = Integer.parseInt(val.toString()); } catch (Exception ignored) {}
            JLabel lbl = new JLabel(val + " copies", SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 11)); lbl.setOpaque(true);
            if (!sel) {
                if (avail == 0) { lbl.setBackground(UITheme.ERROR_BG); lbl.setForeground(UITheme.ERROR); }
                else { lbl.setBackground(UITheme.SUCCESS_BG); lbl.setForeground(UITheme.SUCCESS); }
            } else lbl.setBackground(UITheme.TABLE_SELECTED);
            return lbl;
        });

        String[] memberCols = {"Member ID", "Name", "Email", "Phone", "Department", "Joined", "Status"};
        membersModel = new DefaultTableModel(memberCols, 0);
        JTable membersTable = UITheme.styledTable(membersModel);
        membersTable.getColumnModel().getColumn(1).setPreferredWidth(180);
        membersTable.getColumnModel().getColumn(2).setPreferredWidth(180);

        resultTabs.addTab("📚  Books", UITheme.scrollPane(booksTable));
        resultTabs.addTab("👥  Members", UITheme.scrollPane(membersTable));

        // Listeners
        searchBtn.addActionListener(e -> doSearch());
        searchField.addActionListener(e -> doSearch());

        add(topRow, BorderLayout.NORTH);
        add(resultTabs, BorderLayout.CENTER);

        // Load all initially
        loadAllBooks(); loadAllMembers();
    }

    private void doSearch() {
        String kw   = searchField.getText().trim();
        String type = searchType.getSelectedItem().toString();
        if (kw.isEmpty()) { loadAllBooks(); loadAllMembers(); return; }

        booksModel.setRowCount(0);
        membersModel.setRowCount(0);

        if ("All".equals(type) || type.startsWith("Books")) {
            String field = "Title";
            if (type.contains("Author")) field = "Author";
            else if (type.contains("ISBN")) field = "ISBN";
            else if (type.contains("Category")) field = "Category";
            List<Book> books = db.searchBooks(kw, field);
            for (Book b : books) {
                booksModel.addRow(new Object[]{
                    b.getIsbn(), b.getTitle(), b.getAuthor(), b.getCategory(),
                    b.getPublisher(), b.getYear(), b.getAvailableCopies()
                });
            }
            resultTabs.setSelectedIndex(0);
        }
        if ("All".equals(type) || type.startsWith("Members")) {
            List<Member> members = db.searchMembers(kw);
            for (Member m : members) {
                membersModel.addRow(new Object[]{
                    m.getMemberId(), m.getName(), m.getEmail(), m.getPhone(),
                    m.getDepartment(), m.getMembershipDate(), m.isActive() ? "Active" : "Inactive"
                });
            }
            if (type.startsWith("Members")) resultTabs.setSelectedIndex(1);
        }
    }

    private void loadAllBooks() {
        booksModel.setRowCount(0);
        for (Book b : db.getAllBooks()) {
            booksModel.addRow(new Object[]{
                b.getIsbn(), b.getTitle(), b.getAuthor(), b.getCategory(),
                b.getPublisher(), b.getYear(), b.getAvailableCopies()
            });
        }
    }

    private void loadAllMembers() {
        membersModel.setRowCount(0);
        for (Member m : db.getAllMembers()) {
            membersModel.addRow(new Object[]{
                m.getMemberId(), m.getName(), m.getEmail(), m.getPhone(),
                m.getDepartment(), m.getMembershipDate(), m.isActive() ? "Active" : "Inactive"
            });
        }
    }
}
