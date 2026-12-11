package pl.gameoflife.simulation;

/**
 * Obserwator symulacji (wzorzec Obserwator).
 * <p>
 * Metody mają puste implementacje domyślne, więc klasa nasłuchująca
 * nadpisuje tylko te zdarzenia, które ją interesują.
 *
 * @author Drobnik, Karpowicz
 */
public interface SimulationListener {

    /** Zmieniła się zawartość planszy (edycja, wyczyszczenie, losowanie, zmiana rozmiaru). */
    default void boardChanged(Simulation simulation) {
    }

    /** Symulacja wykonała krok — powstało nowe pokolenie. */
    default void generationAdvanced(Simulation simulation) {
    }

    /** Zmieniono regułę, topologię lub sąsiedztwo. */
    default void settingsChanged(Simulation simulation) {
    }
}
