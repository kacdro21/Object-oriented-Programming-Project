package pl.gameoflife.topology;

import pl.gameoflife.model.Position;

/**
 * Topologia planszy — określa, co dzieje się na jej krawędziach (wzorzec Strategia).
 *
 * @author Drobnik, Karpowicz
 */
public interface Topology {

    /**
     * Przekształca dowolne współrzędne na pozycję na planszy.
     *
     * @return pozycję wewnątrz planszy albo {@code null}, gdy punkt leży poza planszą
     *         i topologia go nie zawija
     */
    Position resolve(int x, int y, int width, int height);

    String getName();
}
