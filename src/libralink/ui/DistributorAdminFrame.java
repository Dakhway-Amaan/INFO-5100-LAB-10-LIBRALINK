package libralink.ui;

import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import libralink.dao.WorkRequestDAO;
import libralink.model.User;
import libralink.model.WorkRequest;

/** Distributor Admin: manages the warehouse, ships purchase orders and replaces damaged books. */
public class DistributorAdminFrame extends BaseFrame {

    private final int distributorId;
    private final WorkRequestDAO requestDAO = new WorkRequestDAO();
    private final BookPanel inventoryPanel;

    // Purchase orders tab
    private final DefaultTableModel orderModel = UI.model("ID", "Book", "Qty", "Library", "Status", "Message");
    private final JTable orderTable = UI.table(orderModel);
    private List<WorkRequest> orders = new ArrayList<>();

    // Damaged returns tab
    private final DefaultTableModel damagedModel = UI.model("ID", "Book", "Qty", "Library", "Status", "Damage");
    private final JTable damagedTable = UI.table(damagedModel);
    private List<WorkRequest> damaged = new ArrayList<>();

    private final UI.BarChart chart = new UI.BarChart();

    public DistributorAdminFrame(User user) {
        super(user);
        distributorId = user.getEnterpriseId();
        inventoryPanel = new BookPanel("Warehouse Inventory", distributorId);
    }

    @Override
    protected void addTabs(JTabbedPane tabs) {
        tabs.addTab("Inventory", inventoryPanel);
        tabs.addTab("Purchase Orders", ordersTab());
        tabs.addTab("Damaged Returns", damagedTab());
        tabs.addTab("Reports", UI.chartPanel("Purchase orders by status", chart));
    }

    @Override
    protected void loadData() throws Exception {
        inventoryPanel.load();

        // the distributor only sees orders the library admin has already approved
        orders = new ArrayList<>();
        for (WorkRequest r : requestDAO.getIncoming(WorkRequest.PURCHASE_ORDER, distributorId)) {
            if (r.getStatus().equals("Approved") || r.getStatus().equals("Shipped")) {
                orders.add(r);
            }
        }
        orderModel.setRowCount(0);
        for (WorkRequest r : orders) {
            orderModel.addRow(new Object[]{r.getId(), r.getBookTitle(), r.getQuantity(), r.getFromName(),
                r.getStatus(), r.getMessage()});
        }

        damaged = requestDAO.getIncoming(WorkRequest.DAMAGED_RETURN, distributorId);
        damagedModel.setRowCount(0);
        for (WorkRequest r : damaged) {
            damagedModel.addRow(new Object[]{r.getId(), r.getBookTitle(), r.getQuantity(), r.getFromName(),
                r.getStatus(), r.getMessage()});
        }

        chart.setData(requestDAO.countByStatus(WorkRequest.PURCHASE_ORDER, distributorId));
    }

    private JPanel ordersTab() {
        JButton ship = new JButton("Ship Order");
        ship.addActionListener(e -> UI.run(this, () -> {
            requestDAO.shipPurchase(orders.get(UI.selectedRow(orderTable)));
            refresh();
            UI.info(this, "Order shipped. The books were added to the library's stock.");
        }));
        return UI.listPanel("Approved purchase orders from libraries", null, orderTable, ship);
    }

    private JPanel damagedTab() {
        JButton replace = new JButton("Send Replacement");
        replace.addActionListener(e -> UI.run(this, () -> {
            requestDAO.replaceDamaged(damaged.get(UI.selectedRow(damagedTable)));
            refresh();
            UI.info(this, "Replacement copies sent to the library.");
        }));
        return UI.listPanel("Damaged books reported by libraries", null, damagedTable, replace);
    }
}
