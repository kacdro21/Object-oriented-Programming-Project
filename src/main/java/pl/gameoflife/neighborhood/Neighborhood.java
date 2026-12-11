package pl.gameoflife.neighborhood;

import pl.gameoflife.model.Position;

import java.util.List;

/**
 * Sąsiedztwo komórki — zbiór przesunięć względem komórki, pod którymi leżą jej sąsiedzi
 * (wzorzec Strategia).
 *
 * @author Drobnik, Karpowicz
 */
public interface Neighborhood {

    /** Przesunięcia do sąsiadów, bez samej komórki (0, 0). */
    List<Position> getOffsets();

    String getName();

    default int size() {
        return getOffsets().size();
    }
}
