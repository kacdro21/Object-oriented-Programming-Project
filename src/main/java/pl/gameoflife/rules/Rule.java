package pl.gameoflife.rules;

/**
 * Reguła przejścia automatu komórkowego (wzorzec Strategia).
 * <p>
 * Silnik symulacji nie wie, jaka konkretnie reguła jest używana — pyta jedynie
 * o następny stan komórki na podstawie jej obecnego stanu i liczby żywych sąsiadów.
 *
 * @author Drobnik, Karpowicz
 */
public interface Rule {

    /**
     * Wyznacza stan komórki w następnym pokoleniu.
     *
     * @param alive          czy komórka jest teraz żywa
     * @param aliveNeighbours liczba żywych sąsiadów
     * @return czy komórka będzie żywa w następnym pokoleniu
     */
    boolean nextState(boolean alive, int aliveNeighbours);

    /** Nazwa czytelna dla użytkownika, np. "Conway". */
    String getName();

    /** Zapis reguły, np. "B3/S23". */
    String getNotation();
}
