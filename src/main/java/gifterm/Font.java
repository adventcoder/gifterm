package gifterm;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class Font {
    private final Glyph[] glyphs = new Glyph[0x10000];

    public Glyph getGlyph(int codePoint) {
        if (codePoint >= glyphs.length) return null;
        return glyphs[codePoint];
    }

    public void readHex(InputStream input) throws IOException {
        BufferedReader reader = new BufferedReader(new InputStreamReader(input, StandardCharsets.US_ASCII));
        while (true) {
            String line = reader.readLine();
            if (line == null) break;

            String[] pair = line.split(":");

            int codePoint = Integer.parseInt(pair[0], 16);
            if (codePoint >= glyphs.length) continue;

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
