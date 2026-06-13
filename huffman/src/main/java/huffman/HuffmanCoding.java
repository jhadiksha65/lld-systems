package huffman;

import java.util.*;

/**
 * Huffman Encoding & Decoding system.
 *
 * Steps:
 *   1. Build frequency table from input text.
 *   2. Build Huffman tree using a min-heap (PriorityQueue).
 *      - Each character starts as a leaf.
 *      - The two lowest-frequency nodes are merged into an internal node.
 *      - Repeat until one root remains.
 *   3. Generate codes by traversing the tree (left=0, right=1).
 *   4. Encode: replace each character with its Huffman code.
 *   5. Decode: walk the tree bit-by-bit.
 */
public class HuffmanCoding {

    private HuffmanNode root;
    private final Map<Character, String> codeTable = new LinkedHashMap<>();

    // ---- 1. Frequency table -------------------------------------------

    public Map<Character, Integer> buildFrequencyTable(String text) {
        Map<Character, Integer> freq = new LinkedHashMap<>();
        for (char c : text.toCharArray()) {
            freq.merge(c, 1, Integer::sum);
        }
        return freq;
    }

    // ---- 2. Huffman tree ----------------------------------------------

    public HuffmanNode buildTree(Map<Character, Integer> freqTable) {
        if (freqTable.isEmpty()) throw new IllegalArgumentException("Empty frequency table");

        PriorityQueue<HuffmanNode> minHeap = new PriorityQueue<>();
        freqTable.forEach((ch, freq) -> minHeap.add(new HuffmanNode(ch, freq)));

        // Single character edge case
        if (minHeap.size() == 1) {
            HuffmanNode single = minHeap.poll();
            root = new HuffmanNode(single, new HuffmanNode('\0', 0));
        } else {
            while (minHeap.size() > 1) {
                HuffmanNode left = minHeap.poll();   // lowest freq
                HuffmanNode right = minHeap.poll();  // second lowest
                minHeap.add(new HuffmanNode(left, right));
            }
            root = minHeap.poll();
        }
        return root;
    }

    // ---- 3. Code generation -------------------------------------------

    public Map<Character, String> generateCodes(HuffmanNode node) {
        codeTable.clear();
        generateCodesHelper(node, "");
        return codeTable;
    }

    private void generateCodesHelper(HuffmanNode node, String code) {
        if (node == null) return;
        if (node.isLeaf()) {
            codeTable.put(node.character, code.isEmpty() ? "0" : code);
            return;
        }
        generateCodesHelper(node.left, code + "0");
        generateCodesHelper(node.right, code + "1");
    }

    // ---- 4. Encode ----------------------------------------------------

    public String encode(String text) {
        if (codeTable.isEmpty()) throw new IllegalStateException("Generate codes first");
        StringBuilder sb = new StringBuilder();
        for (char c : text.toCharArray()) {
            sb.append(codeTable.get(c));
        }
        return sb.toString();
    }

    // ---- 5. Decode ----------------------------------------------------

    public String decode(String encodedBits) {
        if (root == null) throw new IllegalStateException("Build tree first");
        StringBuilder result = new StringBuilder();
        HuffmanNode cur = root;
        for (char bit : encodedBits.toCharArray()) {
            cur = (bit == '0') ? cur.left : cur.right;
            if (cur.isLeaf()) {
                result.append(cur.character);
                cur = root;
            }
        }
        return result.toString();
    }

    // ---- Utility: print tree ------------------------------------------

    public void printTree(HuffmanNode node, String indent, boolean isLeft) {
        if (node == null) return;
        String label = node.isLeaf()
                ? "'" + node.character + "' (" + node.frequency + ")"
                : "[" + node.frequency + "]";
        System.out.println(indent + (isLeft ? "├── " : "└── ") + label);
        String nextIndent = indent + (isLeft ? "│   " : "    ");
        printTree(node.left, nextIndent, true);
        printTree(node.right, nextIndent, false);
    }

    // ---- Stats --------------------------------------------------------

    public void printStats(String original, String encoded) {
        int originalBits = original.length() * 8;
        int encodedBits  = encoded.length();
        double ratio = (1.0 - (double) encodedBits / originalBits) * 100;
        System.out.printf("Original : %d chars = %d bits%n", original.length(), originalBits);
        System.out.printf("Encoded  : %d bits%n", encodedBits);
        System.out.printf("Compression: %.1f%% reduction%n", ratio);
    }
}
