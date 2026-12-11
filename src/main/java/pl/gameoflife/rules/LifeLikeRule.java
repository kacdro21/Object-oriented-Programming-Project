package pl.gameoflife.rules;

import java.util.Arrays;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Reguła z rodziny "Life-like" zapisywana w notacji B/S (Birth/Survival).
 * <p>
 * Przykład: {@code B3/S23} — martwa komórka ożywa przy dokładnie 3 sąsiadach,
 * a żywa przeżywa przy 2 lub 3 sąsiadach. To klasyczna gra w życie Conwaya.
 *
 * @author Drobnik, Karpowicz
 */
public final class LifeLikeRule implements Rule {

    /** Maksymalna liczba sąsiadów w sąsiedztwie Moore'a. */
    public static final int MAX_NEIGHBOURS = 8;

    private static final Pattern BS = Pattern.compile("^B([0-8]*)/S([0-8]*)$");
    private static final Pattern SB = Pattern.compile("^S([0-8]*)/B([0-8]*)$");

    private final String name;
    private final boolean[] birth = new boolean[MAX_NEIGHBOURS + 1];
    private final boolean[] survival = new boolean[MAX_NEIGHBOURS + 1];

    private LifeLikeRule(String name, String birthDigits, String survivalDigits) {
        this.name = name;
        fill(birth, birthDigits);
        fill(survival, survivalDigits);
    }

    /**
     * Metoda wytwórcza tworząca regułę z zapisu tekstowego.
     * Akceptowane formy: {@code B3/S23}, {@code b3/s23}, {@code S23/B3}.
     *
     * @throws IllegalArgumentException gdy zapis jest niepoprawny
     */
    public static LifeLikeRule parse(String name, String notation) {
        if (notation == null) {
            throw new IllegalArgumentException("Brak zapisu reguły");
        }
        String n = notation.trim().toUpperCase(Locale.ROOT).replace(" ", "");
        Matcher m = BS.matcher(n);
        if (m.matches()) {
            return new LifeLikeRule(name, m.group(1), m.group(2));
        }
        m = SB.matcher(n);
        if (m.matches()) {
            return new LifeLikeRule(name, m.group(2), m.group(1));
        }
        throw new IllegalArgumentException("Niepoprawny zapis reguły: \"" + notation + "\" (oczekiwano np. B3/S23)");
    }

    /** Tworzy regułę, której nazwą jest jej zapis (reguła użytkownika). */
    public static LifeLikeRule parse(String notation) {
        LifeLikeRule tmp = parse("", notation);
        return new LifeLikeRule(tmp.getNotation(), digits(tmp.birth), digits(tmp.survival));
    }

    private static void fill(boolean[] target, String digits) {
        for (char c : digits.toCharArray()) {
            target[c - '0'] = true;
        }
    }

    private static String digits(boolean[] table) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < table.length; i++) {
            if (table[i]) {
                sb.append(i);
            }
        }
        return sb.toString();
    }

    @Override
    public boolean nextState(boolean alive, int aliveNeighbours) {
        if (aliveNeighbours < 0 || aliveNeighbours > MAX_NEIGHBOURS) {
            return false;
        }
        return alive ? survival[aliveNeighbours] : birth[aliveNeighbours];
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public String getNotation() {
        return "B" + digits(birth) + "/S" + digits(survival);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof LifeLikeRule other)) {
            return false;
        }
        return Arrays.equals(birth, other.birth) && Arrays.equals(survival, other.survival);
    }

    @Override
    public int hashCode() {
        return 31 * Arrays.hashCode(birth) + Arrays.hashCode(survival);
    }

    @Override
    public String toString() {
        return name.equals(getNotation()) ? name : name + " (" + getNotation() + ")";
    }
}
