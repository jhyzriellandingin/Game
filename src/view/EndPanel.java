package view;

import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

// Game over and victory screens.
public class EndPanel extends JPanel {

    public EndPanel(GameWindow frame, String title, boolean victory, String[] lines) {
        GridBagConstraints gc = new GridBagConstraints();
        JLabel titleLabel = Theme.label(title, new java.awt.Font(java.awt.Font.SERIF, java.awt.Font.BOLD, 46), victory ? Theme.GOLD : Theme.RED);
        StringBuilder text = new StringBuilder("<html><div style='text-align:center;width:460px'>");
        ThemedButton again = Theme.accentButton("New Character");
        ThemedButton quit = Theme.button("Back to Login");

        setLayout(new GridBagLayout());
        setBackground(Theme.BG);
        for (String line : lines) {
            text.append(line).append("<br>");
        }
        text.append("</div></html>");
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        gc.gridx = 0;
        gc.gridy = 0;
        gc.insets = new Insets(10, 10, 10, 10);
        add(titleLabel, gc);
        gc.gridy = 1;
        add(Theme.label(text.toString(), new java.awt.Font(java.awt.Font.SERIF, java.awt.Font.PLAIN, 18), Theme.TEXT), gc);
        gc.gridy = 2;
        again.addActionListener(e -> frame.openCreation());
        add(again, gc);
        gc.gridy = 3;
        quit.addActionListener(e -> frame.backToLogin());
        add(quit, gc);
    }
}
