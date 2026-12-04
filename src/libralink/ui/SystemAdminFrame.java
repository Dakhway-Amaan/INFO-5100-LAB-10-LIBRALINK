package libralink.ui;

import java.util.HashMap;
import java.util.Map;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import libralink.dao.EnterpriseDAO;
import libralink.dao.NetworkDAO;
import libralink.dao.UserDAO;
import libralink.dao.WorkRequestDAO;
import libralink.model.Enterprise;
import libralink.model.Network;
import libralink.model.User;

/** System Admin: manages networks, enterprises and all user accounts. */
public class SystemAdminFrame extends BaseFrame {

    private final NetworkDAO networkDAO = new NetworkDAO();
    private final EnterpriseDAO enterpriseDAO = new EnterpriseDAO();
    private final UserDAO userDAO = new UserDAO();
    private final WorkRequestDAO requestDAO = new WorkRequestDAO();

    // Networks tab
    private final DefaultTableModel networkModel = UI.model("ID", "Name", "City");
    private final JTable networkTable = UI.table(networkModel);
    private final JTextField networkName = new JTextField();
    private final JTextField networkCity = new JTextField();

    // Enterprises tab
    private final DefaultTableModel enterpriseModel = UI.model("ID", "Name", "Type", "Network");
    private final JTable enterpriseTable = UI.table(enterpriseModel);
    private final JTextField enterpriseName = new JTextField();
    private final JComboBox<String> enterpriseType = new JComboBox<>(new String[]{Enterprise.LIBRARY, Enterprise.DISTRIBUTOR});
    private final JComboBox<UI.Item> enterpriseNetwork = new JComboBox<>();

    // Users tab
    private final DefaultTableModel userModel = UI.model("ID", "Username", "Full Name", "Role", "Enterprise");
    private final JTable userTable = UI.table(userModel);
    private final JTextField userUsername = new JTextField();
    private final JTextField userPassword = UI.passwordField();
    private final JTextField userFullName = new JTextField();
    private final JComboBox<String> userRole = new JComboBox<>(User.ALL_ROLES);
    private final JComboBox<UI.Item> userEnterprise = new JComboBox<>();
    private final Map<Integer, String> enterpriseTypes = new HashMap<>();
    private java.util.List<User> users = new java.util.ArrayList<>();

    // Reports tab
    private final UI.BarChart chart = new UI.BarChart();

    // Home page cards
    private final UI.StatCard networkCount = new UI.StatCard("Networks", UI.BLUE);
    private final UI.StatCard enterpriseCount = new UI.StatCard("Enterprises", UI.GREEN);
    private final UI.StatCard userCount = new UI.StatCard("User accounts", UI.AMBER);
    private final UI.StatCard requestCount = new UI.StatCard("Work requests", UI.RED);

    public SystemAdminFrame(User user) {
        super(user);
    }

    @Override
    protected void addPages() {
        addPage("Home", UI.dashboard("Welcome, " + user.getFullName(),
                "You manage the whole LibraLink ecosystem: create <b>networks</b>, add <b>enterprises</b> "
                + "(libraries and distributors) and give people <b>user accounts</b> with the right role.",
                networkCount, enterpriseCount, userCount, requestCount));
        addPage("Networks", networksTab());
        addPage("Enterprises", enterprisesTab());
        addPage("Users", usersTab());
        addPage("Reports", UI.chartPanel("Work requests by type", chart));
    }

    @Override
    protected void loadData() throws Exception {
        networkModel.setRowCount(0);
        enterpriseNetwork.removeAllItems();
        for (Network n : networkDAO.getAll()) {
            networkModel.addRow(new Object[]{n.getId(), n.getName(), n.getCity()});
            enterpriseNetwork.addItem(new UI.Item(n.getId(), n.getName()));
        }

        enterpriseModel.setRowCount(0);
        userEnterprise.removeAllItems();
        userEnterprise.addItem(new UI.Item(0, "None"));
        enterpriseTypes.clear();
        for (Enterprise e : enterpriseDAO.getAll()) {
            enterpriseModel.addRow(new Object[]{e.getId(), e.getName(), e.getType(), e.getNetworkName()});
            userEnterprise.addItem(new UI.Item(e.getId(), e.getName()));
            enterpriseTypes.put(e.getId(), e.getType());
        }

        users = userDAO.getAll();
        userModel.setRowCount(0);
        for (User u : users) {
            userModel.addRow(new Object[]{u.getId(), u.getUsername(), u.getFullName(), u.getRole(),
                u.getEnterpriseName() == null ? "None" : u.getEnterpriseName()});
        }

        Map<String, Integer> requestsByType = requestDAO.countByType();
        chart.setData(requestsByType);

        int totalRequests = 0;
        for (int count : requestsByType.values()) {
            totalRequests += count;
        }
        networkCount.setValue(networkModel.getRowCount());
        enterpriseCount.setValue(enterpriseModel.getRowCount());
        userCount.setValue(users.size());
        requestCount.setValue(totalRequests);
    }

    // ---------------- Networks ----------------

    private JPanel networksTab() {
        networkTable.getSelectionModel().addListSelectionListener(e -> {
            int row = networkTable.getSelectedRow();
            if (row >= 0) {
                networkName.setText(networkTable.getValueAt(row, 1).toString());
                networkCity.setText(networkTable.getValueAt(row, 2).toString());
            }
        });
        JButton add = UI.primary("Add");
        JButton update = UI.secondary("Update");
        JButton delete = UI.danger("Delete");
        add.addActionListener(e -> UI.run(this, () -> {
            networkDAO.insert(new Network(0, UI.text(networkName, "Name"), UI.text(networkCity, "City")));
            refresh();
            UI.info(this, "Network added.");
        }));
        update.addActionListener(e -> UI.run(this, () -> {
            int id = UI.selectedId(networkTable);
            networkDAO.update(new Network(id, UI.text(networkName, "Name"), UI.text(networkCity, "City")));
            refresh();
            UI.info(this, "Network updated.");
        }));
        delete.addActionListener(e -> UI.run(this, () -> {
            int id = UI.selectedId(networkTable);
            if (UI.confirm(this, "Delete this network?")) {
                networkDAO.delete(id);
                refresh();
                UI.info(this, "Network deleted.");
            }
        }));
        return UI.crudPanel("Networks", networkTable,
                UI.form("Name:", networkName, "City:", networkCity), add, update, delete);
    }

