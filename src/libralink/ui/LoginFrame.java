package libralink.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import libralink.dao.UserDAO;
import libralink.model.User;

/** The login window. Opens the right main window for the user's role. */
public class LoginFrame extends JFrame {

    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);

    public LoginFrame() {
        setTitle("LibraLink - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        add(brandPanel(), BorderLayout.WEST);
        add(formPanel(), BorderLayout.CENTER);
        setSize(860, 520);
        setResizable(false);
        setLocationRelativeTo(null);
    }

    /** Left side: name of the app and what it does. */
    private JPanel brandPanel() {
        JLabel logo = new JLabel("LibraLink");
        logo.setFont(UI.FONT.deriveFont(Font.BOLD, 38f));
        logo.setForeground(Color.WHITE);
        JLabel tagline = new JLabel("Library & Book Supply Network");
        tagline.setFont(UI.FONT.deriveFont(16f));
        tagline.setForeground(new Color(147, 197, 253));

        JPanel text = column(logo, tagline, Box.createVerticalStrut(30),
                feature("Find books across every library"),
                feature("Order new stock from distributors"),
                feature("Track every request from start to finish"));
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(UI.NAVY);
        panel.setPreferredSize(new Dimension(390, 10));
        panel.add(text);
        return panel;
    }

    private static JLabel feature(String text) {
        JLabel label = new JLabel("•   " + text);
        label.setForeground(new Color(203, 213, 225));
        label.setBorder(BorderFactory.createEmptyBorder(6, 0, 6, 0));
        return label;
    }

    /** Right side: the sign-in form. */
    private JPanel formPanel() {
        JLabel title = new JLabel("Welcome back");
        title.setFont(UI.FONT.deriveFont(Font.BOLD, 26f));
        title.setForeground(UI.TEXT);
        JLabel subtitle = UI.small("Sign in to continue");

        JButton loginButton = UI.primary("Sign in");
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        loginButton.addActionListener(e -> login());
        passwordField.addActionListener(e -> login());       // Enter also signs in
        usernameField.addActionListener(e -> passwordField.requestFocusInWindow());
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        JLabel hint = new JLabel("<html><b>Demo accounts</b><br>admin / admin<br>"
                + "libadmin, distadmin, librarian,<br>unilibrarian, patron &nbsp;/&nbsp; 1234</html>");
        hint.setForeground(UI.MUTED);
        JPanel hintBox = new JPanel(new BorderLayout());
        hintBox.setBackground(UI.BACKGROUND);
        hintBox.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        hintBox.add(hint);
        hintBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));

        JPanel form = column(title, subtitle, Box.createVerticalStrut(24),
                UI.small("Username"), Box.createVerticalStrut(4), usernameField, Box.createVerticalStrut(14),
                UI.small("Password"), Box.createVerticalStrut(4), passwordField, Box.createVerticalStrut(22),
                loginButton, Box.createVerticalStrut(22), hintBox);
        form.setPreferredSize(new Dimension(320, 400));

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.add(form);
        return panel;
    }

    /** Stacks components on top of each other, left-aligned. */
    private static JPanel column(Component... parts) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        for (Component part : parts) {
            if (part instanceof JComponent) {
                ((JComponent) part).setAlignmentX(Component.LEFT_ALIGNMENT);
            }
            panel.add(part);
        }
        return panel;
    }

    private void login() {
        UI.run(this, () -> {
            User user = new UserDAO().login(usernameField.getText().trim(), new String(passwordField.getPassword()));
            if (user == null) {
                throw new IllegalArgumentException("Wrong username or password.");
            }
            BaseFrame mainWindow = createFrame(user);
            mainWindow.open();
            dispose();
        });
    }

    /** Polymorphism: every role has its own subclass of BaseFrame. */
    public static BaseFrame createFrame(User user) {
        if (!user.getRole().equals(User.SYSTEM_ADMIN) && user.getEnterpriseId() == null) {
            throw new IllegalStateException("This account is not linked to a library or distributor.");
        }
        switch (user.getRole()) {
            case User.SYSTEM_ADMIN:
                return new SystemAdminFrame(user);
            case User.LIBRARY_ADMIN:
                return new LibraryAdminFrame(user);
            case User.DISTRIBUTOR_ADMIN:
                return new DistributorAdminFrame(user);
            case User.LIBRARIAN:
                return new LibrarianFrame(user);
            case User.PATRON:
                return new PatronFrame(user);
            default:
                throw new IllegalStateException("Unknown role: " + user.getRole());
        }
    }
}
