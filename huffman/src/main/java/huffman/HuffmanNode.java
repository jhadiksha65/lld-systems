package huffman;

/**
 * Node in the Huffman tree.
 * Leaf nodes carry a character; internal nodes carry frequency sums.
 */
public class HuffmanNode implements Comparable<HuffmanNode> {
    final char character;   // '\0' for internal nodes
    final int frequency;
    final HuffmanNode left, right;

    // Leaf constructor
    public HuffmanNode(char character, int frequency) {
        this.character = character;
        this.frequency = frequency;
        this.left = null;
        this.right = null;
    }

    // Internal node constructor
    public HuffmanNode(HuffmanNode left, HuffmanNode right) {
        this.character = '\0';
        this.frequency = left.frequency + right.frequency;
        this.left = left;
        this.right = right;
    }

    public boolean isLeaf() { return left == null && right == null; }

    @Override
    public int compareTo(HuffmanNode other) {
        return Integer.compare(this.frequency, other.frequency);
    }
}
