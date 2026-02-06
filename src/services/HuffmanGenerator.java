package services;

import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

import utils.ByteArrayWrapper;

class Node {
  ByteArrayWrapper symbol;
  Long frequency;
  Node left;
  Node right;

  public Node(ByteArrayWrapper symbol, Long frequency) {
    this.symbol = symbol;
    this.frequency = frequency;
    this.left = null;
    this.right = null;
  }
}

public class HuffmanGenerator {
  private Map<ByteArrayWrapper, Long> frequencies;

  public HuffmanGenerator(Map<ByteArrayWrapper, Long> frequencies) {
    this.frequencies = frequencies;
  }

  public Map<ByteArrayWrapper, String> buildHuffmanCodes() {
    Map<ByteArrayWrapper, String> huffmanCode = new HashMap<>();
    // Generating the priority queue
    PriorityQueue<Node> pq = new PriorityQueue<>(Comparator.comparingLong(a -> a.frequency));
    for (ByteArrayWrapper symbol : frequencies.keySet()) {
      pq.add(new Node(symbol, frequencies.get(symbol)));
    }

    // Building the Huffman Tree
    while (pq.size() > 1) {
      Node left = pq.poll();
      Node right = pq.poll();
      Node merged = new Node(null, left.frequency + right.frequency);
      merged.left = left;
      merged.right = right;
      pq.add(merged);
    }
    Node root = pq.poll();

    // Generating codes by traversing the tree
    generateHuffmanCode(root, "", huffmanCode);
    return huffmanCode;
  }

  private void generateHuffmanCode(Node node, String code, Map<ByteArrayWrapper, String> huffmanCode) {
    if (node == null) {
      return;
    }
    if (node.left == null && node.right == null) {
      // Handle single symbol case: assign "0" if code is empty
      huffmanCode.put(node.symbol, code.isEmpty() ? "0" : code);
    }
    generateHuffmanCode(node.left, code + "0", huffmanCode);
    generateHuffmanCode(node.right, code + "1", huffmanCode);
  }

}
