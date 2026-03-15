package library;

import library.models.Book;
import library.models.Member;
import library.models.Transaction;

import java.io.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@SuppressWarnings("unchecked")
public class DatabaseManager {

    private static final String BOOKS_FILE        = "library_books.dat";
    private static final String MEMBERS_FILE      = "library_members.dat";
    private static final String TRANSACTIONS_FILE = "library_transactions.dat";
    private static final String USERS_FILE        = "library_users.dat";

    private static DatabaseManager instance;

    private List<Book>            books        = new ArrayList<>();
    private List<Member>          members      = new ArrayList<>();
    private List<Transaction>     transactions = new ArrayList<>();
    private Map<String, String[]> users        = new LinkedHashMap<>();

    private int bookIdSeq        = 1;
    private int memberIdSeq      = 1;
    private int transactionIdSeq = 1;

    private DatabaseManager() { loadAll(); if (users.isEmpty()) seedDefaultData(); }

    public static synchronized DatabaseManager getInstance() {
        if (instance == null) instance = new DatabaseManager();
        return instance;
    }

    // ── Persistence ───────────────────────────────────────────────────
    private void loadAll() {
        books        = loadList(BOOKS_FILE);
        members      = loadList(MEMBERS_FILE);
        transactions = loadList(TRANSACTIONS_FILE);
        Object u = loadObject(USERS_FILE);
        if (u instanceof Map) users = (Map<String,String[]>) u;
        bookIdSeq        = books.stream().mapToInt(Book::getId).max().orElse(0) + 1;
        memberIdSeq      = members.stream().mapToInt(Member::getId).max().orElse(0) + 1;
        transactionIdSeq = transactions.stream().mapToInt(Transaction::getId).max().orElse(0) + 1;
    }

