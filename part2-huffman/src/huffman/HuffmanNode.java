package huffman;

import java.util.Arrays;

// node for the huffman tree, leaves store the n-byte group
public class HuffmanNode implements Comparable<HuffmanNode> {
    private final byte[] symbol;
    private final long frequency;
    private final HuffmanNode left;
    private final HuffmanNode right;

    public HuffmanNode(byte[] symbol, long frequency) {
        this.symbol = (symbol == null) ? null : Arrays.copyOf(symbol, symbol.length);
        this.frequency = frequency;
        this.left = null;
        this.right = null;
    }

    public HuffmanNode(long frequency, HuffmanNode left, HuffmanNode right) {
        this.symbol = null;
        this.frequency = frequency;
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

    @Override
    public int compareTo(HuffmanNode other) {
        return Long.compare(this.frequency, other.frequency);
    }
}
