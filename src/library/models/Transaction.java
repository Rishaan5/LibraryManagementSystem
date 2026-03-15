package library.models;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

import java.io.Serializable;
public class Transaction implements Serializable {
    private static final long serialVersionUID = 3L;
    private int id;
    private String transactionId;
    private String memberId;
    private String memberName;
    private String bookIsbn;
    private String bookTitle;
    private String issueDate;
    private String dueDate;
    private String returnDate;
    private double fineAmount;
    private boolean finePaid;
    private String status; // ISSUED, RETURNED, OVERDUE
    private String issuedBy;

    public static final double FINE_PER_DAY = 2.0; // ₹2 per day

    public Transaction() {}

    public Transaction(String transactionId, String memberId, String bookIsbn,
                       String issueDate, String dueDate, String issuedBy) {
        this.transactionId = transactionId;
        this.memberId = memberId;
        this.bookIsbn = bookIsbn;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.issuedBy = issuedBy;
        this.status = "ISSUED";
        this.fineAmount = 0;
        this.finePaid = false;
    }

    public double calculateFine() {
        try {
            LocalDate due = LocalDate.parse(dueDate);
            LocalDate ret = (returnDate != null && !returnDate.isEmpty())
                    ? LocalDate.parse(returnDate)
                    : LocalDate.now();
            long daysLate = ChronoUnit.DAYS.between(due, ret);
            return daysLate > 0 ? daysLate * FINE_PER_DAY : 0;
        } catch (Exception e) {
            return 0;
        }
    }

    public boolean isOverdue() {
        if ("RETURNED".equals(status)) return false;
        try {
            LocalDate due = LocalDate.parse(dueDate);
            return LocalDate.now().isAfter(due);
        } catch (Exception e) { return false; }
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }
    public String getMemberId() { return memberId; }
    public void setMemberId(String memberId) { this.memberId = memberId; }
    public String getMemberName() { return memberName; }
    public void setMemberName(String memberName) { this.memberName = memberName; }
    public String getBookIsbn() { return bookIsbn; }
    public void setBookIsbn(String bookIsbn) { this.bookIsbn = bookIsbn; }
    public String getBookTitle() { return bookTitle; }
    public void setBookTitle(String bookTitle) { this.bookTitle = bookTitle; }
    public String getIssueDate() { return issueDate; }
    public void setIssueDate(String issueDate) { this.issueDate = issueDate; }
    public String getDueDate() { return dueDate; }
    public void setDueDate(String dueDate) { this.dueDate = dueDate; }
    public String getReturnDate() { return returnDate; }
    public void setReturnDate(String returnDate) { this.returnDate = returnDate; }
    public double getFineAmount() { return fineAmount; }
    public void setFineAmount(double fineAmount) { this.fineAmount = fineAmount; }
    public boolean isFinePaid() { return finePaid; }
    public void setFinePaid(boolean finePaid) { this.finePaid = finePaid; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getIssuedBy() { return issuedBy; }
    public void setIssuedBy(String issuedBy) { this.issuedBy = issuedBy; }
}
