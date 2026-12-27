package gifterm;

import java.io.Closeable;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

public class Terminal implements Closeable {
    public final PrintStream out;
    public final OutputStream rawOut;

    // private final GifWriter writer;

    private final Font font;
    private final Grid grid;

    private int cursorX = 0;
    private int cursorY = 0;
    private int backgroundColorIndex = 0;
    private int foregroundColorIndex = 7;
    // need to maintain scroll state also

    public Terminal(OutputStream out, int width, int height) throws IOException {
        this(out, new TerminalConfig(width, height));
    }

    public Terminal(OutputStream out, TerminalConfig config) throws IOException {
        this.font = Objects.requireNonNull(config.font); 
        this.grid = new Grid(config.width);

        // this.writer = new GifWriter(out);
        // writer.writeHeader();
        // writer.writeScreenDescriptor(config.width, config.height, config.palette);

        this.rawOut = new AnsiOutputStream(this, config.charset);
        this.out = new PrintStream(rawOut, false, config.charset);
    }

    private int currentStyle() {
        return Cell.makeStyle(backgroundColorIndex, foregroundColorIndex);
    }

    public void putChar(int codePoint) {
        Glyph glyph = font.getGlyph(codePoint);
        if (glyph == null) {
            glyph = font.getGlyph(0xFFFD);
            if (glyph == null)
                return;
        }

        if (cursorX + glyph.cellWidth > grid.width) {
            cursorX = 0;
            cursorY += 1;
        }

        grid.setChar(cursorX, cursorY, codePoint, glyph.cellWidth, currentStyle());
        cursorX += glyph.cellWidth;
    }

    public void backspace() {

    }

    public void tab() {

    }

    public void lineFeed() {

    }

    public void formFeed() {

    }

    public void carriageReturn() {

    }
 
    public void captureFrame(long time, TimeUnit unit) throws IOException {
        // writer.writeGraphicControlExt();
        // writer.writeImage();
    }

    @Override
    public void close() throws IOException {
        // writer.writeTrailer();
        // writer.close();
    }
}
