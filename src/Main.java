import java.util.Scanner;

public class Main {
    // Public ANSI color constants for the retro arcade terminal UI
    public static final String RESET = "\u001B[0m";
    public static final String BOLD = "\u001B[1m";
    public static final String DIM = "\u001B[2m";
    public static final String RED = "\u001B[31m";
    public static final String GREEN = "\u001B[32m";
    public static final String YELLOW = "\u001B[33m";
    public static final String BLUE = "\u001B[34m";
    public static final String MAGENTA = "\u001B[35m";
    public static final String CYAN = "\u001B[36m";
    public static final String WHITE = "\u001B[37m";
    public static final String BRIGHT_RED = "\u001B[91m";
    public static final String BRIGHT_GREEN = "\u001B[92m";
    public static final String BRIGHT_YELLOW = "\u001B[93m";
    public static final String BRIGHT_CYAN = "\u001B[96m";
    public static final String BRIGHT_WHITE = "\u001B[97m";

    // Fixed inner width for all Unicode box borders (total row width = 76 columns)
    private static final int BOX_WIDTH = 74;
    private static final int STARTING_POTIONS = 2;
    private static final int BAR_WIDTH = 16;

    // Parallel arrays holding the 6 balanced ready-made Pokemon roster
    private static final String[] ROSTER_NAMES = {
        "Charizard", "Arcanine", "Blastoise", "Gyarados", "Venusaur", "Sceptile"
    };
    private static final String[] ROSTER_TYPES = {
        "Fire", "Fire", "Water", "Water", "Grass", "Grass"
    };
    private static final int[] ROSTER_HP = {
        115, 125, 135, 120, 130, 110
    };
    private static final int[] ROSTER_ATK = {
        36, 33, 29, 35, 31, 37
    };
    private static final int[] ROSTER_DEF = {
        10, 12, 16, 11, 14, 9
    };
    private static final int[] ROSTER_ENG = {
        60, 60, 60, 60, 60, 60
    };

    public static void main(String[] args) {
        // Validate command-line argument for maximum turns
        if (args.length < 1) {
            printUsage("Missing required <max_turns> argument.");
            return;
        }

        int maxTurns;
        try {
            maxTurns = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            printUsage("Invalid <max_turns> value: \"" + args[0] + "\". Please enter a positive integer.");
            return;
        }

        if (maxTurns <= 0) {
            printUsage("Maximum turns must be greater than 0 (received: " + maxTurns + ").");
            return;
        }

        Scanner sc = new Scanner(System.in);

        printTitleBanner(maxTurns);

        Player player1 = setupPlayer(sc, 1);
        Player player2 = setupPlayer(sc, 2);

        System.out.println();
        printTopBorder();
        printCenteredBoxLine("BATTLE START! LET THE DUEL BEGIN!", BOLD + BRIGHT_YELLOW);
        printBottomBorder();

        int turnsPlayed = 0;
        boolean endedByKO = false;
        Player winner = null;

        for (int turn = 1; turn <= maxTurns; turn++) {
            turnsPlayed = turn;
            displayBattleHUD(turn, maxTurns, player1, player2);

            // Player 1 turn
            takePlayerTurn(sc, player1, player2);
            if (player2.getPokemon().isKO()) {
                System.out.println();
                System.out.println("  " + BRIGHT_RED + BOLD + "[KO!] "
                    + player2.getPokemon().getName() + " fainted! "
                    + player1.getName() + " wins immediately!" + RESET);
                winner = player1;
                endedByKO = true;
                break;
            }

            // Player 2 turn
            takePlayerTurn(sc, player2, player1);
            if (player1.getPokemon().isKO()) {
                System.out.println();
                System.out.println("  " + BRIGHT_RED + BOLD + "[KO!] "
                    + player1.getPokemon().getName() + " fainted! "
                    + player2.getName() + " wins immediately!" + RESET);
                winner = player2;
                endedByKO = true;
                break;
            }
        }

        // Resolve timeout winner when max turns are reached without a KO
        if (!endedByKO) {
            int hp1 = player1.getPokemon().getHp();
            int hp2 = player2.getPokemon().getHp();
            if (hp1 > hp2) {
                winner = player1;
            } else if (hp2 > hp1) {
                winner = player2;
            } else {
                winner = null;
            }
        }

        displayEndScreen(player1, player2, winner, endedByKO, turnsPlayed, maxTurns);
        sc.close();
    }

