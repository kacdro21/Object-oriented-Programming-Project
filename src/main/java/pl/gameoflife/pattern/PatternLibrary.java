package pl.gameoflife.pattern;

import java.util.List;
import java.util.Optional;

import static pl.gameoflife.pattern.PatternCategory.GUN;
import static pl.gameoflife.pattern.PatternCategory.METHUSELAH;
import static pl.gameoflife.pattern.PatternCategory.OSCILLATOR;
import static pl.gameoflife.pattern.PatternCategory.SPACESHIP;
import static pl.gameoflife.pattern.PatternCategory.STILL_LIFE;

/**
 * Biblioteka gotowych, znanych wzorów gry w życie.
 *
 * @author Drobnik, Karpowicz
 */
public final class PatternLibrary {

    public static final Pattern BLOCK = Pattern.fromPlaintext("Blok", STILL_LIFE,
            "Najprostsza struktura stała.",
            "OO",
            "OO");

    public static final Pattern BEEHIVE = Pattern.fromPlaintext("Ul", STILL_LIFE,
            "Stała struktura z 6 komórek.",
            ".OO.",
            "O..O",
            ".OO.");

    public static final Pattern LOAF = Pattern.fromPlaintext("Bochenek", STILL_LIFE,
            "Stała struktura z 7 komórek.",
            ".OO.",
            "O..O",
            ".O.O",
            "..O.");

    public static final Pattern BOAT = Pattern.fromPlaintext("Łódka", STILL_LIFE,
            "Stała struktura z 5 komórek.",
            "OO.",
            "O.O",
            ".O.");

    public static final Pattern BLINKER = Pattern.fromPlaintext("Blinker", OSCILLATOR,
            "Oscylator o okresie 2.",
            "OOO");

    public static final Pattern TOAD = Pattern.fromPlaintext("Ropucha", OSCILLATOR,
            "Oscylator o okresie 2.",
            ".OOO",
            "OOO.");

    public static final Pattern BEACON = Pattern.fromPlaintext("Latarnia", OSCILLATOR,
            "Oscylator o okresie 2.",
            "OO..",
            "OO..",
            "..OO",
            "..OO");

    public static final Pattern PULSAR = Pattern.fromPlaintext("Pulsar", OSCILLATOR,
            "Oscylator o okresie 3.",
            "..OOO...OOO..",
            ".............",
            "O....O.O....O",
            "O....O.O....O",
            "O....O.O....O",
            "..OOO...OOO..",
            ".............",
            "..OOO...OOO..",
            "O....O.O....O",
            "O....O.O....O",
            "O....O.O....O",
            ".............",
            "..OOO...OOO..");

    public static final Pattern PENTADECATHLON = Pattern.fromPlaintext("Pentadekatlon", OSCILLATOR,
            "Oscylator o okresie 15.",
            "..O....O..",
            "OO.OOOO.OO",
            "..O....O..");

    public static final Pattern GLIDER = Pattern.fromPlaintext("Szybowiec", SPACESHIP,
            "Przesuwa się o 1 pole po skosie co 4 pokolenia.",
            ".O.",
            "..O",
            "OOO");

    public static final Pattern LWSS = Pattern.fromPlaintext("Lekki statek (LWSS)", SPACESHIP,
            "Przesuwa się o 2 pola w poziomie co 4 pokolenia.",
            ".O..O",
            "O....",
            "O...O",
            "OOOO.");

    public static final Pattern MWSS = Pattern.fromPlaintext("Średni statek (MWSS)", SPACESHIP,
            "Przesuwa się o 2 pola w poziomie co 4 pokolenia.",
            "..O...",
            "O...O.",
            ".....O",
            "O....O",
            ".OOOOO");

    public static final Pattern R_PENTOMINO = Pattern.fromPlaintext("R-pentomino", METHUSELAH,
            "5 komórek, które stabilizują się dopiero po 1103 pokoleniach.",
            ".OO",
            "OO.",
            ".O.");

    public static final Pattern DIEHARD = Pattern.fromPlaintext("Diehard", METHUSELAH,
            "Znika całkowicie po 130 pokoleniach.",
            "......O.",
            "OO......",
            ".O...OOO");

    public static final Pattern ACORN = Pattern.fromPlaintext("Żołądź", METHUSELAH,
            "7 komórek, które rozrastają się przez 5206 pokoleń.",
            ".O.....",
            "...O...",
            "OO..OOO");

    public static final Pattern GOSPER_GLIDER_GUN = Pattern.fromPlaintext("Działo Gospera", GUN,
            "Wystrzeliwuje nowy szybowiec co 30 pokoleń.",
            "........................O...........",
            "......................O.O...........",
            "............OO......OO............OO",
            "...........O...O....OO............OO",
            "OO........O.....O...OO..............",
            "OO........O...O.OO....O.O...........",
            "..........O.....O.......O...........",
            "...........O...O....................",
            "............OO......................");

    private static final List<Pattern> ALL = List.of(
            BLOCK, BEEHIVE, LOAF, BOAT,
            BLINKER, TOAD, BEACON, PULSAR, PENTADECATHLON,
            GLIDER, LWSS, MWSS,
            R_PENTOMINO, DIEHARD, ACORN,
            GOSPER_GLIDER_GUN);

    private PatternLibrary() {
    }

    /** Wszystkie wzory, uporządkowane według kategorii. */
    public static List<Pattern> all() {
        return ALL;
    }

    /** Wzory z danej kategorii. */
    public static List<Pattern> byCategory(PatternCategory category) {
        return ALL.stream().filter(p -> p.getCategory() == category).toList();
    }

    /** Wyszukuje wzór po nazwie (bez rozróżniania wielkości liter). */
    public static Optional<Pattern> findByName(String name) {
        return ALL.stream().filter(p -> p.getName().equalsIgnoreCase(name)).findFirst();
    }
}
