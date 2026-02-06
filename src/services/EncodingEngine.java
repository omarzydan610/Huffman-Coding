package services;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

import utils.ByteArrayWrapper;
import utils.FileProccessor;

public class EncodingEngine {
  Map<ByteArrayWrapper, Long> symbolsFrequencies = new LinkedHashMap<>();
  Map<ByteArrayWrapper, String> huffmanCodes = new HashMap<>();

  public void encode(String inputFilePath, Integer groupSize) {
    long globalStartTime = System.currentTimeMillis();
    // Preparing output file path
    System.out.println(inputFilePath + ", " + groupSize);
    String outputPath = getOutputPath(inputFilePath, groupSize);
    System.out.println("Output Path: " + outputPath);

    // Get original file size
    long originalFileSize = new java.io.File(inputFilePath).length();

    // Getting symbols frequencies
    long startTime = System.currentTimeMillis();
    System.out.println("Start Getting Frequencies...");
    symbolsFrequencies = FileProccessor.getFrequencies(inputFilePath, groupSize);
    System.out.println("Finished Getting Frequencies in: " + (System.currentTimeMillis() - startTime) + " ms");

    // Generating Huffman Code
    System.out.println("Start Generating Huffman Codes...");
    startTime = System.currentTimeMillis();
    HuffmanGenerator huffmanGenerator = new HuffmanGenerator(symbolsFrequencies);
    huffmanCodes = huffmanGenerator.buildHuffmanCodes();
    System.out.println("Finished Generating Huffman Codes in: " + (System.currentTimeMillis() - startTime) + " ms");

    // Generating Encoded File
    System.out.println("Start Generating Encoded File...");
    startTime = System.currentTimeMillis();
    FileProccessor.encodeAndWrite(inputFilePath, outputPath, symbolsFrequencies, huffmanCodes, groupSize);
    System.out.println("Finished Generating Encoded File in: " + (System.currentTimeMillis() - startTime) + " ms");
    System.out.println("Total Time: " + (System.currentTimeMillis() - globalStartTime) + " ms");

    // Get encoded file size and compression ratio
    long encodedFileSize = new java.io.File(outputPath).length();
    double compressionRatio = ((double) encodedFileSize / originalFileSize);
    System.out.println("---------");
    System.out.println("Original File Size: " + originalFileSize + " bytes");
    System.out.println("Encoded File Size: " + encodedFileSize + " bytes");
    System.out.println("Compression Ratio: " + String.format("%.2f", compressionRatio));
  }

  private String getOutputPath(String inputFilePath, Integer groupSize) {
    java.io.File inputFile = new java.io.File(inputFilePath);
    String parentDir = inputFile.getParent();
    if (parentDir == null) {
      parentDir = ".";
    }

    String fileName = inputFile.getName();
    String outputFileName = "22010966." + groupSize + "." + fileName + ".hc";

    return new java.io.File(parentDir, outputFileName).getAbsolutePath();
  }
}
