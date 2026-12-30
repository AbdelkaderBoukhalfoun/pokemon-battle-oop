# Pokemon Battle Arena (L2 OOP Console Edition)

![Gameplay Demo](assets/gameplay_demo.gif)

A turn-by-turn **console Pokemon Battle game** implemented in **pure Java** for a 2nd-year Computer Science (L2) Object-Oriented Programming individual graded project. Designed strictly within **Java Basics** and **Chapter 2 OOP** (Classes, Objects, Encapsulation, Constructors & Overloading, Composition, `static` Members, and Object Reference Passing) — with **zero inheritance, zero polymorphism, zero Java Collections, and zero external libraries**.

---

## Key Features

- **Retro Arcade Terminal UI:** ANSI color-coded combat output, fixed-width Unicode double-line box borders (`╔═╗║╠╣╚╝`), dynamic HP/Energy progress bars (`Green > 50%`, `Yellow 25–50%`, `Red < 25%`), and compact ASCII art emblems for `Fire`, `Water`, and `Grass`.
- **Ready-Made Roster & Custom Builder:** Choose from **6 balanced Pokemon** (2 Fire, 2 Water, 2 Grass) displayed side-by-side in a stats table, or pick option `7` to build a custom fighter using either balanced type defaults (2-arg overloaded constructor) or fully validated manual stats (6-arg constructor).
- **Strategic Combat Engine:**
  - `Normal Attack (+5 ENG)`: deals defense-mitigated damage and restores energy (clamped at `maxEnergy`).
  - `Special Attack (-20 ENG)`: unleashes a signature move (`FLAME NOVA`, `HYDRO CANNON`, or `SOLAR STORM`) at `1.6x` attack power.
  - `Use Potion (+35 HP)`: restores HP (clamped at `maxHp`) using trainer stock (`2` starting potions per trainer).
  - **15% Critical Hit Chance** (`1.5x` multiplier) on every attack using `Math.random()`.
- **Non-Wasted Turn Validation:** Re-prompts cleanly on invalid inputs, insufficient energy (`< 20 ENG`), full HP potion attempts, or depleted potion stock (`0` left).
- **Immediate KO & Turn-Limit Resolution:** Checks `isKO()` immediately after Player 1's action so a knocked-out Pokemon never counter-attacks. If `maxTurns` is reached, the higher remaining HP wins (or a Draw is declared on a tie).
- **Static Match Telemetry:** Tracks match-wide totals using `static` class counters (`Pokemon.getTotalAttacksLaunched()`, `Pokemon.getTotalCriticalHits()`, `Player.getTotalPotionsUsed()`).
- **Robust CLI Handling:** Parses `maxTurns` from `args[0]` via `Integer.parseInt()` and prints a clear usage guide on missing, non-numeric, or non-positive values.

---

## Type Effectiveness Chart

Matchups are evaluated inside `Pokemon.getTypeMultiplier(Pokemon target)` using `.equalsIgnoreCase()`:

| Attacker \ Defender | Fire | Water | Grass |
| :--- | :---: | :---: | :---: |
| **Fire** | `1.0x` (Neutral) | `0.5x` (Not Very Effective) | `1.5x` (**Super Effective!**) |
| **Water** | `1.5x` (**Super Effective!**) | `1.0x` (Neutral) | `0.5x` (Not Very Effective) |
| **Grass** | `0.5x` (Not Very Effective) | `1.5x` (**Super Effective!**) | `1.0x` (Neutral) |

### Ready-Made Roster

| # | Name | Type | HP | ATK | DEF | ENG |
| :---: | :--- | :---: | :---: | :---: | :---: | :---: |
| 1 | Charizard | Fire | 115 | 36 | 10 | 60 |
| 2 | Arcanine | Fire | 125 | 33 | 12 | 60 |
| 3 | Blastoise | Water | 135 | 29 | 16 | 60 |
| 4 | Gyarados | Water | 120 | 35 | 11 | 60 |
| 5 | Venusaur | Grass | 130 | 31 | 14 | 60 |
| 6 | Sceptile | Grass | 110 | 37 | 9 | 60 |

---

## Architecture & UML Class Diagram

The project intentionally keeps the architecture focused and clean across **3 source files** in `src/` (default package):

