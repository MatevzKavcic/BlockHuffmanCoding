// File: FinalHuffmanAnalysis.java

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.PriorityQueue;

public class FinalHuffmanAnalysis {

    private static final int BLOCK_SIZE_8 = 8;
    private static final int BLOCK_SIZE_16 = 16;

    public static void main(String[] args) throws IOException {
        String mkvPath = args.length > 0 ? args[0] : "5secFilm.mkv";

        String bitString = MKVBitAnalysis.readFileAsBitString(mkvPath);
        long originalBits = bitString.length();
        long usedOriginalBits = (originalBits / BLOCK_SIZE_16) * BLOCK_SIZE_16;
        long ignoredBits = originalBits - usedOriginalBits;
        long originalBytes = Files.size(Paths.get(mkvPath));

        Map<String, Integer> blocks16 = MKVBitAnalysis.getBlockFrequencies(mkvPath, BLOCK_SIZE_16);
        Map<String, Integer> blocks8 = MKVBitAnalysis.getBlockFrequencies(mkvPath, BLOCK_SIZE_8);

        Map<String, Double> probabilities16Direct = MKVBitAnalysis.calculateProbabilities(blocks16);
        Node root16Direct = buildHuffmanTree(probabilities16Direct);
        Map<String, String> codes16Direct = HuffmanCodeGenerator.generateCodes(root16Direct);
        long encodedBits16Direct = encodeBitStringLength(bitString, codes16Direct, BLOCK_SIZE_16);
        long encodedBytes16Direct = (encodedBits16Direct + 7) / 8;

        Map<String, Double> probabilities8Measured = MKVBitAnalysis.calculateProbabilities(blocks8);
        Map<String, Double> probabilities8All = buildAll8BitProbabilities(probabilities8Measured);
        Map<String, Double> probabilities16EstimatedFrom8 = buildAll16BitProbabilitiesFrom8(probabilities8All);
        Node root16EstimatedFrom8 = buildHuffmanTree(probabilities16EstimatedFrom8);
        Map<String, String> codes16EstimatedFrom8 = HuffmanCodeGenerator.generateCodes(root16EstimatedFrom8);
        long encodedBits16EstimatedFrom8 = encodeBitStringLength(bitString, codes16EstimatedFrom8, BLOCK_SIZE_16);
        long encodedBytes16EstimatedFrom8 = (encodedBits16EstimatedFrom8 + 7) / 8;

        System.out.println("=== FINAL HUFFMAN ANALYSIS ===");
        System.out.println("MKV file: " + mkvPath);
        System.out.println("Original MKV size: " + originalBytes + " bytes");
        System.out.println("Original bit length: " + originalBits + " bits");
        System.out.println("Encoded source length (full 16-bit blocks only): " + usedOriginalBits + " bits");
        System.out.println("Ignored leftover bits: " + ignoredBits);

        printResultSection(
                "TEST A - DIRECT 16-BIT PROBABILITIES",
                encodedBits16Direct,
                encodedBytes16Direct,
                usedOriginalBits
        );

        printResultSection(
                "TEST B - 8-BIT MODEL, ESTIMATED 16-BIT PROBABILITIES",
                encodedBits16EstimatedFrom8,
                encodedBytes16EstimatedFrom8,
                usedOriginalBits
        );

        printComparisonSection(
                encodedBits16Direct,
                encodedBits16EstimatedFrom8,
                encodedBytes16Direct,
                encodedBytes16EstimatedFrom8
        );

        System.out.println("\n=== SAMPLE HUFFMAN CODES: TEST A ===");
        printTopCodes(probabilities16Direct, codes16Direct, 15);

        System.out.println("\n=== SAMPLE HUFFMAN CODES: TEST B ===");
        printTopCodes(probabilities16EstimatedFrom8, codes16EstimatedFrom8, 15);

        System.out.println("\n=== HUFFMAN TREE (TOP LEVELS): TEST A ===");
        printTree(root16Direct, "", true, 4);

        System.out.println("\n=== HUFFMAN TREE (TOP LEVELS): TEST B ===");
        printTree(root16EstimatedFrom8, "", true, 4);

        System.out.println("\nNOTE:");
        System.out.println("- Both results represent encoded payload size only.");
        System.out.println("- They do not include the cost of storing the Huffman tree/codebook.");
        System.out.println("- Both tests encode the same actual 16-bit block stream from the MKV file.");
        System.out.println("- Test A uses measured 16-bit probabilities directly.");
        System.out.println("- Test B uses measured 8-bit probabilities and estimates 16-bit probabilities from them.");
    }

    private static void printResultSection(
            String title,
            long encodedBits,
            long encodedBytes,
            long usedOriginalBits
    ) {
        double compressionRatio = usedOriginalBits == 0 ? 0.0 : (double) encodedBits / usedOriginalBits;
        double savedPercent = usedOriginalBits == 0 ? 0.0 : (1.0 - ((double) encodedBits / usedOriginalBits)) * 100.0;

        System.out.println("\n=== " + title + " ===");
        System.out.println("Huffman encoded length: " + encodedBits + " bits");
        System.out.println("Huffman encoded size: " + encodedBytes + " bytes");
        System.out.printf("Compression ratio: %.6f%n", compressionRatio);
        System.out.printf("Space saved: %.2f%%%n", savedPercent);
    }