    // ---------------- Enterprises ----------------

    private JPanel enterprisesTab() {
        enterpriseTable.getSelectionModel().addListSelectionListener(e -> {
            int row = enterpriseTable.getSelectedRow();
            if (row >= 0) {
                enterpriseName.setText(enterpriseTable.getValueAt(row, 1).toString());
                enterpriseType.setSelectedItem(enterpriseTable.getValueAt(row, 2));
                UI.selectLabel(enterpriseNetwork, enterpriseTable.getValueAt(row, 3));
            }
        });
        JButton add = UI.primary("Add");
        JButton update = UI.secondary("Update");
        JButton delete = UI.danger("Delete");
        add.addActionListener(e -> UI.run(this, () -> {
            enterpriseDAO.insert(readEnterprise(0));
            refresh();
            UI.info(this, "Enterprise added.");
        }));
        update.addActionListener(e -> UI.run(this, () -> {
            enterpriseDAO.update(readEnterprise(UI.selectedId(enterpriseTable)));
            refresh();
            UI.info(this, "Enterprise updated.");
        }));
        delete.addActionListener(e -> UI.run(this, () -> {
            int id = UI.selectedId(enterpriseTable);
            if (UI.confirm(this, "Delete this enterprise?")) {
                enterpriseDAO.delete(id);
                refresh();
                UI.info(this, "Enterprise deleted.");
            }
        }));
        return UI.crudPanel("Enterprises", enterpriseTable,
                UI.form("Name:", enterpriseName, "Type:", enterpriseType, "Network:", enterpriseNetwork),
                add, update, delete);
    }

    private Enterprise readEnterprise(int id) {
        return new Enterprise(id, UI.text(enterpriseName, "Name"), (String) enterpriseType.getSelectedItem(),
                UI.selectedItemId(enterpriseNetwork, "network"), null);
    }

    // ---------------- Users ----------------

    private JPanel usersTab() {
        userTable.getSelectionModel().addListSelectionListener(e -> {
            int row = userTable.getSelectedRow();
            if (row >= 0) {
                userUsername.setText(userTable.getValueAt(row, 1).toString());
                userPassword.setText("");   // passwords are hashed; leave empty to keep the current one
                userFullName.setText(userTable.getValueAt(row, 2).toString());
                userRole.setSelectedItem(userTable.getValueAt(row, 3));
                UI.selectLabel(userEnterprise, userTable.getValueAt(row, 4));
            }
        });
        JButton add = UI.primary("Add");
        JButton update = UI.secondary("Update");
        JButton delete = UI.danger("Delete");
        add.addActionListener(e -> UI.run(this, () -> {
            userDAO.insert(readUser(0));
            refresh();
            UI.info(this, "User added.");
        }));
        update.addActionListener(e -> UI.run(this, () -> {
            userDAO.update(readUser(UI.selectedId(userTable)));
            refresh();
            UI.info(this, "User updated.");
        }));
        delete.addActionListener(e -> UI.run(this, () -> {
            int id = UI.selectedId(userTable);
            if (id == user.getId()) {
                throw new IllegalArgumentException("You cannot delete your own account.");
            }
            if (UI.confirm(this, "Delete this user?")) {
                userDAO.delete(id);
                refresh();
                UI.info(this, "User deleted.");
            }
        }));
        return UI.crudPanel("User Accounts", userTable,
                UI.form("Username:", userUsername, "Password:", userPassword, "Full name:", userFullName,
                        "Role:", userRole, "Enterprise:", userEnterprise),
                add, update, delete);
    }

    /** Reads the user form and checks the role fits the enterprise. */
    private User readUser(int id) {
        String role = (String) userRole.getSelectedItem();
        int enterpriseId = UI.selectedItemId(userEnterprise, "enterprise");
        String type = enterpriseTypes.get(enterpriseId);

        if (role.equals(User.SYSTEM_ADMIN) && enterpriseId != 0) {
            throw new IllegalArgumentException("A System Admin must have enterprise 'None'.");
        }
        if (!role.equals(User.SYSTEM_ADMIN) && enterpriseId == 0) {
            throw new IllegalArgumentException("A " + role + " must belong to an enterprise.");
        }
        if (role.equals(User.DISTRIBUTOR_ADMIN) && !Enterprise.DISTRIBUTOR.equals(type)) {
            throw new IllegalArgumentException("A Distributor Admin must belong to a distributor.");
        }
        if ((role.equals(User.LIBRARY_ADMIN) || role.equals(User.LIBRARIAN) || role.equals(User.PATRON))
                && !Enterprise.LIBRARY.equals(type)) {
            throw new IllegalArgumentException("A " + role + " must belong to a library.");
        }
        if (id == user.getId() && !role.equals(User.SYSTEM_ADMIN)) {
            throw new IllegalArgumentException("You cannot change your own role.");
        }
        return new User(id, UI.text(userUsername, "Username"), UI.password(userPassword, id == 0),
                UI.text(userFullName, "Full name"), role, enterpriseId == 0 ? null : enterpriseId, null);
    }
}
