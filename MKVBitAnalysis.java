import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

public class MKVBitAnalysis {

    public static void main(String[] args) throws IOException {

        String filePath = "5secFilm.mkv";

        // Get 8-bit and 16-bit frequency maps
        Map<String, Integer> blocks8 = getBlockFrequencies(filePath, 8);
        Map<String, Integer> blocks16 = getBlockFrequencies(filePath, 16);

        // visuals for printing
        printMap(blocks16, 10, "16-bit Blocks");
        printMap(blocks8, 10, "8-bit Blocks");

        // now hashmap probabilitiou
        Map<String, Double> probabilities8 =
                calculateProbabilities(blocks8);

        // probability visuals
        printProbabilityMap(probabilities8, 10,
                "8-bit Probabilities");
    }

    /**
     * read MKV in split into bit blocks.
     * return frequency map.
     */
    public static Map<String, Integer> getBlockFrequencies(
            String filePath,
            int blockSize
    ) throws IOException {

        String bitString = readFileAsBitString(filePath);

        // Count block frequencies
        Map<String, Integer> frequencies = new HashMap<>();

        for (int i = 0;
             i + blockSize <= bitString.length();
             i += blockSize) {

            String block =
                    bitString.substring(i, i + blockSize);

            frequencies.put(
                    block,
                    frequencies.getOrDefault(block, 0) + 1
            );
        }

        return frequencies;
    }

    /**
     * printej hashmap prvih n blokov.
     */
    public static void printMap(
            Map<String, Integer> map,
            int limit,
            String title
    ) {

        System.out.println("\n--- " + title + " ---");

        int count = 0;

        for (Map.Entry<String, Integer> entry : map.entrySet()) {

            System.out.println(
                    entry.getKey() + " -> " + entry.getValue()
            );

            count++;

            if (count >= limit) {
                break;
            }
        }
    }

    /**
     * Create a probablity map for the given map.
     */
    public static Map<String, Double> calculateProbabilities(
            Map<String, Integer> frequencies
    ) {

        Map<String, Double> probabilities =
                new HashMap<>();

        int total = 0;

        // Sum all frequencies
        for (int value : frequencies.values()) {
            total += value;
        }

        // Compute probabilities
        for (Map.Entry<String, Integer> entry
                : frequencies.entrySet()) {

            double probability =
                    (double) entry.getValue() / total;

            probabilities.put(
                    entry.getKey(),
                    probability
            );
        }

        return probabilities;
    }

    /**
     * Prints first N probability entries.
     */
    public static void printProbabilityMap(
            Map<String, Double> map,
            int limit,
            String title
    ) {

        System.out.println("\n--- " + title + " ---");

        int count = 0;

        for (Map.Entry<String, Double> entry : map.entrySet()) {

            System.out.printf(
                    "%s -> %.6f%n",
                    entry.getKey(),
                    entry.getValue()
            );

            count++;

            if (count >= limit) {
                break;
            }
        }
    }

    /**
     * Coverts file into string.
     */
    public static String readFileAsBitString(String filePath) throws IOException {
    
    byte[] data = Files.readAllBytes(Paths.get(filePath));
    StringBuilder bits = new StringBuilder();

    for (byte b : data) {
        bits.append(
                String.format("%8s", Integer.toBinaryString(b & 0xFF))
                        .replace(' ', '0')
        );
    }

    return bits.toString();
}
}