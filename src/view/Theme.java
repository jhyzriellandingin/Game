package view;

import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;

/**
 * Dark theme with red and gold highlights, shared by every screen.
 */
public class Theme {
    public static final Color BG = new Color(0x14, 0x10, 0x0e);
    public static final Color PANEL = new Color(0x1f, 0x19, 0x16);
    public static final Color PANEL_LIGHT = new Color(0x2d, 0x24, 0x1f);
    public static final Color RED = new Color(0xb0, 0x28, 0x32);
    public static final Color RED_DARK = new Color(0x6e, 0x16, 0x1e);
    public static final Color GOLD = new Color(0xe0, 0xae, 0x45);
    public static final Color GOLD_DARK = new Color(0x8a, 0x6a, 0x26);
    public static final Color TEXT = new Color(0xee, 0xe3, 0xcc);
    public static final Color MUTED = new Color(0xa0, 0x94, 0x7e);
    public static final Color GOOD = new Color(0x62, 0xc0, 0x72);
    public static final Color BAD = new Color(0xe0, 0x58, 0x58);

    public static final Font TITLE = new Font(Font.SERIF, Font.BOLD, 30);
    public static final Font HEADING = new Font(Font.SERIF, Font.BOLD, 19);
    public static final Font BODY = new Font(Font.SANS_SERIF, Font.PLAIN, 14);
    public static final Font BODY_BOLD = new Font(Font.SANS_SERIF, Font.BOLD, 14);
    public static final Font SMALL = new Font(Font.SANS_SERIF, Font.PLAIN, 12);
    public static final Font NARRATION = new Font(Font.SERIF, Font.PLAIN, 15);

    public static JLabel label(String text, Font font, Color color) {
        JLabel label = new JLabel(text);

        label.setFont(font);
        label.setForeground(color);
        return label;
    }

    public static ThemedButton button(String text) {
        return new ThemedButton(text, false);
    }

    public static ThemedButton accentButton(String text) {
        return new ThemedButton(text, true);
    }

    public static JTextField field(int columns) {
        JTextField field = new JTextField(columns);

        styleField(field);
        return field;
    }

    public static JPasswordField passwordField(int columns) {
        JPasswordField field = new JPasswordField(columns);

        styleField(field);
        return field;
    }

    private static void styleField(JTextField field) {
        field.setBackground(PANEL_LIGHT);
        field.setForeground(TEXT);
        field.setCaretColor(GOLD);
        field.setFont(BODY);
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(GOLD_DARK), BorderFactory.createEmptyBorder(6, 8, 6, 8)));
    }

    public static Border goldBorder() {
        return BorderFactory.createLineBorder(GOLD_DARK, 1);
    }

    public static Border titled(String title) {
        TitledBorder border = BorderFactory.createTitledBorder(goldBorder(), " " + title + " ");

        border.setTitleColor(GOLD);
        border.setTitleFont(HEADING);
        return border;
    }

    public static void styleScroll(JScrollPane scroll) {
        scroll.setBorder(goldBorder());
        scroll.getViewport().setBackground(PANEL);
        scroll.setBackground(PANEL);
    }

    public static String abilityName(String ability) {
        switch (ability) {
            case "double": return "Double Strike";
            case "regen": return "Regenerate";
            case "enrage": return "Enrage";
            case "poison": return "Poison";
            default: return ability;
        }
    }

    public static String abilityText(String ability) {
        switch (ability) {
            case "double": return "attacks twice every 3rd turn";
            case "regen": return "heals 5% of its HP each turn";
            case "enrage": return "+2 damage below half HP";
            case "poison": return "hits poison you (2 damage for 3 turns)";
            default: return "";
        }
    }
}
