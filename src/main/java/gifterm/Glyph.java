package gifterm;

import java.util.HexFormat;

public class Glyph {
    public static final int height = 16;
    public final int cellWidth;
    private final byte[] data;

    private Glyph(int cellWidth, byte[] data) {
        this.cellWidth = cellWidth;
        this.data = data;
    }

    public static Glyph readHex(String hex) {
        int cellWidth = hex.length() / 2 / height;
        return new Glyph(cellWidth, HexFormat.of().parseHex(hex));
    }

    public void print() {
        for (int y = 0; y < height; y++) {
            StringBuilder line = new StringBuilder();

            for (int x = 0; x < cellWidth * 8; x++) {
                int byteIndex = y * cellWidth + x / 8;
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
