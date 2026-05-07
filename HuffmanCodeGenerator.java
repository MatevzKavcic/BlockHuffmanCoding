import java.util.HashMap;
import java.util.Map;

public class HuffmanCodeGenerator {

    public static Map<String, String> generateCodes(Node root) {

        Map<String, String> codes = new HashMap<>();

        buildCodes(root, "", codes);

        return codes;
    }

    private static void buildCodes(
            Node node,
            String code,
            Map<String, String> codes
    ) {

        if (node == null) return;

        // Leaf node = actual 16-bit block
        if (node.symbol != null) {

            codes.put(node.symbol, code);
            return;
        }

        buildCodes(node.left, code + "0", codes);
        buildCodes(node.right, code + "1", codes);
    }
}