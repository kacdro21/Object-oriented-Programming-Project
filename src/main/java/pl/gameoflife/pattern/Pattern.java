package pl.gameoflife.pattern;

import pl.gameoflife.model.Position;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.function.UnaryOperator;

/**
 * Wzór — niezmienny zbiór żywych komórek, który można wstawić na planszę.
 * <p>
 * Operacje {@link #rotateClockwise()} i {@link #flipHorizontal()} nie zmieniają
 * obiektu, tylko zwracają nowy wzór (obiekt niezmienny / immutable).
 * Komórki są zawsze znormalizowane tak, aby najmniejsze współrzędne wynosiły 0.
 *
 * @author Drobnik, Karpowicz
 */
public final class Pattern {

    private static final Comparator<Position> ORDER =
            Comparator.comparingInt(Position::y).thenComparingInt(Position::x);

    private final String name;
    private final PatternCategory category;
    private final String description;
    private final List<Position> cells;
    private final int width;
    private final int height;

    public Pattern(String name, PatternCategory category, String description, List<Position> cells) {
        if (cells == null || cells.isEmpty()) {
            throw new IllegalArgumentException("Wzór \"" + name + "\" nie ma żadnych komórek");
        }
        this.name = Objects.requireNonNull(name);
        this.category = Objects.requireNonNull(category);
        this.description = description == null ? "" : description;

        int minX = cells.stream().mapToInt(Position::x).min().orElse(0);
        int minY = cells.stream().mapToInt(Position::y).min().orElse(0);
        List<Position> normalized = new ArrayList<>(cells.stream()
                .map(p -> p.translate(-minX, -minY))
                .distinct()
                .toList());
        normalized.sort(ORDER);
        this.cells = List.copyOf(normalized);
        this.width = this.cells.stream().mapToInt(Position::x).max().orElse(0) + 1;
        this.height = this.cells.stream().mapToInt(Position::y).max().orElse(0) + 1;
    }

    /**
     * Metoda wytwórcza: buduje wzór z zapisu tekstowego w formacie "plaintext",
     * gdzie {@code O} (lub {@code *}) oznacza żywą komórkę, a {@code .} martwą.
     */
    public static Pattern fromPlaintext(String name, PatternCategory category, String description, String... rows) {
        List<Position> cells = new ArrayList<>();
        for (int y = 0; y < rows.length; y++) {
            String row = rows[y];
            for (int x = 0; x < row.length(); x++) {
                char c = row.charAt(x);
                if (c == 'O' || c == '*') {
                    cells.add(new Position(x, y));
                } else if (c != '.') {
                    throw new IllegalArgumentException("Niedozwolony znak '" + c + "' we wzorze " + name);
                }
            }
        }
        return new Pattern(name, category, description, cells);
    }

    /** Zwraca wzór obrócony o 90° zgodnie z ruchem wskazówek zegara. */
    public Pattern rotateClockwise() {
        return transform(p -> new Position(height - 1 - p.y(), p.x()));
    }

    /** Zwraca wzór odbity w poziomie (lustro lewo-prawo). */
    public Pattern flipHorizontal() {
        return transform(p -> new Position(width - 1 - p.x(), p.y()));
    }

    private Pattern transform(UnaryOperator<Position> f) {
        return new Pattern(name, category, description, cells.stream().map(f).toList());
    }

    public String getName() {
        return name;
    }

    public PatternCategory getCategory() {
        return category;
    }

    public String getDescription() {
        return description;
    }

    /** Żywe komórki wzoru (lista niemodyfikowalna). */
    public List<Position> getCells() {
        return cells;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    /** Czy oba wzory mają dokładnie ten sam kształt (niezależnie od nazwy). */
    public boolean hasSameShape(Pattern other) {
        return cells.equals(other.cells);
    }

    @Override
    public String toString() {
        return name;
    }
}