    private static void printComparisonSection(
            long bitsA,
            long bitsB,
            long bytesA,
            long bytesB
    ) {
        System.out.println("\n=== TEST A vs TEST B ===");
        System.out.println("Test A encoded size: " + bytesA + " bytes");
        System.out.println("Test B encoded size: " + bytesB + " bytes");

        if (bitsA < bitsB) {
            System.out.println("Result: Test A compresses better than Test B.");
        } else if (bitsA > bitsB) {
            System.out.println("Result: Test B compresses better than Test A.");
        } else {
            System.out.println("Result: Both tests produce the same encoded size.");
        }

        long bitDifference = Math.abs(bitsA - bitsB);
        long byteDifference = Math.abs(bytesA - bytesB);

        System.out.println("Bit difference: " + bitDifference + " bits");
        System.out.println("Byte difference: " + byteDifference + " bytes");
    }

    private static Map<String, Double> buildAll8BitProbabilities(Map<String, Double> measuredProbabilities) {
        Map<String, Double> allProbabilities = new HashMap<>();

        for (int i = 0; i < 256; i++) {
            String block = toBinaryString(i, BLOCK_SIZE_8);
            allProbabilities.put(block, measuredProbabilities.getOrDefault(block, 0.0));
        }

        return allProbabilities;
    }

    private static Map<String, Double> buildAll16BitProbabilitiesFrom8(Map<String, Double> probabilities8) {
        Map<String, Double> probabilities16 = new HashMap<>();

        for (int first = 0; first < 256; first++) {
            String first8 = toBinaryString(first, BLOCK_SIZE_8);
            double p1 = probabilities8.getOrDefault(first8, 0.0);

            for (int second = 0; second < 256; second++) {
                String second8 = toBinaryString(second, BLOCK_SIZE_8);
                double p2 = probabilities8.getOrDefault(second8, 0.0);
                probabilities16.put(first8 + second8, p1 * p2);
            }
        }

        return probabilities16;
    }

    private static Node buildHuffmanTree(Map<String, Double> probabilities) {
        PriorityQueue<Node> queue = new PriorityQueue<>();

        for (Map.Entry<String, Double> entry : probabilities.entrySet()) {
            if (entry.getValue() > 0.0) {
                queue.add(new Node(entry.getKey(), entry.getValue()));
            }
        }

        if (queue.isEmpty()) {
            return null;
        }

        if (queue.size() == 1) {
            return queue.poll();
        }

        while (queue.size() > 1) {
            Node left = queue.poll();
            Node right = queue.poll();

            Node parent = new Node(null, left.prob + right.prob);
            parent.left = left;
            parent.right = right;

            queue.add(parent);
        }

        return queue.poll();
    }

    private static long encodeBitStringLength(String bitString, Map<String, String> codes, int blockSize) {
        long encodedLength = 0L;

        for (int i = 0; i + blockSize <= bitString.length(); i += blockSize) {
            String block = bitString.substring(i, i + blockSize);
            String code = codes.get(block);

            if (code == null) {
                throw new IllegalStateException("Missing Huffman code for block: " + block);
            }

            encodedLength += code.length();
        }

        return encodedLength;
    }

    private static void printTopCodes(Map<String, Double> probabilities, Map<String, String> codes, int limit) {
        probabilities.entrySet().stream()
                .filter(entry -> entry.getValue() > 0.0)
                .sorted(Map.Entry.<String, Double>comparingByValue(Comparator.reverseOrder()))
                .limit(limit)
                .forEach(entry -> {
                    String symbol = entry.getKey();
                    String code = codes.get(symbol);
                    System.out.printf(
                            "%s | p=%.10f | code=%s | len=%d%n",
                            symbol,
                            entry.getValue(),
                            code,
                            code.length()
                    );
                });
    }

    private static void printTree(Node node, String prefix, boolean isLeft, int maxDepth) {
        printTreeRecursive(node, prefix, isLeft, 0, maxDepth);
    }

    private static void printTreeRecursive(Node node, String prefix, boolean isLeft, int depth, int maxDepth) {
        if (node == null || depth > maxDepth) {
            return;
        }

        String label = node.symbol == null
                ? String.format("[p=%.8f]", node.prob)
                : String.format("%s [p=%.8f]", node.symbol, node.prob);

        System.out.println(prefix + (isLeft ? "├── " : "└── ") + label);

        if (depth == maxDepth) {
            return;
        }

        printTreeRecursive(node.left, prefix + (isLeft ? "│   " : "    "), true, depth + 1, maxDepth);
        printTreeRecursive(node.right, prefix + (isLeft ? "│   " : "    "), false, depth + 1, maxDepth);
    }

    private static String toBinaryString(int value, int width) {
        return String.format("%" + width + "s", Integer.toBinaryString(value)).replace(' ', '0');
    }
}