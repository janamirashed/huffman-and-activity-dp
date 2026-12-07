package huffman;

import java.io.Closeable;
import java.io.IOException;
import java.io.OutputStream;

// writes bits one by one and flushes each full byte to the file
public class BitOutputStream implements Closeable {
    private final OutputStream out;
    private int currentByte;
    private int numBitsFilled;

    public BitOutputStream(OutputStream out) {
        this.out = out;
        this.currentByte = 0;
        this.numBitsFilled = 0;
    }

    public void writeBit(int bit) throws IOException {
        // todo: add bit to currentByte and write when we have 8 bits
        throw new UnsupportedOperationException("BitOutputStream.writeBit is not implemented yet.");
    }

    public void flushRemainingBits() throws IOException {
        // todo: pad with 0s if there are leftover bits and write the last byte
    }

    @Override
    public void close() throws IOException {
        flushRemainingBits();
        out.close();
    }
}
