package libralink.ui;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.BorderUIResource;
import javax.swing.plaf.FontUIResource;
import javax.swing.plaf.metal.MetalLookAndFeel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

/** Colours, fonts and small helper methods shared by all the screens. */
public class UI {

    // ---------------- colours ----------------
    public static final Color NAVY = new Color(23, 43, 77);          // sidebar, login panel
    public static final Color NAVY_LIGHT = new Color(44, 70, 115);   // selected menu item
    public static final Color BLUE = new Color(37, 99, 235);         // main buttons
    public static final Color RED = new Color(220, 38, 38);          // delete / reject
    public static final Color GREEN = new Color(22, 163, 74);
    public static final Color AMBER = new Color(217, 119, 6);
    public static final Color BACKGROUND = new Color(244, 246, 250); // page background
    public static final Color BORDER = new Color(222, 226, 232);
    public static final Color TEXT = new Color(30, 41, 59);
    public static final Color MUTED = new Color(100, 116, 139);
    public static final Color STRIPE = new Color(248, 250, 252);

    public static final Font FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font BOLD = FONT.deriveFont(Font.BOLD);

    /** Sets the look of the whole application. Call once at start-up. */
    public static void applyTheme() {
        try {
            UIManager.put("swing.boldMetal", Boolean.FALSE);
            UIManager.setLookAndFeel(new MetalLookAndFeel());
        } catch (Exception e) {
            // keep the default look
        }
        Object[] keys = UIManager.getLookAndFeelDefaults().keySet().toArray();   // copy first, then change
        for (Object key : keys) {
            if (UIManager.get(key) instanceof FontUIResource) {
                UIManager.put(key, new FontUIResource(FONT));
            }
        }
        Border field = new BorderUIResource(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        UIManager.put("TextField.border", field);
        UIManager.put("PasswordField.border", field);
        UIManager.put("Panel.background", BACKGROUND);
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("OptionPane.messageArea.background", Color.WHITE);
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.selectionBackground", new Color(219, 234, 254));
        UIManager.put("ComboBox.selectionForeground", TEXT);
        UIManager.put("Table.selectionBackground", new Color(219, 234, 254));
        UIManager.put("Table.selectionForeground", TEXT);
        UIManager.put("ScrollPane.border", new BorderUIResource(BorderFactory.createEmptyBorder()));
        UIManager.put("Viewport.background", Color.WHITE);
    }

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
            String state = e.getSQLState() == null ? "" : e.getSQLState();
            if (state.startsWith("08")) {                       // 08xxx = connection problems
                JOptionPane.showMessageDialog(parent, "Cannot connect to the database.\n\n"
                        + "Is MySQL running? (docker compose up -d)", "Database", JOptionPane.ERROR_MESSAGE);
            } else if (state.equals("22001")) {                 // 22001 = text too long for the column
                JOptionPane.showMessageDialog(parent, "One of the values is too long. Please make it shorter.",
                        "Please check", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(parent, "Database error: " + e.getMessage(),
                        "Database", JOptionPane.ERROR_MESSAGE);
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            JOptionPane.showMessageDialog(parent, e.getMessage(), "Please check", JOptionPane.WARNING_MESSAGE);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(parent, "Unexpected error: " + e, "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Done", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Please confirm", JOptionPane.YES_NO_OPTION)
                == JOptionPane.YES_OPTION;
    }

    // ---------------- buttons ----------------

    /** Main action (blue). */
    public static JButton primary(String text) {
        return button(text, BLUE, Color.WHITE, null);
    }

    /** Dangerous action like Delete or Reject (red). */
    public static JButton danger(String text) {
        return button(text, RED, Color.WHITE, null);
    }

    /** Less important action (white with a border). */
    public static JButton secondary(String text) {
        return button(text, Color.WHITE, TEXT, BORDER);
    }

    private static JButton button(String text, Color background, Color foreground, Color line) {
        JButton b = new JButton(text);
        b.setFont(BOLD);
        b.setBackground(background);
        b.setForeground(foreground);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        Border padding = BorderFactory.createEmptyBorder(8, 16, 8, 16);
        b.setBorder(line == null ? padding : BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(line), BorderFactory.createEmptyBorder(7, 15, 7, 15)));
        Color hover = line == null ? background.darker() : new Color(241, 245, 249);
        b.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                b.setBackground(hover);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                b.setBackground(background);
            }
        });
        return b;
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

