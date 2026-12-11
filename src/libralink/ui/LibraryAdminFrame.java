package libralink.ui;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.util.List;
import libralink.db.BookDB;
import libralink.db.EnterpriseDB;
import libralink.db.LoanDB;
import libralink.db.UserDB;
import libralink.db.WorkRequestDB;
import libralink.model.Book;
import libralink.model.Enterprise;
import libralink.model.Loan;
import libralink.model.User;
import libralink.model.WorkRequest;

/** Library Admin: manages books and people, approves purchase orders and returns unsold stock. */
public class LibraryAdminFrame extends BaseFrame {

    private final int libraryId;
    private final UserDB userDB = new UserDB();
    private final WorkRequestDB requestDB = new WorkRequestDB();
    private final LoanDB loanDB = new LoanDB();

    private final BookPanel bookPanel;

    // People tab
    private final DefaultTableModel peopleModel = UI.model("ID", "Username", "Full Name", "Role");
    private final JTable peopleTable = UI.table(peopleModel);
    private final JTextField usernameField = new JTextField();
    private final JTextField passwordField = UI.passwordField();
    private final JTextField fullNameField = new JTextField();
    private final JComboBox<String> roleCombo = new JComboBox<>(new String[]{User.LIBRARIAN, User.PATRON});
    private java.util.List<User> people = new java.util.ArrayList<>();

    // Purchase orders tab
    private final DefaultTableModel orderModel =
            UI.model("ID", "Book", "Qty", "Distributor", "Requested By", "Status", "Message");
    private final JTable orderTable = UI.table(orderModel);
    private java.util.List<WorkRequest> orders = new java.util.ArrayList<>();

    // Stock returns tab
    private final DefaultTableModel returnModel = UI.model("ID", "Book", "Qty", "Distributor", "Status", "Reason");
    private final JTable returnTable = UI.table(returnModel);
    private java.util.List<WorkRequest> returns = new java.util.ArrayList<>();
    private final JComboBox<UI.Item> returnBook = new JComboBox<>();
    private final JComboBox<UI.Item> returnDistributor = new JComboBox<>();
    private final JTextField returnQty = new JTextField("1", 3);
    private final JTextField returnReason = new JTextField(16);

    private final UI.BarChart chart = new UI.BarChart();
    private final BookDB bookDB = new BookDB();
    private final EnterpriseDB enterpriseDB = new EnterpriseDB();

    // Home page cards
    private final UI.StatCard titleCount = new UI.StatCard("Book titles", UI.BLUE);
    private final UI.StatCard copyCount = new UI.StatCard("Copies on the shelf", UI.GREEN);
    private final UI.StatCard ordersWaiting = new UI.StatCard("Orders waiting for you", UI.AMBER);
    private final UI.StatCard unpaidFines = new UI.StatCard("Unpaid fines", UI.RED);

    public LibraryAdminFrame(User user) {
        super(user);
        libraryId = user.getEnterpriseId();
        bookPanel = new BookPanel("Library Books", libraryId);
    }

    @Override
    protected void addPages() {
        addPage("Home", UI.dashboard("Welcome, " + user.getFullName(),
                "Approve or reject the <b>purchase orders</b> your librarians send, send <b>unsold stock</b> back "
                + "to the distributor, keep the <b>book list</b> up to date and manage your <b>librarians and patrons</b>.",
                titleCount, copyCount, ordersWaiting, unpaidFines));
        addPage("Books", bookPanel);
        addPage("Librarians & Patrons", peopleTab());
        addPage("Purchase Orders", ordersTab());
        addPage("Stock Returns", returnsTab());
        addPage("Reports", UI.chartPanel("Most borrowed books", chart));
    }

    @Override
    protected void loadData() throws Exception {
        bookPanel.load();

        people = new java.util.ArrayList<>();
        for (User u : userDB.getByEnterprise(libraryId)) {
            if (u.getRole().equals(User.LIBRARIAN) || u.getRole().equals(User.PATRON)) {
                people.add(u);
            }
        }
        peopleModel.setRowCount(0);
        for (User u : people) {
            peopleModel.addRow(new Object[]{u.getId(), u.getUsername(), u.getFullName(), u.getRole()});
        }

        orders = requestDB.getOutgoing(WorkRequest.PURCHASE_ORDER, libraryId);
        orderModel.setRowCount(0);
        for (WorkRequest r : orders) {
            orderModel.addRow(new Object[]{r.getId(), r.getBookTitle(), r.getQuantity(), r.getToName(),
                r.getSenderName(), r.getStatus(), r.getMessage()});
        }

        returns = requestDB.getOutgoing(WorkRequest.STOCK_RETURN, libraryId);
        returnModel.setRowCount(0);
        for (WorkRequest r : returns) {
            returnModel.addRow(new Object[]{r.getId(), r.getBookTitle(), r.getQuantity(), r.getToName(),
                r.getStatus(), r.getMessage()});
        }

        chart.setData(loanDB.countByBook(libraryId));

        // Home page numbers
        int copies = 0;
        List<Book> books = bookDB.getByEnterprise(libraryId);
        returnBook.removeAllItems();                    // drop-downs for the stock return form
        for (Book b : books) {
            returnBook.addItem(new UI.Item(b.getId(), b.getTitle() + " (" + b.getQuantity() + " on shelf)"));
        }
        returnDistributor.removeAllItems();
        for (Enterprise d : enterpriseDB.getByType(Enterprise.DISTRIBUTOR)) {
            returnDistributor.addItem(new UI.Item(d.getId(), d.getName()));
        }
        for (Book b : books) {
            copies += b.getQuantity();
        }
        int waiting = 0;
        for (WorkRequest r : orders) {
            if (r.getStatus().equals("Pending Approval")) {
                waiting++;
            }
        }
        double fines = 0;
        for (Loan l : loanDB.getByLibrary(libraryId)) {
            if (l.hasUnpaidFine()) {
                fines += l.getFineAmount();
            }
        }
        titleCount.setValue(books.size());
        copyCount.setValue(copies);
        ordersWaiting.setValue(waiting);
        unpaidFines.setValue(UI.dollars(fines));
    }

