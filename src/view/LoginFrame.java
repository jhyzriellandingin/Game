package view;

import controller.AccountStore;
import controller.DataCatalog;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import model.Account;

public class LoginFrame extends JFrame {
    private final DataCatalog catalog;
    private final JTextField userField = Theme.field(18);
    private final JPasswordField passField = Theme.passwordField(18);
    private final JLabel message = Theme.label(" ", Theme.SMALL, Theme.BAD);

    public LoginFrame(DataCatalog catalog) {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        JLabel title = Theme.label("DUNGEON & DICE", new java.awt.Font(java.awt.Font.SERIF, java.awt.Font.BOLD, 40), Theme.GOLD);
        JLabel subtitle = Theme.label("Ten floors. One life. Let the dice decide.", new java.awt.Font(java.awt.Font.SERIF, java.awt.Font.ITALIC, 16), Theme.MUTED);
        ThemedButton login = Theme.accentButton("Login");
        ThemedButton signUp = Theme.button("Sign Up");

        this.catalog = catalog;
        setTitle("Dungeon & Dice - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(520, 560);
        setResizable(false);
        setLocationRelativeTo(null);
        panel.setBackground(Theme.BG);
        gc.gridx = 0;
        gc.gridwidth = 2;
        gc.insets = new Insets(8, 30, 8, 30);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.gridy = 0;
        title.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(title, gc);
        gc.gridy = 1;
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(subtitle, gc);
        gc.gridy = 2;
        gc.insets = new Insets(30, 30, 2, 30);
        panel.add(Theme.label("Username", Theme.BODY, Theme.TEXT), gc);
        gc.gridy = 3;
        gc.insets = new Insets(2, 30, 8, 30);
        panel.add(userField, gc);
        gc.gridy = 4;
        gc.insets = new Insets(8, 30, 2, 30);
        panel.add(Theme.label("Password", Theme.BODY, Theme.TEXT), gc);
        gc.gridy = 5;
        gc.insets = new Insets(2, 30, 8, 30);
        panel.add(passField, gc);
        gc.gridy = 6;
        message.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(message, gc);
        gc.gridy = 7;
        gc.insets = new Insets(14, 30, 6, 30);
        panel.add(login, gc);
        gc.gridy = 8;
        gc.insets = new Insets(6, 30, 6, 30);
        panel.add(signUp, gc);
        setContentPane(panel);
        login.addActionListener(e -> doLogin());
        passField.addActionListener(e -> doLogin());
        signUp.addActionListener(e -> new SignUpFrame(this).setVisible(true));
    }

    public void prefill(String username) {
        userField.setText(username);
        passField.setText("");
        message.setForeground(Theme.GOOD);
        message.setText("Account created. Please log in.");
    }

    private void doLogin() {
        String username = userField.getText().trim();
        String password = new String(passField.getPassword());
        Account account = AccountStore.authenticate(username, password);

        if (account == null) {
            message.setForeground(Theme.BAD);
            message.setText("Wrong username or password.");
            return;
        }
        dispose();
        if (account.getCharacter() != null) {
            new MainGameFrame(account, catalog, null).setVisible(true);
        } else {
            new CharacterCreationFrame(account, catalog).setVisible(true);
        }
    }

    public DataCatalog getCatalog() {
        return catalog;
    }
}
