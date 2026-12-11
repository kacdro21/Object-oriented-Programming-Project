package pl.gameoflife.console;

import pl.gameoflife.model.Board;
import pl.gameoflife.neighborhood.MooreNeighborhood;
import pl.gameoflife.pattern.Pattern;
import pl.gameoflife.pattern.PatternLibrary;
import pl.gameoflife.rules.LifeLikeRule;
import pl.gameoflife.rules.Rule;
import pl.gameoflife.rules.RuleLibrary;
import pl.gameoflife.simulation.Simulation;
import pl.gameoflife.topology.BoundedTopology;
import pl.gameoflife.topology.CylindricalTopology;
import pl.gameoflife.topology.ToroidalTopology;
import pl.gameoflife.topology.Topology;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Random;

/**
 * Bardzo prosty tekstowy program testowy modelu.
 * <p>
 * Pozwala ręcznie sprawdzić działanie klas modelu bez interfejsu graficznego:
 * wstawiać wzory, przełączać komórki, zmieniać reguły i topologie oraz wykonywać kroki.
 * Uruchomiony z argumentem {@code demo} wykonuje gotowy scenariusz i kończy działanie.
 *
 * @author Drobnik, Karpowicz
 */
public class ConsoleApp {

    private static final int WIDTH = 30;
    private static final int HEIGHT = 15;

    private final Simulation simulation;
    private final ConsoleRenderer renderer = new ConsoleRenderer();
    private final PrintStream out;
    private final Random random = new Random();

    public ConsoleApp(Simulation simulation, PrintStream out) {
        this.simulation = simulation;
        this.out = out;
    }

