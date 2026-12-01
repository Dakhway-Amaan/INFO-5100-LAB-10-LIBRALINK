package libralink.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Small helper methods used by all the screens. */
public class UI {

    public static final Color BLUE = new Color(30, 74, 128);

    // ---------------- error handling ----------------

    /** A button action that may fail. */
    public interface Action {
        void run() throws Exception;
    }

    /** Runs an action and shows a friendly message if anything goes wrong (the app never crashes). */
    public static void run(Component parent, Action action) {
        try {
            action.run();
        } catch (SQLIntegrityConstraintViolationException e) {
            String msg = e.getMessage().contains("Duplicate")
                    ? "This value already exists. Please use a different one."
                    : "This record is used by other records, so it cannot be deleted or changed.";
            JOptionPane.showMessageDialog(parent, msg, "Not allowed", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(parent, "Database error: " + e.getMessage()
                    + "\n\nIs MySQL running? (docker compose up -d)", "Database", JOptionPane.ERROR_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(parent, e.getMessage(), "Please check", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(parent, "Unexpected error: " + e, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Confirm", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    // ---------------- tables ----------------

    /** A table model whose cells cannot be edited by typing. */
    public static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    public static JTable table(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(24);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getTableHeader().setReorderingAllowed(false);
        return table;
    }

    /** The selected row's index, or an error message if nothing is selected. */
    public static int selectedRow(JTable table) {
        int row = table.getSelectedRow();
        if (row < 0) {
            throw new IllegalArgumentException("Please select a row in the table first.");
        }
        return row;
    }

    /** The value of the first column (the ID) of the selected row. */
    public static int selectedId(JTable table) {
        return (Integer) table.getValueAt(selectedRow(table), 0);
    }

    // ---------------- input checks ----------------

    public static String text(JTextField field, String name) {
        String value = field.getText().trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException(name + " is required.");
        }
        return value;
    }

    public static int number(JTextField field, String name) {
        try {
            int value = Integer.parseInt(text(field, name));
            if (value < 0) {
                throw new IllegalArgumentException(name + " cannot be negative.");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(name + " must be a whole number.");
        }
    }

    public static double money(JTextField field, String name) {
        try {
            double value = Double.parseDouble(text(field, name));
            if (value < 0) {
                throw new IllegalArgumentException(name + " cannot be negative.");
            }
            return value;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(name + " must be a number, e.g. 12.99");
        }
    }

    // ---------------- combo boxes ----------------

    /** An entry in a combo box: shows a label, remembers an id. */
    public static class Item {
        private final int id;
        private final String label;

        public Item(int id, String label) {
            this.id = id;
            this.label = label;
        }

        public int getId() {
            return id;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    public static int selectedItemId(JComboBox<Item> combo, String name) {
        Item item = (Item) combo.getSelectedItem();
        if (item == null) {
            throw new IllegalArgumentException("Please choose a " + name + ".");
        }
        return item.getId();
    }

    /** Selects the combo entry whose label matches. */
    public static void selectLabel(JComboBox<?> combo, Object label) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).toString().equals(String.valueOf(label))) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    // ---------------- layout ----------------

    /** A form with labels on the left and fields on the right: form("Name:", nameField, ...). */
    public static JPanel form(Object... labelsAndFields) {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < labelsAndFields.length; i += 2) {
            c.gridy = i / 2;
            c.gridx = 0;
            c.weightx = 0;
            panel.add(new JLabel((String) labelsAndFields[i]), c);
            c.gridx = 1;
            c.weightx = 1;
            panel.add((Component) labelsAndFields[i + 1], c);
        }
        return panel;
    }

    /** Standard CRUD screen: table in the middle, form and buttons on the right. */
    public static JPanel crudPanel(String title, JTable table, JPanel form, JButton... buttons) {
        JPanel buttonGrid = new JPanel(new GridLayout(0, 2, 6, 6));
        for (JButton b : buttons) {
            buttonGrid.add(b);
        }
        JPanel side = new JPanel(new BorderLayout(0, 10));
        form.setBorder(BorderFactory.createTitledBorder("Details"));
        side.add(form, BorderLayout.NORTH);
        side.add(buttonGrid, BorderLayout.CENTER);
        JPanel east = new JPanel(new BorderLayout());
        east.add(side, BorderLayout.NORTH);
        east.setPreferredSize(new java.awt.Dimension(340, 10));

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(heading(title), BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(east, BorderLayout.EAST);
        return panel;
    }

    /** Request screen: optional "new request" form on top, table in the middle, buttons below. */
    public static JPanel listPanel(String title, JComponent topForm, JTable table, JButton... buttons) {
        JPanel top = new JPanel(new BorderLayout());
        top.add(heading(title), BorderLayout.NORTH);
        if (topForm != null) {
            top.add(topForm, BorderLayout.CENTER);
        }
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (JButton b : buttons) {
            bottom.add(b);
        }
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    /** A one-line form with a border, e.g. for "New request". */
    public static JPanel rowForm(String title, Object... labelsAndFields) {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        panel.setBorder(BorderFactory.createTitledBorder(title));
        for (Object part : labelsAndFields) {
            panel.add(part instanceof String ? new JLabel((String) part) : (Component) part);
        }
        return panel;
    }

    public static JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 18));
        label.setForeground(BLUE);
        return label;
    }

    // ---------------- chart ----------------

    /** A very simple bar chart drawn with Java2D. */
    public static class BarChart extends JPanel {

        private Map<String, Integer> data = new LinkedHashMap<>();

        public BarChart() {
            setBackground(Color.WHITE);
        }

        public void setData(Map<String, Integer> data) {
            this.data = data;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int left = 50, bottom = 50, top = 30;
            int width = getWidth() - left - 20;
            int height = getHeight() - top - bottom;
            if (data.isEmpty() || width <= 0 || height <= 0) {
                g.drawString("No data yet", getWidth() / 2 - 30, getHeight() / 2);
                return;
            }
            int max = 1;
            for (int value : data.values()) {
                max = Math.max(max, value);
            }
            int slot = width / data.size();
            int barWidth = Math.min(80, slot * 6 / 10);
            int x = left;
            for (Map.Entry<String, Integer> entry : data.entrySet()) {
                int barHeight = entry.getValue() * height / max;
                int barX = x + (slot - barWidth) / 2;
                g.setColor(BLUE);
                g.fillRect(barX, top + height - barHeight, barWidth, barHeight);
                g.setColor(Color.DARK_GRAY);
                g.drawString(String.valueOf(entry.getValue()), barX + barWidth / 2 - 4, top + height - barHeight - 5);
                String label = entry.getKey().length() > 18 ? entry.getKey().substring(0, 16) + ".." : entry.getKey();
                int labelWidth = g.getFontMetrics().stringWidth(label);
                g.drawString(label, barX + barWidth / 2 - labelWidth / 2, top + height + 20);
                x += slot;
            }
            g.drawLine(left, top + height, left + width, top + height);
        }
    }

    /** A tab that shows one bar chart with a title. */
    public static JPanel chartPanel(String title, BarChart chart) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(heading(title), BorderLayout.NORTH);
        panel.add(chart, BorderLayout.CENTER);
        return panel;
    }
}
