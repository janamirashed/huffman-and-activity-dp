# huffman-and-activity-dp

Java implementations of:
1. **Weighted Activity Selection** using Dynamic Programming (`O(n log n)`)
2. **Huffman Coding** supporting arbitrary `n`-byte grouped compression and decompression

## Progress Update (Checkpoint - Dec 7)

### What Has Been Done
- **Part 1 — Weighted Activity Selection (Complete):**
  - Implemented `O(n log n)` bottom-up DP with binary search (`WeightedActivitySelector.java`) and file I/O (`Main.java`, `Activity.java`).
  - Tested on `sample1.in` and verified output file naming (`sample1_23010359.out`).
- **Part 2 — `n`-Byte Huffman Coding (Core Implementation Complete):**
  - Implemented bit-level I/O streams (`BitOutputStream.java`, `BitInputStream.java`) and tree node representation (`HuffmanNode.java`).
  - Implemented `n`-byte chunk frequency counting, `PriorityQueue` Huffman tree construction, codeword generation, pre-order tree header serialization, and bit encoding (`HuffmanEncoder.java`).
  - Implemented header parsing, tree reconstruction, and bit-by-bit decoding (`HuffmanDecoder.java`).
  - Verified round-trip compression and decompression for `n = 1..5` on `sample.txt`.

### Remaining Work
- Run `n = 1..5` compression benchmarks on `gbbct10_old.seq` and the greedy algorithms lecture PDF.
- Compare compression ratios against 7-Zip and write the final analysis report.
- Final edge-case testing and JAR packaging verification.

## Structure

- `part1-activity/` — Weighted Activity Selection solver and CLI
- `part2-huffman/` — `n`-byte grouped Huffman encoder/decoder and bit-level streams
- `report/` — Compression ratio benchmarks (`n = 1..5` vs 7-Zip)
- `Makefile` — Compiles Java sources and packages runnable JARs (including `.java` source files)

## Build

```bash
make
```

Generates:
- `dist/activity_23010359.jar`
- `dist/huffman_23010359.jar`

## Usage

### Weighted Activity Selection

```bash
java -jar dist/activity_23010359.jar /absolute/path/to/test1.in
```

Outputs `test1_23010359.out` in the same directory as the input file.

### Huffman Compression & Decompression

Compress (`n` bytes per symbol):
```bash
java -jar dist/huffman_23010359.jar c /absolute/path/to/file n
```

Decompress:
```bash
java -jar dist/huffman_23010359.jar d /absolute/path/to/file.hc
```
