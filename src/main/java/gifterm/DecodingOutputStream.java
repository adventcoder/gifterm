package gifterm;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CoderResult;
import java.nio.charset.CodingErrorAction;

public abstract class DecodingOutputStream extends OutputStream {
    private static final int DEFAULT_BUFFER_SIZE = 512;

    private final CharsetDecoder decoder;
    private final ByteBuffer input;
    private final CharBuffer output;
    private char highSurrogate = 0;

    public DecodingOutputStream(Charset charset) {
        this(charset, DEFAULT_BUFFER_SIZE);
    }

    public DecodingOutputStream(Charset charset, int bufferSize) {
        this.decoder = charset.newDecoder()
            .onMalformedInput(CodingErrorAction.REPLACE)
            .onUnmappableCharacter(CodingErrorAction.REPLACE);
        this.input = ByteBuffer.allocate(bufferSize);
        this.output = CharBuffer.allocate(calculateOutputSize(decoder, bufferSize));
    }

    private static int calculateOutputSize(CharsetDecoder decoder, int inputSize) {
        // use average chars to calculate the output buffer size but make sure we always have space for at least one full character in the edge case
        float outputSize = Math.max(decoder.averageCharsPerByte() * inputSize, decoder.maxCharsPerByte());
        return (int) Math.ceil(outputSize);
    }

    @Override
    public void write(int b) throws IOException {
        write(new byte[] { (byte) b });
    }

    @Override
    public void write(byte[] b, int off, int len) throws IOException {
        while (len > 0) {
            int n = Math.min(len, input.remaining());
            input.put(b, off, n);
            decodeInput(false);
            off += n;
            len -= n;
        }
    }

    @Override
    public void close() throws IOException {
        decodeInput(true);
        flushDecoder();
        flushHighSurrogate();
        super.close();
    }

    private void decodeInput(boolean endOfInput) throws IOException {
        input.flip();
        while (input.hasRemaining()) {
            CoderResult cr = decoder.decode(input, output, endOfInput);
            flushOutput(); // always flush any output produced immediately
            if (cr.isUnderflow()) break; // produced all output possible with the available input
            if (cr.isError()) cr.throwException();
        }
        input.compact();
    }

    private void flushDecoder() throws IOException {
        while (true) {
            CoderResult cr = decoder.flush(output);
            flushOutput(); // always flush any output produced immediately
            if (cr.isUnderflow()) break; // produced all output possible
            if (cr.isError()) cr.throwException();
        }
    }

    private void flushOutput() throws IOException {
        output.flip();
        while (output.hasRemaining()) {
            char c = output.get();

            if (highSurrogate != 0) {
                if (Character.isLowSurrogate(c)) {
                    acceptChar(Character.toCodePoint(highSurrogate, c));
                } else {
                    acceptChar(highSurrogate);
                    highSurrogate = 0;
                }
            }

            if (Character.isHighSurrogate(c)) {
                highSurrogate = c;
            } else {
                acceptChar(c);
            }
        }
        output.clear();
    }

    private void flushHighSurrogate() throws IOException {
        if (highSurrogate != 0) {
            acceptChar(highSurrogate);
            highSurrogate = 0;
        }
    }

    protected abstract void acceptChar(int codePoint) throws IOException;
}
