package gifterm;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public class TerminalConfig {
    public static final int[] DEFAULT_PALETTE = {
        0x000000, // Black
        0xAA0000, // Red
        0x00AA00, // Green
        0xAA5500, // Yellow
        0x0000AA, // Blue
        0xAA00AA, // Magenta
        0x00AAAA, // Cyan
        0xAAAAAA, // White
        0x555555, // Bright black
        0xFF5555, // Bright red
        0x55FF55, // Bright green
        0xFFFF55, // Bright yellow
        0x5555FF, // Bright blue
        0xFF55FF, // Bright magenta
        0x55FFFF, // Bright cyan
        0xFFFFFF  // Bright white
    };

    public int width;
    public int height;
    public Font font = Font.getDefault();
    public int[] palette = TerminalConfig.DEFAULT_PALETTE;
    public Charset charset = StandardCharsets.UTF_8;

    public TerminalConfig(int width, int height) {
        this.width = width;
        this.height = height;
    }

    public TerminalConfig width(int width) {
        this.width = width;
        return this;
    }

    public TerminalConfig height(int height) {
        this.height = height;
        return this;
    }

    public TerminalConfig palette(int[] palette) {
        this.palette = palette;
        return this;
    }

    public TerminalConfig font(Font font) {
        this.font = font;
        return this;
    }

    public TerminalConfig charset(Charset charset) {
        this.charset = charset;
        return this;
    }
}
