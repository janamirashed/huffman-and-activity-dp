# Analysis Report

## Experimental Setup

- **Metric:** Compression ratio = `compressed_size / original_size` (same definition as 7-Zip; lower is better, `< 1.0` means size reduction).
- **Test Files:**
  1. `gbbct10_old.seq` (extracted from `gbbct10_old.seq.gz`, NIH GenBank sequence database): **496,612,972 bytes** (~473.6 MiB)
  2. `Lecture_7.pdf` (Greedy Algorithms lecture slides): **726,100 bytes** (~709.1 KiB)
- **Tools:**
  - `dist/huffman_23010359.jar` for `n = 1, 2, 3, 4, 5` (all runs verified with round-trip decompression `cmp`)
  - 7-Zip (`7z 26.00`, default `.7z` / LZMA2 settings)

---

## Compression Ratio Comparison

| File | Original Size (bytes) | n=1 | n=2 | n=3 | n=4 | n=5 | 7-Zip |
| --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| `gbbct10_old.seq` | 496,612,972 | 0.506652 | 0.419832 | 0.376253 | **0.355265** | 0.393767 | **0.233164** |
| `Lecture_7.pdf` | 726,100 | **0.946462** | 1.562398 | 2.703356 | 2.310785 | 1.959693 | **0.701646** |

---

## Detailed Measurements

### 1. `gbbct10_old.seq` (496,612,972 bytes)

| Method | Compressed Size (bytes) | Ratio | Compression Time | Decompression Time |
| --- | ---: | ---: | ---: | ---: |
| Huffman (`n=1`) | 251,609,802 | 0.506652 | 32,318 ms | 7,847 ms |
| Huffman (`n=2`) | 208,494,031 | 0.419832 | 27,137 ms | 5,403 ms |
| Huffman (`n=3`) | 186,852,035 | 0.376253 | 26,424 ms | 6,966 ms |
| Huffman (`n=4`) | 176,429,424 | **0.355265** | 22,875 ms | 8,329 ms |
| Huffman (`n=5`) | 195,549,852 | 0.393767 | 35,405 ms | 12,912 ms |
| 7-Zip (`.7z`) | 115,792,346 | **0.233164** | — | — |

### 2. `Lecture_7.pdf` (726,100 bytes)

| Method | Compressed Size (bytes) | Ratio | Compression Time | Decompression Time |
| --- | ---: | ---: | ---: | ---: |
| Huffman (`n=1`) | 687,226 | **0.946462** | 156 ms | 38 ms |
| Huffman (`n=2`) | 1,134,457 | 1.562398 | 354 ms | 66 ms |
| Huffman (`n=3`) | 1,962,907 | 2.703356 | 261 ms | 74 ms |
| Huffman (`n=4`) | 1,677,861 | 2.310785 | 201 ms | 69 ms |
| Huffman (`n=5`) | 1,422,933 | 1.959693 | 202 ms | 56 ms |
| 7-Zip (`.7z`) | 509,465 | **0.701646** | — | — |

---

## Observations & Explanation

1. **Effect of grouping `n` bytes on `gbbct10_old.seq`:**
   - Grouping improves compression steadily from `n = 1` (`0.5067`) to `n = 4` (`0.3553`). Two factors drive this:
     - **Joint symbol statistics:** `gbbct10_old.seq` is an uncompressed GenBank text file containing DNA sequences (`a`, `c`, `g`, `t`), formatting spaces, and structured metadata keywords. Treating `n` adjacent bytes as one symbol captures multi-byte correlations (e.g., repeated spaces, common k-mers, and header tokens).
     - **Amortized Huffman rounding overhead:** Huffman coding assigns an integer number of bits to each symbol, introducing up to `< 1` bit of redundancy per codeword relative to Shannon entropy. Grouping `n` bytes amortizes that per-symbol rounding overhead across `n` bytes.
   - At `n = 5`, the ratio degrades (`0.3938`) because the alphabet of distinct 5-byte chunks grows large relative to the file size: the serialized Huffman tree header (`1` byte node flag + `4` bytes symbol length + `n` bytes per leaf) becomes significantly larger and symbol frequencies become sparser.

2. **Why `Lecture_7.pdf` expands for `n >= 2`:**
   - PDF files store most page content and embedded fonts/images inside `FlateDecode` (DEFLATE) compressed streams, which already have high entropy and a nearly uniform byte distribution.
   - At `n = 1`, the alphabet is bounded by at most 256 byte values, so the header is tiny and slight non-uniformities in uncompressed PDF metadata yield a small reduction (`0.9465`).
   - For `n >= 2`, almost every `n`-byte chunk is unique or occurs very few times. Storing the Huffman tree with `1 + 4 + n` bytes per unique leaf causes the header alone to exceed the original file size (peaking at `n = 3` with `2.7034`, then decreasing slightly at `n = 4, 5` as the total number of chunks `ceil(726100 / n)` drops).

3. **Why 7-Zip outperforms fixed `n`-byte Huffman on both files:**
   - **Dictionary / LZ77-style matching (LZMA/LZMA2):** Unlike static `n`-byte Huffman coding—which only models fixed-offset `n`-byte blocks—7-Zip finds variable-length repeated substrings across a large sliding window (especially effective on repetitive GenBank annotations and DNA segments in `gbbct10_old.seq`, achieving `0.2332` vs. `0.3553`, and also able to exploit repeated PDF object structures in `Lecture_7.pdf`, achieving `0.7016` vs. `0.9465`).
   - **Range coding:** 7-Zip uses arithmetic/range coding rather than Huffman coding, allowing fractional bits per symbol and adaptive probability models without storing a large explicit tree of multi-byte leaves.
