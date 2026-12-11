package pl.gameoflife.simulation;

import org.junit.Test;
import pl.gameoflife.model.Board;
import pl.gameoflife.model.Position;
import pl.gameoflife.neighborhood.MooreNeighborhood;
import pl.gameoflife.neighborhood.VonNeumannNeighborhood;
import pl.gameoflife.pattern.Pattern;
import pl.gameoflife.pattern.PatternLibrary;
import pl.gameoflife.rules.RuleLibrary;
import pl.gameoflife.topology.BoundedTopology;
import pl.gameoflife.topology.ToroidalTopology;

import java.util.HashSet;
import java.util.Random;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class SimulationTest {

    private static Simulation bounded(int w, int h) {
        return new Simulation(new Board(w, h), RuleLibrary.CONWAY, new BoundedTopology(), new MooreNeighborhood());
    }

    private static Set<Position> alive(Simulation s) {
        Set<Position> set = new HashSet<>();
        for (int y = 0; y < s.getBoard().getHeight(); y++) {
            for (int x = 0; x < s.getBoard().getWidth(); x++) {
                if (s.getBoard().isAlive(x, y)) {
                    set.add(new Position(x, y));
                }
            }
        }
        return set;
    }

    private static Set<Position> shifted(Set<Position> cells, int dx, int dy) {
        Set<Position> set = new HashSet<>();
        cells.forEach(p -> set.add(p.translate(dx, dy)));
        return set;
    }

    @Test
    public void blockIsStillLife() {
        Simulation s = bounded(6, 6);
        s.placePattern(PatternLibrary.BLOCK, 2, 2);
        Board before = s.snapshot();
        assertFalse("blok nie powinien się zmienić", s.step());
        assertEquals(before, s.snapshot());
    }

    @Test
    public void blinkerHasPeriodTwo() {
        Simulation s = bounded(5, 5);
        s.placePattern(PatternLibrary.BLINKER, 1, 2);
        Board start = s.snapshot();
        assertTrue(s.step());
        assertNotEquals(start, s.snapshot());
        assertTrue(s.getBoard().isAlive(2, 1));
        assertTrue(s.getBoard().isAlive(2, 3));
        s.step();
        assertEquals(start, s.snapshot());
        assertEquals(2, s.getGeneration());
    }

    @Test
    public void pulsarHasPeriodThree() {
        Simulation s = bounded(20, 20);
        s.placePattern(PatternLibrary.PULSAR, 3, 3);
        Board start = s.snapshot();
        s.step(3);
        assertEquals(start, s.snapshot());
    }

    @Test
    public void pentadecathlonHasPeriodFifteen() {
        Simulation s = bounded(20, 20);
        s.placePattern(PatternLibrary.PENTADECATHLON, 5, 8);
        Board start = s.snapshot();
        s.step(5);
        assertNotEquals(start, s.snapshot());
        s.step(10);
        assertEquals(start, s.snapshot());
    }

    @Test
    public void spaceshipsMoveAfterFourGenerations() {
        assertSpaceship(PatternLibrary.GLIDER, 1, 1);
        assertSpaceship(PatternLibrary.LWSS, -2, 0);
        assertSpaceship(PatternLibrary.MWSS, 2, 0);
    }

    private void assertSpaceship(Pattern ship, int dx, int dy) {
        Simulation s = bounded(30, 30);
        s.placePattern(ship, 12, 12);
        Set<Position> start = alive(s);
        s.step(4);
        assertEquals(ship.getName(), shifted(start, dx, dy), alive(s));
    }

    @Test
    public void gliderWrapsAroundTorus() {
        Simulation s = new Simulation(8, 8); // domyślnie torus
        s.placePattern(PatternLibrary.GLIDER, 0, 0);
        Board start = s.snapshot();
        s.step(4 * 8); // 8 przesunięć po skosie = pełne okrążenie
        assertEquals(start, s.snapshot());
    }

    @Test
    public void gliderDiesOnBoundedEdge() {
        Simulation s = bounded(8, 8);
        s.placePattern(PatternLibrary.GLIDER, 0, 0);
        s.step(60);
        // szybowiec zderza się z krawędzią i zamienia w blok
        assertEquals(4, s.getPopulation());
    }

    @Test
    public void gosperGunProducesGliders() {
        Simulation s = bounded(60, 40);
        s.placePattern(PatternLibrary.GOSPER_GLIDER_GUN, 1, 1);
        int start = s.getPopulation();
        s.step(30);
        assertEquals("po 30 pokoleniach dochodzi 1 szybowiec", start + 5, s.getPopulation());
    }

    @Test
    public void neighbourCountDependsOnNeighborhood() {
        Simulation s = bounded(3, 3);
        s.setCell(0, 0, true);
        s.setCell(1, 0, true);
        assertEquals(2, s.countAliveNeighbours(1, 1));
        s.setNeighborhood(new VonNeumannNeighborhood());
        assertEquals(1, s.countAliveNeighbours(1, 1));
    }

    @Test
    public void patternIsWrappedOnTorusAndClippedWhenBounded() {
        Simulation torus = new Simulation(5, 5);
        torus.placePattern(PatternLibrary.BLOCK, 4, 4);
        assertEquals(4, torus.getPopulation());
        assertTrue(torus.getBoard().isAlive(0, 0));

        Simulation box = bounded(5, 5);
        box.setTopology(new BoundedTopology());
        box.placePattern(PatternLibrary.BLOCK, 4, 4);
        assertEquals(1, box.getPopulation());
    }

    @Test
    public void highLifeReplicatorDiffersFromConway() {
        Simulation conway = bounded(20, 20);
        Simulation high = bounded(20, 20);
        high.setRule(RuleLibrary.HIGH_LIFE);
        Random r1 = new Random(42);
        Random r2 = new Random(42);
        conway.randomize(0.4, r1);
        high.randomize(0.4, r2);
        assertEquals(conway.snapshot(), high.snapshot());
        conway.step(5);
        high.step(5);
        assertNotEquals(conway.snapshot(), high.snapshot());
    }

    @Test
    public void clearResetsGeneration() {
        Simulation s = new Simulation(10, 10);
        s.placePattern(PatternLibrary.GLIDER, 2, 2);
        s.step(3);
        s.clear();
        assertEquals(0, s.getGeneration());
        assertEquals(0, s.getPopulation());
    }

    @Test
    public void resizeKeepsCells() {
        Simulation s = new Simulation(10, 10);
        s.setCell(1, 1, true);
        s.resize(20, 15);
        assertEquals(20, s.getBoard().getWidth());
        assertTrue(s.getBoard().isAlive(1, 1));
        s.step(); // bufor ma właściwy rozmiar
    }

    @Test
    public void listenersAreNotified() {
        Simulation s = new Simulation(5, 5);
        AtomicInteger boardEvents = new AtomicInteger();
        AtomicInteger stepEvents = new AtomicInteger();
        AtomicInteger settingsEvents = new AtomicInteger();
        s.addListener(new SimulationListener() {
            @Override
            public void boardChanged(Simulation sim) {
                boardEvents.incrementAndGet();
            }

            @Override
            public void generationAdvanced(Simulation sim) {
                stepEvents.incrementAndGet();
            }

            @Override
            public void settingsChanged(Simulation sim) {
                settingsEvents.incrementAndGet();
            }
        });
        s.setCell(1, 1, true);
        s.setCell(1, 1, true); // bez zmiany — brak zdarzenia
        s.step();
        s.setRule(RuleLibrary.SEEDS);
        assertEquals(1, boardEvents.get());
        assertEquals(1, stepEvents.get());
        assertEquals(1, settingsEvents.get());
    }
}
