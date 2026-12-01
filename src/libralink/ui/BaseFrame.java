package libralink.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import libralink.model.User;

/**
 * Parent class of every role's main window.
 * It draws the header (name, role, Logout) and the tabs.
 * Each role's window (a subclass) only decides WHICH tabs to show.
 */
public abstract class BaseFrame extends JFrame {

    protected final User user;

    protected BaseFrame(User user) {
        this.user = user;
    }

    /** Each role adds its own tabs. */
    protected abstract void addTabs(JTabbedPane tabs);

    /** Each role reloads its own tables from the database. */
    protected abstract void loadData() throws Exception;

    /** Builds the window and shows it. */
    public void open() {
        setTitle("LibraLink - " + user.getRole());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UI.BLUE);
        header.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        JLabel appName = new JLabel("LibraLink");
        appName.setFont(new Font("SansSerif", Font.BOLD, 20));
        appName.setForeground(Color.WHITE);
        String place = user.getEnterpriseName() == null ? "All networks" : user.getEnterpriseName();
        JLabel who = new JLabel(user.getFullName() + "  |  " + user.getRole() + "  |  " + place + "     ");
        who.setForeground(Color.WHITE);
        JButton logout = new JButton("Logout");
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        JPanel right = new JPanel(new BorderLayout());
        right.setOpaque(false);
        right.add(who, BorderLayout.CENTER);
        right.add(logout, BorderLayout.EAST);
        header.add(appName, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        addTabs(tabs);
        tabs.addChangeListener(e -> refresh());   // reload data whenever the user switches tab

        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        setSize(1150, 680);
        setLocationRelativeTo(null);
        refresh();
        setVisible(true);
    }

    /** Reloads all tables, showing a message if the database has a problem. */
    public void refresh() {
        UI.run(this, this::loadData);
    }
}
