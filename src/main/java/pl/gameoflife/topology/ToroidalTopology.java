package pl.gameoflife.topology;

/**
 * Torus — plansza zawijana w obu osiach. Obiekt wychodzący prawą krawędzią
 * wraca lewą, a wychodzący dołem wraca górą.
 *
 * @author Drobnik, Karpowicz
 */
public class ToroidalTopology extends AbstractTopology {

    public ToroidalTopology() {
        super("Torus");
    }

    @Override
    protected boolean wrapsHorizontally() {
        return true;
    }

    @Override
    protected boolean wrapsVertically() {
        return true;
    }
}
