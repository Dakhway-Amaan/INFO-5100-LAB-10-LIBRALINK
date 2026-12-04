package libralink.model;

import java.time.LocalDate;

/** A book lent to a patron. A late return creates a fine. */
public class Loan {

    public static final int LOAN_DAYS = 14;
    public static final double FINE_PER_DAY = 0.50;

    private int id;
    private int bookId;
    private String bookTitle;
    private int patronId;
    private String patronName;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returnDate;    // null while the book is still out
    private double fineAmount;       // 0 if returned on time
    private boolean finePaid;

    public Loan(int id, int bookId, String bookTitle, int patronId, String patronName,
                LocalDate issueDate, LocalDate dueDate, LocalDate returnDate,
                double fineAmount, boolean finePaid) {
        this.id = id;
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.patronId = patronId;
        this.patronName = patronName;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.fineAmount = fineAmount;
        this.finePaid = finePaid;
    }

    public String getStatus() {
        if (returnDate != null) {
            return "Returned";
        }
        return LocalDate.now().isAfter(dueDate) ? "OVERDUE" : "On loan";
    }

    /** e.g. "-", "$3.00 unpaid" or "$3.00 paid" */
    public String getFineText() {
        if (fineAmount == 0) {
            return "-";
        }
        return String.format("$%.2f %s", fineAmount, finePaid ? "paid" : "unpaid");
    }

    public boolean hasUnpaidFine() {
        return fineAmount > 0 && !finePaid;
    }

    public int getId() { return id; }
    public int getBookId() { return bookId; }
    public String getBookTitle() { return bookTitle; }
    public int getPatronId() { return patronId; }
    public String getPatronName() { return patronName; }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
    public double getFineAmount() { return fineAmount; }
    public boolean isFinePaid() { return finePaid; }
}
