package gifterm;

public class Terminal {
    
    private Font font;
    private Grid grid;
    private int cursorX;
    private int cursorY;

    public void putChar(int codePoint) {
        Glyph glyph = font.getGlyph(codePoint);
        if (glyph == null) {
            glyph = font.getGlyph(0xFFFD);
        }

        int width = glyph.getCellWidth();
        if (cursorX + width > grid.width) {
            cursorX = 0;
            cursorY += 1;
        }

        grid.setChar(cursorX, cursorY, codePoint, width, currentStyle());
        cursorX += width;
    }

    private int currentStyle() {
        return Cell.makeStyle(0, 7); //TODO
    }
}