    // Displays CLI usage instructions cleanly
    private static void printUsage(String reason) {
        System.out.println(BRIGHT_RED + BOLD + "[ERROR] " + RESET + reason);
        System.out.println(BRIGHT_YELLOW + "Usage: " + RESET + "java -cp bin Main <max_turns>");
        System.out.println("Example: java -cp bin Main 5");
    }

    // Renders the retro arcade title banner
    private static void printTitleBanner(int maxTurns) {
        System.out.println();
        printTopBorder();
        printCenteredBoxLine("POKEMON BATTLE ARENA", BOLD + BRIGHT_YELLOW);
        printCenteredBoxLine("L2 OOP Console Edition  |  Turn-by-Turn Duel", BRIGHT_CYAN);
        printMidBorder();
        printCenteredBoxLine("Fire > Grass   |   Grass > Water   |   Water > Fire   |   Max Turns: " + maxTurns, WHITE);
        printBottomBorder();
    }

    // Guides a player through naming and Pokemon selection
    private static Player setupPlayer(Scanner sc, int playerNumber) {
        System.out.println();
        printTopBorder();
        printCenteredBoxLine("PLAYER " + playerNumber + " SETUP", BOLD + BRIGHT_WHITE);
        printBottomBorder();

        String trainerName = readNonEmptyLine(sc, "  Enter Trainer " + playerNumber + " name: ");
        displayRosterTable();

        int choice = readIntInRange(sc, "  Select a Pokemon for " + trainerName + " (1-7): ", 1, 7);
        Pokemon chosen;

        if (choice == 7) {
            chosen = createCustomPokemon(sc);
        } else {
            int idx = choice - 1;
            chosen = new Pokemon(
                ROSTER_NAMES[idx],
                ROSTER_TYPES[idx],
                ROSTER_HP[idx],
                ROSTER_ATK[idx],
                ROSTER_DEF[idx],
                ROSTER_ENG[idx]
            );
        }

        System.out.println();
        printTypeEmblem(chosen.getType(), chosen.getName() + " JOINS " + trainerName.toUpperCase() + "!");
        System.out.println("  " + BOLD + getTypeColor(chosen.getType()) + chosen.getName() + RESET
            + " [" + chosen.getType() + "] ready! HP: " + chosen.getMaxHp()
            + " | ATK: " + chosen.getAttack()
            + " | DEF: " + chosen.getDefense()
            + " | ENG: " + chosen.getMaxEnergy());

        return new Player(trainerName, chosen, STARTING_POTIONS);
    }

    // Displays the formatted side-by-side roster table
    private static void displayRosterTable() {
        System.out.println();
        printTopBorder();
        printCenteredBoxLine("POKEMON ROSTER  |  CHOOSE YOUR FIGHTER", BOLD + BRIGHT_YELLOW);
        printMidBorder();
        String header = "  #   Name          Type     HP     ATK    DEF    ENG";
        printBoxLine(header, BOLD + BRIGHT_WHITE + header + RESET);
        printMidBorder();

        for (int i = 0; i < ROSTER_NAMES.length; i++) {
            String type = ROSTER_TYPES[i];
            String color = getTypeColor(type);
            String num = padRight((i + 1) + ".", 4);
            String name = padRight(ROSTER_NAMES[i], 14);
            String typeCol = padRight(type, 9);
            String hpCol = padRight(String.valueOf(ROSTER_HP[i]), 7);
            String atkCol = padRight(String.valueOf(ROSTER_ATK[i]), 7);
            String defCol = padRight(String.valueOf(ROSTER_DEF[i]), 7);
            String engCol = String.valueOf(ROSTER_ENG[i]);

            String visible = "  " + num + name + typeCol + hpCol + atkCol + defCol + engCol;
            String colored = "  " + BRIGHT_WHITE + num + RESET
                + BOLD + color + name + RESET
                + color + typeCol + RESET
                + GREEN + hpCol + RESET
                + RED + atkCol + RESET
                + CYAN + defCol + RESET
                + YELLOW + engCol + RESET;
            printBoxLine(visible, colored);
        }

        printMidBorder();
        String customVis = "  7.  Create Custom Pokemon (manual stats or balanced type defaults)";
        String customCol = "  " + BRIGHT_YELLOW + BOLD + "7.  Create Custom Pokemon" + RESET
            + DIM + " (manual stats or balanced type defaults)" + RESET;
        printBoxLine(customVis, customCol);
        printBottomBorder();
    }

