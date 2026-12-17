package view;

import controller.GameSession;
import controller.ShopEntry;
import controller.WinReport;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import model.Derived;
import model.Item;
import model.Player;
import model.Slot;

/**
 * Shown after every win and replaces the whole window: rewards, shop, rest and a way
 * on to the next chamber.
 */
public class WinPanel extends JPanel {
    private final GameWindow frame;
    private final GameSession session;
    private final WinReport report;
    private final CardLayout cards = new CardLayout();
    private final JPanel center = new JPanel(cards);
    private final JLabel statusLabel = Theme.label("", Theme.BODY, Theme.TEXT);
    private final JLabel goldLabel = Theme.label("", Theme.HEADING, Theme.GOLD);
    private final JPanel shopList = new JPanel();
    private final JLabel restInfo = Theme.label("", Theme.BODY, Theme.TEXT);
    private final JLabel shopMessage = Theme.label(" ", Theme.SMALL, Theme.MUTED);
    private ThemedButton restButton;

    public WinPanel(GameWindow frame, GameSession session, WinReport report) {
        this.frame = frame;
        this.session = session;
        this.report = report;
        setLayout(new BorderLayout(0, 10));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(16, 22, 16, 22));
        add(buildTop(), BorderLayout.NORTH);
        buildCenter();
        add(center, BorderLayout.CENTER);
        add(buildBottom(), BorderLayout.SOUTH);
        refreshStatus();
        refreshShop();
        refreshRest();
    }

    private JPanel buildTop() {
        JPanel top = new JPanel(new BorderLayout(0, 10));
        JPanel tabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        Player player = session.getPlayer();
        String title = report.boss ? "Floor " + player.getFloor() + " boss defeated!" : "Chamber " + player.getChamber() + " cleared";
        JLabel titleLabel = Theme.label(title, Theme.TITLE, Theme.GOLD);
        ThemedButton rewards = Theme.accentButton("Rewards");
        ThemedButton shop = Theme.accentButton("Shop");
        ThemedButton rest = Theme.accentButton("Rest");
        ThemedButton sheet = Theme.button("Sheet");

        top.setOpaque(false);
        tabs.setOpaque(false);
        rewards.addActionListener(e -> cards.show(center, "rewards"));
        shop.addActionListener(e -> {
            refreshShop();
            cards.show(center, "shop");
        });
        rest.addActionListener(e -> {
            refreshRest();
            cards.show(center, "rest");
        });
        sheet.addActionListener(e -> frame.showSheet(true, () -> frame.showWinAgain(report)));
        tabs.add(rewards);
        tabs.add(shop);
        tabs.add(rest);
        tabs.add(sheet);
        top.add(titleLabel, BorderLayout.NORTH);
        top.add(tabs, BorderLayout.SOUTH);
        return top;
    }

    private void buildCenter() {
        JTextArea rewardText = new JTextArea();
        JScrollPane rewardScroll = new JScrollPane(rewardText);
        JPanel shopPanel = new JPanel(new BorderLayout(0, 8));
        JScrollPane shopScroll = new JScrollPane(shopList);
        JPanel restPanel = new JPanel(new GridBagLayout());
        JLabel restTitle = Theme.label("Take a rest", Theme.HEADING, Theme.GOLD);
        GridBagConstraints gc = new GridBagConstraints();
        StringBuilder text = new StringBuilder();

        for (String line : report.lines) {
            text.append(line).append("\n\n");
        }
        if (report.lines.isEmpty()) {
            text.append("The chamber is quiet. Spend your gold, rest, or move on.\n");
        }
        rewardText.setText(text.toString());
        rewardText.setEditable(false);
        rewardText.setLineWrap(true);
        rewardText.setWrapStyleWord(true);
        rewardText.setFont(Theme.NARRATION);
        rewardText.setBackground(Theme.PANEL);
        rewardText.setForeground(Theme.TEXT);
        rewardText.setMargin(new Insets(14, 16, 14, 16));
        Theme.styleScroll(rewardScroll);

        shopList.setLayout(new BoxLayout(shopList, BoxLayout.Y_AXIS));
        shopList.setBackground(Theme.PANEL);
        Theme.styleScroll(shopScroll);
        shopPanel.setOpaque(false);
        shopPanel.add(goldLabel, BorderLayout.NORTH);
        shopPanel.add(shopScroll, BorderLayout.CENTER);
        shopPanel.add(shopMessage, BorderLayout.SOUTH);

        restPanel.setBackground(Theme.PANEL);
        restPanel.setBorder(Theme.goldBorder());
        restButton = Theme.accentButton("Rest");
        restButton.addActionListener(e -> {
            session.rest();
            refreshRest();
            refreshStatus();
        });
        gc.gridx = 0;
        gc.gridy = 0;
        gc.insets = new Insets(6, 6, 6, 6);
        restPanel.add(restTitle, gc);
        gc.gridy = 1;
        restPanel.add(restInfo, gc);
        gc.gridy = 2;
        restPanel.add(restButton, gc);

        center.setOpaque(false);
        center.add(rewardScroll, "rewards");
        center.add(shopPanel, "shop");
        center.add(restPanel, "rest");
    }

    private JPanel buildBottom() {
        JPanel bottom = new JPanel(new BorderLayout());
        Player player = session.getPlayer();
        String label = player.getChamber() >= 10 ? "Descend to floor " + (player.getFloor() + 1) : "Next chamber";
        ThemedButton next = Theme.accentButton(label + "  >");

        bottom.setOpaque(false);
        next.addActionListener(e -> {
            session.advance();
            frame.showFight();
        });
        bottom.add(statusLabel, BorderLayout.WEST);
        bottom.add(next, BorderLayout.EAST);
        return bottom;
    }

    private void refreshStatus() {
        Player player = session.getPlayer();
        Derived d = session.derived();

        statusLabel.setText("HP " + player.getHp() + "/" + d.maxHp + "     Gold " + player.getGold()
            + "     Level " + player.getLevel() + "     XP " + player.getXp() + "     Time: " + session.phase().getLabel());
        goldLabel.setText("Gold: " + player.getGold());
    }

    private void refreshRest() {
        Player player = session.getPlayer();
        Derived d = session.derived();

        restInfo.setText("<html><div style='text-align:center;width:420px'>Resting heals " + session.restPreview()
            + " HP (50% of your max) but moves time forward one step.<br>HP " + player.getHp() + "/" + d.maxHp
            + "<br>Rests left on this floor: " + player.getRestsLeft() + "<br>Current time: " + session.phase().getLabel() + "</div></html>");
        restInfo.setHorizontalAlignment(SwingConstants.CENTER);
        restButton.setEnabled(player.getRestsLeft() > 0 && player.getHp() < d.maxHp);
    }

    private void refreshShop() {
        Player player = session.getPlayer();

        shopList.removeAll();
        for (ShopEntry entry : session.shopStock()) {
            shopList.add(shopRow(entry));
            shopList.add(Box.createVerticalStrut(2));
        }
        shopList.revalidate();
        shopList.repaint();
        goldLabel.setText("Gold: " + player.getGold() + "     (prices rise with the floor)");
    }

    private String roleHint(Item item) {
        model.RoleData role = session.getCatalog().getRole(session.getPlayer().getRole());

        if (item.slot != Slot.WEAPON) {
            return "";
        }
        return role.weapons.contains(item.weaponType) ? "<br>Matches your role: +1 attack, +1 damage" : "<br>Not a " + role.name + " weapon type (no role bonus)";
    }

    private JPanel shopRow(ShopEntry entry) {
        JPanel row = new JPanel(new BorderLayout(10, 0));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        Item item = entry.item;
        Item current = session.getCatalog().getItem(session.getPlayer().getEquipped(item.slot));
        String detail = item.summary() + roleHint(item);
        JLabel name = Theme.label("<html><b>" + item.name + "</b>" + (item.isConsumable() ? "" : "  [" + item.tierName() + " " + item.slot.label() + "]")
            + "<br><span style='color:#a0947e'>" + detail
            + (!item.isConsumable() && current != null ? "<br>Equipped: " + current.name : "") + "</span></html>", Theme.BODY, Theme.TEXT);
        JLabel price = Theme.label(entry.price + " gold", Theme.BODY_BOLD, Theme.GOLD);
        ThemedButton buy = Theme.button(entry.sold ? "Sold" : "Buy");
        ThemedButton buyEquip = Theme.accentButton("Buy & Equip");

        row.setBackground(Theme.PANEL);
        row.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.PANEL_LIGHT), BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        buttons.setOpaque(false);
        buy.setEnabled(!entry.sold && session.getPlayer().getGold() >= entry.price);
        buyEquip.setEnabled(buy.isEnabled());
        buy.addActionListener(e -> {
            if (session.buy(entry)) {
                shopMessage.setText("Bought " + item.name + ".");
            }
            refreshStatus();
            refreshShop();
        });
        buyEquip.addActionListener(e -> {
            if (session.buy(entry)) {
                session.equip(item);
                shopMessage.setText("Bought and equipped " + item.name + ".");
            }
            refreshStatus();
            refreshShop();
        });
        buttons.add(price);
        buttons.add(buy);
        if (!item.isConsumable() && item.slot != Slot.CONSUMABLE) {
            buttons.add(buyEquip);
        }
        row.add(name, BorderLayout.CENTER);
        row.add(buttons, BorderLayout.EAST);
        return row;
    }
}
