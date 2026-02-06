package utils;

import java.io.*;
import java.util.LinkedHashMap;
import java.util.Map;
import utils.HuffmanTree.TreeNode;


public class FileProccessor {
  static final int BUFFER_SIZE = 65536; // 64 KB

  /**
   * Efficiently reads the input file in chunks of specified size and computes
   * the frequency of each unique chunk.
   */
  public static Map<ByteArrayWrapper, Long> getFrequencies(
      String inputFilePath, int groupSize) {

    Map<ByteArrayWrapper, Long> frequencies = new LinkedHashMap<>();

    try (BufferedInputStream bis = new BufferedInputStream(
        new FileInputStream(inputFilePath), BUFFER_SIZE)) {

      byte[] chunk = new byte[groupSize];
      int bytesRead;

      while ((bytesRead = bis.read(chunk)) != -1) {

        // Handle last partial chunk safely
        byte[] actualChunk = (bytesRead == groupSize)
            ? chunk.clone()
            : java.util.Arrays.copyOf(chunk, bytesRead);

        ByteArrayWrapper key = new ByteArrayWrapper(actualChunk);
        frequencies.put(key, frequencies.getOrDefault(key, 0L) + 1);
      }

    } catch (IOException e) {
      throw new RuntimeException(e);
    }

    return frequencies;
  }

  /**
   * Encodes the input file and writes both header and encoded content to output
   * file.
   * Encoded File Format:
   * MetaData: [groupSize:4][entryCount:4][lastEntrySize:2][paddingBits:1]
   * Frequencies map :
   * [symbol1:groupSize][freq1:8]...[symbolN:lastEntrySize][freqN:8]
   * Encoded content
   */
  public static void encodeAndWrite(String inputFilePath, String outputPath,
      Map<ByteArrayWrapper, Long> frequencies, Map<ByteArrayWrapper, String> huffmanCodes, int groupSize) {
    try (DataOutputStream dos = new DataOutputStream(
        new BufferedOutputStream(new FileOutputStream(outputPath), BUFFER_SIZE))) {

      // Write header
      dos.writeInt(groupSize);
      dos.writeInt(frequencies.size());

      int entryIndex = 0;
      int totalEntries = frequencies.size();
      int lastEntrySize = groupSize;

      // Find last entry size
      for (Map.Entry<ByteArrayWrapper, Long> entry : frequencies.entrySet()) {
        if (entryIndex == totalEntries - 1) {
          lastEntrySize = entry.getKey().getData().length;
        }
        entryIndex++;
      }

      // Write last entry size
      dos.writeShort(lastEntrySize);

      // Placeholder for padding bits
      dos.writeByte(0);

      // Write all frequency entries
      for (Map.Entry<ByteArrayWrapper, Long> entry : frequencies.entrySet()) {
        byte[] keyData = entry.getKey().getData();
        long frequency = entry.getValue();

        dos.write(keyData);
        dos.writeLong(frequency);
      }

      // Encode and write content, tracking padding bits
      int paddingBits = 0;
      try (BufferedInputStream bis = new BufferedInputStream(
          new FileInputStream(inputFilePath), BUFFER_SIZE)) {

        byte[] buffer = new byte[groupSize];
        int bytesRead;
        StringBuilder bitBuffer = new StringBuilder();

        while ((bytesRead = bis.read(buffer)) != -1) {
          byte[] chunk = (bytesRead == groupSize)
              ? buffer.clone()
              : java.util.Arrays.copyOf(buffer, bytesRead);

          ByteArrayWrapper key = new ByteArrayWrapper(chunk);
          String huffmanCode = huffmanCodes.get(key);

          if (huffmanCode != null) {
            bitBuffer.append(huffmanCode);
          }

          // Write complete bytes
          while (bitBuffer.length() >= 8) {
            String byteStr = bitBuffer.substring(0, 8);
            int byteValue = Integer.parseInt(byteStr, 2);
            dos.writeByte(byteValue);
            bitBuffer.delete(0, 8);
          }
        }

        // Write remaining bits with zero padding
        if (bitBuffer.length() > 0) {
          paddingBits = 8 - bitBuffer.length();
          while (bitBuffer.length() < 8) {
            bitBuffer.append('0');
          }
          int byteValue = Integer.parseInt(bitBuffer.toString(), 2);
          dos.writeByte(byteValue);
        }
      }

      dos.flush();

      // Update padding bits in header
      try (java.io.RandomAccessFile file = new java.io.RandomAccessFile(outputPath, "rw")) {
        // Seek to position 10 (groupSize[4] + entryCount[4] + lastEntrySize[2])
        file.seek(10);
        file.writeByte(paddingBits);
      }

    } catch (IOException e) {
      System.err.println("Error encoding file: " + e.getMessage());
      throw new RuntimeException(e);
    }
  }

