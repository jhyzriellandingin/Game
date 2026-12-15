package view;

import controller.GameSession;
import controller.StatCalculator;
import controller.TimeEffects;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import model.Derived;
import model.Item;
import model.Player;
import model.RoleData;
import model.Slot;
import model.Stat;

/**
 * Full character sheet: stats, gear and bag. Gear can only be changed between fights.
 */
public class SheetPanel extends JPanel {
    private final GameSession session;
    private final boolean canEquip;
    private final JPanel left = new JPanel();
    private final JPanel gearPanel = new JPanel(new GridLayout(0, 1, 0, 6));
    private final DefaultListModel<Item> listModel = new DefaultListModel<>();
    private final JList<Item> bag = new JList<>(listModel);
    private final JLabel detail = Theme.label(" ", Theme.SMALL, Theme.MUTED);
    private final ThemedButton equipButton = Theme.accentButton("Equip");
    private final JLabel consumables = Theme.label(" ", Theme.BODY, Theme.TEXT);

    public SheetPanel(GameSession session, boolean canEquip, Runnable onBack) {
        JPanel top = new JPanel(new BorderLayout());
        JPanel body = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        ThemedButton back = Theme.button("< Back");

        this.session = session;
        this.canEquip = canEquip;
        setLayout(new BorderLayout(0, 10));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));
        top.setOpaque(false);
        JPanel titleBox = new JPanel();

        titleBox.setLayout(new BoxLayout(titleBox, BoxLayout.Y_AXIS));
        titleBox.setOpaque(false);
        titleBox.add(Theme.label("Character Sheet", Theme.TITLE, Theme.GOLD));
        titleBox.add(Theme.label(canEquip ? "Select an item in your bag to equip it." : "Gear can only be changed between fights.", Theme.SMALL, Theme.MUTED));
        top.add(titleBox, BorderLayout.WEST);
        back.addActionListener(e -> onBack.run());
        top.add(back, BorderLayout.EAST);
        body.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setBackground(Theme.PANEL);
        left.setBorder(BorderFactory.createCompoundBorder(Theme.titled("Hero"), BorderFactory.createEmptyBorder(6, 12, 8, 12)));
        gearPanel.setBackground(Theme.PANEL);
        gearPanel.setBorder(BorderFactory.createCompoundBorder(Theme.titled("Equipped"), BorderFactory.createEmptyBorder(6, 10, 8, 10)));
        gc.fill = GridBagConstraints.BOTH;
        gc.weighty = 1;
        gc.insets = new Insets(0, 6, 0, 6);
        gc.gridx = 0;
        gc.weightx = 0.3;
        body.add(left, gc);
        gc.gridx = 1;
        gc.weightx = 0.35;
        body.add(gearPanel, gc);
        gc.gridx = 2;
        gc.weightx = 0.35;
        body.add(buildBag(), gc);
        add(top, BorderLayout.NORTH);
        add(body, BorderLayout.CENTER);
        rebuild();
    }

    private JPanel buildBag() {
        JPanel panel = new JPanel(new BorderLayout(0, 6));
        JScrollPane scroll = new JScrollPane(bag);
        JPanel south = new JPanel(new BorderLayout(0, 6));

        panel.setBackground(Theme.PANEL);
        panel.setBorder(BorderFactory.createCompoundBorder(Theme.titled("Bag"), BorderFactory.createEmptyBorder(6, 10, 8, 10)));
        bag.setBackground(Theme.PANEL_LIGHT);
        bag.setForeground(Theme.TEXT);
        bag.setFont(Theme.BODY);
        bag.setSelectionBackground(Theme.RED_DARK);
        bag.setSelectionForeground(Theme.GOLD);
        bag.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bag.setCellRenderer(new javax.swing.DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean selected, boolean focus) {
                Item item = (Item) value;
                boolean worn = item.id.equals(session.getPlayer().getEquipped(item.slot));
                JLabel label = (JLabel) super.getListCellRendererComponent(list, item.name + "  [" + item.tierName() + "]" + (worn ? "  (equipped)" : ""), index, selected, focus);

                label.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
                return label;
            }
        });
        Theme.styleScroll(scroll);
        bag.addListSelectionListener(e -> showDetail());
        equipButton.setEnabled(false);
        equipButton.addActionListener(e -> {
            Item item = bag.getSelectedValue();

            if (item != null && canEquip) {
                session.equip(item);
                rebuild();
            }
        });
        south.setOpaque(false);
        detail.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        detail.setPreferredSize(new Dimension(200, 64));
        south.add(detail, BorderLayout.NORTH);
        south.add(equipButton, BorderLayout.CENTER);
        south.add(consumables, BorderLayout.SOUTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(south, BorderLayout.SOUTH);
        return panel;
    }

    private void showDetail() {
        Item item = bag.getSelectedValue();
        Item worn;

        if (item == null) {
            detail.setText(" ");
            equipButton.setEnabled(false);
            return;
        }
        worn = session.getCatalog().getItem(session.getPlayer().getEquipped(item.slot));
        detail.setText("<html><b>" + item.name + "</b> (" + item.slot.label() + ")<br>" + item.summary()
            + (item.slot == Slot.WEAPON ? "<br>Type: " + item.weaponType : "") + "</html>");
        equipButton.setEnabled(canEquip && (worn == null || !worn.id.equals(item.id)));
    }

    private void rebuild() {
        Player player = session.getPlayer();
        Derived d = session.derived();
        RoleData role = session.getCatalog().getRole(player.getRole());
        PortraitPanel portrait = new PortraitPanel(150);
        int nextXp = player.getLevel() >= session.getCatalog().getConfig().levelCap ? -1
            : session.getCatalog().getConfig().xpThresholds[player.getLevel() - 1];
        int levelBonus = StatCalculator.levelPoints(session.getCatalog().getConfig(), player.getLevel());
        JLabel info;
        List<Item> gearItems = new ArrayList<>();
        Map<Item, Integer> potions = session.consumableCounts();
        StringBuilder potionText = new StringBuilder("<html>");
        Item selected = bag.getSelectedValue();

        portrait.setImage(PortraitFactory.get(role.portrait, player.getRole(), false));
        portrait.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
        info = new JLabel("<html><div style='color:#eee3cc;width:200px'><b style='font-size:15px'>" + player.getName() + "</b><br>"
            + player.getRole() + ", Level " + player.getLevel() + "<br><br>"
            + "HP " + player.getHp() + " / " + d.maxHp + "<br>XP " + player.getXp() + (nextXp > 0 ? " / " + nextXp : " (max level)") + "<br>Gold " + player.getGold()
            + "<br><br>STR " + d.stats.get(Stat.STR) + " (" + TimeEffects.sign(Derived.modifier(d.stats.get(Stat.STR))) + ")"
            + "<br>DEX " + d.stats.get(Stat.DEX) + " (" + TimeEffects.sign(Derived.modifier(d.stats.get(Stat.DEX))) + ")"
            + "<br>INT " + d.stats.get(Stat.INT) + " (" + TimeEffects.sign(Derived.modifier(d.stats.get(Stat.INT))) + ")"
            + "<br><br>Armor Class " + d.ac + "<br>Attack bonus " + TimeEffects.sign(d.attackBonus)
            + "<br>Damage d" + d.weaponDie + TimeEffects.sign(d.damageFlat)
            + "<br>Role weapon match: " + (d.weaponMatch ? "yes (+1 attack, +1 damage)" : "no")
            + "<br>Level bonus: +" + levelBonus + " " + role.mainStat.name()
            + "</div></html>");
        info.setFont(Theme.SMALL);
        info.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
        left.removeAll();
        left.add(portrait);
        left.add(javax.swing.Box.createVerticalStrut(8));
        left.add(info);
        left.revalidate();
        left.repaint();

        gearPanel.removeAll();
        for (Slot slot : new Slot[]{Slot.WEAPON, Slot.ARMOR, Slot.ACCESSORY}) {
            gearPanel.add(gearRow(slot));
        }
        gearPanel.revalidate();
        gearPanel.repaint();

        listModel.clear();
        for (String id : new java.util.LinkedHashSet<>(player.getInventory())) {
            Item item = session.getCatalog().getItem(id);

            if (item != null && !item.isConsumable()) {
                gearItems.add(item);
            }
        }
        for (Item item : gearItems) {
            listModel.addElement(item);
        }
        for (Map.Entry<Item, Integer> entry : potions.entrySet()) {
            potionText.append(entry.getKey().name).append(" x").append(entry.getValue()).append("<br>");
        }
        potionText.append(potions.isEmpty() ? "No consumables" : "").append("</html>");
        consumables.setText(potionText.toString());
        consumables.setFont(Theme.SMALL);
        if (selected != null) {
            bag.setSelectedValue(selected, true);
        }
        bag.repaint();
        showDetail();
    }

    private JPanel gearRow(Slot slot) {
        JPanel row = new JPanel(new BorderLayout(8, 0));
        Item item = session.getCatalog().getItem(session.getPlayer().getEquipped(slot));
        JLabel label = Theme.label("<html><span style='color:#e0ae45'>" + slot.label() + "</span><br><b>" + (item == null ? "Empty" : item.name)
            + "</b><br><span style='color:#a0947e'>" + (item == null ? "" : item.summary()) + "</span></html>", Theme.BODY, Theme.TEXT);
        ThemedButton remove = Theme.button("Unequip");

        row.setBackground(Theme.PANEL_LIGHT);
        row.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        remove.setEnabled(canEquip && item != null);
        remove.addActionListener(e -> {
            session.unequip(slot);
            rebuild();
        });
        JPanel buttonBox = new JPanel(new GridBagLayout());

        buttonBox.setOpaque(false);
        buttonBox.add(remove);
        row.add(label, BorderLayout.CENTER);
        row.add(buttonBox, BorderLayout.EAST);
        return row;
    }
}
