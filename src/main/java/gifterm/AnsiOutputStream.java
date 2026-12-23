package gifterm;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.Charset;

public class AnsiOutputStream extends OutputStream {
    private final Terminal terminal;

    public AnsiOutputStream(Terminal terminal, Charset charset) {
        this.terminal = terminal;
    }

    @Override
    public void write(int b) throws IOException {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'write'");
    }


}
