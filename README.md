# Huffman's Coding

A Java implementation of the Huffman Coding algorithm for file compression and decompression.

## Overview

This project implements Huffman Coding, a lossless data compression algorithm that uses variable-length codes for different characters based on their frequency of occurrence. Characters that appear more frequently receive shorter bit sequences, while less frequent characters receive longer sequences, resulting in overall file compression.

## Features

- **File Encoding**: Compress files using Huffman Coding algorithm
- **File Decoding**: Decompress previously encoded files back to their original state
- **Flexible Byte Handling**: Supports encoding of arbitrary byte sequences
- **Command-line Interface**: Easy-to-use command-line arguments for encoding and decoding operations

## Project Structure

```
├── src/
│   ├── App.java                          # Main entry point
│   ├── services/
│   │   ├── EncodingEngine.java          # Handles file encoding/compression
│   │   ├── DecodingEngine.java          # Handles file decoding/decompression
│   │   └── HuffmanGenerator.java        # Builds Huffman tree and generates codes
│   └── utils/
│       ├── ArgsParser.java              # Command-line argument parser
│       ├── ByteArrayWrapper.java        # Wrapper for byte array comparison
│       ├── FileProccessor.java          # File I/O operations
│       ├── HeaderInfo.java              # Metadata for encoded files
│       └── HuffmanTree.java             # Huffman tree structure representation
└── bin/                                  # Compiled class files
    └── services/
        ├── Decoding/
        └── Encoding/
```

## Usage

### Compilation

```bash
javac -d bin src/**/*.java
```

### Encoding (Compression)

Compress a file using Huffman Coding:

```bash
java -cp bin App c <input_file> [n]
```

**Parameters:**
- `c` - Operation code for compression/encoding
- `<input_file>` - Path to the file to compress
- `[n]` - Optional parameter (integer)

**Example:**
```bash
java -cp bin App c document.txt
```

### Decoding (Decompression)

Decompress a previously encoded file:

```bash
java -cp bin App d <encoded_file>
```

**Parameters:**
- `d` - Operation code for decompression/decoding
- `<encoded_file>` - Path to the encoded file

**Example:**
```bash
java -cp bin App d document.txt.huff
```

## How It Works

### Encoding Process

1. **Frequency Analysis**: Analyzes the input file to count the frequency of each byte
2. **Tree Construction**: Builds a Huffman tree using a priority queue:
   - Creates a leaf node for each unique byte with its frequency
   - Repeatedly combines the two nodes with lowest frequency until only one node remains
3. **Code Generation**: Traverses the Huffman tree to generate variable-length binary codes:
   - Left path = 0, Right path = 1
   - More frequent bytes receive shorter codes
4. **File Writing**: Writes the encoded data with a header containing the Huffman tree information

### Decoding Process

1. **Header Reading**: Reads and reconstructs the Huffman tree from the file header
2. **Bit Stream Decoding**: Traverses the Huffman tree using the encoded bit stream
3. **Reconstruction**: Outputs the original bytes as they are decoded
4. **File Writing**: Writes the decompressed data to the output file

## Key Components

### HuffmanGenerator
Responsible for building the Huffman tree and generating optimal variable-length codes based on byte frequencies.

### EncodingEngine
Orchestrates the compression process:
- Reads input file
- Counts byte frequencies
- Generates Huffman codes
- Encodes the file content
- Writes output with metadata

### DecodingEngine
Orchestrates the decompression process:
- Reads encoded file header
- Reconstructs Huffman tree
- Decodes bit stream
- Writes original file content

### Utilities
- **ArgsParser**: Validates and parses command-line arguments
- **FileProccessor**: Handles file reading/writing operations
- **ByteArrayWrapper**: Enables byte arrays to be used as HashMap keys
- **HeaderInfo**: Manages metadata storage in encoded files

## Algorithm Complexity

- **Time Complexity**: O(n log k) where n is the file size and k is the number of unique bytes
- **Space Complexity**: O(k) for storing the Huffman tree and codes

## Compression Ratio

The compression efficiency depends on the input data:
- **Highly repetitive data**: Can achieve 70-90% compression
- **Random data**: May achieve little to no compression
- **Text files**: Typically achieves 40-60% compression

## Requirements

- Java 8 or higher
- Command-line environment (bash, zsh, cmd, etc.)

## Notes

- The encoded file includes header information containing the Huffman tree structure
- Original file content can be perfectly reconstructed from encoded files
- This implementation supports binary files, not just text files
