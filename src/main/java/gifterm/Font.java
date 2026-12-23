package gifterm;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

public class Font {
    private static Font defaultFont;

    public static Font getDefault() {
        if (defaultFont == null) {
            try {
                defaultFont = loadHexResource("unifont-18.0.01.hex");
            } catch (IOException ex) {
                throw new UncheckedIOException(ex);
            }
        }
        return defaultFont;
    }

    public static Font loadHexResource(String path) throws IOException {
        Font font = new Font();

        ClassLoader classLoader = Thread.currentThread().getContextClassLoader();
        try (InputStream input = classLoader.getResourceAsStream(path)) {
            if (input == null)
                throw new FileNotFoundException("Resource not found: " + path);

            font.readHex(input);
        }

        return font;
    }

    private final Glyph[] glyphs = new Glyph[0x10000];

    public Glyph getGlyph(int codePoint) {
        if (codePoint < 0 || codePoint >= glyphs.length) return null;
        return glyphs[codePoint];
    }

    public void readHex(InputStream input) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.US_ASCII));
        while (true) {
            String line = reader.readLine();
            if (line == null) break;

            String[] pair = line.split(":");

            int codePoint = Integer.parseInt(pair[0], 16);
            if (codePoint < 0 || codePoint >= glyphs.length) continue;

            glyphs[codePoint] = Glyph.readHex(pair[1]);
        }
    }

    public static void main(String[] args) throws IOException {
        Font font = new Font();
        try (InputStream in = Font.class.getResourceAsStream("/unifont-18.0.01.hex")) {
            font.readHex(in);
        }

        Glyph glyph = font.getGlyph('私');
        if (glyph != null) {
            glyph.print();
        }
    }
}