    // Builds a custom Pokemon using either the 2-arg or 6-arg overloaded constructor
    private static Pokemon createCustomPokemon(Scanner sc) {
        System.out.println();
        System.out.println(BOLD + BRIGHT_YELLOW + "  --- CUSTOM POKEMON BUILDER ---" + RESET);
        String name = readNonEmptyLine(sc, "  Enter Pokemon name: ");

        String type = "";
        while (type.isEmpty()) {
            String input = readNonEmptyLine(sc, "  Enter type (Fire / Water / Grass): ");
            if (input.equalsIgnoreCase("Fire")) {
                type = "Fire";
            } else if (input.equalsIgnoreCase("Water")) {
                type = "Water";
            } else if (input.equalsIgnoreCase("Grass")) {
                type = "Grass";
            } else {
                System.out.println("  " + BRIGHT_RED + "[!] Invalid type. Please enter Fire, Water, or Grass." + RESET);
            }
        }

        boolean useDefaults = readYesNo(sc, "  Use balanced default stats for " + type + "? (y/n): ");
        if (useDefaults) {
            return new Pokemon(name, type);
        }

        int hp = readIntInRange(sc, "  Enter Max HP (50-300): ", 50, 300);
        int atk = readIntInRange(sc, "  Enter Attack (10-80): ", 10, 80);
        int def = readIntInRange(sc, "  Enter Defense (0-50): ", 0, 50);
        int eng = readIntInRange(sc, "  Enter Max Energy (20-100): ", 20, 100);
        return new Pokemon(name, type, hp, atk, def, eng);
    }

    // Displays the retro arcade battle HUD for both trainers and Pokemon
    private static void displayBattleHUD(int turn, int maxTurns, Player p1, Player p2) {
        System.out.println();
        printTopBorder();
        printCenteredBoxLine("ROUND " + turn + " / " + maxTurns, BOLD + BRIGHT_YELLOW);
        printMidBorder();
        printFighterStatus(p1, "P1");
        printMidBorder();
        printFighterStatus(p2, "P2");
        printBottomBorder();
    }

    // Prints one trainer's Pokemon status block inside the battle HUD
    private static void printFighterStatus(Player player, String tag) {
        Pokemon pk = player.getPokemon();
        String color = getTypeColor(pk.getType());

        String headerVis = "  [" + tag + "] " + player.getName() + "  |  "
            + pk.getName() + " (" + pk.getType() + ")  |  Potions: " + player.getPotions();
        String headerCol = "  " + BOLD + BRIGHT_WHITE + "[" + tag + "] " + player.getName() + RESET
            + "  |  " + BOLD + color + pk.getName() + " (" + pk.getType() + ")" + RESET
            + "  |  " + BRIGHT_GREEN + "Potions: " + player.getPotions() + RESET;
        printBoxLine(headerVis, headerCol);

        String hpNumbers = pk.getHp() + "/" + pk.getMaxHp();
        String hpBarRaw = "[" + buildBar(pk.getHp(), pk.getMaxHp(), BAR_WIDTH) + "]";
        String hpBarColored = "[" + buildColoredHpBar(pk.getHp(), pk.getMaxHp(), BAR_WIDTH) + "]";
        String hpVis = "       HP  " + hpBarRaw + " " + padRight(hpNumbers, 9)
            + "   ATK: " + padRight(String.valueOf(pk.getAttack()), 4)
            + "DEF: " + pk.getDefense();
        String hpCol = "       " + BOLD + "HP  " + RESET + hpBarColored + " " + padRight(hpNumbers, 9)
            + "   " + RED + "ATK: " + RESET + padRight(String.valueOf(pk.getAttack()), 4)
            + CYAN + "DEF: " + RESET + pk.getDefense();
        printBoxLine(hpVis, hpCol);

        String engNumbers = pk.getEnergy() + "/" + pk.getMaxEnergy();
        String engBarRaw = "[" + buildBar(pk.getEnergy(), pk.getMaxEnergy(), BAR_WIDTH) + "]";
        String engBarColored = YELLOW + "[" + buildBar(pk.getEnergy(), pk.getMaxEnergy(), BAR_WIDTH) + "]" + RESET;
        String engVis = "       ENG " + engBarRaw + " " + engNumbers;
        String engCol = "       " + BOLD + "ENG " + RESET + engBarColored + " " + YELLOW + engNumbers + RESET;
        printBoxLine(engVis, engCol);
    }

