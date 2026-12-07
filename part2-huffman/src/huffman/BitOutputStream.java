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

    // adds one bit (0 or 1) into currentByte and writes it once 8 bits are collected
    public void writeBit(int bit) throws IOException {
        if (bit != 0 && bit != 1) {
            throw new IllegalArgumentException("Bit must be 0 or 1");
        }

        // shift existing bits left by 1 and place the new bit in the rightmost spot
        currentByte = (currentByte << 1) | bit;
        numBitsFilled++;

        // once we have 8 bits, flush the byte to the output stream and reset
        if (numBitsFilled == 8) {
            out.write(currentByte);
            currentByte = 0;
            numBitsFilled = 0;
        }
    }

    // pads any leftover bits with trailing 0s so the last partial byte is written
    public void flushRemainingBits() throws IOException {
        if (numBitsFilled > 0) {
            // push leftover bits to the left so they sit at the top of the byte
            currentByte <<= (8 - numBitsFilled);
            out.write(currentByte);
            currentByte = 0;
            numBitsFilled = 0;
        }
    }

    @Override
    public void close() throws IOException {
        flushRemainingBits();
        out.close();
    }
}

/*
 * Example: writing bits 1, 0, 1 then closing:
 *   writeBit(1) -> currentByte = 00000001 (1 bit)
 *   writeBit(0) -> currentByte = 00000010 (2 bits)
 *   writeBit(1) -> currentByte = 00000101 (3 bits)
 *   close()     -> shifts left by (8 - 3) = 5 -> writes 10100000
 */
