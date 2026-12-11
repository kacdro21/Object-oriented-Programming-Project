package pl.gameoflife.console;

import pl.gameoflife.model.BoardView;
import pl.gameoflife.simulation.Simulation;

/**
 * Zamienia stan symulacji na tekst, który można wypisać w konsoli.
 * Żywa komórka to {@code O}, martwa to {@code .}.
 *
 * @author Drobnik, Karpowicz
 */
public class ConsoleRenderer {

    private final char alive;
    private final char dead;

    public ConsoleRenderer() {
        this('O', '.');
    }

    public ConsoleRenderer(char alive, char dead) {
        this.alive = alive;
        this.dead = dead;
    }

    /** Sama plansza, wiersz po wierszu. */
    public String renderBoard(BoardView board) {
        StringBuilder sb = new StringBuilder();
        for (int y = 0; y < board.getHeight(); y++) {
            for (int x = 0; x < board.getWidth(); x++) {
                sb.append(board.isAlive(x, y) ? alive : dead);
            }
            sb.append(System.lineSeparator());
        }
        return sb.toString();
    }

    /** Nagłówek z numerem pokolenia, populacją i ustawieniami, a pod nim plansza. */
    public String render(Simulation simulation) {
        return "Pokolenie: " + simulation.getGeneration()
                + " | Populacja: " + simulation.getPopulation()
                + " | " + simulation.getRule().getNotation()
                + " | " + simulation.getTopology().getName()
                + System.lineSeparator()
                + renderBoard(simulation.getBoard());
    }
}
