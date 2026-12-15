package view;

import controller.AccountStore;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

public class SignUpFrame extends JFrame {
    private final LoginFrame login;
    private final JTextField userField = Theme.field(18);
    private final JPasswordField passField = Theme.passwordField(18);
    private final JPasswordField confirmField = Theme.passwordField(18);
    private final JLabel message = Theme.label(" ", Theme.SMALL, Theme.BAD);

    public SignUpFrame(LoginFrame login) {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        ThemedButton create = Theme.accentButton("Create Account");
        ThemedButton cancel = Theme.button("Cancel");
        String[] labels = {"Username (3-20 letters, digits, _ or -)", "Password", "Confirm password"};
        JTextField[] fields = {userField, passField, confirmField};

        this.login = login;
        setTitle("Dungeon & Dice - Sign Up");
        setSize(480, 500);
        setResizable(false);
        setLocationRelativeTo(login);
        panel.setBackground(Theme.BG);
        gc.gridx = 0;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.insets = new Insets(4, 30, 4, 30);
        gc.gridy = 0;
        panel.add(Theme.label("Create an Account", Theme.TITLE, Theme.GOLD), gc);
        for (int i = 0; i < 3; i++) {
            gc.gridy = 1 + i * 2;
            gc.insets = new Insets(i == 0 ? 20 : 8, 30, 2, 30);
            panel.add(Theme.label(labels[i], Theme.BODY, Theme.TEXT), gc);
            gc.gridy = 2 + i * 2;
            gc.insets = new Insets(2, 30, 4, 30);
            panel.add(fields[i], gc);
        }
        gc.gridy = 7;
        message.setHorizontalAlignment(SwingConstants.CENTER);
        panel.add(message, gc);
        gc.gridy = 8;
        gc.insets = new Insets(12, 30, 6, 30);
        panel.add(create, gc);
        gc.gridy = 9;
        gc.insets = new Insets(4, 30, 6, 30);
        panel.add(cancel, gc);
        setContentPane(panel);
        create.addActionListener(e -> doCreate());
        cancel.addActionListener(e -> dispose());
    }

    private void doCreate() {
        String username = userField.getText().trim();
        String password = new String(passField.getPassword());
        String confirm = new String(confirmField.getPassword());

        if (!AccountStore.validName(username)) {
            message.setText("Username needs 3-20 letters, digits, _ or -.");
        } else if (AccountStore.exists(username)) {
            message.setText("That username is already taken.");
        } else if (password.length() < 3) {
            message.setText("Password needs at least 3 characters.");
        } else if (!password.equals(confirm)) {
            message.setText("The passwords do not match.");
        } else {
            AccountStore.create(username, password);
            login.prefill(username);
            dispose();
        }
    }
}
