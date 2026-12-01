package libralink.ui;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import libralink.dao.LoanDAO;
import libralink.dao.UserDAO;
import libralink.dao.WorkRequestDAO;
import libralink.model.User;
import libralink.model.WorkRequest;

/** Library Admin: manages the library's books and people, and approves purchase orders. */
public class LibraryAdminFrame extends BaseFrame {

    private final int libraryId;
    private final UserDAO userDAO = new UserDAO();
    private final WorkRequestDAO requestDAO = new WorkRequestDAO();
    private final LoanDAO loanDAO = new LoanDAO();

    private final BookPanel bookPanel;

    // People tab
    private final DefaultTableModel peopleModel = UI.model("ID", "Username", "Full Name", "Role");
    private final JTable peopleTable = UI.table(peopleModel);
    private final JTextField usernameField = new JTextField();
    private final JTextField passwordField = new JTextField();
    private final JTextField fullNameField = new JTextField();
    private final JComboBox<String> roleCombo = new JComboBox<>(new String[]{User.LIBRARIAN, User.PATRON});
    private java.util.List<User> people = new java.util.ArrayList<>();

    // Purchase orders tab
    private final DefaultTableModel orderModel =
            UI.model("ID", "Book", "Qty", "Distributor", "Requested By", "Status", "Message");
    private final JTable orderTable = UI.table(orderModel);
    private java.util.List<WorkRequest> orders = new java.util.ArrayList<>();

    private final UI.BarChart chart = new UI.BarChart();

    public LibraryAdminFrame(User user) {
        super(user);
        libraryId = user.getEnterpriseId();
        bookPanel = new BookPanel("Library Books", libraryId);
    }

    @Override
    protected void addTabs(JTabbedPane tabs) {
        tabs.addTab("Books", bookPanel);
        tabs.addTab("Librarians & Patrons", peopleTab());
        tabs.addTab("Purchase Orders", ordersTab());
        tabs.addTab("Reports", UI.chartPanel("Most borrowed books", chart));
    }

    @Override
    protected void loadData() throws Exception {
        bookPanel.load();

        people = new java.util.ArrayList<>();
        for (User u : userDAO.getByEnterprise(libraryId)) {
            if (u.getRole().equals(User.LIBRARIAN) || u.getRole().equals(User.PATRON)) {
                people.add(u);
            }
        }
        peopleModel.setRowCount(0);
        for (User u : people) {
            peopleModel.addRow(new Object[]{u.getId(), u.getUsername(), u.getFullName(), u.getRole()});
        }

        orders = requestDAO.getOutgoing(WorkRequest.PURCHASE_ORDER, libraryId);
        orderModel.setRowCount(0);
        for (WorkRequest r : orders) {
            orderModel.addRow(new Object[]{r.getId(), r.getBookTitle(), r.getQuantity(), r.getToName(),
                r.getSenderName(), r.getStatus(), r.getMessage()});
        }

        chart.setData(loanDAO.countByBook(libraryId));
    }

    // ---------------- People ----------------

    private JPanel peopleTab() {
        peopleTable.getSelectionModel().addListSelectionListener(e -> {
            int row = peopleTable.getSelectedRow();
            if (row >= 0) {
                usernameField.setText(peopleTable.getValueAt(row, 1).toString());
                passwordField.setText(people.get(row).getPassword());
                fullNameField.setText(peopleTable.getValueAt(row, 2).toString());
                roleCombo.setSelectedItem(peopleTable.getValueAt(row, 3));
            }
        });
        JButton add = new JButton("Add");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Delete");
        add.addActionListener(e -> UI.run(this, () -> {
            userDAO.insert(readPerson(0));
            refresh();
            UI.info(this, "Person added.");
        }));
        update.addActionListener(e -> UI.run(this, () -> {
            userDAO.update(readPerson(UI.selectedId(peopleTable)));
            refresh();
            UI.info(this, "Person updated.");
        }));
        delete.addActionListener(e -> UI.run(this, () -> {
            int id = UI.selectedId(peopleTable);
            if (UI.confirm(this, "Delete this person?")) {
                userDAO.delete(id);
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
        return new User(id, UI.text(usernameField, "Username"), UI.text(passwordField, "Password"),
                UI.text(fullNameField, "Full name"), (String) roleCombo.getSelectedItem(), libraryId, null);
    }

    // ---------------- Purchase orders ----------------

    private JPanel ordersTab() {
        JButton approve = new JButton("Approve");
        JButton reject = new JButton("Reject");
        approve.addActionListener(e -> UI.run(this, () -> {
            requestDAO.approvePurchase(orders.get(UI.selectedRow(orderTable)));
            refresh();
            UI.info(this, "Order approved. The distributor can now ship it.");
        }));
        reject.addActionListener(e -> UI.run(this, () -> {
            requestDAO.reject(orders.get(UI.selectedRow(orderTable)), "Pending Approval");
            refresh();
            UI.info(this, "Order rejected.");
        }));
        return UI.listPanel("Purchase orders from our librarians (need your approval)", null, orderTable,
                approve, reject);
    }
}
