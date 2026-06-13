package huffman;

import java.util.Map;

public class Main {
    public static void main(String[] args) {
        String text = "huffman encoding is a lossless data compression algorithm";
        System.out.println("Input: \"" + text + "\"\n");

        HuffmanCoding hc = new HuffmanCoding();

        // Step 1: Frequency table
        Map<Character, Integer> freq = hc.buildFrequencyTable(text);
        System.out.println("=== Frequency Table ===");
        freq.entrySet().stream()
                .sorted(Map.Entry.<Character, Integer>comparingByValue().reversed())
                .forEach(e -> System.out.printf("  '%s' : %d%n", e.getKey(), e.getValue()));

        // Step 2: Build tree
        HuffmanNode root = hc.buildTree(freq);
        System.out.println("\n=== Huffman Tree ===");
        System.out.println("└── [root " + root.frequency + "]");
        hc.printTree(root.left, "    ", true);
        hc.printTree(root.right, "    ", false);

        // Step 3: Generate codes
        Map<Character, String> codes = hc.generateCodes(root);
        System.out.println("\n=== Code Table ===");
        codes.entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .forEach(e -> System.out.printf("  '%s' → %s%n", e.getKey(), e.getValue()));

        // Step 4: Encode
        String encoded = hc.encode(text);
        System.out.println("\n=== Encoded (first 80 bits) ===");
        System.out.println(encoded.substring(0, Math.min(80, encoded.length())) + "...");

        // Step 5: Decode
        String decoded = hc.decode(encoded);
        System.out.println("\n=== Decoded ===");
        System.out.println(decoded);
        System.out.println("Match: " + text.equals(decoded));

        // Stats
        System.out.println("\n=== Compression Stats ===");
        hc.printStats(text, encoded);
    }
}
