package pl.gameoflife.topology;

import org.junit.Test;
import pl.gameoflife.model.Position;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

public class TopologyTest {

    private static final int W = 10;
    private static final int H = 5;

    @Test
    public void insidePointsAreUnchanged() {
        for (Topology t : new Topology[]{new BoundedTopology(), new ToroidalTopology(), new CylindricalTopology()}) {
            assertEquals(new Position(3, 2), t.resolve(3, 2, W, H));
        }
    }

    @Test
    public void boundedRejectsOutsidePoints() {
        Topology t = new BoundedTopology();
        assertNull(t.resolve(-1, 0, W, H));
        assertNull(t.resolve(0, H, W, H));
    }

    @Test
    public void torusWrapsBothAxes() {
        Topology t = new ToroidalTopology();
        assertEquals(new Position(W - 1, 0), t.resolve(-1, 0, W, H));
        assertEquals(new Position(0, H - 1), t.resolve(W, -1, W, H));
        assertEquals(new Position(2, 1), t.resolve(2 + 3 * W, 1 + 2 * H, W, H));
    }

    @Test
    public void cylinderWrapsOnlyHorizontally() {
        Topology t = new CylindricalTopology();
        assertEquals(new Position(W - 1, 2), t.resolve(-1, 2, W, H));
        assertNull(t.resolve(2, -1, W, H));
    }
}
