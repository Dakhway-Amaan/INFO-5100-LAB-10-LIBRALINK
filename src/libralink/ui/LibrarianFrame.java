package libralink.ui;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import libralink.dao.BookDAO;
import libralink.dao.EnterpriseDAO;
import libralink.dao.LoanDAO;
import libralink.dao.UserDAO;
import libralink.dao.WorkRequestDAO;
import libralink.model.Book;
import libralink.model.Enterprise;
import libralink.model.Loan;
import libralink.model.User;
import libralink.model.WorkRequest;

/** Librarian: handles holds and loans, and sends requests to other libraries and distributors. */
public class LibrarianFrame extends BaseFrame {

    private final int libraryId;
    private final WorkRequestDAO requestDAO = new WorkRequestDAO();
    private final LoanDAO loanDAO = new LoanDAO();
    private final BookDAO bookDAO = new BookDAO();
    private final EnterpriseDAO enterpriseDAO = new EnterpriseDAO();
    private final UserDAO userDAO = new UserDAO();

    // Holds
    private final DefaultTableModel holdModel = UI.model("ID", "Book", "Patron", "Status", "Note");
    private final JTable holdTable = UI.table(holdModel);
    private List<WorkRequest> holds = new ArrayList<>();

    // Loans
    private final DefaultTableModel loanModel =
            UI.model("ID", "Book", "Patron", "Issued", "Due", "Returned", "Status", "Fine");
    private final JTable loanTable = UI.table(loanModel);
    private List<Loan> loans = new ArrayList<>();
    private final JComboBox<UI.Item> issuePatron = new JComboBox<>();
    private final JComboBox<UI.Item> issueBook = new JComboBox<>();

    // Home page cards
    private final UI.StatCard holdsWaiting = new UI.StatCard("Holds waiting", UI.AMBER);
    private final UI.StatCard booksOut = new UI.StatCard("Books on loan", UI.BLUE);
    private final UI.StatCard overdue = new UI.StatCard("Overdue loans", UI.RED);
    private final UI.StatCard illToAnswer = new UI.StatCard("Loan requests to answer", UI.GREEN);

    // Inter-library loans
    private final DefaultTableModel illModel = UI.model("ID", "Book", "Qty", "From", "To", "Status", "Message");
    private final JTable illTable = UI.table(illModel);
    private List<WorkRequest> ills = new ArrayList<>();
    private final JComboBox<UI.Item> illLibrary = new JComboBox<>();
    private final JComboBox<UI.Item> illBook = new JComboBox<>();
    private final JTextField illQty = new JTextField("1", 3);
    private final JTextField illNote = new JTextField(15);

    // Purchase orders
    private final DefaultTableModel orderModel = UI.model("ID", "Book", "Qty", "Distributor", "Status", "Message");
    private final JTable orderTable = UI.table(orderModel);
    private List<WorkRequest> orders = new ArrayList<>();
    private final JComboBox<UI.Item> orderBook = new JComboBox<>();
    private final JTextField orderQty = new JTextField("1", 3);
    private final JTextField orderNote = new JTextField(15);

    // Damaged books
    private final DefaultTableModel damagedModel = UI.model("ID", "Book", "Qty", "Distributor", "Status", "Damage");
    private final JTable damagedTable = UI.table(damagedModel);
    private final JComboBox<UI.Item> damagedBook = new JComboBox<>();
    private final JComboBox<UI.Item> damagedDistributor = new JComboBox<>();
    private final JTextField damagedQty = new JTextField("1", 3);
    private final JTextField damagedNote = new JTextField(15);

    public LibrarianFrame(User user) {
        super(user);
        libraryId = user.getEnterpriseId();
    }

    @Override
    protected void addPages() {
        addPage("Home", UI.dashboard("Welcome, " + user.getFullName(),
                "Issue books for <b>holds</b> or to <b>walk-in</b> patrons, take <b>returns</b> (late returns create "
                + "a fine of " + UI.dollars(Loan.FINE_PER_DAY) + " per day), borrow from other libraries and "
                + "order new stock from distributors.",
                holdsWaiting, booksOut, overdue, illToAnswer));
        addPage("Holds", holdsTab());
        addPage("Loans", loansTab());
        addPage("Inter-Library Loans", illTab());
        addPage("Purchase Orders", ordersTab());
        addPage("Damaged Books", damagedTab());
    }

