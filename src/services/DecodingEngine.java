package services;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import utils.ByteArrayWrapper;
import utils.FileProccessor;
import utils.HeaderInfo;
import utils.HuffmanTree;

public class DecodingEngine {

  public void decode(String inputFilePath) {
    long globalStartTime = System.currentTimeMillis();
    Map<utils.ByteArrayWrapper, Long> symbolsFrequencies = new LinkedHashMap<>();
    Map<ByteArrayWrapper, String> huffmanCode = new HashMap<>();

    System.out.println(inputFilePath);
    String outputPath = getOutputPath(inputFilePath);
    System.out.println("Output Path: " + outputPath);

    // Read header and get frequencies
    System.out.println("Start Reading Header...");
    long startTime = System.currentTimeMillis();
    HeaderInfo headerInfo = utils.FileProccessor.readHeader(inputFilePath);
    symbolsFrequencies = headerInfo.frequencies;
    System.out.println("Finished Reading Header in: " + (System.currentTimeMillis() - startTime) + " ms");

    // Generating Huffman Codes
    System.out.println("Start Generating Huffman Codes...");
    startTime = System.currentTimeMillis();
    HuffmanGenerator huffmanGenerator = new HuffmanGenerator(symbolsFrequencies);
    huffmanCode = huffmanGenerator.buildHuffmanCodes();
    System.out.println("Finished Generating Huffman Codes in: " + (System.currentTimeMillis() - startTime) + " ms");

    // Building Huffman Tree for efficient decoding
    System.out.println("Start Building Huffman Tree...");
    startTime = System.currentTimeMillis();
    HuffmanTree huffmanTree = new HuffmanTree();
    for (Map.Entry<ByteArrayWrapper, String> entry : huffmanCode.entrySet()) {
      huffmanTree.insert(entry.getValue(), entry.getKey().getData());
    }
    System.out.println("Finished Building Huffman Tree in: " + (System.currentTimeMillis() - startTime) + " ms");

    // Decoding the content
    System.out.println("Start Decoding Content...");
    startTime = System.currentTimeMillis();
    FileProccessor.decodeAndWrite(inputFilePath, outputPath, huffmanTree, headerInfo);
    System.out.println("Finished Decoding Content in: " + (System.currentTimeMillis() - startTime) + " ms");
    System.out.println("Total Time: " + (System.currentTimeMillis() - globalStartTime) + " ms");
  }

  private String getOutputPath(String inputFilePath) {
    java.io.File inputFile = new java.io.File(inputFilePath);
    String parentDir = inputFile.getParent();
    if (parentDir == null) {
      parentDir = ".";
    }

    String fileName = inputFile.getName();

    // Remove .hc extension if present
    if (fileName.endsWith(".hc")) {
      fileName = fileName.substring(0, fileName.length() - 3);
    }

    String outputFileName = "extracted." + fileName;

    return parentDir + java.io.File.separator + outputFileName;
  }
}
