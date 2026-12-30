public class Pokemon {
    // Private ANSI color codes for combat log formatting
    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";
    private static final String RED = "\u001B[31m";
    private static final String YELLOW = "\u001B[33m";
    private static final String CYAN = "\u001B[36m";
    private static final String BRIGHT_RED = "\u001B[91m";
    private static final String BRIGHT_GREEN = "\u001B[92m";
    private static final String BRIGHT_YELLOW = "\u001B[93m";
    private static final String BRIGHT_CYAN = "\u001B[96m";

    // Private combat constants
    private static final double TYPE_ADVANTAGE = 1.5;
    private static final double TYPE_DISADVANTAGE = 0.5;
    private static final double TYPE_NEUTRAL = 1.0;
    private static final double CRIT_CHANCE = 0.15;
    private static final double CRIT_MULTIPLIER = 1.5;
    private static final double SPECIAL_MULTIPLIER = 1.6;
    private static final double DEFENSE_FACTOR = 0.5;
    private static final int NORMAL_ENERGY_GAIN = 5;
    private static final int DEFAULT_SPECIAL_COST = 20;
    private static final int DEFAULT_MAX_ENERGY = 60;

    // Private instance attributes (Encapsulation)
    private String name;
    private String type;
    private int hp;
    private int maxHp;
    private int attack;
    private int defense;
    private int energy;
    private int maxEnergy;
    private int specialCost;

    // Static class attributes shared across all Pokemon instances
    private static int totalAttacksLaunched = 0;
    private static int totalCriticalHits = 0;

    // Constructor 1: Full constructor with explicit validation and clamping
    public Pokemon(String name, String type, int maxHp, int attack, int defense, int maxEnergy) {
        String cleanName = (name == null) ? "" : name.trim();
        this.name = cleanName.isEmpty() ? "Unknown" : cleanName;
        this.type = normalizeType(type);
        this.maxHp = (maxHp > 0) ? maxHp : 100;
        this.hp = this.maxHp;
        this.attack = (attack > 0) ? attack : 20;
        this.defense = (defense >= 0) ? defense : 10;
        this.maxEnergy = (maxEnergy >= DEFAULT_SPECIAL_COST) ? maxEnergy : 40;
        this.energy = this.maxEnergy;
        this.specialCost = DEFAULT_SPECIAL_COST;
    }

    // Constructor 2: Shortcut constructor chaining to Constructor 1 via this(...)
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

    // Private static helpers providing balanced defaults for the shortcut constructor
    private static int defaultMaxHp(String rawType) {
        String normalized = normalizeType(rawType);
        if (normalized.equalsIgnoreCase("Fire")) {
            return 115;
        }
        if (normalized.equalsIgnoreCase("Water")) {
            return 130;
        }
        return 125;
    }

    private static int defaultAttack(String rawType) {
        String normalized = normalizeType(rawType);
        if (normalized.equalsIgnoreCase("Fire")) {
            return 36;
        }
        if (normalized.equalsIgnoreCase("Water")) {
            return 30;
        }
        return 32;
    }

    private static int defaultDefense(String rawType) {
        String normalized = normalizeType(rawType);
        if (normalized.equalsIgnoreCase("Fire")) {
            return 10;
        }
        if (normalized.equalsIgnoreCase("Water")) {
            return 14;
        }
        return 12;
    }

    // Normalizes type text using case-insensitive comparison
    private static String normalizeType(String rawType) {
        if (rawType != null) {
            String trimmed = rawType.trim();
            if (trimmed.equalsIgnoreCase("Fire")) {
                return "Fire";
            }
            if (trimmed.equalsIgnoreCase("Water")) {
                return "Water";
            }
            if (trimmed.equalsIgnoreCase("Grass")) {
                return "Grass";
            }
        }
        return "Fire";
    }

    // Computes elemental type multiplier using equalsIgnoreCase()
    private double getTypeMultiplier(Pokemon target) {
        if (this.type.equalsIgnoreCase("Fire") && target.type.equalsIgnoreCase("Grass")) {
            return TYPE_ADVANTAGE;
        }
        if (this.type.equalsIgnoreCase("Water") && target.type.equalsIgnoreCase("Fire")) {
            return TYPE_ADVANTAGE;
        }
        if (this.type.equalsIgnoreCase("Grass") && target.type.equalsIgnoreCase("Water")) {
            return TYPE_ADVANTAGE;
        }

        if (this.type.equalsIgnoreCase("Fire") && target.type.equalsIgnoreCase("Water")) {
            return TYPE_DISADVANTAGE;
        }
        if (this.type.equalsIgnoreCase("Water") && target.type.equalsIgnoreCase("Grass")) {
            return TYPE_DISADVANTAGE;
        }
        if (this.type.equalsIgnoreCase("Grass") && target.type.equalsIgnoreCase("Fire")) {
            return TYPE_DISADVANTAGE;
        }

        return TYPE_NEUTRAL;
    }

    // Returns signature move name for each elemental type
    private String getSpecialMoveName() {
        if (this.type.equalsIgnoreCase("Fire")) {
            return "FLAME NOVA";
        }
        if (this.type.equalsIgnoreCase("Water")) {
            return "HYDRO CANNON";
        }
        return "SOLAR STORM";
    }

    // Returns the ANSI color associated with this Pokemon's type
    private String getTypeColor() {
        if (this.type.equalsIgnoreCase("Fire")) {
            return BRIGHT_RED;
        }
        if (this.type.equalsIgnoreCase("Water")) {
            return BRIGHT_CYAN;
        }
        return BRIGHT_GREEN;
    }

    // Builds effectiveness status label for combat log output
    private String formatEffectiveness(double multiplier) {
        if (multiplier > TYPE_NEUTRAL) {
            return BRIGHT_GREEN + "Super Effective! (1.5x)" + RESET;
        }
        if (multiplier < TYPE_NEUTRAL) {
            return YELLOW + "Not Very Effective... (0.5x)" + RESET;
        }
        return "";
    }

    // Returns true when this Pokemon has been knocked out
    public boolean isKO() {
        return this.hp <= 0;
    }

    // Launches a standard attack, deals damage, and restores up to +5 energy
    public int normalAttack(Pokemon target) {
        double baseDamage = this.attack - (target.getDefense() * DEFENSE_FACTOR);
        if (baseDamage < 1.0) {
            baseDamage = 1.0;
        }

        double typeMult = getTypeMultiplier(target);
        boolean isCrit = Math.random() < CRIT_CHANCE;
        double critMult = isCrit ? CRIT_MULTIPLIER : 1.0;

        int damage = (int) Math.round(baseDamage * typeMult * critMult);
        if (damage < 1) {
            damage = 1;
        }

        target.takeDamage(damage);

        int energyBefore = this.energy;
        this.energy = Math.min(this.maxEnergy, this.energy + NORMAL_ENERGY_GAIN);
        int energyGained = this.energy - energyBefore;

        totalAttacksLaunched++;
        if (isCrit) {
            totalCriticalHits++;
        }

        StringBuilder log = new StringBuilder();
        log.append("  ").append(BOLD).append(getTypeColor()).append(this.name).append(RESET)
           .append(" uses ").append(BOLD).append("Normal Attack").append(RESET)
           .append(" on ").append(BOLD).append(target.getTypeColor()).append(target.getName()).append(RESET)
           .append(" for ").append(BOLD).append(RED).append(damage).append(" DMG").append(RESET).append("!");

        String effText = formatEffectiveness(typeMult);
        if (!effText.isEmpty()) {
            log.append(" ").append(effText);
        }
        if (isCrit) {
            log.append(" ").append(BOLD).append(BRIGHT_YELLOW).append("CRITICAL HIT! (1.5x)").append(RESET);
        }
        log.append(" ").append(CYAN).append("[+").append(energyGained).append(" ENG]").append(RESET);

        System.out.println(log.toString());
        return damage;
    }

    // Launches an amplified signature attack if energy is sufficient
    public boolean specialAttack(Pokemon target) {
        if (this.energy < this.specialCost) {
            System.out.println(
                "  " + YELLOW + BOLD + "[!] Not enough energy! " + RESET
                + this.name + " needs " + this.specialCost + " ENG (current: "
                + this.energy + " ENG). Choose another action."
            );
            return false;
        }

        this.energy -= this.specialCost;

        double baseDamage = (this.attack * SPECIAL_MULTIPLIER) - (target.getDefense() * DEFENSE_FACTOR);
        if (baseDamage < 1.0) {
            baseDamage = 1.0;
        }

        double typeMult = getTypeMultiplier(target);
        boolean isCrit = Math.random() < CRIT_CHANCE;
        double critMult = isCrit ? CRIT_MULTIPLIER : 1.0;

        int damage = (int) Math.round(baseDamage * typeMult * critMult);
        if (damage < 1) {
            damage = 1;
        }

        target.takeDamage(damage);

        totalAttacksLaunched++;
        if (isCrit) {
            totalCriticalHits++;
        }

        StringBuilder log = new StringBuilder();
        log.append("  ").append(BOLD).append(getTypeColor()).append(this.name).append(RESET)
           .append(" unleashes ").append(BOLD).append(getTypeColor()).append(getSpecialMoveName()).append(RESET)
           .append(" on ").append(BOLD).append(target.getTypeColor()).append(target.getName()).append(RESET)
           .append(" for ").append(BOLD).append(BRIGHT_RED).append(damage).append(" DMG").append(RESET).append("!");

        String effText = formatEffectiveness(typeMult);
        if (!effText.isEmpty()) {
            log.append(" ").append(effText);
        }
        if (isCrit) {
            log.append(" ").append(BOLD).append(BRIGHT_YELLOW).append("CRITICAL HIT! (1.5x)").append(RESET);
        }
        log.append(" ").append(YELLOW).append("[-").append(this.specialCost).append(" ENG]").append(RESET);

        System.out.println(log.toString());
        return true;
    }

    // Reduces HP safely without dropping below 0
    public void takeDamage(int amount) {
        if (amount <= 0) {
            return;
        }
        this.hp -= amount;
        if (this.hp < 0) {
            this.hp = 0;
        }
    }

    // Restores HP safely without exceeding maxHp; returns actual HP restored
    public int heal(int amount) {
        if (amount <= 0 || this.hp <= 0) {
            return 0;
        }
        int hpBefore = this.hp;
        this.hp += amount;
        if (this.hp > this.maxHp) {
            this.hp = this.maxHp;
        }
        return this.hp - hpBefore;
    }

    // Instance getters
    public String getName() {
        return this.name;
    }

    public String getType() {
        return this.type;
    }

    public int getHp() {
        return this.hp;
    }

    public int getMaxHp() {
        return this.maxHp;
    }

    public int getAttack() {
        return this.attack;
    }

    public int getDefense() {
        return this.defense;
    }

    public int getEnergy() {
        return this.energy;
    }

    public int getMaxEnergy() {
        return this.maxEnergy;
    }

    public int getSpecialCost() {
        return this.specialCost;
    }

    // Validating setters
    public void setHp(int hp) {
        if (hp < 0) {
            this.hp = 0;
        } else if (hp > this.maxHp) {
            this.hp = this.maxHp;
        } else {
            this.hp = hp;
        }
    }

    public void setAttack(int attack) {
        if (attack > 0) {
            this.attack = attack;
        }
    }

    public void setDefense(int defense) {
        if (defense >= 0) {
            this.defense = defense;
        }
    }

    public void setEnergy(int energy) {
        if (energy < 0) {
            this.energy = 0;
        } else if (energy > this.maxEnergy) {
            this.energy = this.maxEnergy;
        } else {
            this.energy = energy;
        }
    }

    // Static getters for post-match telemetry
    public static int getTotalAttacksLaunched() {
        return totalAttacksLaunched;
    }

    public static int getTotalCriticalHits() {
        return totalCriticalHits;
    }
}
