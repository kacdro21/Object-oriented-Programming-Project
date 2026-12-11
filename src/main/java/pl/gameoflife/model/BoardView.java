package pl.gameoflife.model;

/**
 * Widok planszy tylko do odczytu.
 * <p>
 * Dzięki temu interfejsowi warstwa prezentacji (GUI) może rysować planszę,
 * ale nie może jej zmieniać z pominięciem silnika symulacji (hermetyzacja).
 *
 * @author Drobnik, Karpowicz
 */
public interface BoardView {

    int getWidth();

    int getHeight();

    /** Czy komórka (x, y) jest żywa. */
    boolean isAlive(int x, int y);

    /** Czy punkt leży wewnątrz planszy. */
    default boolean contains(int x, int y) {
        return x >= 0 && y >= 0 && x < getWidth() && y < getHeight();
    }

    default boolean isAlive(Position p) {
        return isAlive(p.x(), p.y());
    }

    /** Liczba żywych komórek (populacja). */
    int countAlive();
}
