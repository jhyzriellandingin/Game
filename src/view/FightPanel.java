package view;

import controller.CombatEngine;
import controller.CombatEngine.Beat;
import controller.DeathReport;
import controller.GameSession;
import controller.TimeEffects;
import controller.WinReport;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import model.Attack;
import model.Derived;
import model.Enemy;
import model.Item;
import model.Phase;
import model.Player;

/**
 * The fight screen: hero on the left, enemy on the right, and in the centre the
 * choice buttons that swap into sub-menus, then the dice roll and result text.
 */
public class FightPanel extends JPanel {
    private static final String MENU = "menu";
    private static final String TYPE = "type";
    private static final String PICK = "pick";
    private static final String POTION = "potion";
    private static final String PLAYING = "playing";
    private static final String CONTINUE = "continue";

    private final GameWindow frame;
    private final GameSession session;

    private final JLabel headerLabel = Theme.label("", Theme.HEADING, Theme.GOLD);

    private final PortraitPanel heroPortrait = new PortraitPanel(210);
    private final JLabel heroName = Theme.label("", Theme.HEADING, Theme.TEXT);
    private final JLabel heroRole = Theme.label("", Theme.BODY, Theme.MUTED);
    private final HpBar heroBar = new HpBar();
    private final JLabel heroNumbers = new JLabel();
    private final JLabel heroStatus = Theme.label(" ", Theme.SMALL, Theme.GOLD);

    private final PortraitPanel enemyPortrait = new PortraitPanel(210);
    private final JLabel enemyName = Theme.label("", Theme.HEADING, Theme.TEXT);
    private final JLabel enemyType = Theme.label("", Theme.BODY, Theme.MUTED);
    private final HpBar enemyBar = new HpBar();
    private final JLabel enemyNumbers = new JLabel();
    private final JLabel enemyTime = Theme.label(" ", Theme.SMALL, Theme.GOLD);

    private final JLabel turnLabel = Theme.label("Your turn", Theme.HEADING, Theme.GOLD);
    private final DiceView diceView = new DiceView();
    private final JTextArea narration = new JTextArea();
    private final CardLayout actionCards = new CardLayout();
    private final JPanel actionPanel = new JPanel(actionCards);
    private final JPanel typePanel = new JPanel();
    private final JPanel pickPanel = new JPanel();
    private final JPanel potionPanel = new JPanel();
    private final ThemedButton attackButton = Theme.accentButton("Attack");
    private final ThemedButton potionButton = Theme.button("Potion");
    private final ThemedButton fleeButton = Theme.button("Flee");
    private final ThemedButton continueButton = Theme.accentButton("Continue");

    private List<Beat> queue;
    private int queueIndex;
    private boolean skipping;
    private Timer typeTimer;
    private Timer pauseTimer;
    private Runnable afterBeats;
    private Runnable onContinue;

