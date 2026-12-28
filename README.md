<div align="center">

# Huffman Coding & Weighted Activity Selection

**Java implementations of an `O(n log n)` weighted activity selection solver and an arbitrary `n`-byte grouped Huffman compressor/decompressor, benchmarked against 7-Zip across large genomic and PDF datasets.**

[![Java](https://img.shields.io/badge/Java-ED8B00?style=flat-square&logo=openjdk&logoColor=white)](https://www.java.com/)
[![Make](https://img.shields.io/badge/Make-427819?style=flat-square&logo=gnu&logoColor=white)](https://www.gnu.org/software/make/)

<sub>
<a href="#overview">Overview</a> &nbsp;·&nbsp;
<a href="#algorithms">Algorithms</a> &nbsp;·&nbsp;
<a href="#benchmark-results">Benchmarks</a> &nbsp;·&nbsp;
<a href="#project-structure">Structure</a> &nbsp;·&nbsp;
<a href="#running-locally">Run Locally</a>
</sub>

</div>

---

## Overview

**Part 1** solves the weighted activity selection problem in `O(n log n)` using bottom-up dynamic programming paired with binary search to find the latest non-overlapping activity. **Part 2** implements file compression and decompression using Huffman coding over arbitrary `n`-byte symbol groups, complete with custom bit-level I/O streams and serialized tree headers.

---

## Algorithms

| Algorithm | Problem | Complexity |
| :--- | :--- | :--- |
| Weighted Activity Selection | Interval Scheduling (DP + Binary Search) | `O(n log n)` |
| `n`-Byte Huffman Coding | Lossless Compression & Decompression | `O(N + K log K)` |

*(where `N` is the number of `n`-byte chunks and `K` is the number of unique symbols)*

---

## Benchmark Results

Evaluated compression ratio (`compressed_size / original_size`, lower is better) for group sizes `n = 1..5` against 7-Zip (`7z 26.00`) on an uncompressed 496.6 MB NIH genetic sequence file (`gbbct10_old.seq`) and a 726 KB PDF (`Lecture_7.pdf`), with byte-for-byte round-trip verification:

| File | Original Size | `n = 1` | `n = 2` | `n = 3` | `n = 4` | `n = 5` | 7-Zip |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| `gbbct10_old.seq` | 496.6 MB | 0.5067 | 0.4198 | 0.3763 | **0.3553** | 0.3938 | **0.2332** |
| `Lecture_7.pdf` | 726.1 KB | **0.9465** | 1.5624 | 2.7034 | 2.3108 | 1.9597 | **0.7016** |

Grouping bytes on repetitive text (`gbbct10_old.seq`) improves compression down to `0.3553` at `n = 4` before tree-header overhead grows at `n = 5`. On already-compressed data (`Lecture_7.pdf`), larger `n` causes the serialized tree header to exceed the original file size. Full measurements and analysis are available in [report/report.pdf](report/report.pdf).

---

## Project Structure

<details>
<summary><b>View directory tree</b></summary>

```text
huffman-and-activity-dp/
├── part1-activity/
│   ├── src/activity/
│   │   ├── Activity.java                   # interval (start, finish, weight)
│   │   ├── WeightedActivitySelector.java   # O(n log n) DP + binary search
│   │   └── Main.java                       # CLI & file I/O
│   └── test/
│       └── sample1.in
├── part2-huffman/
│   ├── src/huffman/
│   │   ├── BitInputStream.java             # bit-level reader
│   │   ├── BitOutputStream.java            # bit-level writer
│   │   ├── HuffmanNode.java                # tree node
│   │   ├── HuffmanEncoder.java             # n-byte frequency count & encoding
│   │   ├── HuffmanDecoder.java             # tree reconstruction & decoding
│   │   └── Main.java                       # compress/decompress CLI
│   └── test/
│       └── sample.txt
├── report/
│   ├── report.tex                          # LaTeX benchmark report
│   ├── report.pdf                          # compiled PDF report
│   └── README.md                           # markdown benchmark summary
└── Makefile                                # builds runnable JARs with sources
```

</details>

---

## Running Locally

**Prerequisites:** Java 17+, `make`

**Build runnable JARs**
```bash
make
# generates dist/activity_23010359.jar and dist/huffman_23010359.jar
```

**Run Weighted Activity Selection**
```bash
java -jar dist/activity_23010359.jar /absolute/path/to/sample1.in
# writes sample1_23010359.out in the same directory
```

**Compress & Decompress with `n`-Byte Huffman**
```bash
# compress with group size n
java -jar dist/huffman_23010359.jar c /absolute/path/to/file n

# decompress (.hc -> extracted.<name>)
java -jar dist/huffman_23010359.jar d /absolute/path/to/file.hc
```

---

<div align="center">
<sub>
<strong>Jana Rashed</strong> &nbsp;·&nbsp;
<a href="https://github.com/janamirashed">GitHub</a> &nbsp;·&nbsp;
<a href="https://www.linkedin.com/in/jana-rashed/">LinkedIn</a> &nbsp;·&nbsp;
<a href="https://janamirashed.github.io/my-portfolio/">Portfolio</a>
</sub>
</div>