    public static void main(String[] args) throws IOException {
        PrintStream out = new PrintStream(System.out, true, StandardCharsets.UTF_8);
        Simulation simulation = new Simulation(WIDTH, HEIGHT);
        ConsoleApp app = new ConsoleApp(simulation, out);
        if (args.length > 0 && args[0].equalsIgnoreCase("demo")) {
            app.runDemo();
        } else {
            app.runInteractive(new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8)));
        }
    }

    // ------------------------------------------------------------------ tryb interaktywny

    public void runInteractive(BufferedReader in) throws IOException {
        out.println("=== Gra w życie: program testowy (tryb tekstowy) ===");
        printHelp();
        show();
        while (true) {
            out.print("> ");
            out.flush();
            String line = in.readLine();
            if (line == null) {
                break; // koniec wejścia
            }
            try {
                if (!execute(line.trim())) {
                    break;
                }
            } catch (ArrayIndexOutOfBoundsException e) {
                out.println("Błąd: brakuje argumentów polecenia. Wpisz h, aby zobaczyć pomoc.");
            } catch (IllegalArgumentException | IndexOutOfBoundsException e) {
                out.println("Błąd: " + e.getMessage());
            }
        }
        out.println("Koniec.");
    }

    /**
     * Wykonuje jedno polecenie.
     *
     * @return {@code false}, jeśli użytkownik chce zakończyć program
     */
    boolean execute(String line) {
        if (line.isEmpty()) {
            return true;
        }
        String[] a = line.split("\\s+");
        switch (a[0].toLowerCase()) {
            case "n" -> {
                simulation.step(a.length > 1 ? Integer.parseInt(a[1]) : 1);
                show();
            }
            case "t" -> {
                simulation.toggleCell(Integer.parseInt(a[1]), Integer.parseInt(a[2]));
                show();
            }
            case "w" -> {
                if (a.length < 4) {
                    listPatterns();
                } else {
                    Pattern p = PatternLibrary.all().get(Integer.parseInt(a[1]) - 1);
                    simulation.placePattern(p, Integer.parseInt(a[2]), Integer.parseInt(a[3]));
                    out.println("Wstawiono: " + p.getName());
                    show();
                }
            }
            case "r" -> {
                if (a.length < 2) {
                    listRules();
                } else {
                    simulation.setRule(parseRule(a[1]));
                    out.println("Reguła: " + simulation.getRule());
                }
            }
            case "top" -> {
                simulation.setTopology(parseTopology(a.length > 1 ? a[1] : ""));
                out.println("Topologia: " + simulation.getTopology().getName());
            }
            case "los" -> {
                simulation.randomize(a.length > 1 ? Double.parseDouble(a[1]) : 0.3, random);
                show();
            }
            case "c" -> {
                simulation.clear();
                show();
            }
            case "p" -> show();
            case "demo" -> runDemo();
            case "h", "?" -> printHelp();
            case "q" -> {
                return false;
            }
            default -> out.println("Nieznane polecenie. Wpisz h, aby zobaczyć pomoc.");
        }
        return true;
    }

    private Rule parseRule(String arg) {
        if (arg.chars().allMatch(Character::isDigit)) {
            return RuleLibrary.all().get(Integer.parseInt(arg) - 1);
        }
        return LifeLikeRule.parse(arg);
    }

    private static Topology parseTopology(String name) {
        return switch (name.toLowerCase()) {
            case "torus" -> new ToroidalTopology();
            case "walec" -> new CylindricalTopology();
            case "ogr" -> new BoundedTopology();
            default -> throw new IllegalArgumentException("dostępne topologie: torus, walec, ogr");
        };
    }

    // ------------------------------------------------------------------ scenariusz demonstracyjny

    /** Gotowy scenariusz pokazujący najważniejsze możliwości modelu. */
    public void runDemo() {
        out.println("--- 1. Blinker: oscylator o okresie 2 ---");
        Simulation s = small(new ToroidalTopology());
        s.placePattern(PatternLibrary.BLINKER, 3, 4);
        showSteps(s, 2, 1);

        out.println("--- 2. Szybowiec na torusie: wychodzi prawą krawędzią i wraca lewą ---");
        s = small(new ToroidalTopology());
        s.placePattern(PatternLibrary.GLIDER, 6, 2);
        showSteps(s, 3, 4);

        out.println("--- 3. Ten sam szybowiec na planszy ograniczonej: rozbija się o ścianę ---");
        s = small(new BoundedTopology());
        s.placePattern(PatternLibrary.GLIDER, 6, 2);
        showSteps(s, 3, 4);

        out.println("--- 4. Zmiana reguły: R-pentomino według Conwaya i według Seeds (B2/S) ---");
        for (Rule rule : List.of(RuleLibrary.CONWAY, RuleLibrary.SEEDS)) {
            s = small(new BoundedTopology());
            s.setRule(rule);
            s.placePattern(PatternLibrary.R_PENTOMINO, 3, 3);
            s.step(3);
            out.println("Reguła " + rule + " po 3 krokach:");
            out.println(renderer.render(s));
        }
        out.println("--- 5. Obrót wzoru (LWSS i LWSS obrócony o 90°) ---");
        s = new Simulation(new Board(14, 6), RuleLibrary.CONWAY, new BoundedTopology(), new MooreNeighborhood());
        s.placePattern(PatternLibrary.LWSS, 0, 0);
        s.placePattern(PatternLibrary.LWSS.rotateClockwise(), 8, 0);
        out.println(renderer.renderBoard(s.getBoard()));
    }

    private static Simulation small(Topology topology) {
        return new Simulation(new Board(10, 8), RuleLibrary.CONWAY, topology, new MooreNeighborhood());
    }

    /** Wypisuje {@code times} stanów planszy, wykonując {@code every} kroków między nimi. */
    private void showSteps(Simulation s, int times, int every) {
        out.println(renderer.render(s));
        for (int i = 0; i < times; i++) {
            s.step(every);
            out.println(renderer.render(s));
        }
    }

    // ------------------------------------------------------------------ wypisywanie

    private void show() {
        out.println(renderer.render(simulation));
    }

    private void listPatterns() {
        out.println("Wzory (użycie: w <nr> <x> <y>):");
        List<Pattern> all = PatternLibrary.all();
        for (int i = 0; i < all.size(); i++) {
            Pattern p = all.get(i);
            out.printf("  %2d. %-22s %-11s %dx%d%n", i + 1, p.getName(), p.getCategory(), p.getWidth(), p.getHeight());
        }
    }

    private void listRules() {
        out.println("Reguły (użycie: r <nr> albo r B36/S23):");
        List<Rule> all = RuleLibrary.all();
        for (int i = 0; i < all.size(); i++) {
            out.printf("  %d. %s%n", i + 1, all.get(i));
        }
    }

    private void printHelp() {
        out.println("""
                Polecenia:
                  n [k]          wykonaj k kroków (domyślnie 1)
                  t <x> <y>      przełącz komórkę
                  w              lista wzorów;  w <nr> <x> <y>  wstaw wzór
                  r              lista reguł;   r <nr> | r <B../S..>  zmień regułę
                  top <torus|walec|ogr>  zmień topologię
                  los [gęstość]  wypełnij losowo (domyślnie 0.3)
                  c              wyczyść planszę
                  p              pokaż planszę
                  demo           uruchom scenariusz demonstracyjny
                  h              pomoc
                  q              wyjście""");
    }
}
