package gifterm;

public class Cell {
    public int codePoint;
    public int cellIndex;
    public int style = makeStyle(0, 7);

    public Cell() {
        clear();
    }

    public void clear() {
        this.codePoint = ' ';
        this.cellIndex = 0;
    }

    public void set(int codePoint, int cellIndex, int style) {
        this.codePoint = codePoint;
        this.cellIndex = cellIndex;
        this.style = style;
    }

    public static int makeStyle(int backgroundColorIndex, int foregroundColorIndex) {
        return (backgroundColorIndex & 0xFF) | ((foregroundColorIndex & 0xFF) << 8);
    }
}