  /**
   * Efficiently reads the frequency dictionary from the compressed file.
   * Reads groupSize, entryCount, lastEntrySize, and paddingBits from header.
   * Then reads the frequency map accordingly.
   */
  public static HeaderInfo readHeader(String inputPath) {
    Map<ByteArrayWrapper, Long> frequencies = new LinkedHashMap<>();

    try (DataInputStream dis = new DataInputStream(
        new BufferedInputStream(new FileInputStream(inputPath), BUFFER_SIZE))) {

      int groupSize = dis.readInt();
      int entryCount = dis.readInt();
      int lastEntrySize = dis.readShort();
      int paddingBits = dis.readUnsignedByte();

      for (int i = 0; i < entryCount; i++) {
        byte[] keyData;

        if (i == entryCount - 1) {
          // Last entry uses lastEntrySize
          keyData = new byte[lastEntrySize];
        } else {
          // Non-last entries use groupSize
          keyData = new byte[groupSize];
        }

        dis.readFully(keyData);
        long frequency = dis.readLong();

        ByteArrayWrapper key = new ByteArrayWrapper(keyData);
        frequencies.put(key, frequency);
      }

      System.out.println("Dictionary loaded: " + entryCount + " entries, Padding bits: " + paddingBits);
      return new HeaderInfo(frequencies, groupSize, entryCount, lastEntrySize, paddingBits);
    } catch (IOException e) {
      System.err.println("Error reading dictionary: " + e.getMessage());
      throw new RuntimeException(e);
    }
  }

  /**
   * Decodes the encoded content from input file and writes the decoded content to output file.
   */
  public static void decodeAndWrite(String inputFilePath, String outputFilePath,
      HuffmanTree huffmanTree, HeaderInfo headerInfo) {

    try (
        DataInputStream dis = new DataInputStream(
            new BufferedInputStream(new FileInputStream(inputFilePath), BUFFER_SIZE));
        DataOutputStream dos = new DataOutputStream(
            new BufferedOutputStream(new FileOutputStream(outputFilePath), BUFFER_SIZE))) {

      // Skip entire header (metadata + frequency dictionary)
      dis.skip(headerInfo.totalHeaderSize);

      // Decode chunk by chunk
      byte[] allBytes = new byte[BUFFER_SIZE];
      int bytesRead = dis.read(allBytes);
      long totalBytesRead = 0;
      long totalEncodedBytes = new File(inputFilePath).length() - headerInfo.totalHeaderSize;
      TreeNode currentNode = huffmanTree.getRoot();

      while (bytesRead != -1) {
        totalBytesRead += bytesRead;

        // Check if this is the last chunk
        boolean isLastChunk = totalBytesRead >= totalEncodedBytes;
        int bitsToProcess = bytesRead * 8;
        if (isLastChunk) {
          bitsToProcess = bitsToProcess - headerInfo.paddingBits;
        }

        // Process bytes and traverse the Tree
        int bitsProcessed = 0;
        for (int i = 0; i < bytesRead && bitsProcessed < bitsToProcess; i++) {
          byte b = allBytes[i];
          for (int j = 7; j >= 0 && bitsProcessed < bitsToProcess; j--) {
            int bit = (b >> j) & 1;
            bitsProcessed++;

            if (bit == 0) {
              currentNode = currentNode.left;
            } else {
              currentNode = currentNode.right;
            }

            if (currentNode != null && currentNode.symbol != null) {
              dos.write(currentNode.symbol);
              currentNode = huffmanTree.getRoot();
            }
          }
        }

        bytesRead = dis.read(allBytes);
      }

      dos.flush();
    } catch (IOException e) {
      System.err.println("Error decoding file: " + e.getMessage());
      throw new RuntimeException(e);
    }
  }
}