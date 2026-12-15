package view;

import controller.DataCatalog;
import controller.GameSession;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import model.Account;
import model.Derived;
import model.Item;
import model.RoleData;
import model.Stat;
import util.Dice;

/**
 * Pick a name and a role, then use the role's standard array or roll 4d6 (drop lowest)
 * for the three attributes.
 */
public class CharacterCreationPanel extends JPanel {
    private final Account account;
    private final DataCatalog catalog;
    private final Runnable onBack;
    private final java.util.function.Consumer<GameSession> onCreated;
    private final Dice dice = new Dice();
    private final JTextField nameField = Theme.field(16);
    private final EnumMap<Stat, Integer> stats = new EnumMap<>(Stat.class);
    private final List<JPanel> roleCards = new ArrayList<>();
    private final JLabel statLabel = new JLabel();
    private final JLabel rolledNote = Theme.label(" ", Theme.SMALL, Theme.MUTED);
    private final PortraitPanel portrait = new PortraitPanel(190);
    private final JLabel roleInfo = new JLabel();
    private final JLabel message = Theme.label(" ", Theme.SMALL, Theme.BAD);
    private String role;

    public CharacterCreationPanel(Account account, DataCatalog catalog, Runnable onBack, java.util.function.Consumer<GameSession> onCreated) {
        JPanel root = new JPanel(new BorderLayout(14, 14));

        this.account = account;
        this.catalog = catalog;
        this.onBack = onBack;
        this.onCreated = onCreated;
        this.role = catalog.getRoleNames().get(0);
        root.setBackground(Theme.BG);
        root.setBorder(BorderFactory.createEmptyBorder(18, 24, 18, 24));
        root.add(Theme.label("Create Your Adventurer", Theme.TITLE, Theme.GOLD), BorderLayout.NORTH);
        root.add(buildForm(), BorderLayout.CENTER);
        root.add(buildPreview(), BorderLayout.EAST);
        root.add(buildButtons(), BorderLayout.SOUTH);
        setLayout(new BorderLayout());
        setBackground(Theme.BG);
        add(root, BorderLayout.CENTER);
        useStandardArray();
        refresh();
    }

