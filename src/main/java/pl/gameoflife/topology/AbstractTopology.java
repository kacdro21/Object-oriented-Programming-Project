package pl.gameoflife.topology;

import pl.gameoflife.model.Position;

/**
 * Klasa bazowa topologii (wzorzec Metoda Szablonowa).
 * <p>
 * Algorytm {@link #resolve} jest wspólny: najpierw każda oś jest osobno zawijana
 * lub sprawdzana, a następnie budowana jest pozycja. Klasy pochodne decydują tylko,
 * czy dana oś jest zawijana.
 *
 * @author Drobnik, Karpowicz
 */
public abstract class AbstractTopology implements Topology {

    private final String name;

    protected AbstractTopology(String name) {
        this.name = name;
    }

    /** Czy oś pozioma (X) jest zawijana. */
    protected abstract boolean wrapsHorizontally();

    /** Czy oś pionowa (Y) jest zawijana. */
    protected abstract boolean wrapsVertically();

    @Override
    public final Position resolve(int x, int y, int width, int height) {
        int rx = resolveAxis(x, width, wrapsHorizontally());
        int ry = resolveAxis(y, height, wrapsVertically());
        if (rx < 0 || ry < 0) {
            return null;
        }
        return new Position(rx, ry);
    }

    private static int resolveAxis(int value, int size, boolean wrap) {
        if (wrap) {
            return Math.floorMod(value, size);
        }
        return (value >= 0 && value < size) ? value : -1;
    }

    @Override
    public final String getName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}
