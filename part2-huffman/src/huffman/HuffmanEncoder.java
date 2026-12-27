package huffman;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

// compresses a file by grouping every n bytes together
public class HuffmanEncoder {
    // 64 KB memory bucket so we read/write in big batches instead of slow tiny disk trips
    private static final int BUFFER_SIZE = 65536;

    public void compress(Path inputPath, Path outputPath, int groupSize) throws IOException {
        long originalSize = Files.size(inputPath);

        // 1. count how often each n-byte group appears
        Map<SymbolKey, Long> frequencies = countFrequencies(inputPath, groupSize);

        // 2. build the huffman tree using a min-heap
        HuffmanNode root = buildTree(frequencies);

        // 3. generate binary codewords (0 = left, 1 = right) for each group
        Map<SymbolKey, String> codewords = new HashMap<>();
        if (root != null) {
            buildCodewords(root, "", codewords);
        }

        // 4. write header (original size, groupSize, tree) and then the encoded bits
        // creates the new .hc file and gives it a 64 KB fast-memory bucket
        try (BufferedOutputStream bufferedOut = new BufferedOutputStream(Files.newOutputStream(outputPath), BUFFER_SIZE)) {
            DataOutputStream dataOut = new DataOutputStream(bufferedOut); // a helper wrapped around bufferedOut that knows
            // how to write whole numbers because bufferedOut only writes raw bytes
            dataOut.writeLong(originalSize);
            dataOut.writeInt(groupSize);

            // no tree and no data to compress to wait for
            if (originalSize == 0) {
                dataOut.flush();
                return;
            }

            // for later use by decoder for rebuilding
            writeTree(root, dataOut);
            dataOut.flush();

            // 5. re-read the input file and write each chunk's codeword bits
            try (BitOutputStream bitOut = new BitOutputStream(bufferedOut);
                 InputStream in = new BufferedInputStream(Files.newInputStream(inputPath), BUFFER_SIZE)) {
                byte[] buffer = new byte[groupSize]; // ie. chunk size
                while (true) {
                    int bytesRead = readChunk(in, buffer, groupSize);
                    if (bytesRead <= 0) {
                        break;
                    }
                    SymbolKey key = new SymbolKey(Arrays.copyOf(buffer, bytesRead));
                    String code = codewords.get(key); // look for corresponding binary string
                    for (int i = 0; i < code.length(); i++) {
                        bitOut.writeBit(code.charAt(i) - '0'); // to covert the char into a real number
                    }
                }
            }
        }
    }

    // reads the file in n-byte chunks and counts each chunk's frequency
    private Map<SymbolKey, Long> countFrequencies(Path inputPath, int groupSize) throws IOException {
        Map<SymbolKey, Long> frequencies = new HashMap<>();
        byte[] buffer = new byte[groupSize];

        try (InputStream in = new BufferedInputStream(Files.newInputStream(inputPath), BUFFER_SIZE)) {
            while (true) {
                int bytesRead = readChunk(in, buffer, groupSize);
                if (bytesRead <= 0) { // nothing read end of the file
                    break;
                }
                // copy only bytesRead so the last partial chunk keeps its exact length
                SymbolKey key = new SymbolKey(Arrays.copyOf(buffer, bytesRead)); // key: what was read, ex: "AB"
                frequencies.merge(key, 1L, Long::sum);
            }
        }
        return frequencies;
    }

    // reads up to groupSize bytes (handles partial reads from BufferedInputStream)
    private int readChunk(InputStream in, byte[] buffer, int groupSize) throws IOException {
        int totalRead = 0;
        while (totalRead < groupSize) { // reads chars upto chunk size for buffer to get
            int n = in.read(buffer, totalRead, groupSize - totalRead);
            if (n == -1) {
                break;
            }
            totalRead += n;
        }
        return totalRead;
    }

    // builds the huffman tree by repeatedly merging the two lowest-frequency nodes
    private HuffmanNode buildTree(Map<SymbolKey, Long> frequencies) {
        if (frequencies.isEmpty()) {
            return null;
        }

        PriorityQueue<HuffmanNode> pq = new PriorityQueue<>();
        for (Map.Entry<SymbolKey, Long> entry : frequencies.entrySet()) {
            pq.add(new HuffmanNode(entry.getKey().bytes, entry.getValue()));
        }

        while (pq.size() > 1) {
            HuffmanNode left = pq.poll();
            HuffmanNode right = pq.poll();
            pq.add(new HuffmanNode(left.getFrequency() + right.getFrequency(), left, right));
        }
        return pq.poll();
    }

    // assigns binary codewords by walking the tree recursively
    private void buildCodewords(HuffmanNode node, String code, Map<SymbolKey, String> codewords) {
        if (node.isLeaf()) {
            // single-symbol file gets "0" so it still has a non-empty codeword
            // save the codeword with its corresponding string
            codewords.put(new SymbolKey(node.getSymbol()), code.isEmpty() ? "0" : code);
            return;
        }
        buildCodewords(node.getLeft(), code + "0", codewords);
        buildCodewords(node.getRight(), code + "1", codewords);
    }

    // saves the tree in pre-order: 1 + length + bytes for a leaf, 0 + left + right for internal
    // ex: with "C" left and "B" right
    // at (glue): writes 0 → goes left → goes right.
    // at "C" (1 byte): writes 1, 1 (length), 'C'.
    // at "AB" (2 bytes): writes 1, 2 (length), 'A' 'B'.
    // so the saved tree in the file is just: 0, 1, 1, 'C', 1, 2, 'A', 'B'.
    private void writeTree(HuffmanNode node, DataOutputStream out) throws IOException {
        if (node.isLeaf()) {
            byte[] symbol = node.getSymbol();
            out.writeByte(1);
            out.writeInt(symbol.length); // "2" for "AB" and "1" for "c"
            out.write(symbol); //
            return;
        }
        // internal nodes
        out.writeByte(0);
        writeTree(node.getLeft(), out);
        writeTree(node.getRight(), out);
    }

    // wrapper around byte[] so HashMap compares byte contents instead of array references
    // needed for merge in countFrequencies
    private static final class SymbolKey {
        private final byte[] bytes;
        private final int hash;

        SymbolKey(byte[] bytes) {
            this.bytes = bytes;
            this.hash = Arrays.hashCode(bytes);
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof SymbolKey)) return false;
            return Arrays.equals(this.bytes, ((SymbolKey) obj).bytes);
        }

        @Override
        public int hashCode() {
            return hash;
        }
    }
}

/*
 * Example ("ABABABC" = 7 bytes, with groupSize n = 2):
 *   1. countFrequencies: chunks are "AB"(x3) and "C"(x1, partial last chunk)
 *   2. buildTree: merges ("C",1) and ("AB",3) under root (null, 4)
 *   3. buildCodewords: "C" -> "0", "AB" -> "1"
 *   4. Header written via DataOutputStream:
 *        originalSize=7, groupSize=2, pre-order tree: 0, 1+1+"C", 1+2+"AB"
 *   5. Payload bits via BitOutputStream:
 *        "AB" "AB" "AB" "C" -> 1 1 1 0 -> padded to 11100000 (1 byte)
 */
