package libralink;

import javax.swing.SwingUtilities;
import libralink.ui.LoginFrame;
import libralink.ui.UI;

/** Starts the application. */
public class Main {

    public static void main(String[] args) {
        UI.applyTheme();
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
