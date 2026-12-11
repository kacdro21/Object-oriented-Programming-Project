package pl.gameoflife.model;

/**
 * Niezmienny obiekt wartości opisujący położenie komórki (lub przesunięcie) na planszy.
 *
 * @param x kolumna
 * @param y wiersz
 *
 * @author Drobnik, Karpowicz
 */
public record Position(int x, int y) {

    /** Zwraca nową pozycję przesuniętą o podany wektor. */
    public Position translate(int dx, int dy) {
        return new Position(x + dx, y + dy);
    }

    /** Zwraca nową pozycję przesuniętą o inną pozycję traktowaną jak wektor. */
    public Position plus(Position offset) {
        return translate(offset.x, offset.y);
    }
}