    /** A styled table: striped rows, coloured "Status" column, message when empty. */
    public static JTable table(DefaultTableModel model) {
        JTable table = new JTable(model) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getRowCount() == 0) {
                    g.setColor(MUTED);
                    g.setFont(FONT);
                    String msg = "Nothing here yet";
                    g.drawString(msg, (getWidth() - g.getFontMetrics().stringWidth(msg)) / 2, 60);
                }
            }
        };
        table.setRowHeight(32);
        table.setFillsViewportHeight(true);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(237, 240, 244));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setDefaultRenderer(Object.class, new CellRenderer());
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setDefaultRenderer(new HeaderRenderer());
        table.getTableHeader().setPreferredSize(new Dimension(10, 36));
        return table;
    }

    /** Draws normal cells, with the Status column in colour. */
    private static class CellRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, false, row, column);
            setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
            setFont(FONT);
            setForeground(TEXT);
            if (!selected) {
                setBackground(row % 2 == 0 ? Color.WHITE : STRIPE);
            }
            if ("Status".equals(table.getColumnName(column)) && value != null) {
                setForeground(statusColor(value.toString()));
                setFont(BOLD);
            }
            return this;
        }
    }

    /** Draws the column titles. */
    private static class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focus, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            setFont(BOLD);
            setForeground(MUTED);
            setBackground(new Color(241, 245, 249));
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER), BorderFactory.createEmptyBorder(0, 12, 0, 12)));
            return this;
        }
    }

    /** Amber = waiting, blue = in progress, green = done, red = rejected / overdue. */
    public static Color statusColor(String status) {
        switch (status) {
            case "Pending":
            case "Pending Approval":
            case "Requested":
            case "Reported":
                return new Color(180, 83, 9);
            case "Approved":
            case "On loan":
                return new Color(29, 78, 216);
            case "Issued":
            case "Accepted":
            case "Shipped":
            case "Replaced":
            case "Returned":
                return new Color(21, 128, 61);
            case "Rejected":
            case "Rejected by Distributor":
            case "OVERDUE":
                return new Color(185, 28, 28);
            default:
                return TEXT;
        }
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

    /** A masked password box. When editing a user, leaving it empty keeps the old password. */
    public static javax.swing.JPasswordField passwordField() {
        javax.swing.JPasswordField field = new javax.swing.JPasswordField();
        field.setToolTipText("When editing a user, leave this empty to keep the current password");
        return field;
    }

    /** Reads a password box: required for new users, optional (null = keep) when editing. */
    public static String password(JTextField field, boolean required) {
        String value = field.getText().trim();
        if (value.isEmpty()) {
            if (required) {
                throw new IllegalArgumentException("Password is required.");
            }
            return null;
        }
        if (value.length() < 4) {
            throw new IllegalArgumentException("Password must be at least 4 characters.");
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

    /** A white box with a thin border. */
    public static JPanel card(JComponent content) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createLineBorder(BORDER));
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    public static JLabel heading(String text) {
        JLabel label = new JLabel(text);
        label.setFont(FONT.deriveFont(Font.BOLD, 22f));
        label.setForeground(TEXT);
        return label;
    }

    public static JLabel small(String text) {
        JLabel label = new JLabel(text);
        label.setForeground(MUTED);
        return label;
    }

    /** A form with labels on the left and fields on the right: form("Name:", nameField, ...). */
    public static JPanel form(Object... labelsAndFields) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 0, 5, 8);
        c.fill = GridBagConstraints.HORIZONTAL;
        for (int i = 0; i < labelsAndFields.length; i += 2) {
            c.gridy = i / 2;
            c.gridx = 0;
            c.weightx = 0;
            JLabel label = new JLabel((String) labelsAndFields[i]);
            label.setForeground(MUTED);
            panel.add(label, c);
            c.gridx = 1;
            c.weightx = 1;
            panel.add((Component) labelsAndFields[i + 1], c);
        }
        return panel;
    }

    /** Standard CRUD page: table on the left, a "Details" card with the form and buttons on the right. */
    public static JPanel crudPanel(String title, JTable table, JPanel form, JButton... buttons) {
        JPanel buttonGrid = new JPanel(new GridLayout(0, 2, 8, 8));
        buttonGrid.setOpaque(false);
        for (JButton b : buttons) {
            buttonGrid.add(b);
        }
        JLabel details = new JLabel("Details");
        details.setFont(BOLD.deriveFont(16f));
        JPanel inside = new JPanel(new BorderLayout(0, 12));
        inside.setOpaque(false);
        inside.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        inside.add(details, BorderLayout.NORTH);
        inside.add(form, BorderLayout.CENTER);
        inside.add(buttonGrid, BorderLayout.SOUTH);
        JPanel side = new JPanel(new BorderLayout());
        side.setOpaque(false);
        side.add(card(inside), BorderLayout.NORTH);
        side.setPreferredSize(new Dimension(360, 10));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(heading(title), BorderLayout.NORTH);
        header.add(small("Click a row to edit it, or fill in the form and press Add."), BorderLayout.SOUTH);

        JPanel page = page();
        page.add(header, BorderLayout.NORTH);
        page.add(card(new JScrollPane(table)), BorderLayout.CENTER);
        page.add(side, BorderLayout.EAST);
        return page;
    }

    /** Request page: title and action buttons at the top, optional "new" form, then the table. */
    public static JPanel listPanel(String title, JComponent topForm, JTable table, JButton... buttons) {
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actions.setOpaque(false);
        for (JButton b : buttons) {
            actions.add(b);
        }
        JPanel titleBlock = new JPanel(new BorderLayout());
        titleBlock.setOpaque(false);
        titleBlock.add(heading(title), BorderLayout.NORTH);
        if (buttons.length > 0) {
            titleBlock.add(small("Select a row, then choose an action on the right."), BorderLayout.SOUTH);
        }
        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.add(titleBlock, BorderLayout.WEST);
        titleRow.add(actions, BorderLayout.EAST);

        JPanel top = new JPanel(new BorderLayout(0, 12));
        top.setOpaque(false);
        top.add(titleRow, BorderLayout.NORTH);
        if (topForm != null) {
            top.add(topForm, BorderLayout.CENTER);
        }

        JPanel page = page();
        page.add(top, BorderLayout.NORTH);
        page.add(card(new JScrollPane(table)), BorderLayout.CENTER);
        return page;
    }

    /** A one-line form in a white card, e.g. for "New request". */
    public static JPanel rowForm(String title, Object... labelsAndFields) {
        JPanel fields = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        fields.setOpaque(false);
        for (Object part : labelsAndFields) {
            if (part instanceof String) {
                JLabel label = new JLabel((String) part);
                label.setForeground(MUTED);
                fields.add(label);
            } else {
                fields.add((Component) part);
            }
        }
        JLabel name = new JLabel(title);
        name.setFont(BOLD);
        JPanel inside = new JPanel(new BorderLayout(0, 8));
        inside.setOpaque(false);
        inside.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        inside.add(name, BorderLayout.NORTH);
        inside.add(fields, BorderLayout.CENTER);
        return card(inside);
    }

    private static JPanel page() {
        JPanel page = new JPanel(new BorderLayout(16, 16));
        page.setBackground(BACKGROUND);
        page.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        return page;
    }

    public static String dollars(double amount) {
        return String.format("$%.2f", amount);
    }

    // ---------------- dashboard ----------------

    /** A card on the Home page showing one number, e.g. "Holds waiting: 3". */
    public static class StatCard extends JPanel {

        private final JLabel value = new JLabel("0");

        public StatCard(String title, Color accent) {
            super(new BorderLayout(0, 6));
            setBackground(Color.WHITE);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDER),
                            BorderFactory.createMatteBorder(4, 0, 0, 0, accent)),
                    BorderFactory.createEmptyBorder(16, 18, 18, 18)));
            value.setFont(FONT.deriveFont(Font.BOLD, 34f));
            value.setForeground(TEXT);
            add(small(title), BorderLayout.NORTH);
            add(value, BorderLayout.CENTER);
        }

        public void setValue(Object number) {
            value.setText(String.valueOf(number));
        }
    }

    /** The Home page: a greeting, a row of number cards and a short tip. */
    public static JPanel dashboard(String title, String tip, StatCard... cards) {
        JPanel row = new JPanel(new GridLayout(1, cards.length, 16, 16));
        row.setOpaque(false);
        for (StatCard c : cards) {
            row.add(c);
        }
        JLabel tipLabel = new JLabel("<html>" + tip + "</html>");
        tipLabel.setForeground(TEXT);
        JPanel tipCard = card(tipLabel);
        tipLabel.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JPanel body = new JPanel(new BorderLayout(0, 16));
        body.setOpaque(false);
        body.add(row, BorderLayout.NORTH);
        body.add(tipCard, BorderLayout.CENTER);
        JPanel bodyTop = new JPanel(new BorderLayout());
        bodyTop.setOpaque(false);
        bodyTop.add(body, BorderLayout.NORTH);

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(heading(title), BorderLayout.NORTH);
        header.add(small("Here is what needs your attention today."), BorderLayout.SOUTH);

        JPanel page = page();
        page.add(header, BorderLayout.NORTH);
        page.add(bodyTop, BorderLayout.CENTER);
        return page;
    }

    // ---------------- chart ----------------

    /** A simple bar chart drawn with Java2D. */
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
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics;
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setFont(FONT);
            FontMetrics fm = g.getFontMetrics();
            int left = 60, right = 30, top = 40, bottom = 60;
            int width = getWidth() - left - right;
            int height = getHeight() - top - bottom;
            if (data.isEmpty() || width <= 0 || height <= 0) {
                g.setColor(MUTED);
                g.drawString("No data yet", (getWidth() - fm.stringWidth("No data yet")) / 2, getHeight() / 2);
                return;
            }
            int max = 1;
            for (int value : data.values()) {
                max = Math.max(max, value);
            }
            int scale = ((max + 3) / 4) * 4;   // round up so the 4 grid lines are whole numbers

            // grid lines with numbers
            for (int i = 0; i <= 4; i++) {
                int y = top + height - i * height / 4;
                g.setColor(new Color(237, 240, 244));
                g.drawLine(left, y, left + width, y);
                g.setColor(MUTED);
                String label = String.valueOf(scale * i / 4);
                g.drawString(label, left - 12 - fm.stringWidth(label), y + 5);
            }

            // bars
            int slot = width / data.size();
            int barWidth = Math.min(90, slot * 55 / 100);
            int x = left;
            for (Map.Entry<String, Integer> entry : data.entrySet()) {
                int barHeight = entry.getValue() * height / scale;
                int barX = x + (slot - barWidth) / 2;
                g.setColor(BLUE);
                g.fillRoundRect(barX, top + height - barHeight, barWidth, barHeight, 10, 10);
                g.setColor(TEXT);
                g.setFont(BOLD);
                String value = String.valueOf(entry.getValue());
                g.drawString(value, barX + (barWidth - g.getFontMetrics().stringWidth(value)) / 2,
                        top + height - barHeight - 8);
                g.setFont(FONT);
                g.setColor(MUTED);
                String label = entry.getKey().length() > 22 ? entry.getKey().substring(0, 20) + ".." : entry.getKey();
                g.drawString(label, barX + (barWidth - fm.stringWidth(label)) / 2, top + height + 24);
                x += slot;
            }
            g.setColor(BORDER);
            g.setStroke(new BasicStroke(1.5f));
            g.drawLine(left, top + height, left + width, top + height);
        }
    }

    /** A page that shows one bar chart. */
    public static JPanel chartPanel(String title, BarChart chart) {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.add(heading(title), BorderLayout.NORTH);
        header.add(small("Updated every time you open this page."), BorderLayout.SOUTH);
        JPanel page = page();
        page.add(header, BorderLayout.NORTH);
        page.add(card(chart), BorderLayout.CENTER);
        return page;
    }

    // ---------------- sidebar ----------------

    /** A menu button for the left sidebar. */
    public static JButton navButton(String text) {
        JButton b = new JButton(text);
        b.setFont(FONT.deriveFont(15f));
        b.setForeground(new Color(203, 213, 225));
        b.setBackground(NAVY);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(12, 24, 12, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        return b;
    }

    /** Highlights the selected sidebar button. */
    public static void setNavSelected(JButton b, boolean selected) {
        b.setBackground(selected ? NAVY_LIGHT : NAVY);
        b.setForeground(selected ? Color.WHITE : new Color(203, 213, 225));
        b.setFont(selected ? BOLD.deriveFont(15f) : FONT.deriveFont(15f));
        b.setBorder(selected
                ? BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 4, 0, 0, BLUE),
                        BorderFactory.createEmptyBorder(12, 20, 12, 16))
                : BorderFactory.createEmptyBorder(12, 24, 12, 16));
    }
}
