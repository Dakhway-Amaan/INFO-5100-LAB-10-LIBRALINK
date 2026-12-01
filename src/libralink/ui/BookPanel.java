package libralink.ui;

import java.awt.BorderLayout;
import java.sql.SQLException;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import libralink.dao.BookDAO;
import libralink.model.Book;

/** CRUD screen for the books of one enterprise. Used by the Library Admin and the Distributor Admin. */
public class BookPanel extends JPanel {

    private final int enterpriseId;
    private final BookDAO bookDAO = new BookDAO();

    private final DefaultTableModel model = UI.model("ID", "ISBN", "Title", "Author", "Price ($)", "Quantity");
    private final JTable table = UI.table(model);
    private final JTextField isbnField = new JTextField();
    private final JTextField titleField = new JTextField();
    private final JTextField authorField = new JTextField();
    private final JTextField priceField = new JTextField();
    private final JTextField quantityField = new JTextField();

    public BookPanel(String title, int enterpriseId) {
        this.enterpriseId = enterpriseId;

        // clicking a row copies it into the form
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                isbnField.setText(table.getValueAt(row, 1).toString());
                titleField.setText(table.getValueAt(row, 2).toString());
                authorField.setText(table.getValueAt(row, 3).toString());
                priceField.setText(table.getValueAt(row, 4).toString());
                quantityField.setText(table.getValueAt(row, 5).toString());
            }
        });

        JButton add = new JButton("Add");
        JButton update = new JButton("Update");
        JButton delete = new JButton("Delete");
        JButton clear = new JButton("Clear");

        add.addActionListener(e -> UI.run(this, () -> {
            bookDAO.insert(readForm(0));
            load();
            UI.info(this, "Book added.");
        }));
        update.addActionListener(e -> UI.run(this, () -> {
            bookDAO.update(readForm(UI.selectedId(table)));
            load();
            UI.info(this, "Book updated.");
        }));
        delete.addActionListener(e -> UI.run(this, () -> {
            int id = UI.selectedId(table);
            if (UI.confirm(this, "Delete this book?")) {
                bookDAO.delete(id);
                load();
                UI.info(this, "Book deleted.");
            }
        }));
        clear.addActionListener(e -> clearForm());

        setLayout(new BorderLayout());
        add(UI.crudPanel(title, table, UI.form("ISBN:", isbnField, "Title:", titleField, "Author:", authorField,
                "Price ($):", priceField, "Quantity:", quantityField), add, update, delete, clear));
    }

    /** Checks the form and turns it into a Book. */
    private Book readForm(int id) {
        return new Book(id, UI.text(isbnField, "ISBN"), UI.text(titleField, "Title"),
                UI.text(authorField, "Author"), UI.money(priceField, "Price"),
                UI.number(quantityField, "Quantity"), enterpriseId);
    }

    private void clearForm() {
        table.clearSelection();
        isbnField.setText("");
        titleField.setText("");
        authorField.setText("");
        priceField.setText("");
        quantityField.setText("");
    }

    /** Reloads the table from the database. */
    public void load() throws SQLException {
        model.setRowCount(0);
        for (Book b : bookDAO.getByEnterprise(enterpriseId)) {
            model.addRow(new Object[]{b.getId(), b.getIsbn(), b.getTitle(), b.getAuthor(),
                String.format("%.2f", b.getPrice()), b.getQuantity()});
        }
        clearForm();
    }
}
