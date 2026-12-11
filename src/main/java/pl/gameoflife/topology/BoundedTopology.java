package pl.gameoflife.topology;

/**
 * Plansza ograniczona — wszystko poza krawędzią traktowane jest jako martwe.
 *
 * @author Drobnik, Karpowicz
 */
public class BoundedTopology extends AbstractTopology {

    public BoundedTopology() {
        super("Ograniczona");
    }

    @Override
    protected boolean wrapsHorizontally() {
        return false;
    }

    @Override
    protected boolean wrapsVertically() {
        return false;
    }
}
