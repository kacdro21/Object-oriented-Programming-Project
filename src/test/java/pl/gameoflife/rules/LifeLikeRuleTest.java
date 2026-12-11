package pl.gameoflife.rules;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class LifeLikeRuleTest {

    @Test
    public void conwayRules() {
        Rule r = RuleLibrary.CONWAY;
        // narodziny tylko przy 3 sąsiadach
        assertTrue(r.nextState(false, 3));
        assertFalse(r.nextState(false, 2));
        assertFalse(r.nextState(false, 4));
        // przetrwanie przy 2 lub 3
        assertTrue(r.nextState(true, 2));
        assertTrue(r.nextState(true, 3));
        // samotność i przeludnienie
        assertFalse(r.nextState(true, 1));
        assertFalse(r.nextState(true, 4));
    }

    @Test
    public void parsesDifferentNotations() {
        assertEquals("B36/S23", LifeLikeRule.parse("b36/s23").getNotation());
        assertEquals("B3/S23", LifeLikeRule.parse("S23/B3").getNotation());
        assertEquals("B2/S", LifeLikeRule.parse(" B2 / S ").getNotation());
        assertEquals(RuleLibrary.CONWAY, LifeLikeRule.parse("B3/S23"));
    }

    @Test
    public void digitsAreNormalized() {
        assertEquals("B36/S23", LifeLikeRule.parse("B63/S32").getNotation());
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsInvalidNotation() {
        LifeLikeRule.parse("B9/S23");
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsGarbage() {
        LifeLikeRule.parse("hello");
    }

    @Test
    public void customRuleIsNamedByNotation() {
        Rule r = LifeLikeRule.parse("b1/s");
        assertEquals("B1/S", r.getName());
    }

    @Test
    public void allLibraryRulesHaveNames() {
        for (Rule r : RuleLibrary.all()) {
            assertFalse(r.getName().isBlank());
            assertTrue(r.getNotation().startsWith("B"));
        }
    }
}