    // Runs one trainer's turn with re-prompting on invalid or failed actions
    private static void takePlayerTurn(Scanner sc, Player attacker, Player defender) {
        Pokemon pk = attacker.getPokemon();
        String color = getTypeColor(pk.getType());

        System.out.println();
        System.out.println("  " + BOLD + color + ">> " + attacker.getName()
            + "'s Turn (" + pk.getName() + ")" + RESET);
        System.out.println("     1. Normal Attack  (+5 ENG)");
        System.out.println("     2. Special Attack (-" + pk.getSpecialCost() + " ENG)");
        System.out.println("     3. Use Potion     (+35 HP | Potions left: " + attacker.getPotions() + ")");

        boolean actionDone = false;
        while (!actionDone) {
            int choice = readIntInRange(sc, "  Choose action (1-3): ", 1, 3);
            switch (choice) {
                case 1:
                    pk.normalAttack(defender.getPokemon());
                    actionDone = true;
                    break;
                case 2:
                    if (pk.getEnergy() >= pk.getSpecialCost()) {
                        printTypeEmblem(pk.getType(), pk.getName().toUpperCase() + " SPECIAL STRIKE!");
                    }
                    actionDone = pk.specialAttack(defender.getPokemon());
                    break;
                case 3:
                    actionDone = attacker.usePotion();
                    break;
                default:
                    System.out.println("  " + BRIGHT_RED + "[!] Invalid choice. Enter 1, 2, or 3." + RESET);
                    break;
            }
        }
    }

    // Displays compact ASCII art emblem for each elemental type
    private static void printTypeEmblem(String type, String caption) {
        String color = getTypeColor(type);
        String[] art;

        if (type.equalsIgnoreCase("Fire")) {
            art = new String[] {
                "    (  .  )    ",
                "  (  (   )  )  ",
                "  ( /\\   /\\ )  ",
                "   \\__FIRE__/  "
            };
        } else if (type.equalsIgnoreCase("Water")) {
            art = new String[] {
                "       /\\      ",
                "     /    \\    ",
                "    (  ~~  )   ",
                "    \\_WATER_/  "
            };
        } else {
            art = new String[] {
                "     _/^\\_     ",
                "   /  \\|/  \\   ",
                "   \\ _/|\\_ /   ",
                "    \\_GRASS/   "
            };
        }

        printTopBorder();
        for (int i = 0; i < art.length; i++) {
            printCenteredBoxLine(art[i], BOLD + color);
        }
        printCenteredBoxLine(caption, BOLD + BRIGHT_WHITE);
        printBottomBorder();
    }

