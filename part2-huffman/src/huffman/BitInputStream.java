package huffman;

import java.io.Closeable;
import java.io.IOException;
import java.io.InputStream;

// reads bits one by one from an input stream
public class BitInputStream implements Closeable {
    private final InputStream in;
    private int currentByte;
    private int numBitsRemaining;

    public BitInputStream(InputStream in) {
        this.in = in;
        this.currentByte = 0;
        this.numBitsRemaining = 0;
    }

    public int readBit() throws IOException {
        // todo: read a new byte when numBitsRemaining reaches 0
        throw new UnsupportedOperationException("BitInputStream.readBit is not implemented yet.");
    }

    @Override
    public void close() throws IOException {
        in.close();
    }
}
