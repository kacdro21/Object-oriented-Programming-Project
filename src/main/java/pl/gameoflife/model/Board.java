package pl.gameoflife.model;

import java.util.Arrays;

/**
 * Prostokątna plansza komórek. Każda komórka jest żywa albo martwa.
 * <p>
 * Stan przechowywany jest w prywatnej tablicy, a dostęp odbywa się wyłącznie
 * przez metody klasy, które pilnują poprawności współrzędnych.
 *
 * @author Drobnik, Karpowicz
 */
public class Board implements BoardView {

    private final int width;
    private final int height;
    private final boolean[] cells;

    public Board(int width, int height) {
        if (width <= 0 || height <= 0) {
            throw new IllegalArgumentException("Wymiary planszy muszą być dodatnie: " + width + "x" + height);
        }
        this.width = width;
        this.height = height;
        this.cells = new boolean[width * height];
    }

    @Override
    public int getWidth() {
        return width;
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Override
    public boolean isAlive(int x, int y) {
        return cells[indexOf(x, y)];
    }

    public void setAlive(int x, int y, boolean alive) {
        cells[indexOf(x, y)] = alive;
    }

    public void setAlive(Position p, boolean alive) {
        setAlive(p.x(), p.y(), alive);
    }

    public void toggle(int x, int y) {
        int i = indexOf(x, y);
        cells[i] = !cells[i];
    }

    public void clear() {
        Arrays.fill(cells, false);
    }

    @Override
    public int countAlive() {
        int count = 0;
        for (boolean c : cells) {
            if (c) {
                count++;
            }
        }
        return count;
    }

    /** Kopiuje stan innej planszy o tych samych wymiarach. */
    public void copyFrom(Board other) {
        if (other.width != width || other.height != height) {
            throw new IllegalArgumentException("Plansze mają różne wymiary");
        }
        System.arraycopy(other.cells, 0, cells, 0, cells.length);
    }

    /** Zwraca niezależną kopię planszy. */
    public Board copy() {
        Board b = new Board(width, height);
        b.copyFrom(this);
        return b;
    }

    /**
     * Zwraca nową planszę o podanym rozmiarze, zachowując komórki z części wspólnej
     * (lewy górny róg).
     */
    public Board resized(int newWidth, int newHeight) {
        Board b = new Board(newWidth, newHeight);
        int w = Math.min(width, newWidth);
        int h = Math.min(height, newHeight);
        for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
                b.setAlive(x, y, isAlive(x, y));
            }
        }
        return b;
    }

    private int indexOf(int x, int y) {
        if (!contains(x, y)) {
            throw new IndexOutOfBoundsException("Pozycja (" + x + ", " + y + ") poza planszą " + width + "x" + height);
        }
        return y * width + x;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Board other)) {
            return false;
        }
        return width == other.width && height == other.height && Arrays.equals(cells, other.cells);
    }

    @Override
    public int hashCode() {
        return 31 * (31 * width + height) + Arrays.hashCode(cells);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                sb.append(isAlive(x, y) ? 'O' : '.');
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
