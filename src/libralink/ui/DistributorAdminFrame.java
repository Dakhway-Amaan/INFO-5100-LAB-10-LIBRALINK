package libralink.ui;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import libralink.db.BookDB;
import libralink.db.WorkRequestDB;
import libralink.model.Book;
import libralink.model.User;
import libralink.model.WorkRequest;

/** Distributor Admin: manages the warehouse, ships or rejects orders, replaces damaged books, takes back stock. */
public class DistributorAdminFrame extends BaseFrame {

    private final int distributorId;
    private final WorkRequestDB requestDB = new WorkRequestDB();
    private final BookDB bookDB = new BookDB();
    private final BookPanel inventoryPanel;

    // Purchase orders page
    private final DefaultTableModel orderModel = UI.model("ID", "Book", "Qty", "Library", "Status", "Message");
    private final JTable orderTable = UI.table(orderModel);
    private List<WorkRequest> orders = new ArrayList<>();

    // Damaged returns page
    private final DefaultTableModel damagedModel = UI.model("ID", "Book", "Qty", "Library", "Status", "Damage");
    private final JTable damagedTable = UI.table(damagedModel);
    private List<WorkRequest> damaged = new ArrayList<>();

    // Stock returns page
    private final DefaultTableModel returnModel = UI.model("ID", "Book", "Qty", "Library", "Status", "Reason");
    private final JTable returnTable = UI.table(returnModel);
    private List<WorkRequest> returns = new ArrayList<>();

    private final UI.BarChart chart = new UI.BarChart();

    // Home page cards
    private final UI.StatCard returnsToReview = new UI.StatCard("Stock returns to review", UI.BLUE);
    private final UI.StatCard copyCount = new UI.StatCard("Copies in the warehouse", UI.GREEN);
    private final UI.StatCard ordersToShip = new UI.StatCard("Orders to ship", UI.AMBER);
    private final UI.StatCard damagedToReplace = new UI.StatCard("Damaged books to replace", UI.RED);

    public DistributorAdminFrame(User user) {
        super(user);
        distributorId = user.getEnterpriseId();
        inventoryPanel = new BookPanel("Warehouse Inventory", distributorId);
    }

    @Override
    protected void addPages() {
        addPage("Home", UI.dashboard("Welcome, " + user.getFullName(),
                "<b>Ship</b> or <b>reject</b> the purchase orders libraries send you, send <b>replacements</b> "
                + "for damaged books, take back <b>unsold stock</b> and keep your <b>warehouse inventory</b> up to date.",
                returnsToReview, copyCount, ordersToShip, damagedToReplace));
        addPage("Inventory", inventoryPanel);
        addPage("Purchase Orders", ordersTab());
        addPage("Damaged Returns", damagedTab());
        addPage("Stock Returns", returnsTab());
        addPage("Reports", UI.chartPanel("Purchase orders by status", chart));
    }

    @Override
    protected void loadData() throws Exception {
        inventoryPanel.load();

        // the distributor only sees orders the library admin has already approved
        orders = new ArrayList<>();
        int toShip = 0;
        for (WorkRequest r : requestDB.getIncoming(WorkRequest.PURCHASE_ORDER, distributorId)) {
            String status = r.getStatus();
            if (status.equals("Approved") || status.equals("Shipped") || status.equals("Rejected by Distributor")) {
                orders.add(r);
            }
            if (status.equals("Approved")) {
                toShip++;
            }
        }
        orderModel.setRowCount(0);
        for (WorkRequest r : orders) {
            orderModel.addRow(new Object[]{r.getId(), r.getBookTitle(), r.getQuantity(), r.getFromName(),
                r.getStatus(), r.getMessage()});
        }

        damaged = requestDB.getIncoming(WorkRequest.DAMAGED_RETURN, distributorId);
        int toReplace = 0;
        damagedModel.setRowCount(0);
        for (WorkRequest r : damaged) {
            damagedModel.addRow(new Object[]{r.getId(), r.getBookTitle(), r.getQuantity(), r.getFromName(),
                r.getStatus(), r.getMessage()});
            if (r.getStatus().equals("Reported")) {
                toReplace++;
            }
        }

        returns = requestDB.getIncoming(WorkRequest.STOCK_RETURN, distributorId);
        int toReview = 0;
        returnModel.setRowCount(0);
        for (WorkRequest r : returns) {
            returnModel.addRow(new Object[]{r.getId(), r.getBookTitle(), r.getQuantity(), r.getFromName(),
                r.getStatus(), r.getMessage()});
            if (r.getStatus().equals("Requested")) {
                toReview++;
            }
        }

        chart.setData(requestDB.countByStatus(WorkRequest.PURCHASE_ORDER, distributorId));

        // Home page numbers
        List<Book> stock = bookDB.getByEnterprise(distributorId);
        int copies = 0;
        for (Book b : stock) {
            copies += b.getQuantity();
        }
        returnsToReview.setValue(toReview);
        copyCount.setValue(copies);
        ordersToShip.setValue(toShip);
        damagedToReplace.setValue(toReplace);
    }

    private JPanel ordersTab() {
        JButton ship = UI.primary("Ship Order");
        ship.addActionListener(e -> UI.run(this, () -> {
            requestDB.shipPurchase(orders.get(UI.selectedRow(orderTable)));
            refresh();
            UI.info(this, "Order shipped. The books were added to the library's stock.");
        }));
        JButton reject = UI.danger("Reject");
        reject.addActionListener(e -> UI.run(this, () -> {
            WorkRequest order = orders.get(UI.selectedRow(orderTable));
            String reason = JOptionPane.showInputDialog(this,
                    "Why are you rejecting this order? (the library will see this)", "Not enough stock");
            if (reason == null) {
                return;   // the user pressed Cancel
            }
            requestDB.rejectPurchaseByDistributor(order, reason.trim());
            refresh();
            UI.info(this, "Order rejected. The library can see your reason.");
        }));
        return UI.listPanel("Approved purchase orders from libraries", null, orderTable, ship, reject);
    }

    private JPanel damagedTab() {
        JButton replace = UI.primary("Send Replacement");
        replace.addActionListener(e -> UI.run(this, () -> {
            requestDB.replaceDamaged(damaged.get(UI.selectedRow(damagedTable)));
            refresh();
            UI.info(this, "Replacement copies sent to the library.");
        }));
        return UI.listPanel("Damaged books reported by libraries", null, damagedTable, replace);
    }

    private JPanel returnsTab() {
        JButton accept = UI.primary("Accept Return");
        accept.addActionListener(e -> UI.run(this, () -> {
            requestDB.acceptStockReturn(returns.get(UI.selectedRow(returnTable)));
            refresh();
            UI.info(this, "Return accepted. The copies moved from the library back into your warehouse.");
        }));
        JButton reject = UI.danger("Reject");
        reject.addActionListener(e -> UI.run(this, () -> {
            requestDB.reject(returns.get(UI.selectedRow(returnTable)), "Requested");
            refresh();
            UI.info(this, "Stock return rejected. The copies stay at the library.");
        }));
        return UI.listPanel("Unsold stock that libraries want to send back", null, returnTable, accept, reject);
    }
}
