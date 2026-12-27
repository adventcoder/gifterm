package gifterm;

import java.io.IOException;
import java.nio.charset.Charset;
import java.util.logging.Logger;

public class AnsiOutputStream extends DecodingOutputStream {

    private enum State { GROUND, ESCAPE, CSI }

    private static final Logger log = Logger.getLogger(AnsiOutputStream.class.getName());

    private final Terminal terminal;
    private State state = State.GROUND;
    private StringBuilder intermediates = new StringBuilder();
    private StringBuilder params = new StringBuilder();

    public AnsiOutputStream(Terminal terminal, Charset charset) {
        super(charset);
        this.terminal = terminal;
    }

    @Override
    protected void acceptChar(int codePoint) throws IOException {
        switch (state) {
            case GROUND -> {
                if (Character.isISOControl(codePoint)) {
                    handleControl(codePoint);
                } else {
                    terminal.putChar(codePoint);
                }
            }
            case ESCAPE -> {
                if (codePoint >= 0x20 && codePoint <= 0x2F) {
                    intermediates.appendCodePoint(codePoint);
                } else {
                    handleEscape(codePoint);
                    intermediates.setLength(0);
                    state = State.GROUND;
                }
            }
            case CSI -> {
                if (codePoint >= 0x20 && codePoint <= 0x2F) {
                    intermediates.appendCodePoint(codePoint);
                } else if (intermediates.isEmpty() && codePoint >= 0x30 && codePoint <= 0x3F) {
                    params.appendCodePoint(codePoint);
                } else {
                    handleCSI(codePoint);
                    params.setLength(0);
                    intermediates.setLength(0);
                    state = State.GROUND;
                }
            }
        }
    }

    private void handleControl(int codePoint) {
        if (codePoint == 0x1B) {
            state = State.ESCAPE;
        } else if (codePoint == '\b') {
            terminal.backspace();
        } else if (codePoint == '\t') {
            terminal.tab();
        } else if (codePoint == '\n') {
            terminal.lineFeed();
        } else if (codePoint == '\f') {
            terminal.formFeed();
        } else if (codePoint == '\r') {
            terminal.carriageReturn();
        } else {
            log.info("Unhandled control: " + new String(Character.toChars(codePoint)));
        }
    }

    private void handleEscape(int codePoint) {
        if (intermediates.isEmpty() && codePoint >= 0x40 && codePoint <= 0X5F) {
            handleControl(codePoint ^ 0xC0);
        } else {
            log.info("Unhandled escape: " + new String(Character.toChars(codePoint)) + ", intermediates: " + intermediates);
        }
    }

    private void handleCSI(int codePoint) {
        log.info("Unhandled CSI: " + new String(Character.toChars(codePoint)) + ", intermediates: " + intermediates + ", params: " + params);
    }
}
