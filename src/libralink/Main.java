package libralink;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import libralink.ui.LoginFrame;

/** Starts the application. */
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel("javax.swing.plaf.nimbus.NimbusLookAndFeel");
        } catch (Exception e) {
            // keep the default look if Nimbus is not available
        }
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