    @Override
    protected void loadData() throws Exception {
        holds = requestDAO.getIncoming(WorkRequest.HOLD, libraryId);
        holdModel.setRowCount(0);
        for (WorkRequest r : holds) {
            holdModel.addRow(new Object[]{r.getId(), r.getBookTitle(), r.getSenderName(), r.getStatus(), r.getMessage()});
        }

        loans = loanDAO.getByLibrary(libraryId);
        loanModel.setRowCount(0);
        int onLoan = 0;
        int late = 0;
        for (Loan l : loans) {
            loanModel.addRow(new Object[]{l.getId(), l.getBookTitle(), l.getPatronName(), l.getIssueDate(),
                l.getDueDate(), l.getReturnDate() == null ? "-" : l.getReturnDate(), l.getStatus(), l.getFineText()});
            if (l.getReturnDate() == null) {
                onLoan++;
            }
            if (l.getStatus().equals("OVERDUE")) {
                late++;
            }
        }

        ills = requestDAO.getForEnterprise(WorkRequest.ILL, libraryId);
        illModel.setRowCount(0);
        int toAnswer = 0;
        for (WorkRequest r : ills) {
            illModel.addRow(new Object[]{r.getId(), r.getBookTitle(), r.getQuantity(), r.getFromName(),
                r.getToName(), r.getStatus(), r.getMessage()});
            if (r.getToEnterpriseId() == libraryId && r.getStatus().equals("Requested")) {
                toAnswer++;
            }
        }

        int waiting = 0;
        for (WorkRequest r : holds) {
            if (r.getStatus().equals("Pending")) {
                waiting++;
            }
        }
        holdsWaiting.setValue(waiting);
        booksOut.setValue(onLoan);
        overdue.setValue(late);
        illToAnswer.setValue(toAnswer);

        orders = requestDAO.getOutgoing(WorkRequest.PURCHASE_ORDER, libraryId);
        orderModel.setRowCount(0);
        for (WorkRequest r : orders) {
            orderModel.addRow(new Object[]{r.getId(), r.getBookTitle(), r.getQuantity(), r.getToName(),
                r.getStatus(), r.getMessage()});
        }

        damagedModel.setRowCount(0);
        for (WorkRequest r : requestDAO.getOutgoing(WorkRequest.DAMAGED_RETURN, libraryId)) {
            damagedModel.addRow(new Object[]{r.getId(), r.getBookTitle(), r.getQuantity(), r.getToName(),
                r.getStatus(), r.getMessage()});
        }

        loadComboBoxes();
    }

    /** Fills the drop-down lists used by the "new request" forms. */
    private void loadComboBoxes() throws Exception {
        if (illLibrary.getItemCount() == 0) {          // other libraries (only needs loading once)
            for (Enterprise e : enterpriseDAO.getByType(Enterprise.LIBRARY)) {
                if (e.getId() != libraryId) {
                    illLibrary.addItem(new UI.Item(e.getId(), e.getName()));
                }
            }
        }
        loadIllBooks();

        orderBook.removeAllItems();                     // books sold by every distributor
        damagedDistributor.removeAllItems();
        for (Enterprise d : enterpriseDAO.getByType(Enterprise.DISTRIBUTOR)) {
            damagedDistributor.addItem(new UI.Item(d.getId(), d.getName()));
            for (Book b : bookDAO.getByEnterprise(d.getId())) {
                orderBook.addItem(new UI.Item(b.getId(),
                        b.getTitle() + " - " + d.getName() + " ($" + String.format("%.2f", b.getPrice()) + ")"));
            }
        }

        damagedBook.removeAllItems();                   // our own books
        issueBook.removeAllItems();
        for (Book b : bookDAO.getByEnterprise(libraryId)) {
            String label = b.getTitle() + " (" + b.getQuantity() + " on shelf)";
            damagedBook.addItem(new UI.Item(b.getId(), label));
            issueBook.addItem(new UI.Item(b.getId(), label));
        }

        issuePatron.removeAllItems();                   // our patrons
        for (User u : userDAO.getByEnterprise(libraryId)) {
            if (u.getRole().equals(User.PATRON)) {
                issuePatron.addItem(new UI.Item(u.getId(), u.getFullName() + " (" + u.getUsername() + ")"));
            }
        }
    }

    /** Books of the library chosen in the inter-library loan form. */
    private void loadIllBooks() throws Exception {
        illBook.removeAllItems();
        UI.Item library = (UI.Item) illLibrary.getSelectedItem();
        if (library != null) {
            for (Book b : bookDAO.getByEnterprise(library.getId())) {
                illBook.addItem(new UI.Item(b.getId(), b.getTitle() + " (" + b.getQuantity() + " available)"));
            }
        }
    }

    // ---------------- Holds ----------------

    private JPanel holdsTab() {
        JButton issue = UI.primary("Issue Book");
        JButton reject = UI.danger("Reject");
        issue.addActionListener(e -> UI.run(this, () -> {
            requestDAO.issueHold(holds.get(UI.selectedRow(holdTable)));
            refresh();
            UI.info(this, "Book issued. It is due back in " + Loan.LOAN_DAYS + " days.");
        }));
        reject.addActionListener(e -> UI.run(this, () -> {
            requestDAO.reject(holds.get(UI.selectedRow(holdTable)), "Pending");
            refresh();
            UI.info(this, "Hold rejected.");
        }));
        return UI.listPanel("Hold requests from patrons", null, holdTable, issue, reject);
    }

    // ---------------- Loans ----------------

