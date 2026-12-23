package gifterm;

import java.util.HashMap;
import java.util.Map;

public class Grid {
    public final int width;
    private final Map<Integer, Cell[]> rows = new HashMap<>();

    public Grid(int width) {
        this.width = width;
    }

    private void checkRow(int y) {
        if (y < 0)
            throw new IndexOutOfBoundsException("y coordinate of " + y + " out of bounds (y >= 0)");
    }

    private void checkColumn(int x) {
        if (x < 0 || x >= width)
            throw new IndexOutOfBoundsException("x coordinate of " + x + " out of bounds (0 <= x < " + width + ")");
    }

    public void setChar(int x, int y, int codePoint, int charWidth, int style) {
        checkColumn(x);
        checkColumn(x + charWidth - 1);

        Cell[] row = getRow(y);

        // Clear wide char cells to the left
        for (int i = x - 1; i >= 0 && row[i].codePoint == row[i + 1].codePoint && row[i].cellIndex == row[i + 1].cellIndex - 1; i--) {
            row[i].clear();
        }
        // Clear wide char cells to the right
        for (int i = x + charWidth; i < width && row[i].codePoint == row[i - 1].codePoint && row[i].cellIndex == row[i - 1].cellIndex + 1; i++) {
            row[i].clear();
        }

        for (int i = 0; i < charWidth; i++) {
            row[x + i].set(codePoint, i, style);
        }
    }

    private Cell[] getRow(int y) {
        checkRow(y);
        return rows.computeIfAbsent(y, this::createRow);
    }

    private Cell[] createRow(int y) {
        Cell[] row = new Cell[width];
        for (int x = 0; x < width; x++) {
            row[x] = new Cell();
        }
        return row;
    }

    public void render(int x, int y, int width, int height, Font font) {
        //TODO
    }
}
