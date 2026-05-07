class Node implements Comparable<Node> {

    String symbol;   // 16-bit block
    double prob;

    Node left;
    Node right;

    Node(String symbol, double prob) {
        this.symbol = symbol;
        this.prob = prob;
    }

    public int compareTo(Node other) {
        return Double.compare(this.prob, other.prob);
    }
}