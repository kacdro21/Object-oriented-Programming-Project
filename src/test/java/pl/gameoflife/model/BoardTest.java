package pl.gameoflife.model;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

public class BoardTest {

    @Test
    public void newBoardIsEmpty() {
        Board b = new Board(5, 4);
        assertEquals(5, b.getWidth());
        assertEquals(4, b.getHeight());
        assertEquals(0, b.countAlive());
    }

    @Test
    public void setAndToggleCells() {
        Board b = new Board(3, 3);
        b.setAlive(1, 2, true);
        assertTrue(b.isAlive(1, 2));
        b.toggle(1, 2);
        assertFalse(b.isAlive(1, 2));
        b.toggle(0, 0);
        assertEquals(1, b.countAlive());
    }

    @Test(expected = IndexOutOfBoundsException.class)
    public void accessOutsideBoardThrows() {
        new Board(3, 3).isAlive(3, 0);
    }

    @Test(expected = IllegalArgumentException.class)
    public void nonPositiveSizeThrows() {
        new Board(0, 10);
    }

    @Test
    public void copyIsIndependent() {
        Board b = new Board(3, 3);
        b.setAlive(1, 1, true);
        Board c = b.copy();
        assertEquals(b, c);
        c.setAlive(0, 0, true);
        assertNotEquals(b, c);
        assertFalse(b.isAlive(0, 0));
    }

    @Test
    public void resizeKeepsCommonPart() {
        Board b = new Board(4, 4);
        b.setAlive(0, 0, true);
        b.setAlive(3, 3, true);
        Board smaller = b.resized(2, 2);
        assertTrue(smaller.isAlive(0, 0));
        assertEquals(1, smaller.countAlive());
        Board bigger = b.resized(6, 5);
        assertTrue(bigger.isAlive(3, 3));
        assertEquals(2, bigger.countAlive());
    }
}
