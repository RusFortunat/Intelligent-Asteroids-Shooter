package root.intelligentasteroidsshooter.game;

/** Single-player difficulty levels; the labels match the buttons in choose-fighter.fxml. */
public enum Difficulty {
    NO_SWEAT("no sweat", 0.01, 0),
    SURVIVAL("survival", 0.05, 1),
    EXTREME("extreme", 0.1, 2);

    private final String label;
    private final double spawnChance;
    private final int extraAsteroidBoosts;

    Difficulty(String label, double spawnChance, int extraAsteroidBoosts) {
        this.label = label;
        this.spawnChance = spawnChance;
        this.extraAsteroidBoosts = extraAsteroidBoosts;
    }

    public String label() { return label; }

    public double spawnChance() { return spawnChance; }

    public int extraAsteroidBoosts() { return extraAsteroidBoosts; }

    public static Difficulty fromLabel(String label) {
        for (Difficulty d : values()) {
            if (d.label.equals(label)) return d;
        }
        throw new IllegalArgumentException("Unknown difficulty: " + label);
    }
}
