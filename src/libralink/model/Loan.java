package libralink.model;

import java.time.LocalDate;

/** A book lent to a patron. */
public class Loan {

    public static final int LOAN_DAYS = 14;

    private int id;
    private int bookId;
    private String bookTitle;
    private int patronId;
    private String patronName;
    private LocalDate issueDate;
    private LocalDate dueDate;
    private LocalDate returnDate;    // null while the book is still out

    public Loan(int id, int bookId, String bookTitle, int patronId, String patronName,
                LocalDate issueDate, LocalDate dueDate, LocalDate returnDate) {
        this.id = id;
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.patronId = patronId;
        this.patronName = patronName;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
    }

    public String getStatus() {
        if (returnDate != null) {
            return "Returned";
        }
        return LocalDate.now().isAfter(dueDate) ? "OVERDUE" : "On loan";
    }

    public int getId() { return id; }
    public int getBookId() { return bookId; }
    public String getBookTitle() { return bookTitle; }
    public int getPatronId() { return patronId; }
    public String getPatronName() { return patronName; }
    public LocalDate getIssueDate() { return issueDate; }
    public LocalDate getDueDate() { return dueDate; }
    public LocalDate getReturnDate() { return returnDate; }
}