    // Displays the end-of-match verdict and static match telemetry
    private static void displayEndScreen(
        Player p1,
        Player p2,
        Player winner,
        boolean endedByKO,
        int turnsPlayed,
        int maxTurns
    ) {
        int hpMargin = Math.abs(p1.getPokemon().getHp() - p2.getPokemon().getHp());

        System.out.println();
        printTopBorder();
        printCenteredBoxLine("MATCH OVER", BOLD + BRIGHT_YELLOW);
        printMidBorder();

        if (winner == null) {
            printCenteredBoxLine("IT'S A DRAW! BOTH TRAINERS TIED ON HP!", BOLD + BRIGHT_CYAN);
        } else {
            String reason = endedByKO ? "BY KNOCKOUT" : "BY HIGHER HP AT TURN LIMIT";
            printCenteredBoxLine("WINNER: " + winner.getName().toUpperCase()
                + " (" + winner.getPokemon().getName() + ")", BOLD + BRIGHT_GREEN);
            printCenteredBoxLine(reason, BRIGHT_WHITE);
        }

        printMidBorder();
        printCenteredBoxLine("FINAL STATUS", BOLD + BRIGHT_WHITE);
        String p1Final = "  " + p1.getName() + " - " + p1.getPokemon().getName()
            + " (" + p1.getPokemon().getType() + "): "
            + p1.getPokemon().getHp() + "/" + p1.getPokemon().getMaxHp() + " HP"
            + (p1.getPokemon().isKO() ? " [KO]" : "");
        String p2Final = "  " + p2.getName() + " - " + p2.getPokemon().getName()
            + " (" + p2.getPokemon().getType() + "): "
            + p2.getPokemon().getHp() + "/" + p2.getPokemon().getMaxHp() + " HP"
            + (p2.getPokemon().isKO() ? " [KO]" : "");
        printBoxLine(p1Final, "  " + getTypeColor(p1.getPokemon().getType()) + p1Final.trim() + RESET);
        printBoxLine(p2Final, "  " + getTypeColor(p2.getPokemon().getType()) + p2Final.trim() + RESET);

        printMidBorder();
        printCenteredBoxLine("MATCH TELEMETRY (STATIC CLASS COUNTERS)", BOLD + BRIGHT_YELLOW);
        printTelemetryRow("Turns Played", turnsPlayed + " / " + maxTurns, BRIGHT_WHITE);
        printTelemetryRow("Total Attacks Launched", String.valueOf(Pokemon.getTotalAttacksLaunched()), BRIGHT_CYAN);
        printTelemetryRow("Critical Hits Landed", String.valueOf(Pokemon.getTotalCriticalHits()), BRIGHT_YELLOW);
        printTelemetryRow("Total Potions Used", String.valueOf(Player.getTotalPotionsUsed()), BRIGHT_GREEN);
        printTelemetryRow("Winning HP Margin", hpMargin + " HP", BRIGHT_WHITE);
        printBottomBorder();
        System.out.println();
    }

    // Prints a formatted key-value row in the telemetry table
    private static void printTelemetryRow(String label, String value, String valueColor) {
        String labelCol = padRight("  " + label + ":", 32);
        String visible = labelCol + value;
        String colored = BRIGHT_WHITE + labelCol + RESET + BOLD + valueColor + value + RESET;
        printBoxLine(visible, colored);
    }

    // Builds an uncolored bar string of exact length barWidth
    private static String buildBar(int current, int max, int barWidth) {
        double ratio = (max <= 0) ? 0.0 : (double) current / max;
        if (ratio < 0.0) {
            ratio = 0.0;
        } else if (ratio > 1.0) {
            ratio = 1.0;
        }
        int filled = (int) Math.round(ratio * barWidth);
        if (current > 0 && filled == 0) {
            filled = 1;
        }
        return repeatStr("\u2588", filled) + repeatStr("\u2591", barWidth - filled);
    }

    // Builds a color-coded HP bar (Green > 50%, Yellow 25-50%, Red < 25%)
    private static String buildColoredHpBar(int hp, int maxHp, int barWidth) {
        double ratio = (maxHp <= 0) ? 0.0 : (double) hp / maxHp;
        String barColor;
        if (ratio > 0.5) {
            barColor = BRIGHT_GREEN;
        } else if (ratio >= 0.25) {
            barColor = BRIGHT_YELLOW;
        } else {
            barColor = BRIGHT_RED;
        }
        return barColor + buildBar(hp, maxHp, barWidth) + RESET;
    }

    // Returns the ANSI color associated with a Pokemon type
    private static String getTypeColor(String type) {
        if (type.equalsIgnoreCase("Fire")) {
            return BRIGHT_RED;
        }
        if (type.equalsIgnoreCase("Water")) {
            return BRIGHT_CYAN;
        }
        return BRIGHT_GREEN;
    }

