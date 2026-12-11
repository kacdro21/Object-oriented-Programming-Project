package pl.gameoflife.neighborhood;

import pl.gameoflife.model.Position;

import java.util.List;

/**
 * Sąsiedztwo von Neumanna — 4 komórki stykające się bokiem (góra, dół, lewo, prawo).
 *
 * @author Drobnik, Karpowicz
 */
public class VonNeumannNeighborhood extends AbstractNeighborhood {

    public VonNeumannNeighborhood() {
        super("von Neumanna", List.of(
                new Position(0, -1),
                new Position(-1, 0),
                new Position(1, 0),
                new Position(0, 1)));
    }
}