    private <T> List<T> loadList(String file) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return (List<T>) ois.readObject();
        } catch (Exception e) { return new ArrayList<>(); }
    }

    private Object loadObject(String file) {
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            return ois.readObject();
        } catch (Exception e) { return null; }
    }

    private void saveBooks()        { saveObject(books, BOOKS_FILE); }
    private void saveMembers()      { saveObject(members, MEMBERS_FILE); }
    private void saveTransactions() { saveObject(transactions, TRANSACTIONS_FILE); }
    private void saveUsers()        { saveObject(users, USERS_FILE); }

    private void saveObject(Object obj, String file) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(obj);
        } catch (IOException e) { e.printStackTrace(); }
    }

    // ── Seed ─────────────────────────────────────────────────────────
    private void seedDefaultData() {
        users.put("admin",     new String[]{"admin123", "admin",     "System Administrator"});
        users.put("librarian", new String[]{"lib123",   "librarian", "Head Librarian"});
        saveUsers();

        String[][] bd = {
            {"978-0-13-468599-1","Clean Code","Robert C. Martin","Programming","Prentice Hall","2008","3","450"},
            {"978-0-13-110362-7","The C Programming Language","Brian Kernighan","Programming","Prentice Hall","1988","2","300"},
            {"978-0-20-163361-5","Design Patterns","Gang of Four","Software Engineering","Addison-Wesley","1994","2","550"},
            {"978-0-59-651774-8","JavaScript: The Good Parts","Douglas Crockford","Web Development","O'Reilly","2008","4","350"},
            {"978-0-13-235088-4","Introduction to Algorithms","Cormen et al.","Computer Science","MIT Press","2009","2","800"},
            {"978-1-49-195016-0","Learning Python","Mark Lutz","Programming","O'Reilly","2013","3","500"},
            {"978-0-13-468599-2","Database System Concepts","Silberschatz","Databases","McGraw-Hill","2019","2","650"},
            {"978-0-32-187058-0","Operating System Concepts","Silberschatz","OS","Wiley","2018","3","700"}
        };
        for (String[] b : bd) {
            Book book = new Book(b[0],b[1],b[2],b[3],b[4],Integer.parseInt(b[5]),Integer.parseInt(b[6]),Double.parseDouble(b[7]));
            book.setId(bookIdSeq++); book.setAddedAt(LocalDate.now().toString()); books.add(book);
        }
        saveBooks();

        String[][] md = {
            {"MEM001","Alice Johnson","alice@example.com","9876543210","Block A","Computer Science"},
            {"MEM002","Bob Smith","bob@example.com","9876543211","Block B","Electronics"},
            {"MEM003","Carol Davis","carol@example.com","9876543212","Block C","Mechanical"},
            {"MEM004","David Wilson","david@example.com","9876543213","Block D","Civil"}
        };
        for (String[] m : md) {
            Member mem = new Member(m[0],m[1],m[2],m[3],m[4],m[5]);
            mem.setId(memberIdSeq++); mem.setMembershipDate(LocalDate.now().toString()); members.add(mem);
        }
        saveMembers();
    }

    // ── Auth ─────────────────────────────────────────────────────────
    public String[] authenticate(String username, String password) {
        String[] d = users.get(username);
        return (d != null && d[0].equals(password)) ? new String[]{d[1], d[2]} : null;
    }

    public boolean addUser(String u, String p, String role, String name) {
        if (users.containsKey(u)) return false;
        users.put(u, new String[]{p, role, name}); saveUsers(); return true;
    }

    // ── Books ────────────────────────────────────────────────────────
    public boolean addBook(Book book) {
        if (books.stream().anyMatch(b -> b.getIsbn().equals(book.getIsbn()))) return false;
        book.setId(bookIdSeq++); book.setAddedAt(LocalDate.now().toString());
        books.add(book); saveBooks(); return true;
    }

    public boolean updateBook(Book book) {
        for (int i = 0; i < books.size(); i++) {
            if (books.get(i).getIsbn().equals(book.getIsbn())) { books.set(i, book); saveBooks(); return true; }
        }
        return false;
    }

    public boolean deleteBook(String isbn) {
        boolean r = books.removeIf(b -> b.getIsbn().equals(isbn));
        if (r) saveBooks(); return r;
    }

    public List<Book> getAllBooks() {
        return books.stream().sorted(Comparator.comparing(Book::getTitle, String.CASE_INSENSITIVE_ORDER)).collect(Collectors.toList());
    }

    public List<Book> searchBooks(String kw, String field) {
        String k = kw.toLowerCase();
        return books.stream().filter(b -> {
            switch (field.toLowerCase()) {
                case "isbn":     return b.getIsbn().toLowerCase().contains(k);
                case "author":   return b.getAuthor().toLowerCase().contains(k);
                case "category": return b.getCategory() != null && b.getCategory().toLowerCase().contains(k);
                default:         return b.getTitle().toLowerCase().contains(k);
            }
        }).sorted(Comparator.comparing(Book::getTitle, String.CASE_INSENSITIVE_ORDER)).collect(Collectors.toList());
    }

    public Book getBookByIsbn(String isbn) {
        return books.stream().filter(b -> b.getIsbn().equals(isbn)).findFirst().orElse(null);
    }

    // ── Members ──────────────────────────────────────────────────────
    public boolean addMember(Member member) {
        if (members.stream().anyMatch(m -> m.getMemberId().equals(member.getMemberId()))) return false;
        member.setId(memberIdSeq++);
        if (member.getMembershipDate() == null) member.setMembershipDate(LocalDate.now().toString());
        members.add(member); saveMembers(); return true;
    }

    public boolean updateMember(Member member) {
        for (int i = 0; i < members.size(); i++) {
            if (members.get(i).getMemberId().equals(member.getMemberId())) { members.set(i, member); saveMembers(); return true; }
        }
        return false;
    }

    public boolean deleteMember(String memberId) {
        boolean r = members.removeIf(m -> m.getMemberId().equals(memberId));
        if (r) saveMembers(); return r;
    }

    public List<Member> getAllMembers() {
        return members.stream().sorted(Comparator.comparing(Member::getName, String.CASE_INSENSITIVE_ORDER)).collect(Collectors.toList());
    }

    public List<Member> searchMembers(String kw) {
        String k = kw.toLowerCase();
        return members.stream().filter(m ->
            m.getName().toLowerCase().contains(k) ||
            m.getMemberId().toLowerCase().contains(k) ||
            (m.getDepartment() != null && m.getDepartment().toLowerCase().contains(k))
        ).collect(Collectors.toList());
    }

    public Member getMemberById(String memberId) {
        return members.stream().filter(m -> m.getMemberId().equalsIgnoreCase(memberId)).findFirst().orElse(null);
    }

    public String generateNextMemberId() {
        int max = members.stream().mapToInt(m -> {
            try { return Integer.parseInt(m.getMemberId().replaceAll("[^0-9]", "")); } catch (Exception e) { return 0; }
        }).max().orElse(0);
        return String.format("MEM%03d", max + 1);
    }

    // ── Transactions ─────────────────────────────────────────────────
    public boolean issueBook(String memberId, String bookIsbn, String issuedBy) {
        Book book = getBookByIsbn(bookIsbn);
        if (book == null || book.getAvailableCopies() < 1) return false;
        String txId = "TXN" + System.currentTimeMillis();
        Transaction t = new Transaction(txId, memberId, bookIsbn, LocalDate.now().toString(), LocalDate.now().plusDays(14).toString(), issuedBy);
        t.setId(transactionIdSeq++);
        Member m = getMemberById(memberId);
        if (m != null) t.setMemberName(m.getName());
        t.setBookTitle(book.getTitle());
        book.setAvailableCopies(book.getAvailableCopies() - 1);
        transactions.add(t); saveTransactions(); saveBooks(); return true;
    }

    public boolean returnBook(int transactionId, double fineAmount, boolean finePaid) {
        for (Transaction t : transactions) {
            if (t.getId() == transactionId) {
                t.setReturnDate(LocalDate.now().toString());
                t.setFineAmount(fineAmount); t.setFinePaid(finePaid); t.setStatus("RETURNED");
                Book book = getBookByIsbn(t.getBookIsbn());
                if (book != null) { book.setAvailableCopies(book.getAvailableCopies() + 1); saveBooks(); }
                saveTransactions(); return true;
            }
        }
        return false;
    }

    public List<Transaction> getAllTransactions() {
        List<Transaction> list = new ArrayList<>(transactions);
        list.sort(Comparator.comparingInt(Transaction::getId).reversed());
        return list;
    }

    public List<Transaction> getActiveTransactions() {
        return transactions.stream().filter(t -> "ISSUED".equals(t.getStatus()))
            .sorted(Comparator.comparing(Transaction::getDueDate)).collect(Collectors.toList());
    }

    public List<Transaction> getOverdueTransactions() {
        String today = LocalDate.now().toString();
        return transactions.stream()
            .filter(t -> "ISSUED".equals(t.getStatus()) && t.getDueDate().compareTo(today) < 0)
            .sorted(Comparator.comparing(Transaction::getDueDate)).collect(Collectors.toList());
    }

    public List<Transaction> getTransactionsByMember(String memberId) {
        return transactions.stream().filter(t -> memberId.equals(t.getMemberId()))
            .sorted(Comparator.comparingInt(Transaction::getId).reversed()).collect(Collectors.toList());
    }

    // ── Stats ─────────────────────────────────────────────────────────
    public int getTotalBooks()   { return books.size(); }
    public int getTotalMembers() { return (int) members.stream().filter(Member::isActive).count(); }
    public int getBooksIssued()  { return (int) transactions.stream().filter(t -> "ISSUED".equals(t.getStatus())).count(); }
    public int getOverdueCount() {
        String today = LocalDate.now().toString();
        return (int) transactions.stream().filter(t -> "ISSUED".equals(t.getStatus()) && t.getDueDate().compareTo(today) < 0).count();
    }
    public double getTotalFinesCollected() {
        return transactions.stream().filter(Transaction::isFinePaid).mapToDouble(Transaction::getFineAmount).sum();
    }
}
