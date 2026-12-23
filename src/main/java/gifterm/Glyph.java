package gifterm;

import java.util.HexFormat;

public class Glyph {
    public static final int height = 16;
    public final int width;
    private final byte[] data;

    private Glyph(int width, byte[] data) {
        this.width = width;
        this.data = data;
    }

    public static Glyph readHex(String hex) {
        int width = hex.length() * 4 / height;
        return new Glyph(width, HexFormat.of().parseHex(hex));
    }

    public int getCellWidth() {
        return (width + 7) / 8;
    }

    public void print() {
        int bytesPerRow = getCellWidth();

        for (int y = 0; y < height; y++) {
            StringBuilder line = new StringBuilder();

            for (int x = 0; x < width; x++) {
                int byteIndex = y * bytesPerRow + x / 8;
                int bitIndex = 7 - (x % 8);

                boolean pixelOn =
                    ((data[byteIndex] & 0xFF) & (1 << bitIndex)) != 0;

                if (x > 0)
                    line.append(' ');
                line.append(pixelOn ? '#' : ' ');
            }

            System.out.println(line);
        }
    }
}
