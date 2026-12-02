package libralink.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import libralink.model.User;

/**
 * Parent class of every role's main window.
 * It draws the left sidebar (user info, menu, Logout) and switches between pages.
 * Each role's window (a subclass) only decides WHICH pages it has.
 */
public abstract class BaseFrame extends JFrame {

    protected final User user;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final JPanel menu = new JPanel();
    private final Map<String, JButton> menuButtons = new LinkedHashMap<>();

    protected BaseFrame(User user) {
        this.user = user;
    }

    /** Each role adds its own pages with addPage(...). */
    protected abstract void addPages();

    /** Each role reloads its own tables from the database. */
    protected abstract void loadData() throws Exception;

    /** Adds a page and a menu button for it. */
    protected void addPage(String title, JPanel page) {
        content.add(page, title);
        JButton button = UI.navButton(title);
        button.addActionListener(e -> showPage(title));
        menu.add(button);
        menuButtons.put(title, button);
    }

    /** Shows a page, highlights its menu button and reloads the data. */
    public void showPage(String title) {
        cards.show(content, title);
        for (Map.Entry<String, JButton> entry : menuButtons.entrySet()) {
            UI.setNavSelected(entry.getValue(), entry.getKey().equals(title));
        }
        refresh();
    }

    public List<String> getPageNames() {
        return new ArrayList<>(menuButtons.keySet());
    }

    /** Builds the window and shows it. */
    public void open() {
        setTitle("LibraLink - " + user.getRole());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // --- sidebar: logo, user, menu, logout ---
        JLabel logo = new JLabel("LibraLink");
        logo.setFont(UI.FONT.deriveFont(Font.BOLD, 24f));
        logo.setForeground(Color.WHITE);
        JLabel tagline = new JLabel("Library & Book Supply Network");
        tagline.setForeground(new Color(148, 163, 184));

        JLabel name = new JLabel(user.getFullName());
        name.setFont(UI.BOLD);
        name.setForeground(Color.WHITE);
        JLabel role = new JLabel(user.getRole());
        role.setForeground(new Color(147, 197, 253));
        JLabel place = new JLabel(user.getEnterpriseName() == null ? "All networks" : user.getEnterpriseName());
        place.setForeground(new Color(148, 163, 184));

        JPanel top = new JPanel();
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        top.setOpaque(false);
        top.setBorder(BorderFactory.createEmptyBorder(24, 24, 20, 24));
        for (Component c : new Component[]{logo, tagline, spacer(24), name, role, place}) {
            top.add(c);
        }

        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setOpaque(false);
        addPages();

        JButton logout = UI.navButton("Logout");
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UI.NAVY_LIGHT));
        bottom.add(logout, BorderLayout.CENTER);

        JPanel menuArea = new JPanel(new BorderLayout());
        menuArea.setOpaque(false);
        menuArea.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UI.NAVY_LIGHT));
        menuArea.add(menu, BorderLayout.NORTH);

        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(UI.NAVY);
        sidebar.setPreferredSize(new Dimension(250, 10));
        sidebar.add(top, BorderLayout.NORTH);
        sidebar.add(menuArea, BorderLayout.CENTER);
        sidebar.add(bottom, BorderLayout.SOUTH);

        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);

        setMinimumSize(new Dimension(1100, 650));
        setSize(1300, 780);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);   // use the whole screen so no button is hidden
        showPage(getPageNames().get(0));
        setVisible(true);
    }

    private static JLabel spacer(int height) {
        JLabel spacer = new JLabel(" ");
        spacer.setPreferredSize(new Dimension(1, height));
        return spacer;
    }

    /** Reloads all tables, showing a message if the database has a problem. */
    public void refresh() {
        UI.run(this, this::loadData);
    }
}
