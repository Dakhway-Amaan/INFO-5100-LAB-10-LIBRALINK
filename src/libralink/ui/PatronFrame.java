package libralink.ui;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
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
    private final DefaultTableModel loanModel = UI.model("ID", "Book", "Issued", "Due", "Returned", "Status");
    private final JTable loanTable = UI.table(loanModel);

    public PatronFrame(User user) {
        super(user);
        libraryId = user.getEnterpriseId();
    }

    @Override
    protected void addTabs(JTabbedPane tabs) {
        tabs.addTab("Search Books", catalogTab());
        tabs.addTab("My Holds", holdsTab());
        tabs.addTab("My Loans", UI.listPanel("My loans", null, loanTable));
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

        loanModel.setRowCount(0);
        for (Loan l : loanDAO.getByPatron(user.getId())) {
            loanModel.addRow(new Object[]{l.getId(), l.getBookTitle(), l.getIssueDate(), l.getDueDate(),
                l.getReturnDate() == null ? "-" : l.getReturnDate(), l.getStatus()});
        }
    }

    private JPanel catalogTab() {
        JButton search = new JButton("Search");
        search.addActionListener(e -> refresh());
        searchField.addActionListener(e -> refresh());   // Enter also searches

        JButton hold = new JButton("Place Hold");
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
        JButton cancel = new JButton("Cancel Hold");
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