- **`Pokemon.java`** — Combatant class encapsulating stats, overloaded constructors (`this(...)` chaining), combat calculations, type multipliers, clamping helpers, and `static` attack/critical-hit counters.
- **`Player.java`** — Trainer class demonstrating **Composition** (`Player` *has-a* `Pokemon`), potion inventory management, and a `static` potion-usage counter.
- **`Main.java`** — Console entry point handling `args[0]` parsing, `Scanner` validation, parallel-array roster selection, the turn-by-turn game loop, retro arcade HUD rendering, and end-of-match telemetry.

![UML Class Diagram](assets/uml_diagram.png)

> **Static UI Preview:** See also [`assets/battle_hud.png`](assets/battle_hud.png) for a high-resolution snapshot of the mid-battle HUD, Super Effective Critical Hit, and Potion heal log.

---

## Compile & Run Commands

Ensure a JDK (Java 8+) is installed and available on your `PATH`. Run from the project root directory:

```bash
# Compile all 3 source files into bin/
javac -d bin src/*.java

# Launch a 5-turn match
java -cp bin Main 5
```

### CLI Validation Examples

```bash
java -cp bin Main        # Prints error + usage (missing argument)
java -cp bin Main abc    # Prints error + usage (non-numeric argument)
java -cp bin Main 0      # Prints error + usage (must be > 0)
```

---

## Project Structure

```text
pokemon-battle-oop/
├── src/
│   ├── Pokemon.java
│   ├── Player.java
│   └── Main.java
├── bin/
│   ├── Pokemon.class
│   ├── Player.class
│   └── Main.class
├── assets/
│   ├── uml_diagram.png
│   ├── gameplay_demo.gif
│   └── battle_hud.png
├── presentation/
│   └── Pokemon_Battle_Defense.pptx
├── README.md
└── DEFENSE_QA.md
```

---

## Syllabus Alignment Table (L2 OOP — Chapter 2)

| Syllabus Concept | Where Applied | Concrete Implementation |
| :--- | :--- | :--- |
| Primitives & Control Flow | All classes | `int`, `double`, `boolean`, `for`, `while`, `if/else`, `switch`, ternary `?:` |
| Command-Line Arguments (`args[]`) | `Main.java` | Checks `args.length`, parses `args[0]` with `Integer.parseInt()` inside `try/catch` |
| Keyboard Input (`Scanner`) | `Main.java` | Validated `readNonEmptyLine`, `readYesNo`, and `readIntInRange` with newline clearing |
| Basic Arrays & Parallel Arrays | `Main.java` | `ROSTER_NAMES[]`, `ROSTER_TYPES[]`, `ROSTER_HP[]`, `ROSTER_ATK[]`, `ROSTER_DEF[]`, `ROSTER_ENG[]` |
| `String` & `Math` API | `Pokemon.java`, `Main.java` | `.equalsIgnoreCase()`, `.trim()`, `.toUpperCase()`, `Math.random()`, `Math.round()`, `Math.min()`, `Math.abs()` |
| Encapsulation (`private`/`public`) | `Pokemon.java`, `Player.java` | All attributes `private`; controlled access via public getters & validating setters |
| `this` Reference | `Pokemon.java`, `Player.java` | Disambiguates shadowed fields in constructors, setters, and combat methods |
| Constructor Overloading & Chaining | `Pokemon.java` | 2-arg `Pokemon(name, type)` chains to 6-arg constructor via `this(...)` on line 1 |
| Composition (*has-a*) | `Player.java` | `private Pokemon pokemon;` links each trainer to their fighter object |
| `static` Attributes & Methods | `Pokemon.java`, `Player.java` | `totalAttacksLaunched`, `totalCriticalHits`, `totalPotionsUsed`, read via `ClassName.get...()` |
| Object Reference Parameter Passing | `Pokemon.java`, `Main.java` | `normalAttack(Pokemon target)` and `specialAttack(Pokemon target)` mutate target HP |

### Strict Compliance Guarantee
This codebase deliberately contains **zero** usage of:
- Inheritance or polymorphism (`extends`, `implements`, `abstract`, `super`, `@Override`, `interface`)
- Java Collections or modern functional features (`ArrayList`, `HashMap`, `LinkedList`, `List`, `Map`, `enum`, lambdas, Streams, `Optional`, `record`)
- External libraries or GUI frameworks (`Swing`, `JavaFX`, `AWT`)