    private JPanel loansTab() {
        // walk-in: give a book to a patron at the desk, without a hold
        JButton issue = UI.primary("Issue Book");
        issue.addActionListener(e -> UI.run(this, () -> {
            loanDAO.issueBook(UI.selectedItemId(issueBook, "book"), UI.selectedItemId(issuePatron, "patron"));
            refresh();
            UI.info(this, "Book issued. It is due back in " + Loan.LOAN_DAYS + " days.");
        }));
        JPanel form = UI.rowForm("Issue a book at the desk (walk-in)", "Patron:", issuePatron,
                "Book:", issueBook, issue);

        JButton returnBook = UI.primary("Return Book");
        returnBook.addActionListener(e -> UI.run(this, () -> {
            double fine = loanDAO.returnBook(loans.get(UI.selectedRow(loanTable)));
            refresh();
            UI.info(this, fine > 0
                    ? "Book returned late. A fine of " + UI.dollars(fine) + " was added to the patron's account."
                    : "Book returned on time and put back on the shelf.");
        }));
        return UI.listPanel("Loans", form, loanTable, returnBook);
    }

    // ---------------- Inter-library loans ----------------

    private JPanel illTab() {
        illLibrary.addActionListener(e -> UI.run(this, this::loadIllBooks));
        JButton send = UI.primary("Send Request");
        send.addActionListener(e -> UI.run(this, () -> {
            requestDAO.requestIll(user, UI.selectedItemId(illBook, "book"),
                    UI.selectedItemId(illLibrary, "library"), UI.number(illQty, "Quantity"), illNote.getText().trim());
            illNote.setText("");
            refresh();
            UI.info(this, "Request sent to the other library.");
        }));
        JButton approve = UI.primary("Approve (lend our books)");
        JButton reject = UI.danger("Reject");
        approve.addActionListener(e -> UI.run(this, () -> {
            WorkRequest r = selectedIncomingIll();
            requestDAO.approveIll(r);
            refresh();
            UI.info(this, "Approved. The books were moved to " + r.getFromName() + ".");
        }));
        reject.addActionListener(e -> UI.run(this, () -> {
            requestDAO.reject(selectedIncomingIll(), "Requested");
            refresh();
            UI.info(this, "Request rejected.");
        }));
        JButton giveBack = UI.secondary("Return to Lender");
        giveBack.addActionListener(e -> UI.run(this, () -> {
            WorkRequest r = ills.get(UI.selectedRow(illTable));
            if (r.getFromEnterpriseId() != libraryId) {
                throw new IllegalArgumentException("Only " + r.getFromName() + " (the borrowing library) can return these books.");
            }
            requestDAO.returnIll(r);
            refresh();
            UI.info(this, "Books returned to " + r.getToName() + ".");
        }));
        JPanel form = UI.rowForm("Borrow books from another library", "Library:", illLibrary, "Book:", illBook,
                "Qty:", illQty, "Note:", illNote, send);
        return UI.listPanel("Inter-library loans (sent and received)", form, illTable, approve, reject, giveBack);
    }

    /** Only the library that OWNS the books may approve or reject. */
    private WorkRequest selectedIncomingIll() {
        WorkRequest r = ills.get(UI.selectedRow(illTable));
        if (r.getToEnterpriseId() != libraryId) {
            throw new IllegalArgumentException("Only " + r.getToName() + " can answer this request.");
        }
        return r;
    }

    // ---------------- Purchase orders ----------------

    private JPanel ordersTab() {
        JButton send = UI.primary("Send Order");
        send.addActionListener(e -> UI.run(this, () -> {
            requestDAO.requestPurchase(user, UI.selectedItemId(orderBook, "book"),
                    UI.number(orderQty, "Quantity"), orderNote.getText().trim());
            orderNote.setText("");
            refresh();
            UI.info(this, "Order sent. Your Library Admin must approve it first.");
        }));
        JButton delete = UI.danger("Delete Order");
        delete.addActionListener(e -> UI.run(this, () -> {
            WorkRequest r = orders.get(UI.selectedRow(orderTable));
            if (!r.getStatus().equals("Pending Approval")) {
                throw new IllegalStateException("Only orders that are still 'Pending Approval' can be deleted.");
            }
            if (UI.confirm(this, "Delete this order?")) {
                requestDAO.delete(r.getId());
                refresh();
                UI.info(this, "Order deleted.");
            }
        }));
        JPanel form = UI.rowForm("Order new books from a distributor", "Book:", orderBook,
                "Qty:", orderQty, "Note:", orderNote, send);
        return UI.listPanel("Our purchase orders", form, orderTable, delete);
    }

    // ---------------- Damaged books ----------------

    private JPanel damagedTab() {
        JButton report = UI.primary("Report Damaged");
        report.addActionListener(e -> UI.run(this, () -> {
            requestDAO.reportDamaged(user, UI.selectedItemId(damagedBook, "book"),
                    UI.selectedItemId(damagedDistributor, "distributor"), UI.number(damagedQty, "Quantity"),
                    damagedNote.getText().trim());
            damagedNote.setText("");
            refresh();
            UI.info(this, "Damaged copies removed from the shelf and reported to the distributor.");
        }));
        JPanel form = UI.rowForm("Report damaged copies", "Book:", damagedBook, "Distributor:", damagedDistributor,
                "Qty:", damagedQty, "Damage:", damagedNote, report);
        return UI.listPanel("Damaged books sent back", form, damagedTable);
    }
}
