package huffman;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/*
 * main class for compressing and decompressing files with huffman coding
 * compress:   java -jar huffman_<id>.jar c <file> <n>
 * decompress: java -jar huffman_<id>.jar d <file>
 */
public class Main {
    // for file output file name later on
    private static final String STUDENT_ID = "23010359";

    public static void main(String[] args) {
        if (args.length < 2) {
            printUsage();
            System.exit(1);
        }

        String mode = args[0]; // c for compression d for decompression
        Path inputPath = Paths.get(args[1]);

        try {
            if ("c".equals(mode)) {
                if (args.length < 3) { // no bytes given for size of chunk
                    printUsage();
                    System.exit(1);
                }
                int n = Integer.parseInt(args[2]);
                if (n <= 0) {
                    System.err.println("Error: n must be a positive integer.");
                    System.exit(1);
                }
                Path outputPath = buildCompressedPath(inputPath, n);

                long startNs = System.nanoTime();
                new HuffmanEncoder().compress(inputPath, outputPath, n);
                long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;

                long originalSize = Files.size(inputPath);
                long compressedSize = Files.size(outputPath);
                double ratio = originalSize == 0 ? 0.0 : (double) compressedSize / originalSize;

                System.out.printf("Compression ratio: %.6f%n", ratio);
                System.out.printf("Compression time: %d ms%n", elapsedMs);
            } else if ("d".equals(mode)) {
                Path outputPath = buildDecompressedPath(inputPath);

                long startNs = System.nanoTime();
                new HuffmanDecoder().decompress(inputPath, outputPath);
                long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;

                System.out.printf("Decompression time: %d ms%n", elapsedMs);
            } else {
                printUsage();
                System.exit(1);
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error: " + e.getMessage());
            System.exit(1);
        }
    }

    // output file name: <id>.<n>.<original_name>.hc
    private static Path buildCompressedPath(Path inputPath, int n) {
        String fileName = inputPath.getFileName().toString();
        String outName = STUDENT_ID + "." + n + "." + fileName + ".hc";
        Path parent = inputPath.getParent();
        return (parent == null) ? Paths.get(outName) : parent.resolve(outName);
    }

    // output file name: extracted.<name_without_hc>
    private static Path buildDecompressedPath(Path inputPath) {
        String fileName = inputPath.getFileName().toString();
        String baseName = fileName.endsWith(".hc")
                ? fileName.substring(0, fileName.length() - 3) // chops off last 3 ".hc"
                : fileName;
        String outName = "extracted." + baseName;
        Path parent = inputPath.getParent();
        return (parent == null) ? Paths.get(outName) : parent.resolve(outName); // saves back in parent directory
    }

    // util method for giving user a hint :)
    private static void printUsage() {
        System.err.println("Usage:");
        System.err.println("  Compress:   java -jar huffman_<id>.jar c <absolute_path_to_input_file> <n>");
        System.err.println("  Decompress: java -jar huffman_<id>.jar d <absolute_path_to_input_file>");
    }
}