    // ---------------- People ----------------

    private JPanel peopleTab() {
        peopleTable.getSelectionModel().addListSelectionListener(e -> {
            int row = peopleTable.getSelectedRow();
            if (row >= 0) {
                usernameField.setText(peopleTable.getValueAt(row, 1).toString());
                passwordField.setText("");   // passwords are hashed; leave empty to keep the current one
                fullNameField.setText(peopleTable.getValueAt(row, 2).toString());
                roleCombo.setSelectedItem(peopleTable.getValueAt(row, 3));
            }
        });
        JButton add = UI.primary("Add");
        JButton update = UI.secondary("Update");
        JButton delete = UI.danger("Delete");
        add.addActionListener(e -> UI.run(this, () -> {
            userDB.insert(readPerson(0));
            refresh();
            UI.info(this, "Person added.");
        }));
        update.addActionListener(e -> UI.run(this, () -> {
            userDB.update(readPerson(UI.selectedId(peopleTable)));
            refresh();
            UI.info(this, "Person updated.");
        }));
        delete.addActionListener(e -> UI.run(this, () -> {
            int id = UI.selectedId(peopleTable);
            if (UI.confirm(this, "Delete this person?")) {
                userDB.delete(id);
                refresh();
                UI.info(this, "Person deleted.");
            }
        }));
        return UI.crudPanel("Librarians & Patrons", peopleTable,
                UI.form("Username:", usernameField, "Password:", passwordField, "Full name:", fullNameField,
                        "Role:", roleCombo),
                add, update, delete);
    }

    private User readPerson(int id) {
        return new User(id, UI.text(usernameField, "Username"), UI.password(passwordField, id == 0),
                UI.text(fullNameField, "Full name"), (String) roleCombo.getSelectedItem(), libraryId, null);
    }

    // ---------------- Purchase orders ----------------

    private JPanel ordersTab() {
        JButton approve = UI.primary("Approve");
        JButton reject = UI.danger("Reject");
        approve.addActionListener(e -> UI.run(this, () -> {
            requestDB.approvePurchase(orders.get(UI.selectedRow(orderTable)));
            refresh();
            UI.info(this, "Order approved. The distributor can now ship it.");
        }));
        reject.addActionListener(e -> UI.run(this, () -> {
            requestDB.reject(orders.get(UI.selectedRow(orderTable)), "Pending Approval");
            refresh();
            UI.info(this, "Order rejected.");
        }));
        return UI.listPanel("Purchase orders from our librarians (need your approval)", null, orderTable,
                approve, reject);
    }

    // ---------------- Stock returns ----------------

    private JPanel returnsTab() {
        JButton send = UI.primary("Send Return");
        send.addActionListener(e -> UI.run(this, () -> {
            requestDB.requestStockReturn(user, UI.selectedItemId(returnBook, "book"),
                    UI.selectedItemId(returnDistributor, "distributor"), UI.number(returnQty, "Quantity"),
                    returnReason.getText().trim());
            returnReason.setText("");
            refresh();
            UI.info(this, "Stock return sent. The copies stay on your shelf until the distributor accepts.");
        }));
        JButton cancel = UI.danger("Cancel Return");
        cancel.addActionListener(e -> UI.run(this, () -> {
            WorkRequest r = returns.get(UI.selectedRow(returnTable));
            if (UI.confirm(this, "Cancel this stock return?")) {
                requestDB.cancelStockReturn(r);
                refresh();
                UI.info(this, "Stock return cancelled.");
            }
        }));
        JPanel form = UI.rowForm("Send unsold copies back to a distributor", "Book:", returnBook,
                "Distributor:", returnDistributor, "Qty:", returnQty, "Reason:", returnReason, send);
        return UI.listPanel("Stock returns to distributors", form, returnTable, cancel);
    }
}
