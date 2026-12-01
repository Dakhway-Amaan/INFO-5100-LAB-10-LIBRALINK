package libralink.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import libralink.dao.UserDAO;
import libralink.model.User;

/** The login window. Opens the right main window for the user's role. */
public class LoginFrame extends JFrame {

    private final JTextField usernameField = new JTextField(15);
    private final JPasswordField passwordField = new JPasswordField(15);

    public LoginFrame() {
        setTitle("LibraLink - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel title = new JLabel("LibraLink", SwingConstants.CENTER);
        title.setFont(new Font("SansSerif", Font.BOLD, 30));
        title.setForeground(UI.BLUE);
        JLabel subtitle = new JLabel("Library & Book Supply Network", SwingConstants.CENTER);
        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(title);
        top.add(subtitle);

        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> login());
        passwordField.addActionListener(e -> login());   // pressing Enter also logs in

        JLabel hint = new JLabel("<html>Demo users: admin / admin<br>libadmin, distadmin, librarian, "
                + "unilibrarian, patron / 1234</html>");
        hint.setForeground(Color.GRAY);
        JPanel bottom = new JPanel(new BorderLayout(5, 8));
        bottom.add(loginButton, BorderLayout.NORTH);
        bottom.add(hint, BorderLayout.CENTER);

        JPanel content = new JPanel(new BorderLayout(10, 15));
        content.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        content.add(top, BorderLayout.NORTH);
        content.add(UI.form("Username:", usernameField, "Password:", passwordField), BorderLayout.CENTER);
        content.add(bottom, BorderLayout.SOUTH);
        add(content);

        pack();
        setResizable(false);
        setLocationRelativeTo(null);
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
