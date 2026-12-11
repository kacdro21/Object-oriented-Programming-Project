package pl.gameoflife.console;

import org.junit.Test;
import pl.gameoflife.model.Board;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class ConsoleRendererTest {

    private static final String NL = System.lineSeparator();

    @Test
    public void rendersAliveAndDeadCells() {
        Board b = new Board(3, 2);
        b.setAlive(0, 0, true);
        b.setAlive(2, 1, true);
        assertEquals("O.." + NL + "..O" + NL, new ConsoleRenderer().renderBoard(b));
    }

    @Test
    public void customCharacters() {
        Board b = new Board(2, 1);
        b.setAlive(1, 0, true);
        assertEquals("-#" + NL, new ConsoleRenderer('#', '-').renderBoard(b));
    }

    @Test
    public void headerContainsGenerationAndPopulation() {
        pl.gameoflife.simulation.Simulation s = new pl.gameoflife.simulation.Simulation(5, 5);
        s.setCell(1, 1, true);
        String text = new ConsoleRenderer().render(s);
        assertTrue(text.startsWith("Pokolenie: 0 | Populacja: 1 | B3/S23 | Torus"));
    }
}