    public FightPanel(GameWindow frame, GameSession session) {
        this.frame = frame;
        this.session = session;
        setLayout(new BorderLayout());
        setBackground(Theme.BG);
        add(buildHeader(), BorderLayout.NORTH);
        add(buildBody(), BorderLayout.CENTER);
        buildActionPanel();
        refresh();
        showCard(MENU);
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(new BorderLayout());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        ThemedButton sheet = Theme.button("Sheet");
        ThemedButton quit = Theme.button("Save & Quit");

        header.setBackground(Theme.PANEL);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 2, 0, Theme.RED_DARK), BorderFactory.createEmptyBorder(10, 18, 10, 14)));
        headerLabel.setFont(Theme.HEADING);
        buttons.setOpaque(false);
        sheet.addActionListener(e -> frame.showSheet(false, () -> frame.showFight()));
        quit.addActionListener(e -> frame.saveAndQuit());
        buttons.add(sheet);
        buttons.add(quit);
        header.add(headerLabel, BorderLayout.WEST);
        header.add(buttons, BorderLayout.EAST);
        return header;
    }

    private JPanel card(JPanel content) {
        JPanel box = new JPanel();

        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBackground(Theme.PANEL);
        box.setBorder(BorderFactory.createCompoundBorder(Theme.goldBorder(), BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        box.add(content);
        return box;
    }

    private void center(Component c) {
        if (c instanceof javax.swing.JComponent) {
            ((javax.swing.JComponent) c).setAlignmentX(Component.CENTER_ALIGNMENT);
        }
    }

    private JPanel sideColumn(PortraitPanel portrait, JLabel name, JLabel role, HpBar bar, JLabel numbers, JLabel status) {
        JPanel col = new JPanel();

        col.setLayout(new BoxLayout(col, BoxLayout.Y_AXIS));
        col.setBackground(Theme.PANEL);
        col.setBorder(BorderFactory.createCompoundBorder(Theme.goldBorder(), BorderFactory.createEmptyBorder(12, 12, 12, 12)));
        for (Component c : new Component[]{portrait, name, role, bar, numbers, status}) {
            center(c);
        }
        numbers.setFont(Theme.SMALL);
        numbers.setForeground(Theme.TEXT);
        numbers.setHorizontalAlignment(SwingConstants.CENTER);
        status.setHorizontalAlignment(SwingConstants.CENTER);
        col.add(portrait);
        col.add(Box.createVerticalStrut(8));
        col.add(name);
        col.add(role);
        col.add(Box.createVerticalStrut(8));
        col.add(bar);
        col.add(Box.createVerticalStrut(8));
        col.add(numbers);
        col.add(Box.createVerticalStrut(6));
        col.add(status);
        col.add(Box.createVerticalGlue());
        return col;
    }

    private JPanel buildBody() {
        JPanel body = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        JPanel hero = sideColumn(heroPortrait, heroName, heroRole, heroBar, heroNumbers, heroStatus);
        JPanel enemy = sideColumn(enemyPortrait, enemyName, enemyType, enemyBar, enemyNumbers, enemyTime);
        JPanel middle = buildCenter();

        hero.setPreferredSize(new Dimension(270, 100));
        enemy.setPreferredSize(new Dimension(270, 100));
        middle.setPreferredSize(new Dimension(420, 100));
        body.setBackground(Theme.BG);
        body.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        gc.fill = GridBagConstraints.BOTH;
        gc.weighty = 1;
        gc.insets = new Insets(0, 6, 0, 6);
        gc.gridx = 0;
        gc.weightx = 0.28;
        body.add(hero, gc);
        gc.gridx = 1;
        gc.weightx = 0.44;
        body.add(middle, gc);
        gc.gridx = 2;
        gc.weightx = 0.28;
        body.add(enemy, gc);
        return body;
    }

    private JPanel buildCenter() {
        JPanel middle = new JPanel(new BorderLayout(0, 8));
        JPanel top = new JPanel(new BorderLayout());
        JScrollPane scroll = new JScrollPane(narration);

        middle.setBackground(Theme.BG);
        top.setBackground(Theme.BG);
        turnLabel.setHorizontalAlignment(SwingConstants.CENTER);
        top.add(turnLabel, BorderLayout.NORTH);
        top.add(diceView, BorderLayout.CENTER);
        narration.setEditable(false);
        narration.setLineWrap(true);
        narration.setWrapStyleWord(true);
        narration.setFont(Theme.NARRATION);
        narration.setBackground(Theme.PANEL);
        narration.setForeground(Theme.TEXT);
        narration.setMargin(new Insets(10, 12, 10, 12));
        Theme.styleScroll(scroll);
        actionPanel.setBackground(Theme.BG);
        actionPanel.setPreferredSize(new Dimension(300, 236));
        middle.add(top, BorderLayout.NORTH);
        middle.add(scroll, BorderLayout.CENTER);
        middle.add(actionPanel, BorderLayout.SOUTH);
        return middle;
    }

    private JPanel buttonColumn() {
        JPanel panel = new JPanel(new GridLayout(0, 1, 0, 8));

        panel.setBackground(Theme.BG);
        return panel;
    }

    private void buildActionPanel() {
        JPanel menu = buttonColumn();
        JPanel playing = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 60));
        JPanel continuePanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 60));
        ThemedButton skip = Theme.button("Skip >>");

        menu.add(attackButton);
        menu.add(potionButton);
        menu.add(fleeButton);
        attackButton.addActionListener(e -> showTypeMenu());
        potionButton.addActionListener(e -> showPotionMenu());
        fleeButton.addActionListener(e -> startTurn(session::flee));
        playing.setBackground(Theme.BG);
        playing.add(skip);
        skip.addActionListener(e -> skipAnimation());
        continuePanel.setBackground(Theme.BG);
        continuePanel.add(continueButton);
        continueButton.addActionListener(e -> {
            if (onContinue != null) {
                onContinue.run();
            }
        });
        typePanel.setLayout(new GridLayout(0, 1, 0, 6));
        typePanel.setBackground(Theme.BG);
        pickPanel.setLayout(new GridLayout(0, 1, 0, 6));
        pickPanel.setBackground(Theme.BG);
        potionPanel.setLayout(new GridLayout(0, 1, 0, 6));
        potionPanel.setBackground(Theme.BG);
        actionPanel.add(menu, MENU);
        actionPanel.add(typePanel, TYPE);
        actionPanel.add(pickPanel, PICK);
        actionPanel.add(potionPanel, POTION);
        actionPanel.add(playing, PLAYING);
        actionPanel.add(continuePanel, CONTINUE);
    }

    private void showCard(String name) {
        actionCards.show(actionPanel, name);
    }

    private ThemedButton backButton(String target) {
        ThemedButton back = Theme.button("Back");

        back.addActionListener(e -> showCard(target));
        return back;
    }

    private void showTypeMenu() {
        typePanel.removeAll();
        for (String type : session.getCatalog().getConfig().attackTypeNames()) {
            ThemedButton button = Theme.button(type + "  -  " + session.getCatalog().getConfig().typeText(type));

            button.addActionListener(e -> showAttackPick(type));
            typePanel.add(button);
        }
        typePanel.add(backButton(MENU));
        typePanel.revalidate();
        showCard(TYPE);
    }

    private void showAttackPick(String type) {
        pickPanel.removeAll();
        for (Attack attack : session.attacksFor(type)) {
            ThemedButton button = Theme.accentButton(attack.name);

            button.setToolTipText(attack.text);
            button.addActionListener(e -> startTurn(() -> session.attack(attack)));
            pickPanel.add(button);
            pickPanel.add(Theme.label("<html><div style='width:330px;text-align:center'>" + attack.text + "</div>", Theme.SMALL, Theme.MUTED));
        }
        pickPanel.add(backButton(TYPE));
        pickPanel.revalidate();
        showCard(PICK);
    }

    private void showPotionMenu() {
        Map<Item, Integer> counts = session.getCatalogCounts();
        Player player = session.getPlayer();

        potionPanel.removeAll();
        for (Map.Entry<Item, Integer> entry : counts.entrySet()) {
            Item item = entry.getKey();
            ThemedButton button = Theme.accentButton(item.name + " x" + entry.getValue());

            button.setToolTipText(item.desc);
            button.setEnabled(!(item.effect.equals("attack") && player.isElixirActive()));
            button.addActionListener(e -> startTurn(() -> session.useConsumable(item)));
            potionPanel.add(button);
        }
        if (counts.isEmpty()) {
            potionPanel.add(Theme.label("You have no potions left.", Theme.BODY, Theme.MUTED));
        }
        potionPanel.add(backButton(MENU));
        potionPanel.revalidate();
        showCard(POTION);
    }

    public void refresh() {
        Player player = session.getPlayer();
        Derived d = session.derived();
        Enemy enemy = session.currentEnemy();
        Phase phase = session.phase();
        StringBuilder status = new StringBuilder();
        int potions = player.count("healing_potion");
        String abilities = "";

        headerLabel.setText(String.format("Floor %d   |   Chamber %d of 10   |   %s", player.getFloor(), player.getChamber(), phase.getLabel()));
        heroPortrait.setImage(PortraitFactory.get(session.getCatalog().getRole(player.getRole()).portrait, player.getRole(), false));
        heroName.setText(player.getName());
        heroRole.setText(player.getRole() + ", Level " + player.getLevel());
        heroBar.setValues(player.getHp(), d.maxHp);
        heroNumbers.setText("<html><div style='text-align:center'>AC " + d.ac + "   ATK " + TimeEffects.sign(d.attackBonus)
            + "   DMG d" + d.weaponDie + TimeEffects.sign(d.damageFlat) + "<br>STR " + d.stats.get(model.Stat.STR)
            + "  DEX " + d.stats.get(model.Stat.DEX) + "  INT " + d.stats.get(model.Stat.INT)
            + "<br>XP " + player.getXp() + "   Gold " + player.getGold() + "   Potions " + potions
            + "<br><br>Weapon: " + (d.weapon == null ? "none" : d.weapon.name + (d.weaponMatch ? " (role match)" : ""))
            + "<br>Armor: " + (d.armor == null ? "none" : d.armor.name)
            + (d.accessory == null ? "" : "<br>Accessory: " + d.accessory.name) + "</div></html>");
        if (player.getPoisonTurns() > 0) {
            status.append("Poisoned (").append(player.getPoisonTurns()).append(")  ");
        }
        if (player.isElixirActive()) {
            status.append("Dawn Elixir +1 ATK");
        }
        heroStatus.setText(status.length() == 0 ? " " : status.toString());
        enemyPortrait.setImage(PortraitFactory.get(enemy.getPortrait(), enemy.getType(), enemy.isBoss()));
        enemyName.setText(enemy.getName());
        enemyType.setText(enemy.getType() + (enemy.isBoss() ? "  -  BOSS" : ""));
        enemyBar.setValues(enemy.getHp(), enemy.getMaxHp());
        for (String ability : enemy.getAbilities()) {
            abilities += (abilities.isEmpty() ? "" : ", ") + Theme.abilityName(ability);
        }
        enemyNumbers.setText("<html><div style='text-align:center'>AC " + enemy.getAc() + "   ATK " + TimeEffects.sign(enemy.getAttackBonus())
            + "   DMG d" + enemy.getDie() + (abilities.isEmpty() ? "" : "<br>Ability: " + abilities
            + "<br><span style='color:#a0947e'>" + wrap(abilityHelp(enemy), 32) + "</span>")
            + "<br><br><i style='color:#a0947e'>" + wrap(enemy.getBlurb(), 32) + "</i></div></html>");
        String timeText = TimeEffects.describe(enemy.getType(), enemy.isBoss(), phase);
        enemyTime.setText(timeText.isEmpty() ? "No time-of-day effect right now" : timeText);
        enemyTime.setForeground(timeText.isEmpty() ? Theme.MUTED : (timeText.contains("+") ? Theme.BAD : Theme.GOOD));
        fleeButton.setEnabled(!enemy.isBoss());
        fleeButton.setToolTipText(enemy.isBoss() ? "There is no escape from a boss" : "Try to run (DEX check)");
        potionButton.setText("Potion (" + session.getPlayer().getInventory().stream()
            .filter(id -> session.getCatalog().getItem(id) != null && session.getCatalog().getItem(id).isConsumable()).count() + ")");
    }

    // Breaks text into short lines with <br> so it never gets cut off in a label.
    private static String wrap(String text, int width) {
        StringBuilder out = new StringBuilder();
        int lineLength = 0;

        for (String word : text.split(" ")) {
            if (lineLength + word.length() > width && lineLength > 0) {
                out.append("<br>");
                lineLength = 0;
            }
            out.append(lineLength == 0 ? "" : " ").append(word);
            lineLength += word.length() + 1;
        }
        return out.toString();
    }

    private String abilityHelp(Enemy enemy) {
        StringBuilder help = new StringBuilder();

        for (String ability : enemy.getAbilities()) {
            help.append(help.length() == 0 ? "" : "; ").append(Theme.abilityText(ability));
        }
        return help.toString();
    }

    // Runs one player action and plays back everything that happened.
    private void startTurn(java.util.function.Supplier<CombatEngine.TurnResult> action) {
        CombatEngine.TurnResult result;

        narration.setText("");
        turnLabel.setText("Rolling...");
        result = action.get();
        play(result);
    }

    private void play(CombatEngine.TurnResult result) {
        queue = result.beats;
        queueIndex = 0;
        skipping = false;
        showCard(PLAYING);
        afterBeats = () -> finishTurn(result.outcome);
        nextBeat();
    }

    private void nextBeat() {
        Beat beat;

        if (queueIndex >= queue.size()) {
            afterBeats.run();
            return;
        }
        beat = queue.get(queueIndex++);
        if (beat.die > 0 && !skipping) {
            diceView.roll(beat.die, () -> typeBeat(beat));
        } else {
            if (beat.die > 0) {
                diceView.setValue(beat.die);
            }
            typeBeat(beat);
        }
    }

    private void typeBeat(Beat beat) {
        int[] position = {0};
        String text = beat.text + "\n";

        heroBar.setValues(beat.playerHp, session.derived().maxHp);
        enemyBar.setValues(beat.enemyHp, session.currentEnemyMaxHp());
        typeTimer = new Timer(14, null);
        typeTimer.addActionListener(e -> {
            if (skipping) {
                narration.append(text.substring(position[0]));
                position[0] = text.length();
            } else {
                narration.append(String.valueOf(text.charAt(position[0]++)));
            }
            narration.setCaretPosition(narration.getDocument().getLength());
            if (position[0] >= text.length()) {
                typeTimer.stop();
                pause();
            }
        });
        typeTimer.start();
    }

    private void pause() {
        if (skipping) {
            SwingUtilities.invokeLater(this::nextBeat);
            return;
        }
        pauseTimer = new Timer(450, e -> {
            pauseTimer.stop();
            nextBeat();
        });
        pauseTimer.setRepeats(false);
        pauseTimer.start();
    }

    private void skipAnimation() {
        skipping = true;
        if (pauseTimer != null && pauseTimer.isRunning()) {
            pauseTimer.stop();
            nextBeat();
        }
    }

    private void finishTurn(CombatEngine.Outcome outcome) {
        Enemy enemy = session.currentEnemy();

        if (outcome == CombatEngine.Outcome.ONGOING) {
            refresh();
            turnLabel.setText("Your turn");
            showCard(MENU);
        } else if (outcome == CombatEngine.Outcome.WON) {
            turnLabel.setText("Victory!");
            continueButton.setText("Claim your reward");
            onContinue = () -> {
                WinReport report = session.resolveWin();

                if (report.victory) {
                    frame.showVictory(report);
                } else {
                    frame.showWin(report);
                }
            };
            showCard(CONTINUE);
        } else if (outcome == CombatEngine.Outcome.DEAD) {
            turnLabel.setText("You have fallen");
            continueButton.setText("Continue");
            onContinue = () -> {
                DeathReport report = session.die(enemy.getName());

                frame.showDeath(report);
            };
            showCard(CONTINUE);
        } else {
            turnLabel.setText("Escaped!");
            continueButton.setText("Press on");
            onContinue = () -> {
                session.afterFlee();
                narration.setText("");
                refresh();
                turnLabel.setText("Your turn");
                showCard(MENU);
            };
            showCard(CONTINUE);
        }
    }

    public void showFresh() {
        narration.setText("");
        refresh();
        turnLabel.setText("Your turn");
        showCard(MENU);
    }
}
