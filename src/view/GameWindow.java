package view;

import controller.DeathReport;
import controller.WinReport;

// What the game screens need from the window that hosts them.
public interface GameWindow {
    void showFight();

    void showWin(WinReport report);

    void showWinAgain(WinReport report);

    void showSheet(boolean canEquip, Runnable onBack);

    void showDeath(DeathReport report);

    void showVictory(WinReport report);

    void saveAndQuit();

    void openCreation();

    void backToLogin();
}
