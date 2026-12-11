package pl.gameoflife.simulation;

import pl.gameoflife.model.Board;
import pl.gameoflife.model.BoardView;
import pl.gameoflife.model.Position;
import pl.gameoflife.neighborhood.MooreNeighborhood;
import pl.gameoflife.neighborhood.Neighborhood;
import pl.gameoflife.pattern.Pattern;
import pl.gameoflife.rules.Rule;
import pl.gameoflife.rules.RuleLibrary;
import pl.gameoflife.topology.ToroidalTopology;
import pl.gameoflife.topology.Topology;

import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Silnik gry w życie.
 * <p>
 * Łączy planszę z trzema wymiennymi strategiami: regułą ({@link Rule}),
 * topologią ({@link Topology}) i sąsiedztwem ({@link Neighborhood}).
 * Jest jedynym miejscem, przez które można zmieniać planszę, i powiadamia
 * zarejestrowanych obserwatorów o każdej zmianie.
 * <p>
 * Klasa nie zależy od Swinga — ten sam model mógłby obsługiwać aplikację
 * konsolową albo webową.
 *
 * @author Drobnik, Karpowicz
 */
public class Simulation {

    private Board board;
    private Board buffer;
    private Rule rule;
    private Topology topology;
    private Neighborhood neighborhood;
    private long generation;

    private final List<SimulationListener> listeners = new CopyOnWriteArrayList<>();

    /** Tworzy symulację z klasycznymi ustawieniami: Conway, torus, sąsiedztwo Moore'a. */
    public Simulation(int width, int height) {
        this(new Board(width, height), RuleLibrary.CONWAY, new ToroidalTopology(), new MooreNeighborhood());
    }

    public Simulation(Board board, Rule rule, Topology topology, Neighborhood neighborhood) {
        this.board = Objects.requireNonNull(board);
        this.buffer = new Board(board.getWidth(), board.getHeight());
        this.rule = Objects.requireNonNull(rule);
        this.topology = Objects.requireNonNull(topology);
        this.neighborhood = Objects.requireNonNull(neighborhood);
    }

    // ------------------------------------------------------------------ ewolucja

    /**
     * Oblicza następne pokolenie.
     * <p>
     * Nowy stan zapisywany jest do osobnego bufora, żeby zmiany w trakcie obliczeń
     * nie wpływały na liczenie sąsiadów pozostałych komórek. Po zakończeniu
     * plansza i bufor zamieniają się miejscami.
     *
     * @return {@code true}, jeśli którakolwiek komórka zmieniła stan
     */
    public boolean step() {
        boolean changed = false;
        int w = board.getWidth();
        int h = board.getHeight();
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                boolean alive = board.isAlive(x, y);
                boolean next = rule.nextState(alive, countAliveNeighbours(x, y));
                buffer.setAlive(x, y, next);
                changed |= (next != alive);
            }
        }
        Board tmp = board;
        board = buffer;
        buffer = tmp;
        generation++;
        listeners.forEach(l -> l.generationAdvanced(this));
        return changed;
    }

    /** Wykonuje podaną liczbę kroków. */
    public void step(int count) {
        for (int i = 0; i < count; i++) {
            step();
        }
    }

    /** Liczy żywych sąsiadów komórki (x, y) zgodnie z bieżącym sąsiedztwem i topologią. */
    public int countAliveNeighbours(int x, int y) {
        int w = board.getWidth();
        int h = board.getHeight();
        int count = 0;
        for (Position offset : neighborhood.getOffsets()) {
            Position p = topology.resolve(x + offset.x(), y + offset.y(), w, h);
            // na małym torusie sąsiad może "zawinąć się" z powrotem na samą komórkę
            if (p != null && !(p.x() == x && p.y() == y) && board.isAlive(p)) {
                count++;
            }
        }
        return count;
    }

    // ------------------------------------------------------------------ edycja planszy

    public void setCell(int x, int y, boolean alive) {
        if (board.contains(x, y) && board.isAlive(x, y) != alive) {
            board.setAlive(x, y, alive);
            fireBoardChanged();
        }
    }

    public void toggleCell(int x, int y) {
        if (board.contains(x, y)) {
            board.toggle(x, y);
            fireBoardChanged();
        }
    }

    /**
     * Wstawia wzór tak, by jego lewy górny róg znalazł się w (x, y).
     * Komórki wychodzące poza planszę są zawijane albo pomijane — zależnie od topologii.
     */
    public void placePattern(Pattern pattern, int x, int y) {
        for (Position cell : pattern.getCells()) {
            Position p = topology.resolve(x + cell.x(), y + cell.y(), board.getWidth(), board.getHeight());
            if (p != null) {
                board.setAlive(p, true);
            }
        }
        fireBoardChanged();
    }

    /** Czyści planszę i zeruje licznik pokoleń. */
    public void clear() {
        board.clear();
        generation = 0;
        fireBoardChanged();
    }

    /**
     * Wypełnia planszę losowo.
     *
     * @param density prawdopodobieństwo, że komórka będzie żywa (0..1)
     */
    public void randomize(double density, Random random) {
        if (density < 0 || density > 1) {
            throw new IllegalArgumentException("Gęstość musi być z przedziału 0..1");
        }
        for (int y = 0; y < board.getHeight(); y++) {
            for (int x = 0; x < board.getWidth(); x++) {
                board.setAlive(x, y, random.nextDouble() < density);
            }
        }
        generation = 0;
        fireBoardChanged();
    }

    /** Zmienia rozmiar planszy, zachowując komórki z lewego górnego rogu. */
    public void resize(int width, int height) {
        board = board.resized(width, height);
        buffer = new Board(width, height);
        fireBoardChanged();
    }

    // ------------------------------------------------------------------ ustawienia

    public void setRule(Rule rule) {
        this.rule = Objects.requireNonNull(rule);
        fireSettingsChanged();
    }

    public void setTopology(Topology topology) {
        this.topology = Objects.requireNonNull(topology);
        fireSettingsChanged();
    }

    public void setNeighborhood(Neighborhood neighborhood) {
        this.neighborhood = Objects.requireNonNull(neighborhood);
        fireSettingsChanged();
    }

    public Rule getRule() {
        return rule;
    }

    public Topology getTopology() {
        return topology;
    }

    public Neighborhood getNeighborhood() {
        return neighborhood;
    }

    /** Plansza tylko do odczytu — zmiany możliwe wyłącznie przez metody symulacji. */
    public BoardView getBoard() {
        return board;
    }

    /** Kopia bieżącej planszy (np. do testów lub zapisu stanu). */
    public Board snapshot() {
        return board.copy();
    }

    public long getGeneration() {
        return generation;
    }

    public int getPopulation() {
        return board.countAlive();
    }

    // ------------------------------------------------------------------ obserwatorzy

    public void addListener(SimulationListener listener) {
        listeners.add(Objects.requireNonNull(listener));
    }

    public void removeListener(SimulationListener listener) {
        listeners.remove(listener);
    }

    private void fireBoardChanged() {
        listeners.forEach(l -> l.boardChanged(this));
    }

    private void fireSettingsChanged() {
        listeners.forEach(l -> l.settingsChanged(this));
    }
}
