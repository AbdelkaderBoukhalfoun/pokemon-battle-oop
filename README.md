# Pokemon Battle Arena

**Turn-by-Turn Console Game in Pure Java**
> **Student:** Abdelkader Boukhalfoun &nbsp;|&nbsp; **Level:** L2 Computer Science (OOP — Chapter 2) &nbsp;|&nbsp; **Year:** 2026–2027

**Quick Jump:**
[Demo](#gameplay-demo) · [Overview](#what-is-this-project) · [Run](#how-to-run) · [Game Rules](#how-the-game-works) · [UML](#architecture--uml) · [OOP Concepts](#main-oop-concepts) · [UI](#terminal-ui) · [Testing](#testing--checks) · [Files](#project-files)

---

## Gameplay Demo

![Gameplay Demo](assets/gameplay_demo.gif)

---

## What Is This Project?

This is a **2-player turn-by-turn Pokemon battle game** that runs in the terminal using **only pure Java** (Java Basics + Chapter 2 OOP).

- Two trainers each pick a fighter (from a ready-made list or a custom builder).
- They take turns attacking or healing until one Pokemon is knocked out (KO) or the turn limit is reached.
- The game displays live HP/Energy bars, type effects, critical hits, and match statistics at the end.

### Project Scope & Rules

| Allowed (Used) | Not Allowed (Zero Used) |
| :--- | :--- |
| Classes, Objects, `private` / `public`, `this` | Inheritance or polymorphism (`extends`, `implements`, `abstract`, `super`, `@Override`, `interface`) |
| Constructors & constructor overloading (`this(...)`) | Collections (`ArrayList`, `HashMap`, `LinkedList`, `List`, `Map`) |
| Composition (*has-a*) & `static` members | `enum`, lambdas, Streams, `Optional`, `record` |
| `Scanner`, `args[]`, `Integer.parseInt()`, `String`, `Math`, basic arrays | External libraries or GUI (`Swing`, `JavaFX`, `AWT`) |

---

## How to Run

Make sure Java (JDK 8+) is installed, then run these commands from the project folder:

```bash
# 1. Compile all 3 Java files into bin/
javac -d bin src/*.java

# 2. Start a 5-turn match
java -cp bin Main 5
```

### Bad Input Protection (`args[0]`)

The game checks the turn limit before starting and prints a clear help message instead of crashing:

```bash
java -cp bin Main       # Missing turn limit -> shows usage
java -cp bin Main abc   # Not a number       -> shows usage
java -cp bin Main 0     # Must be > 0        -> shows usage
```

---

## How the Game Works

### 1. Actions Each Turn

| Choice | Action | Effect |
| :---: | :--- | :--- |
| `1` | **Normal Attack** | Deals standard damage and gives **`+5 ENG`** (up to `maxEnergy`). |
| `2` | **Special Attack** | Costs **`20 ENG`**, hits at **`1.6x` attack power** with a signature move (`FLAME NOVA`, `HYDRO CANNON`, `SOLAR STORM`). |
| `3` | **Use Potion** | Heals **`+35 HP`** (up to `maxHp`). Each trainer starts with **`2` potions**. |

> **No wasted turns:** If you pick Special Attack with less than `20 ENG`, or try to use a Potion when you have `0` left or full HP, the game warns you and lets you choose again.

### 2. Type Chart (Rock–Paper–Scissors)

Types are compared with `.equalsIgnoreCase()`, so `"fire"`, `"Fire"`, and `"FIRE"` all work:

| Attacker \ Defender | Fire | Water | Grass |
| :--- | :---: | :---: | :---: |
| **Fire** | `1.0x` | `0.5x` (Weak) | `1.5x` (**Strong**) |
| **Water** | `1.5x` (**Strong**) | `1.0x` | `0.5x` (Weak) |
| **Grass** | `0.5x` (Weak) | `1.5x` (**Strong**) | `1.0x` |

### 3. Damage Formula

```text
base   = max(1, (ATK * moveMult) - (DEF * 0.5))
damage = max(1, round(base * typeMult * critMult))
```

- `moveMult`: `1.0` for Normal Attack, `1.6` for Special Attack.
- `critMult`: `1.5` on a **15% critical hit chance** (`Math.random() < 0.15`), otherwise `1.0`.
- Damage is always **at least `1`** (never zero or negative).
- **KO check happens right after Player 1 moves**, so a knocked-out Pokemon never attacks back. If all turns finish, higher HP wins (or **Draw** if tied).

### 4. Ready-Made Roster (Option `7` = Custom Pokemon)

| # | Name | Type | HP | ATK | DEF | ENG |
| :---: | :--- | :---: | :---: | :---: | :---: | :---: |
| 1 | Charizard | Fire | 115 | 36 | 10 | 60 |
| 2 | Arcanine | Fire | 125 | 33 | 12 | 60 |
| 3 | Blastoise | Water | 135 | 29 | 16 | 60 |
| 4 | Gyarados | Water | 120 | 35 | 11 | 60 |
| 5 | Venusaur | Grass | 130 | 31 | 14 | 60 |
| 6 | Sceptile | Grass | 110 | 37 | 9 | 60 |

Picking **option `7`** lets you create your own Pokemon using either balanced type defaults or custom stats (`HP 50–300`, `ATK 10–80`, `DEF 0–50`, `ENG 20–100`).

---

## Architecture & UML

The project is split into **only 3 clean classes** inside `src/`:

- **`Pokemon.java`** — Stores stats, handles attacks, type multipliers, critical hits, healing, and `static` attack/crit counters.
- **`Player.java`** — Represents a trainer who **owns a `Pokemon`** (Composition), manages potions, and tracks total potions used (`static`).
- **`Main.java`** — Reads `args[0]`, validates `Scanner` input, stores the roster in parallel arrays, runs the turn loop, and draws the terminal UI.

![UML Class Diagram](assets/uml_diagram.png)

---

## Main OOP Concepts

Short code examples showing the exact Chapter 2 OOP concepts used in this project:

### 1. Encapsulation (`private` fields + validating setter)
All attributes are `private`. Methods keep HP safely between `0` and `maxHp` (`src/Pokemon.java`):

```java
public void setHp(int hp) {
    if (hp < 0) {
        this.hp = 0;
    } else if (hp > this.maxHp) {
        this.hp = this.maxHp;
    } else {
        this.hp = hp;
    }
}
```

### 2. Composition (*has-a* relationship)
A `Player` *has a* `Pokemon` object instead of inheriting from it (`src/Player.java`):

```java
private String name;
private Pokemon pokemon;
private int potions;
```

### 3. Constructor Overloading & `this(...)` Chaining
The 2-argument shortcut constructor calls the full 6-argument constructor on its very first line (`src/Pokemon.java`):

```java
public Pokemon(String name, String type) {
    this(
        name,
        type,
        defaultMaxHp(type),
        defaultAttack(type),
        defaultDefense(type),
        DEFAULT_MAX_ENERGY
    );
}
```

### 4. `static` Counters (Class-Level Stats)
Counters are shared across all objects and read using the class name at the end of the match (`src/Pokemon.java`, `src/Player.java`):

```java
private static int totalAttacksLaunched = 0;
private static int totalCriticalHits = 0;
private static int totalPotionsUsed = 0;

// Read at match end:
Pokemon.getTotalAttacksLaunched()
Pokemon.getTotalCriticalHits()
Player.getTotalPotionsUsed()
```

### 5. Passing Objects to Methods
Passing `target` copies the object reference, so calling `target.takeDamage(damage)` updates the real defending Pokemon (`src/Pokemon.java`):

```java
public int normalAttack(Pokemon target) {
    // ... compute damage ...
    target.takeDamage(damage);
    // ... restore +5 energy and update static counters ...
    return damage;
}
```

### 6. Clean `Scanner` & Array Basics (`src/Main.java`)
- Calls `sc.nextLine()` right after `sc.nextInt()` so leftover newlines never skip prompts.
- Stores the 6 ready-made Pokemon in parallel arrays (`ROSTER_NAMES[]`, `ROSTER_TYPES[]`, `ROSTER_HP[]`, `ROSTER_ATK[]`, `ROSTER_DEF[]`, `ROSTER_ENG[]`).

---

## Terminal UI

![Battle HUD Snapshot](assets/battle_hud.png)

- **Color-coded output** using ANSI constants (`Fire` Red, `Water` Cyan, `Grass` Green, `Energy/Crit` Yellow).
- **Dynamic HP bars** that change color live: **Green** (`> 50%`), **Yellow** (`25–50%`), **Red** (`< 25%`).
- **Straight borders** — box padding counts only visible text length, so ANSI color codes never misalign the frame.
- **ASCII type emblems** displayed when selecting a fighter and launching a Special Attack.

---

## Testing & Checks

| Check | Result |
| :--- | :--- |
| Compile with `javac -Xlint:all -d bin src/*.java` | **0 errors, 0 warnings** |
| Forbidden Java features check (`src/*.java`) | **0 found** |
| CLI validation (missing, `"abc"`, `0`, `-5`) | **Pass** — clear usage message, no crash |
| Gameplay edge cases (full-HP potion, low energy, `0` potions, custom builder) | **Pass** — re-prompts without losing turn |
| Mid-round KO, timeout winner & draw tie | **Pass** — KO Pokemon never counter-attacks |
| Unicode box border alignment (`76` columns) | **0 misaligned lines** out of 333 checked |

---

## Project Files

```text
pokemon-battle-oop/
├── src/
│   ├── Pokemon.java      # Combatant class
│   ├── Player.java       # Trainer class (Composition)
│   └── Main.java         # Game loop, roster & terminal UI
├── bin/                  # Generated after running javac
├── assets/
│   ├── gameplay_demo.gif # Animated playthrough preview
│   ├── battle_hud.png    # Mid-battle screenshot
│   └── uml_diagram.png   # Chapter 2 UML diagram
├── .gitignore
└── README.md
```
