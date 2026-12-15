# Dungeon & Dice

A single-player, turn-based dungeon climb in Java Swing. Ten floors, ten chambers each. Dice decide every hit, miss and
damage roll. Dying deletes your character.

## Run it

Needs a JDK (17 or newer). From the project folder:

    ./run.sh

or in VS Code: open the project folder, then in the terminal run `./run.sh`.
Manual way:

    mkdir -p out
    javac -d out -sourcepath src $(find src -name '*.java')
    java -cp out Main

Always start from the project folder so `src/data` and `src/accounts` are found.

## How to play

- Sign up, log in, create a character (Warrior, Rogue or Mage). Use the standard array or roll 4d6 (drop lowest).
- Each fight: choose Attack (attack type, then a specific attack), Potion, or Flee. Enemy rolls are shown.
- After every win the win panel opens: rewards, Shop, Rest (heals 50%, moves time forward, 2 per floor) and Sheet.
- Gear can only be changed from the Sheet between fights. The right weapon type for your role gives +1 attack and +1 damage.
- Time moves forward one step per cleared chamber, rest or flee. Dark enemies are stronger at night and weaker by day.
- Every 10th chamber is a boss with a signature move. Bosses cannot be fled and always drop a gear upgrade.

## Project layout

    src/Main.java            entry point
    src/model/               data classes (Player, Enemy, Item, Attack, Config ...)
    src/view/                every window and panel (Swing)
    src/controller/          rules: GameSession, CombatEngine, EntityFactory, StatCalculator, DataCatalog ...
    src/util/                Json (hand written), Dice, FileHelper
    src/data/*.json          all game data: config, entities, floors, items, attacks
    src/accounts/            saved accounts, one JSON file each
    src/images/              optional portrait PNGs (see README.txt inside)
    src/tools/Playtest.java  balance checker (no window)

## Tuning

Every number lives in `src/data`. Change a value, restart, done. No recompiling needed for data changes.
`./playtest.sh 2000` plays the real engine with an automatic player and prints clear rates per role.
