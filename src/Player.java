public class Player {
    // Private ANSI color codes for trainer action messages
    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";
    private static final String YELLOW = "\u001B[33m";
    private static final String BRIGHT_GREEN = "\u001B[92m";
    private static final String BRIGHT_WHITE = "\u001B[97m";

    // Potion healing value
    private static final int POTION_HEAL_AMOUNT = 35;

    // Private instance attributes (Composition: Player HAS-A Pokemon)
    private String name;
    private Pokemon pokemon;
    private int potions;

    // Static class attribute shared across all Player instances
    private static int totalPotionsUsed = 0;

    // Constructor initializing trainer name, active Pokemon, and potion stock
    public Player(String name, Pokemon pokemon, int potions) {
        String cleanName = (name == null) ? "" : name.trim();
        this.name = cleanName.isEmpty() ? "Trainer" : cleanName;
        this.pokemon = pokemon;
        this.potions = (potions >= 0) ? potions : 0;
    }

    // Uses one potion to heal the trainer's Pokemon; returns false if action cannot be performed
    public boolean usePotion() {
        if (this.potions <= 0) {
            System.out.println(
                "  " + YELLOW + BOLD + "[!] No potions left! " + RESET
                + this.name + " has 0 potions remaining. Choose another action."
            );
            return false;
        }

        if (this.pokemon.getHp() == this.pokemon.getMaxHp()) {
            System.out.println(
                "  " + YELLOW + BOLD + "[!] Potion not needed! " + RESET
                + this.pokemon.getName() + " is already at full HP ("
                + this.pokemon.getHp() + "/" + this.pokemon.getMaxHp() + "). Choose another action."
            );
            return false;
        }

        this.potions--;
        totalPotionsUsed++;
        int restored = this.pokemon.heal(POTION_HEAL_AMOUNT);

        System.out.println(
            "  " + BRIGHT_GREEN + BOLD + "[+] " + this.name + " used a Potion! " + RESET
            + BRIGHT_WHITE + this.pokemon.getName() + RESET
            + " recovered " + BRIGHT_GREEN + BOLD + "+" + restored + " HP" + RESET
            + " (" + this.pokemon.getHp() + "/" + this.pokemon.getMaxHp()
            + " HP | Potions left: " + this.potions + ")"
        );
        return true;
    }

    // Instance getters
    public String getName() {
        return this.name;
    }

    public Pokemon getPokemon() {
        return this.pokemon;
    }

    public int getPotions() {
        return this.potions;
    }

    // Static getter for post-match telemetry
    public static int getTotalPotionsUsed() {
        return totalPotionsUsed;
    }
}
