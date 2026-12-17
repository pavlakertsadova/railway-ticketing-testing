package softwaretesting.cfg;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Control flow graph of one function. Nodes are placed on a grid (row, column) for drawing.
 *
 * @param function the function signature shown as the title
 */
public record ControlFlowGraph(String function, List<Node> nodes, List<Edge> edges) {

    public enum Kind {
        STATEMENT,
        DECISION,
        /** A node that leaves the function: return or throw. */
        EXIT
    }

    public record Node(int id, Kind kind, int row, int column, String code) {}

    /** @param label "T" or "F" for the branches of a decision, empty otherwise */
    public record Edge(int from, int to, String label) {}

    public Node node(int id) {
        return nodes.stream()
                .filter(node -> node.id() == id)
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No node " + id));
    }

    public long decisions() {
        return nodes.stream().filter(node -> node.kind() == Kind.DECISION).count();
    }

    /**
     * McCabe's V(G) = E - N + 2, after joining all exit nodes into one virtual end node.
     * For graphs with binary decisions only, this equals decisions + 1.
     */
    public long cyclomaticComplexity() {
        long exits = nodes.stream().filter(node -> node.kind() == Kind.EXIT).count();
        return (edges.size() + exits) - (nodes.size() + 1) + 2;
    }

    public Optional<Node> nodeAt(int row, int column) {
        return nodes.stream().filter(node -> node.row() == row && node.column() == column).findFirst();
    }

    public static Builder builder(String function) {
        return new Builder(function);
    }

    public static final class Builder {
        private final String function;
        private final List<Node> nodes = new ArrayList<>();
        private final List<Edge> edges = new ArrayList<>();

        private Builder(String function) {
            this.function = function;
        }

        public Builder statement(int id, int row, int column, String code) {
            nodes.add(new Node(id, Kind.STATEMENT, row, column, code));
            return this;
        }

        public Builder decision(int id, int row, int column, String code) {
            nodes.add(new Node(id, Kind.DECISION, row, column, code));
            return this;
        }

        public Builder exit(int id, int row, int column, String code) {
            nodes.add(new Node(id, Kind.EXIT, row, column, code));
            return this;
        }

        public Builder edge(int from, int to) {
            return edge(from, to, "");
        }

        public Builder edge(int from, int to, String label) {
            edges.add(new Edge(from, to, label));
            return this;
        }

        public ControlFlowGraph build() {
            return new ControlFlowGraph(function, List.copyOf(nodes), List.copyOf(edges));
        }
    }
}
