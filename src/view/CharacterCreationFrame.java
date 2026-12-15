package view;

import controller.DataCatalog;
import javax.swing.JFrame;
import model.Account;

// Window around the character creation screen.
public class CharacterCreationFrame extends JFrame {

    public CharacterCreationFrame(Account account, DataCatalog catalog) {
        setTitle("Dungeon & Dice - Create Character");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(960, 640);
        setLocationRelativeTo(null);
        setContentPane(new CharacterCreationPanel(account, catalog,
            () -> {
                dispose();
                new LoginFrame(catalog).setVisible(true);
            },
            session -> {
                dispose();
                new MainGameFrame(account, catalog, session).setVisible(true);
            }));
    }
}
