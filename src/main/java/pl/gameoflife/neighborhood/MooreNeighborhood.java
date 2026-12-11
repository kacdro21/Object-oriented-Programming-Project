package pl.gameoflife.neighborhood;

import pl.gameoflife.model.Position;

import java.util.ArrayList;
import java.util.List;

/**
 * Sąsiedztwo Moore'a — 8 komórek dookoła (również po skosie).
 * To sąsiedztwo używane w klasycznej grze w życie.
 *
 * @author Drobnik, Karpowicz
 */
public class MooreNeighborhood extends AbstractNeighborhood {

    public MooreNeighborhood() {
        super("Moore'a", buildOffsets());
    }

    private static List<Position> buildOffsets() {
        List<Position> list = new ArrayList<>();
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                if (dx != 0 || dy != 0) {
                    list.add(new Position(dx, dy));
                }
            }
        }
        return list;
    }
}
