package library.ui.panels;

import library.DatabaseManager;
import library.UITheme;
import library.models.Book;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class BooksPanel extends JPanel {

    private final DatabaseManager db = DatabaseManager.getInstance();
    private DefaultTableModel tableModel;
    private JTable table;
    private JTextField searchField;
    private JComboBox<String> searchCategory;

    public BooksPanel() {
        setLayout(new BorderLayout(0, 0));
        setOpaque(false);
        buildUI();
    }

    private void buildUI() {
        // ── Toolbar ───────────────────────────────────────────────────
        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setOpaque(false);
        toolbar.setBorder(BorderFactory.createEmptyBorder(14, 18, 10, 18));

        // Search bar
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchBar.setOpaque(false);
        searchField = UITheme.styledField("Search books…");
        searchField.setPreferredSize(new Dimension(260, 36));
        String[] cats = {"Title", "Author", "ISBN", "Category"};
        searchCategory = UITheme.styledCombo(cats);
        searchCategory.setPreferredSize(new Dimension(110, 36));
        JButton searchBtn = UITheme.primaryButton("🔍  Search");
        searchBtn.setPreferredSize(new Dimension(110, 36));
        JButton clearBtn = UITheme.secondaryButton("Clear");
        clearBtn.setPreferredSize(new Dimension(80, 36));

        searchBar.add(new JLabel("Search:")); searchBar.add(searchField);
        searchBar.add(searchCategory); searchBar.add(searchBtn); searchBar.add(clearBtn);

        // Action buttons
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        JButton addBtn    = UITheme.accentButton("➕  Add Book");
        JButton editBtn   = UITheme.primaryButton("✏️  Edit");
        JButton deleteBtn = UITheme.dangerButton("🗑  Delete");
        JButton refreshBtn = UITheme.secondaryButton("⟳ Refresh");
        addBtn.setPreferredSize(new Dimension(130, 36));
        editBtn.setPreferredSize(new Dimension(100, 36));
        deleteBtn.setPreferredSize(new Dimension(100, 36));
        refreshBtn.setPreferredSize(new Dimension(100, 36));
        actions.add(refreshBtn); actions.add(deleteBtn);
        actions.add(editBtn); actions.add(addBtn);

        toolbar.add(searchBar, BorderLayout.WEST);
        toolbar.add(actions, BorderLayout.EAST);

        // ── Table ─────────────────────────────────────────────────────
        String[] cols = {"#", "ISBN", "Title", "Author", "Category", "Publisher", "Year", "Total", "Available", "Price (₹)"};
        tableModel = new DefaultTableModel(cols, 0);
        table = UITheme.styledTable(tableModel);
        table.getColumnModel().getColumn(0).setPreferredWidth(40);
        table.getColumnModel().getColumn(1).setPreferredWidth(140);
        table.getColumnModel().getColumn(2).setPreferredWidth(220);
        table.getColumnModel().getColumn(3).setPreferredWidth(160);
        table.getColumnModel().getColumn(4).setPreferredWidth(110);
        table.getColumnModel().getColumn(5).setPreferredWidth(120);
        table.getColumnModel().getColumn(6).setPreferredWidth(60);
        table.getColumnModel().getColumn(7).setPreferredWidth(60);
        table.getColumnModel().getColumn(8).setPreferredWidth(80);
        table.getColumnModel().getColumn(9).setPreferredWidth(80);

        // Colour availability column
        table.getColumnModel().getColumn(8).setCellRenderer((t, val, sel, foc, row, col) -> {
            JLabel lbl = new JLabel(val == null ? "0" : val.toString(), SwingConstants.CENTER);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
            lbl.setOpaque(true);
            int avail = 0;
            try { avail = Integer.parseInt(val.toString()); } catch (Exception ignored) {}
            if (!sel) {
                if (avail == 0) { lbl.setBackground(UITheme.ERROR_BG); lbl.setForeground(UITheme.ERROR); }
                else if (avail <= 1) { lbl.setBackground(UITheme.WARNING_BG); lbl.setForeground(UITheme.WARNING); }
                else { lbl.setBackground(UITheme.SUCCESS_BG); lbl.setForeground(UITheme.SUCCESS); }
            } else lbl.setBackground(UITheme.TABLE_SELECTED);
            return lbl;
        });

        JScrollPane sp = UITheme.scrollPane(table);
        sp.setBorder(BorderFactory.createEmptyBorder(0, 18, 18, 18));

        // ── Status bar ───────────────────────────────────────────────
        JPanel statusBar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusBar.setOpaque(false);
        statusBar.setBorder(BorderFactory.createEmptyBorder(0, 18, 4, 18));
        JLabel countLbl = new JLabel();
        countLbl.setFont(UITheme.FONT_SMALL); countLbl.setForeground(UITheme.TEXT_MUTED);
        statusBar.add(countLbl);

        add(toolbar, BorderLayout.NORTH);
        add(sp, BorderLayout.CENTER);
        add(statusBar, BorderLayout.SOUTH);

        // ── Listeners ────────────────────────────────────────────────
        searchBtn.addActionListener(e -> doSearch());
        clearBtn.addActionListener(e -> { searchField.setText(""); loadBooks(); });
        addBtn.addActionListener(e -> showBookDialog(null));
        editBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) { alert("Please select a book to edit."); return; }
            String isbn = tableModel.getValueAt(row, 1).toString();
            showBookDialog(db.getBookByIsbn(isbn));
        });
        deleteBtn.addActionListener(e -> deleteBook());
        refreshBtn.addActionListener(e -> loadBooks());
        searchField.addActionListener(e -> doSearch());

        // Update status bar on model change
        tableModel.addTableModelListener(ev ->
            countLbl.setText("Showing " + tableModel.getRowCount() + " book(s)"));

        loadBooks();
    }

    public void loadBooks() {
        tableModel.setRowCount(0);
        List<Book> books = db.getAllBooks();
        int i = 1;
        for (Book b : books) {
            tableModel.addRow(new Object[]{
                i++, b.getIsbn(), b.getTitle(), b.getAuthor(), b.getCategory(),
                b.getPublisher(), b.getYear(), b.getTotalCopies(),
                b.getAvailableCopies(), String.format("%.2f", b.getPrice())
            });
        }
    }

    private void doSearch() {
        String kw = searchField.getText().trim();
        if (kw.isEmpty()) { loadBooks(); return; }
        tableModel.setRowCount(0);
        List<Book> books = db.searchBooks(kw, searchCategory.getSelectedItem().toString());
        int i = 1;
        for (Book b : books) {
            tableModel.addRow(new Object[]{
                i++, b.getIsbn(), b.getTitle(), b.getAuthor(), b.getCategory(),
                b.getPublisher(), b.getYear(), b.getTotalCopies(),
                b.getAvailableCopies(), String.format("%.2f", b.getPrice())
            });
        }
    }

    private void deleteBook() {
        int row = table.getSelectedRow();
        if (row < 0) { alert("Please select a book to delete."); return; }
        String title = tableModel.getValueAt(row, 2).toString();
        String isbn  = tableModel.getValueAt(row, 1).toString();
        int confirm = JOptionPane.showConfirmDialog(this,
            "Delete \"" + title + "\"?\n\nThis action cannot be undone.",
            "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            if (db.deleteBook(isbn)) { loadBooks(); success("Book deleted successfully."); }
            else error("Could not delete book. It may have active transactions.");
        }
    }

    private void showBookDialog(Book existing) {
        boolean isEdit = existing != null;
        JDialog dlg = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
            isEdit ? "Edit Book" : "Add New Book", true);
        dlg.setSize(520, 560);
        dlg.setLocationRelativeTo(this);
        dlg.setResizable(false);

        JPanel content = new JPanel(new BorderLayout());
        content.setBackground(Color.WHITE);
        content.setOpaque(true);

        JPanel header = UITheme.createGradientHeader(
            isEdit ? "✏️  Edit Book" : "➕  Add New Book",
            isEdit ? "Update book details" : "Fill in the details below");
        content.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setOpaque(true);
        form.setBorder(BorderFactory.createEmptyBorder(20, 24, 10, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL; gbc.insets = new Insets(6, 0, 6, 12);
        gbc.anchor = GridBagConstraints.WEST;

        JTextField isbnF   = UITheme.styledField("e.g. 978-0-13-468599-1");
        JTextField titleF  = UITheme.styledField("Book title");
        JTextField authorF = UITheme.styledField("Author name");
        String[] categoryOptions = {"Programming", "Computer Science", "Mathematics",
            "Science", "Engineering", "Literature", "History", "Business", "Other"};
        JComboBox<String> catCombo = UITheme.styledCombo(categoryOptions);
        JTextField pubF    = UITheme.styledField("Publisher name");
        JSpinner yearSpin  = UITheme.styledSpinner(1900, 2026, 2023);
        JSpinner copiesSpin = UITheme.styledSpinner(1, 100, 1);
        JTextField priceF  = UITheme.styledField("0.00");

        if (isEdit) {
            isbnF.setText(existing.getIsbn()); isbnF.setEditable(false);
            isbnF.setBackground(new Color(0xF5F5F5));
            titleF.setText(existing.getTitle()); authorF.setText(existing.getAuthor());
            String cat = existing.getCategory();
            for (int i = 0; i < categoryOptions.length; i++) {
                if (categoryOptions[i].equalsIgnoreCase(cat)) { catCombo.setSelectedIndex(i); break; }
            }
            pubF.setText(existing.getPublisher());
            yearSpin.setValue(existing.getYear());
            copiesSpin.setValue(existing.getTotalCopies());
            priceF.setText(String.format("%.2f", existing.getPrice()));
        }

        Object[][] fields = {
            {"ISBN *", isbnF}, {"Title *", titleF}, {"Author *", authorF},
            {"Category", catCombo}, {"Publisher", pubF}, {"Year", yearSpin},
            {"Copies", copiesSpin}, {"Price (₹)", priceF}
        };
        int row = 0;
        for (Object[] f : fields) {
            gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.3; gbc.gridwidth = 1;
            form.add(UITheme.fieldLabel(f[0].toString()), gbc);
            gbc.gridx = 1; gbc.weightx = 0.7;
            form.add((Component) f[1], gbc);
            row++;
        }

        JScrollPane formScroll = new JScrollPane(form);
        formScroll.setBorder(BorderFactory.createEmptyBorder());
        content.add(formScroll, BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        btnPanel.setBackground(new Color(0xF5F5F5));
        btnPanel.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UITheme.DIVIDER));
        JButton cancelBtn = UITheme.secondaryButton("Cancel");
        JButton saveBtn   = isEdit ? UITheme.primaryButton("💾  Update") : UITheme.accentButton("➕  Add Book");
        cancelBtn.addActionListener(e -> dlg.dispose());
        saveBtn.addActionListener(e -> {
            String isbn   = isbnF.getText().trim();
            String title  = titleF.getText().trim();
            String author = authorF.getText().trim();
            if (isbn.isEmpty() || title.isEmpty() || author.isEmpty()) {
                JOptionPane.showMessageDialog(dlg, "ISBN, Title and Author are required.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            double price = 0;
            try { price = Double.parseDouble(priceF.getText().trim()); } catch (Exception ignored) {}
            Book book = new Book(isbn, title, author,
                catCombo.getSelectedItem().toString(), pubF.getText().trim(),
                (int) yearSpin.getValue(), (int) copiesSpin.getValue(), price);
            if (isEdit) {
                book.setAvailableCopies(existing.getAvailableCopies());
                if (db.updateBook(book)) { success("Book updated!"); loadBooks(); dlg.dispose(); }
                else error("Failed to update book.");
            } else {
                if (db.addBook(book)) { success("Book added!"); loadBooks(); dlg.dispose(); }
                else error("Failed to add book. ISBN may already exist.");
            }
        });
        btnPanel.add(cancelBtn); btnPanel.add(saveBtn);
        content.add(btnPanel, BorderLayout.SOUTH);

        dlg.setContentPane(content);
        dlg.setVisible(true);
    }

    private void alert(String msg)   { JOptionPane.showMessageDialog(this, msg, "Info", JOptionPane.INFORMATION_MESSAGE); }
    private void success(String msg) { JOptionPane.showMessageDialog(this, msg, "Success", JOptionPane.INFORMATION_MESSAGE); }
    private void error(String msg)   { JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE); }
}
