package huffman;

import java.util.Arrays;

// node for the huffman tree: leaves hold an n-byte symbol, internal nodes hold null
public class HuffmanNode implements Comparable<HuffmanNode> {
    private final byte[] symbol; // n-byte chunk (only set on leaf nodes) for ex: "AB" for n = 2
    private final long frequency; // how often this symbol (or subtree) appears
    private final HuffmanNode left;
    private final HuffmanNode right;

    // constructor for leaf nodes: stores the actual n-byte symbol and its count
    public HuffmanNode(byte[] symbol, long frequency) {
        this.symbol = (symbol == null) ? null : Arrays.copyOf(symbol, symbol.length); // just for safety
        this.frequency = frequency;
        this.left = null;
        this.right = null;
    }

    // constructor for internal nodes: merges two smaller nodes (no symbol stored)
    public HuffmanNode(long frequency, HuffmanNode left, HuffmanNode right) {
        this.symbol = null;
        this.frequency = frequency; // sum of freqs of children
        this.left = left;
        this.right = right;
    }

    public boolean isLeaf() {
        return left == null && right == null;
    }

    public byte[] getSymbol() {
        return symbol;
    }

    public long getFrequency() {
        return frequency;
    }

    public HuffmanNode getLeft() {
        return left;
    }

    public HuffmanNode getRight() {
        return right;
    }

    // lets PriorityQueue pop the lowest-frequency nodes first
    @Override
    public int compareTo(HuffmanNode other) {
        return Long.compare(this.frequency, other.frequency);
    }
}

/*
 * Example (n = 2 bytes per symbol):
 *   Leaves: ("AB", 5), ("CD", 9), ("EF", 12), ("GH", 13)
 *
 *   Merge 1: ("AB", 5) + ("CD", 9)   -> internal node (null, 14)
 *   Merge 2: ("EF", 12) + ("GH", 13) -> internal node (null, 25)
 *   Merge 3: (null, 14) + (null, 25) -> root (null, 39)
 *
 *              (null, 39)
 *             /          \
 *       (null, 14)     (null, 25)
 *       /       \       /       \
 *   ("AB",5) ("CD",9) ("EF",12) ("GH",13)
 *
 *   Codewords (0 = left, 1 = right): AB=00, CD=01, EF=10, GH=11
 */
