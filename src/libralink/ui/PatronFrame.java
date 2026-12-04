package libralink.ui;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import libralink.dao.BookDAO;
import libralink.dao.LoanDAO;
import libralink.dao.WorkRequestDAO;
import libralink.model.Book;
import libralink.model.Loan;
import libralink.model.User;
import libralink.model.WorkRequest;

/** Patron: searches the library's books, places holds and sees their loans. */
public class PatronFrame extends BaseFrame {

    private final int libraryId;
    private final BookDAO bookDAO = new BookDAO();
    private final WorkRequestDAO requestDAO = new WorkRequestDAO();
    private final LoanDAO loanDAO = new LoanDAO();

    // Catalog
    private final DefaultTableModel bookModel = UI.model("ID", "Title", "Author", "ISBN", "Available");
    private final JTable bookTable = UI.table(bookModel);
    private final JTextField searchField = new JTextField(15);
    private final JTextField noteField = new JTextField(15);

    // My holds
    private final DefaultTableModel holdModel = UI.model("ID", "Book", "Status", "Note", "Date");
    private final JTable holdTable = UI.table(holdModel);
    private List<WorkRequest> holds = new ArrayList<>();

    // My loans
    private final DefaultTableModel loanModel = UI.model("ID", "Book", "Issued", "Due", "Returned", "Status", "Fine");
    private final JTable loanTable = UI.table(loanModel);
    private List<Loan> loans = new ArrayList<>();

    // Home page cards
    private final UI.StatCard booksOut = new UI.StatCard("Books I have", UI.BLUE);
    private final UI.StatCard overdue = new UI.StatCard("Overdue", UI.RED);
    private final UI.StatCard pendingHolds = new UI.StatCard("Holds waiting", UI.AMBER);
    private final UI.StatCard finesDue = new UI.StatCard("Fines to pay", UI.GREEN);

    public PatronFrame(User user) {
        super(user);
        libraryId = user.getEnterpriseId();
    }

    @Override
    protected void addPages() {
        addPage("Home", UI.dashboard("Welcome, " + user.getFullName(),
                "<b>Search</b> for a book and place a <b>hold</b>; the librarian will issue it to you. "
                + "Books are lent for " + Loan.LOAN_DAYS + " days. Late returns cost "
                + UI.dollars(Loan.FINE_PER_DAY) + " per day, and you cannot borrow again until fines are paid.",
                booksOut, overdue, pendingHolds, finesDue));
        addPage("Search Books", catalogTab());
        addPage("My Holds", holdsTab());
        addPage("My Loans", loansTab());
    }

    @Override
    protected void loadData() throws Exception {
        bookModel.setRowCount(0);
        for (Book b : bookDAO.search(libraryId, searchField.getText())) {
            bookModel.addRow(new Object[]{b.getId(), b.getTitle(), b.getAuthor(), b.getIsbn(), b.getQuantity()});
        }

        holds = requestDAO.getBySender(WorkRequest.HOLD, user.getId());
        holdModel.setRowCount(0);
        for (WorkRequest r : holds) {
            holdModel.addRow(new Object[]{r.getId(), r.getBookTitle(), r.getStatus(), r.getMessage(),
                r.getRequestDate() == null ? "" : r.getRequestDate().toLocalDate()});
        }

        loans = loanDAO.getByPatron(user.getId());
        loanModel.setRowCount(0);
        int out = 0;
        int late = 0;
        double fines = 0;
        for (Loan l : loans) {
            loanModel.addRow(new Object[]{l.getId(), l.getBookTitle(), l.getIssueDate(), l.getDueDate(),
                l.getReturnDate() == null ? "-" : l.getReturnDate(), l.getStatus(), l.getFineText()});
            if (l.getReturnDate() == null) {
                out++;
            }
            if (l.getStatus().equals("OVERDUE")) {
                late++;
            }
            if (l.hasUnpaidFine()) {
                fines += l.getFineAmount();
            }
        }

        int waiting = 0;
        for (WorkRequest r : holds) {
            if (r.getStatus().equals("Pending")) {
                waiting++;
            }
        }
        booksOut.setValue(out);
        overdue.setValue(late);
        pendingHolds.setValue(waiting);
        finesDue.setValue(UI.dollars(fines));
    }

    private JPanel loansTab() {
        JButton pay = UI.primary("Pay Fine");
        pay.addActionListener(e -> UI.run(this, () -> {
            Loan loan = loans.get(UI.selectedRow(loanTable));
            if (!loan.hasUnpaidFine()) {
                throw new IllegalStateException("This loan has no unpaid fine.");
            }
            if (UI.confirm(this, "Pay the fine of " + UI.dollars(loan.getFineAmount()) + "?")) {
                loanDAO.payFine(loan);
                refresh();
                UI.info(this, "Fine paid. Thank you!");
            }
        }));
        return UI.listPanel("My loans", null, loanTable, pay);
    }

    private JPanel catalogTab() {
        JButton search = UI.secondary("Search");
        search.addActionListener(e -> refresh());
        searchField.addActionListener(e -> refresh());   // Enter also searches

        JButton hold = UI.primary("Place Hold");
        hold.addActionListener(e -> UI.run(this, () -> {
            requestDAO.placeHold(user, UI.selectedId(bookTable), noteField.getText().trim());
            noteField.setText("");
            refresh();
            UI.info(this, "Hold placed. The librarian will issue the book to you.");
        }));
        JPanel form = UI.rowForm("Find a book", "Title or author:", searchField, search,
                "   Note for librarian:", noteField);
        return UI.listPanel("Books at " + user.getEnterpriseName(), form, bookTable, hold);
    }

    private JPanel holdsTab() {
        JButton cancel = UI.danger("Cancel Hold");
        cancel.addActionListener(e -> UI.run(this, () -> {
            WorkRequest r = holds.get(UI.selectedRow(holdTable));
            if (UI.confirm(this, "Cancel this hold?")) {
                requestDAO.cancelHold(r);
                refresh();
                UI.info(this, "Hold cancelled.");
            }
        }));
        return UI.listPanel("My hold requests", null, holdTable, cancel);
    }
}
