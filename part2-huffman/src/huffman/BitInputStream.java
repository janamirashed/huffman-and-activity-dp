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

    // returns the next bit (0 or 1), or -1 when we reach end of stream
    public int readBit() throws IOException {
        // load a fresh byte when all 8 bits of the current one have been read
        if (numBitsRemaining == 0) {
            currentByte = in.read();
            if (currentByte == -1) {
                return -1;
            }
            numBitsRemaining = 8;
        }

        // read from most-significant bit (index 7) down to least-significant bit (index 0)
        numBitsRemaining--;
        return (currentByte >> numBitsRemaining) & 1;
    }

    @Override
    public void close() throws IOException {
        in.close();
    }
}

/*
 * Example: reading byte 10100000:
 *   1st readBit() -> numBitsRemaining = 7 -> (10100000 >> 7) & 1 = 1
 *   2nd readBit() -> numBitsRemaining = 6 -> (10100000 >> 6) & 1 = 0
 *   3rd readBit() -> numBitsRemaining = 5 -> (10100000 >> 5) & 1 = 1
 */
