package pl.gameoflife.pattern;

/**
 * Kategorie wzorów występujących w grze w życie.
 *
 * @author Drobnik, Karpowicz
 */
public enum PatternCategory {
    STILL_LIFE("Stałe"),
    OSCILLATOR("Oscylatory"),
    SPACESHIP("Statki"),
    METHUSELAH("Matuzalemy"),
    GUN("Działa");

    private final String displayName;

    PatternCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    @Override
    public String toString() {
        return displayName;
    }
}