    private JPanel buildForm() {
        JPanel form = new JPanel();
        JPanel roles = new JPanel(new GridLayout(1, 0, 10, 0));
        JPanel statButtons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        ThemedButton standard = Theme.button("Standard array");
        ThemedButton roll = Theme.accentButton("Roll 4d6 (drop lowest)");

        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);
        form.add(Theme.label("Name", Theme.HEADING, Theme.TEXT));
        form.add(javax.swing.Box.createVerticalStrut(4));
        nameField.setMaximumSize(new java.awt.Dimension(320, 34));
        nameField.setAlignmentX(LEFT_ALIGNMENT);
        form.add(nameField);
        form.add(javax.swing.Box.createVerticalStrut(16));
        form.add(Theme.label("Role", Theme.HEADING, Theme.TEXT));
        form.add(javax.swing.Box.createVerticalStrut(6));
        roles.setOpaque(false);
        roles.setMaximumSize(new java.awt.Dimension(640, 110));
        roles.setAlignmentX(LEFT_ALIGNMENT);
        for (String name : catalog.getRoleNames()) {
            roles.add(roleCard(name));
        }
        form.add(roles);
        form.add(javax.swing.Box.createVerticalStrut(16));
        form.add(Theme.label("Attributes", Theme.HEADING, Theme.TEXT));
        form.add(javax.swing.Box.createVerticalStrut(6));
        statLabel.setAlignmentX(LEFT_ALIGNMENT);
        form.add(statLabel);
        form.add(javax.swing.Box.createVerticalStrut(8));
        statButtons.setOpaque(false);
        statButtons.setAlignmentX(LEFT_ALIGNMENT);
        statButtons.setMaximumSize(new java.awt.Dimension(640, 46));
        statButtons.add(standard);
        statButtons.add(roll);
        form.add(statButtons);
        form.add(javax.swing.Box.createVerticalStrut(6));
        rolledNote.setAlignmentX(LEFT_ALIGNMENT);
        form.add(rolledNote);
        form.add(javax.swing.Box.createVerticalGlue());
        standard.addActionListener(e -> {
            useStandardArray();
            refresh();
        });
        roll.addActionListener(e -> {
            rollStats();
            refresh();
        });
        return form;
    }

    private JPanel roleCard(String name) {
        JPanel card = new JPanel(new BorderLayout());
        RoleData data = catalog.getRole(name);
        JLabel label = new JLabel("<html><div style='width:150px'><b style='color:#e0ae45;font-size:14px'>" + name + "</b><br>"
            + "<span style='color:#a0947e'>Main stat: " + data.mainStat.name() + "<br>HP " + data.startHp + "</span></div></html>");

        card.setBackground(Theme.PANEL);
        card.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        label.setFont(Theme.SMALL);
        card.add(label, BorderLayout.CENTER);
        card.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                role = name;
                useStandardArray();
                refresh();
            }
        });
        card.putClientProperty("role", name);
        roleCards.add(card);
        return card;
    }

    private JPanel buildPreview() {
        JPanel preview = new JPanel();

        preview.setLayout(new BoxLayout(preview, BoxLayout.Y_AXIS));
        preview.setBackground(Theme.PANEL);
        preview.setBorder(BorderFactory.createCompoundBorder(Theme.goldBorder(), BorderFactory.createEmptyBorder(14, 14, 14, 14)));
        portrait.setAlignmentX(CENTER_ALIGNMENT);
        preview.add(portrait);
        preview.add(javax.swing.Box.createVerticalStrut(10));
        roleInfo.setAlignmentX(CENTER_ALIGNMENT);
        preview.add(roleInfo);
        return preview;
    }

    private JPanel buildButtons() {
        JPanel buttons = new JPanel(new BorderLayout());
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        ThemedButton create = Theme.accentButton("Begin the Climb");
        ThemedButton logout = Theme.button("Back to Login");

        buttons.setOpaque(false);
        right.setOpaque(false);
        right.add(logout);
        right.add(create);
        message.setHorizontalAlignment(SwingConstants.LEFT);
        buttons.add(message, BorderLayout.CENTER);
        buttons.add(right, BorderLayout.EAST);
        create.addActionListener(e -> create());
        logout.addActionListener(e -> onBack.run());
        return buttons;
    }

    private void useStandardArray() {
        RoleData data = catalog.getRole(role);

        stats.clear();
        stats.putAll(data.stats);
        rolledNote.setText("Standard array: 15 / 13 / 8 assigned for this role.");
    }

    // Roll three scores, keep them between 8 and 15 for balance, give the best to the main stat.
    private void rollStats() {
        RoleData data = catalog.getRole(role);
        List<Integer> rolls = new ArrayList<>();
        List<Stat> order = new ArrayList<>(List.of(Stat.values()));
        int value;

        for (int i = 0; i < 3; i++) {
            value = Math.max(8, Math.min(15, dice.rollAbility()));
            rolls.add(value);
        }
        Collections.sort(rolls, Collections.reverseOrder());
        order.sort((a, b) -> data.stats.get(b) - data.stats.get(a));
        stats.clear();
        for (int i = 0; i < 3; i++) {
            stats.put(order.get(i), rolls.get(i));
        }
        rolledNote.setText("Rolled 4d6 (drop lowest), kept between 8 and 15: " + rolls.get(0) + " / " + rolls.get(1) + " / " + rolls.get(2) + ".");
    }

    private void refresh() {
        RoleData data = catalog.getRole(role);
        Item weapon = catalog.getItem(data.starterWeapon);
        StringBuilder text = new StringBuilder("<html><div style='font-size:14px;color:#eee3cc'>");

        for (Stat stat : Stat.values()) {
            text.append("<b>").append(stat.name()).append("</b> ").append(stats.get(stat))
                .append(" (").append(Derived.modifier(stats.get(stat)) >= 0 ? "+" : "").append(Derived.modifier(stats.get(stat))).append(")")
                .append(stat == data.mainStat ? "  <span style='color:#e0ae45'>main stat</span>" : "").append("<br>");
        }
        text.append("</div></html>");
        statLabel.setText(text.toString());
        for (JPanel card : roleCards) {
            boolean selected = role.equals(card.getClientProperty("role"));

            card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(selected ? Theme.GOLD : Theme.GOLD_DARK, selected ? 3 : 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)));
            card.setBackground(selected ? Theme.PANEL_LIGHT : Theme.PANEL);
        }
        portrait.setImage(PortraitFactory.get(data.portrait, role, false));
        roleInfo.setText("<html><div style='text-align:center;width:210px;color:#eee3cc'><b style='color:#e0ae45;font-size:16px'>" + role + "</b><br>"
            + data.blurb + "<br><br><span style='color:#a0947e'>Starts with: " + (weapon == null ? "" : weapon.name)
            + ", Leather Armor, " + catalog.getConfig().startingPotions + " Healing Potions<br>Starting HP " + data.startHp
            + ", +" + data.hpPerLevel + " per level</span></div></html>");
    }

    private void create() {
        String name = nameField.getText().trim();
        GameSession session;

        if (name.length() < 2 || name.length() > 16) {
            message.setText("Pick a name with 2-16 characters.");
            return;
        }
        session = GameSession.startNew(account, catalog, dice, name, role, new EnumMap<>(stats));
        onCreated.accept(session);
    }
}
