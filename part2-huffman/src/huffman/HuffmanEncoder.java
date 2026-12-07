package huffman;

import java.io.IOException;
import java.nio.file.Path;

// compresses a file by grouping every n bytes together
public class HuffmanEncoder {

    public void compress(Path inputPath, Path outputPath, int groupSize) throws IOException {
        /*
         * todo:
         * 1. count how many times each n-byte group appears
         * 2. build the huffman tree using a priority queue
         * 3. get the bit code for each group
         * 4. write the header (original size, n, and tree/codes)
         * 5. write the encoded bits to outputPath
         */
        throw new UnsupportedOperationException("HuffmanEncoder.compress is not implemented yet.");
    }
}
