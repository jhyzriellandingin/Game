package controller;

import java.util.ArrayList;
import java.util.List;
import model.Item;

// What the player earned for clearing a chamber.
public class WinReport {
    public final List<String> lines = new ArrayList<>();
    public int xp;
    public int gold;
    public int levelsGained;
    public int healed;
    public boolean boss;
    public boolean victory;
    public Item drop;
    public String enemyName = "";
}
