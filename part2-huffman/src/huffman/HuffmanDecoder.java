package huffman;

import java.io.IOException;
import java.nio.file.Path;

// reads a .hc file and restores the original file
public class HuffmanDecoder {

    public void decompress(Path inputPath, Path outputPath) throws IOException {
        /*
         * todo:
         * 1. read the header (original size, n, and saved tree/codes)
         * 2. rebuild the huffman tree
         * 3. read bits and walk the tree until we write all original bytes
         */
        throw new UnsupportedOperationException("HuffmanDecoder.decompress is not implemented yet.");
    }
}
