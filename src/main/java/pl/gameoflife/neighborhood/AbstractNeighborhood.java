package pl.gameoflife.neighborhood;

import pl.gameoflife.model.Position;

import java.util.List;

/**
 * Klasa bazowa sąsiedztw — przechowuje nazwę i niemodyfikowalną listę przesunięć.
 * Klasy pochodne decydują jedynie o tym, które przesunięcia należą do sąsiedztwa.
 *
 * @author Drobnik, Karpowicz
 */
public abstract class AbstractNeighborhood implements Neighborhood {

    private final String name;
    private final List<Position> offsets;

    protected AbstractNeighborhood(String name, List<Position> offsets) {
        this.name = name;
        this.offsets = List.copyOf(offsets);
    }

    @Override
    public final List<Position> getOffsets() {
        return offsets;
    }

    @Override
    public final String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name + " (" + size() + ")";
    }
}
