package huffman;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataInputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;

// reads a .hc file and restores the original file
public class HuffmanDecoder {
    private static final int BUFFER_SIZE = 65536;

    public void decompress(Path inputPath, Path outputPath) throws IOException {
        try (BufferedInputStream bufferedIn = new BufferedInputStream(Files.newInputStream(inputPath), BUFFER_SIZE);
             OutputStream out = new BufferedOutputStream(Files.newOutputStream(outputPath), BUFFER_SIZE)) {

            DataInputStream dataIn = new DataInputStream(bufferedIn);

            // 1. read header: original file size and group size n
            long originalSize = dataIn.readLong();
            dataIn.readInt(); // groupSize (stored in header for reference)

            if (originalSize == 0) { // file was already empty
                return;
            }

            // 2. rebuild the huffman tree from the saved pre-order representation
            HuffmanNode root = readTree(dataIn);

            // 3. read bits one by one and walk the tree until all original bytes are written
            try (BitInputStream bitIn = new BitInputStream(bufferedIn)) {
                long bytesWritten = 0;

                // special case: file had only 1 unique symbol (no left no right)
                if (root.isLeaf()) {
                    byte[] symbol = root.getSymbol();
                    while (bytesWritten < originalSize) { // keep repeating the same symbol until done
                        if (bitIn.readBit() == -1) {
                            throw new EOFException("Unexpected end of compressed stream.");
                        }
                        out.write(symbol);
                        bytesWritten += symbol.length;
                    }
                    return;
                }

                while (bytesWritten < originalSize) {
                    HuffmanNode current = root;
                    while (!current.isLeaf()) {
                        int bit = bitIn.readBit();
                        if (bit == -1) {
                            throw new EOFException("Unexpected end of compressed stream.");
                        }
                        current = (bit == 0) ? current.getLeft() : current.getRight();
                    }
                    byte[] symbol = current.getSymbol();
                    out.write(symbol);
                    bytesWritten += symbol.length;
                }
            }
        }
    }

    // rebuilds the tree in pre-order: 1 + length + bytes for a leaf, 0 + left + right for internal
    private HuffmanNode readTree(DataInputStream in) throws IOException {
        int flag = in.readByte();
        if (flag == 1) {
            int length = in.readInt();
            byte[] symbol = in.readNBytes(length);
            if (symbol.length != length) {
                throw new EOFException("Unexpected end of file while reading Huffman tree.");
            }
            return new HuffmanNode(symbol, 0);
        }
        HuffmanNode left = readTree(in);
        HuffmanNode right = readTree(in);
        return new HuffmanNode(0, left, right);
    }
}

/*
 * Walkthrough example (restoring "ABABABC" = 7 bytes, n = 2):
 *
 *   What the .hc file contains in order:
 *     [originalSize = 7] [groupSize = 2] [tree: 0, 1+1+'C', 1+2+"AB"] [bits: 11100000]
 *
 *   What HuffmanDecoder does step by step:
 *     1. Read header: originalSize = 7, then skip groupSize = 2
 *     2. readTree reads 0, 1+1+'C', 1+2+"AB" and rebuilds:
 *              (root)
 *              /    \
 *            "C"    "AB"
 *     3. Read bits one by one via BitInputStream (0 = go left, 1 = go right):
 *          bit 1 -> right -> leaf "AB" -> write "AB" (bytesWritten = 2)
 *          bit 1 -> right -> leaf "AB" -> write "AB" (bytesWritten = 4)
 *          bit 1 -> right -> leaf "AB" -> write "AB" (bytesWritten = 6)
 *          bit 0 -> left  -> leaf "C"  -> write "C"  (bytesWritten = 7)
 *     4. bytesWritten == originalSize (7), so the loop stops and ignores the trailing 0000 padding
 */
