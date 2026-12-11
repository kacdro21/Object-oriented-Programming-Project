package pl.gameoflife.rules;

import java.util.List;

/**
 * Zbiór gotowych, znanych reguł typu Life-like.
 *
 * @author Drobnik, Karpowicz
 */
public final class RuleLibrary {

    public static final Rule CONWAY = LifeLikeRule.parse("Conway", "B3/S23");
    public static final Rule HIGH_LIFE = LifeLikeRule.parse("HighLife", "B36/S23");
    public static final Rule DAY_AND_NIGHT = LifeLikeRule.parse("Day & Night", "B3678/S34678");
    public static final Rule SEEDS = LifeLikeRule.parse("Seeds", "B2/S");
    public static final Rule LIFE_WITHOUT_DEATH = LifeLikeRule.parse("Life without Death", "B3/S012345678");
    public static final Rule MAZE = LifeLikeRule.parse("Maze", "B3/S12345");
    public static final Rule REPLICATOR = LifeLikeRule.parse("Replicator", "B1357/S1357");
    public static final Rule TWO_BY_TWO = LifeLikeRule.parse("2x2", "B36/S125");

    private static final List<Rule> ALL = List.of(
            CONWAY, HIGH_LIFE, DAY_AND_NIGHT, SEEDS, LIFE_WITHOUT_DEATH, MAZE, REPLICATOR, TWO_BY_TWO);

    private RuleLibrary() {
    }

    /** Wszystkie gotowe reguły (lista niemodyfikowalna). */
    public static List<Rule> all() {
        return ALL;
    }
}
