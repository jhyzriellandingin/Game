package view;

import controller.DataCatalog;
import controller.DeathReport;
import controller.GameSession;
import controller.WinReport;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.JFrame;
import javax.swing.JPanel;
import model.Account;
import model.Player;
import util.Dice;

/**
 * The one game window. Every screen (fight, win panel, sheet, game over) is a card
 * in this frame, so there are no pop-up windows.
 */
public class MainGameFrame extends JFrame implements GameWindow {
    private final CardLayout cards = new CardLayout();
    private final JPanel root = new JPanel(cards);
    private final GameSession session;
    private final Account account;
    private final DataCatalog catalog;
    private FightPanel fightPanel;
    private JPanel winCard;
    private JPanel sheetCard;
    private JPanel endCard;

    public MainGameFrame(Account account, DataCatalog catalog, GameSession existing) {
        this.account = account;
        this.catalog = catalog;
        this.session = existing != null ? existing : new GameSession(account, catalog, new Dice());
        setTitle("Dungeon & Dice");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setMinimumSize(new Dimension(980, 660));
        setSize(1020, 700);
        setLocationRelativeTo(null);
        root.setBackground(Theme.BG);
        setContentPane(root);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                saveAndExit();
            }
        });
        fightPanel = new FightPanel(this, session);
        root.add(fightPanel, "fight");
        if (session.isAwaitingNext()) {
            WinReport resume = new WinReport();
            Player player = session.getPlayer();

            resume.boss = player.getChamber() >= 10;
            resume.lines.add("Welcome back. This chamber is already cleared.");
            showWin(resume);
        } else {
            showFight();
        }
    }

    @Override
    public void showFight() {
        fightPanel.showFresh();
        cards.show(root, "fight");
    }

    private void replace(JPanel old, JPanel fresh, String name) {
        if (old != null) {
            root.remove(old);
        }
        root.add(fresh, name);
        cards.show(root, name);
        root.revalidate();
        root.repaint();
    }

    @Override
    public void showWin(WinReport report) {
        winCard = new WinPanel(this, session, report);
        replace(null, winCard, "win" + System.nanoTime());
    }

    // Used when coming back from the sheet to the same win panel.
    @Override
    public void showWinAgain(WinReport report) {
        showWin(report);
    }

    @Override
    public void showSheet(boolean canEquip, Runnable onBack) {
        sheetCard = new SheetPanel(session, canEquip, onBack);
        replace(null, sheetCard, "sheet" + System.nanoTime());
    }

    @Override
    public void showDeath(DeathReport report) {
        String[] lines = {
            report.characterName + " the " + report.role + " (level " + report.level + ") was slain by " + report.killer + ".",
            "Reached floor " + report.floor + ", chamber " + report.chamber + ".",
            "Your best floor: " + report.bestFloor + ".",
            "The character is gone for good. Time to start again."
        };

        endCard = new EndPanel(this, "YOU DIED", false, lines);
        replace(null, endCard, "end" + System.nanoTime());
    }

    @Override
    public void showVictory(WinReport report) {
        String[] lines = {
            "You defeated the Night Sovereign and conquered all ten floors!",
            "Dungeons cleared on this account: " + account.getClears() + ".",
            "Your hero retires as a legend. Create a new adventurer to climb again."
        };

        endCard = new EndPanel(this, "VICTORY", true, lines);
        replace(null, endCard, "end" + System.nanoTime());
    }

    @Override
    public void saveAndQuit() {
        session.save();
        dispose();
        new LoginFrame(catalog).setVisible(true);
    }

    private void saveAndExit() {
        if (account.getCharacter() != null) {
            session.save();
        }
        dispose();
        System.exit(0);
    }

    @Override
    public void openCreation() {
        dispose();
        new CharacterCreationFrame(account, catalog).setVisible(true);
    }

    @Override
    public void backToLogin() {
        dispose();
        new LoginFrame(catalog).setVisible(true);
    }
}
