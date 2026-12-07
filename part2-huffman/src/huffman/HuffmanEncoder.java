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
        try (BufferedOutputStream bufferedOut = new BufferedOutputStream(Files.newOutputStream(outputPath), BUFFER_SIZE)) {
            DataOutputStream dataOut = new DataOutputStream(bufferedOut);
            dataOut.writeLong(originalSize);
            dataOut.writeInt(groupSize);

            if (originalSize == 0) {
                dataOut.flush();
                return;
            }

            writeTree(root, dataOut);
            dataOut.flush();

            // 5. re-read the input file and write each chunk's codeword bits
            try (BitOutputStream bitOut = new BitOutputStream(bufferedOut);
                 InputStream in = new BufferedInputStream(Files.newInputStream(inputPath), BUFFER_SIZE)) {
                byte[] buffer = new byte[groupSize];
                while (true) {
                    int bytesRead = readChunk(in, buffer, groupSize);
                    if (bytesRead <= 0) {
                        break;
                    }
                    SymbolKey key = new SymbolKey(Arrays.copyOf(buffer, bytesRead));
                    String code = codewords.get(key);
                    for (int i = 0; i < code.length(); i++) {
                        bitOut.writeBit(code.charAt(i) - '0');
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
                if (bytesRead <= 0) {
                    break;
                }
                // copy only bytesRead so the last partial chunk keeps its exact length
                SymbolKey key = new SymbolKey(Arrays.copyOf(buffer, bytesRead));
                frequencies.merge(key, 1L, Long::sum);
            }
        }
        return frequencies;
    }

    // reads up to groupSize bytes (handles partial reads from BufferedInputStream)
    private int readChunk(InputStream in, byte[] buffer, int groupSize) throws IOException {
        int totalRead = 0;
        while (totalRead < groupSize) {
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
            codewords.put(new SymbolKey(node.getSymbol()), code.isEmpty() ? "0" : code);
            return;
        }
        buildCodewords(node.getLeft(), code + "0", codewords);
        buildCodewords(node.getRight(), code + "1", codewords);
    }

    // saves the tree in pre-order: 1 + length + bytes for a leaf, 0 + left + right for internal
    private void writeTree(HuffmanNode node, DataOutputStream out) throws IOException {
        if (node.isLeaf()) {
            byte[] symbol = node.getSymbol();
            out.writeByte(1);
            out.writeInt(symbol.length);
            out.write(symbol);
            return;
        }
        out.writeByte(0);
        writeTree(node.getLeft(), out);
        writeTree(node.getRight(), out);
    }

    // wrapper around byte[] so HashMap compares byte contents instead of array references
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
