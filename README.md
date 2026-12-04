# The Terminal Awakens

[![CI](https://github.com/pitercoding/the-terminal-awakens/actions/workflows/ci.yml/badge.svg)](https://github.com/pitercoding/the-terminal-awakens/actions/workflows/ci.yml)
![Java 21](https://img.shields.io/badge/Java-21-orange)
![Maven](https://img.shields.io/badge/build-Maven-blue)
![JUnit 6](https://img.shields.io/badge/tests-JUnit%206-green)
[![License: MIT](https://img.shields.io/badge/license-MIT-lightgrey)](LICENSE)

The Terminal Awakens is a turn-based RPG that runs in the terminal, written in plain Java with no external libraries. You create a hero, explore a small map, fight monsters, buy equipment, and try to defeat the final boss, the Terminal of Vortex.

It started as a personal learning project and was later cleaned up into a small, tested codebase with a Maven build and continuous integration.

## Features

- Four vocations: Knight, Paladin, Druid and Sorcerer, each with its own stats, growth per level, special attack and signature weapon.
- Turn-based combat with basic and special attacks, mana, potions, a Mana Shield for the magic vocations, and a chance to flee.
- Seven regular monsters and a boss. Which monsters appear depends on the player's level.
- Map exploration with monsters, loot, an NPC, shops and the boss tile.
- Item shop (potions) and equipment shop (weapons and armor).
- XP, levels and stat growth.
- A colored interface with health, mana and XP bars. Colors can be turned off, and the game falls back to plain ASCII when the console cannot display block characters.
- ASCII portraits for monsters and the boss, printed slowly for atmosphere.

## Screenshots

Combat, with health, mana and XP bars and the action menu:

![Combat against a Goblin](docs/images/combat.png)

Character status and the main menu:

![Character status](docs/images/character-status.png)

Exploring the map:

![Map exploration](docs/images/exploration.png)

The equipment shop:

![Equipment shop](docs/images/shop.png)

The final boss, the Terminal of Vortex:

![Boss encounter](docs/images/boss.png)

## Requirements

- Java 21 or newer (JDK, to build)
- Maven

The project has no runtime dependencies. JUnit is used only for tests.

## Build and run

From the project root:

```bash
mvn verify
java -jar target/the-terminal-awakens.jar
```

`mvn verify` compiles the project, runs all tests and builds `target/the-terminal-awakens.jar`.

On Windows, run `chcp 65001` before starting the game so the console can display emojis:

```bat
mvn verify
chcp 65001
java -jar target/the-terminal-awakens.jar
```

If the console cannot display emojis, the game prints a short hint when it starts, and emojis show up as `?`. Git Bash (mintty) on Windows is not supported; use PowerShell or Command Prompt there.

### Colors

Colors are turned on automatically when the game runs in an interactive terminal. You can control them like this:

| Option | Effect |
| --- | --- |
| `--no-color` | Turns colors off. |
| `--color` | Turns colors on, for terminals that cannot be detected (some IDE consoles). |
| `NO_COLOR` environment variable (any non-empty value) | Turns colors off, see [no-color.org](https://no-color.org). |
| `TERM=dumb` | Turns colors off. |

`--no-color` wins over `--color`, and both win over the environment variables. Colors are always off when the output is redirected to a file or pipe.

```bash
java -jar target/the-terminal-awakens.jar --no-color
```

## How to play

At the main menu you can explore the map, check your status, or visit the shops. While exploring, move with `W`, `A`, `S` and `D`, and press `Q` to go back to the menu.

| Tile | What happens |
| --- | --- |
| Monster | A fight starts. The monster is chosen by your level. It leaves the map only if you win; if you run, it stays. When every monster has been defeated, the map is restored with new monsters and loot. |
| Loot | You find a potion. |
| NPC | You hear a hint from Old Eremo. |
| Shop | The item shop opens. |
| Empty | Nothing happens, but a monster or loot can still appear. |
| Boss | The Terminal of Vortex. You need to be at least level 4. |

In combat you choose one action per turn:

1. Basic attack.
2. Special attack (costs mana).
3. Use an item (does not cost a turn).
4. Toggle Mana Shield (Druid and Sorcerer only, does not cost a turn).
5. Run (50% chance; a failed attempt costs the turn).

### Vocations

| Vocation | HP | Mana | Attack | Special | Defense | Signature weapon |
| --- | --- | --- | --- | --- | --- | --- |
| Knight | 120 | 30 | 13 | 19 | 15 | Iron Sword |
| Paladin | 95 | 60 | 15 | 21 | 10 | Crossbow Of Heavens |
| Druid | 70 | 100 | 17 | 22 | 9 | Wrath Rod |
| Sorcerer | 60 | 110 | 18 | 25 | 8 | Volcano Wand |

These are the base values at level 1, before the starter weapon. The Knight is the toughest, the Sorcerer hits the hardest, and the Paladin sits in between.

### Sample output

Plain text of a real session (emojis and colors removed):

```text
============= CHARACTER STATUS =============
Name:        Aria
Vocation:    Knight
Level:       1
XP:          [----------] 0/100
HP:          [##########] 120/120
Mana:        [##########] 30/30
Basic ATK:   17
Special ATK: 21
Defense:     15
Weapon:      Club
Gold:        0
```

```text
--------------------------------------------
Aria  Lv.1  |  Club
HP   [##########] 120/120
MP   [##########] 30/30
XP   [----------] 0/100

Orc
HP   [##########] 90/90
--------------------------------------------
 1 - Basic Attack     2 - Special Attack
 3 - Use Item         4 - Toggle Mana Shield
 5 - Run
Your choice: 2

Aria uses Power Strike!
   Orc took 21 damage. (69/90 HP)

Orc attacks Aria for 22 damage!
   Aria took 7 damage. (113/120 HP)
```

## Project structure

```text
src/main/java/com/terminalawakens/
  Main.java              entry point: reads options, sets up colors, starts the game
  character/             Character base class, the four vocations, Spellcaster, starter kits
  creatures/             Monster base class, monsters, the boss and MonsterFactory
  engine/                GameEngine (menus, exploration) and CombatEngine (battles)
  equipment/             Weapons and armor
  items/                 Potions and ItemFactory
  shop/                  Item shop and equipment shop
  util/                  Input parsing and loot drops
  util/messages/         Intro, ending, ASCII portraits and slow printing
  util/ui/               Colors, bars and all console output
  world/                 Map, tile types and positions
src/test/java/           JUnit tests
.github/workflows/       Continuous integration
```

A few design notes:

- `Main` creates one `Scanner` and one `Random` and passes them into `GameEngine`, which hands them to `CombatEngine`. This keeps input and randomness controllable in tests.
- `CombatEngine.battle` returns a `BattleResult` (victory, defeat or escaped), and `GameEngine` decides what happens next. No class calls `System.exit`.
- All console output goes through `Ui`, so colors, spacing and fallbacks are handled in one place.
- Numeric input is read through `InputParser.parseInRange`, so invalid or oversized numbers never crash the game.

## Tests and continuous integration

```bash
mvn verify
```

The test suite covers character stats and leveling, vocation balance, the Mana Shield, combat outcomes, shops, the monster factory, input parsing, the map and the console interface. Combat tests use scripted input, a fixed `Random` and a test monster with fixed stats, so they are deterministic.

GitHub Actions runs `mvn verify` on Java 21 for every push to `main` and every pull request. Dependabot opens weekly updates for Maven and GitHub Actions dependencies.

## Known limitations

- The main game loop in `GameEngine` is not covered by automated tests; combat, shops and the other classes are.
- Balance was checked with simulations, not with long playtests.
- Loot drops use a shared `Random` that cannot be injected, so they are not deterministic in tests.
- Color output was checked in PowerShell and Command Prompt. Legacy Windows consoles without ANSI support were not tested.

## License

This project is licensed under the MIT License. See [LICENSE](LICENSE).

## Author

Piter Gomes

[Email](mailto:piterg.bio@gmail.com) | [LinkedIn](https://www.linkedin.com/in/piter-gomes-4a39281a1/) | [Portfolio](https://portfolio-pitergomes.vercel.app/) | [GitHub](https://github.com/pitercoding) |
