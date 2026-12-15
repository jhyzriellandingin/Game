import controller.DataCatalog;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import view.LoginFrame;

/**
 * Entry point. Run from the project folder so the src/data and src/accounts folders are found.
 */
public class Main {

    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        SwingUtilities.invokeLater(() -> {
            DataCatalog catalog;

            try {
                catalog = DataCatalog.load();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Could not load the game data from src/data:\n" + e.getMessage()
                    + "\nStart the game from the project folder.", "Dungeon & Dice", JOptionPane.ERROR_MESSAGE);
                return;
            }
            new LoginFrame(catalog).setVisible(true);
        });
    }
}
