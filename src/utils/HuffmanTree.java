package utils;

public class HuffmanTree {
  public class TreeNode {
    public TreeNode left;
    public TreeNode right;
    public byte[] symbol;
  }

  private TreeNode root;

  public HuffmanTree() {
    root = new TreeNode();
  }

  public void insert(String code, byte[] symbol) {
    TreeNode current = root;
    for (char bit : code.toCharArray()) {
      if (bit == '0') {
        if (current.left == null) {
          current.left = new TreeNode();
        }
        current = current.left;
      } else {
        if (current.right == null) {
          current.right = new TreeNode();
        }
        current = current.right;
      }
    }
    current.symbol = symbol;
  }

  public TreeNode getRoot() {
    return root;
  }
}
