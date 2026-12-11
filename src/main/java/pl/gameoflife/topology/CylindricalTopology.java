package pl.gameoflife.topology;

/**
 * Walec — plansza zawijana tylko w poziomie; górna i dolna krawędź są ścianami.
 *
 * @author Drobnik, Karpowicz
 */
public class CylindricalTopology extends AbstractTopology {

    public CylindricalTopology() {
        super("Walec");
    }

    @Override
    protected boolean wrapsHorizontally() {
        return true;
    }

    @Override
    protected boolean wrapsVertically() {
        return false;
    }
}
