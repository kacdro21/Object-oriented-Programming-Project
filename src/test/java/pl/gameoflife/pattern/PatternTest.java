package pl.gameoflife.pattern;

import org.junit.Test;
import pl.gameoflife.model.Position;

import java.util.HashSet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class PatternTest {

    @Test
    public void parsesPlaintext() {
        Pattern p = PatternLibrary.GLIDER;
        assertEquals(3, p.getWidth());
        assertEquals(3, p.getHeight());
        assertEquals(5, p.getCells().size());
        assertTrue(p.getCells().contains(new Position(1, 0)));
    }

    @Test
    public void gosperGunHasExpectedSize() {
        Pattern gun = PatternLibrary.GOSPER_GLIDER_GUN;
        assertEquals(36, gun.getWidth());
        assertEquals(9, gun.getHeight());
        assertEquals(36, gun.getCells().size());
    }

    @Test
    public void fourRotationsGiveOriginal() {
        for (Pattern p : PatternLibrary.all()) {
            Pattern r = p.rotateClockwise().rotateClockwise().rotateClockwise().rotateClockwise();
            assertTrue(p.getName(), p.hasSameShape(r));
        }
    }

    @Test
    public void rotationSwapsDimensions() {
        Pattern lwss = PatternLibrary.LWSS;
        Pattern r = lwss.rotateClockwise();
        assertEquals(lwss.getWidth(), r.getHeight());
        assertEquals(lwss.getHeight(), r.getWidth());
    }

    @Test
    public void doubleFlipGivesOriginal() {
        Pattern g = PatternLibrary.GLIDER;
        assertFalse(g.hasSameShape(g.flipHorizontal()));
        assertTrue(g.hasSameShape(g.flipHorizontal().flipHorizontal()));
    }

    @Test
    public void transformationsKeepCellCount() {
        for (Pattern p : PatternLibrary.all()) {
            assertEquals(p.getCells().size(), p.rotateClockwise().getCells().size());
            assertEquals(p.getCells().size(), new HashSet<>(p.flipHorizontal().getCells()).size());
        }
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsUnknownCharacters() {
        Pattern.fromPlaintext("zły", PatternCategory.STILL_LIFE, "", "OX");
    }

    @Test
    public void libraryLookup() {
        assertTrue(PatternLibrary.findByName("pulsar").isPresent());
        assertEquals(4, PatternLibrary.byCategory(PatternCategory.STILL_LIFE).size());
    }
}