    // Reads a non-empty line safely and handles EOF cleanly
    private static String readNonEmptyLine(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!sc.hasNextLine()) {
                System.out.println();
                System.out.println("  " + BRIGHT_RED + "[ERROR] Input stream ended unexpectedly." + RESET);
                System.exit(1);
            }
            String line = sc.nextLine().trim();
            if (!line.isEmpty()) {
                return line;
            }
            System.out.println("  " + BRIGHT_RED + "[!] Input cannot be empty. Please try again." + RESET);
        }
    }

    // Reads a y/n confirmation cleanly
    private static boolean readYesNo(Scanner sc, String prompt) {
        while (true) {
            String line = readNonEmptyLine(sc, prompt);
            if (line.equalsIgnoreCase("y") || line.equalsIgnoreCase("yes")) {
                return true;
            }
            if (line.equalsIgnoreCase("n") || line.equalsIgnoreCase("no")) {
                return false;
            }
            System.out.println("  " + BRIGHT_RED + "[!] Please answer with 'y' or 'n'." + RESET);
        }
    }

    // Reads a validated integer in [min, max] and consumes trailing newline
    private static int readIntInRange(Scanner sc, String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            if (!sc.hasNext()) {
                System.out.println();
                System.out.println("  " + BRIGHT_RED + "[ERROR] Input stream ended unexpectedly." + RESET);
                System.exit(1);
            }
            if (!sc.hasNextInt()) {
                String badInput = sc.next();
                sc.nextLine();
                System.out.println("  " + BRIGHT_RED + "[!] Invalid number \"" + badInput
                    + "\". Enter an integer between " + min + " and " + max + "." + RESET);
                continue;
            }
            int value = sc.nextInt();
            sc.nextLine(); // Consume leftover newline to prevent skipping subsequent nextLine() calls
            if (value < min || value > max) {
                System.out.println("  " + BRIGHT_RED + "[!] Value out of range. Enter an integer between "
                    + min + " and " + max + "." + RESET);
                continue;
            }
            return value;
        }
    }

    // Box drawing helpers ensuring exact column alignment
    private static void printTopBorder() {
        System.out.println(BLUE + BOLD + "\u2554" + repeatStr("\u2550", BOX_WIDTH) + "\u2557" + RESET);
    }

    private static void printMidBorder() {
        System.out.println(BLUE + BOLD + "\u2560" + repeatStr("\u2550", BOX_WIDTH) + "\u2563" + RESET);
    }

    private static void printBottomBorder() {
        System.out.println(BLUE + BOLD + "\u255A" + repeatStr("\u2550", BOX_WIDTH) + "\u255D" + RESET);
    }

    private static void printBoxLine(String visibleContent, String coloredContent) {
        int remaining = BOX_WIDTH - visibleContent.length();
        String padding = (remaining > 0) ? repeatStr(" ", remaining) : "";
        String content = coloredContent;
        if (remaining < 0) {
            content = visibleContent.substring(0, BOX_WIDTH);
        }
        System.out.println(BLUE + BOLD + "\u2551" + RESET + content + padding + BLUE + BOLD + "\u2551" + RESET);
    }

    private static void printCenteredBoxLine(String text, String stylePrefix) {
        String safeText = (text.length() > BOX_WIDTH) ? text.substring(0, BOX_WIDTH) : text;
        int leftPad = (BOX_WIDTH - safeText.length()) / 2;
        int rightPad = BOX_WIDTH - safeText.length() - leftPad;
        String visible = repeatStr(" ", leftPad) + safeText + repeatStr(" ", rightPad);
        String colored = repeatStr(" ", leftPad) + stylePrefix + safeText + RESET + repeatStr(" ", rightPad);
        printBoxLine(visible, colored);
    }

    private static String padRight(String text, int width) {
        if (text.length() >= width) {
            return text;
        }
        return text + repeatStr(" ", width - text.length());
    }

    private static String repeatStr(String unit, int count) {
        if (count <= 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < count; i++) {
            sb.append(unit);
        }
        return sb.toString();
    }
}
