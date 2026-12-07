# huffman-and-activity-dp

Java implementations of:
1. **Weighted Activity Selection** using Dynamic Programming (`O(n log n)`)
2. **Huffman Coding** supporting arbitrary `n`-byte grouped compression and decompression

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
