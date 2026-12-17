package softwaretesting.cfg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import softwaretesting.cfg.ControlFlowGraph.Edge;
import softwaretesting.cfg.ControlFlowGraph.Kind;
import softwaretesting.cfg.ControlFlowGraph.Node;

class RailwayGraphsTest {

    static Stream<Arguments> graphs() {
        return RailwayGraphs.all().entrySet().stream().map(entry -> Arguments.of(entry.getKey(), entry.getValue()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("graphs")
    void everyDecisionHasOneTrueAndOneFalseBranch(String name, ControlFlowGraph graph) {
        for (Node node : graph.nodes()) {
            List<String> labels = graph.edges().stream()
                    .filter(edge -> edge.from() == node.id())
                    .map(Edge::label)
                    .sorted()
                    .toList();
            switch (node.kind()) {
                case DECISION -> assertEquals(List.of("F", "T"), labels, "node " + node.id());
                case STATEMENT -> assertEquals(List.of(""), labels, "node " + node.id());
                case EXIT -> assertEquals(List.of(), labels, "node " + node.id());
            }
        }
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("graphs")
    void everyNodeExceptTheFirstIsReachable(String name, ControlFlowGraph graph) {
        graph.nodes().stream().skip(1).forEach(node -> assertTrue(
                graph.edges().stream().anyMatch(edge -> edge.to() == node.id()), "node " + node.id()));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("graphs")
    void cyclomaticComplexityEqualsDecisionsPlusOne(String name, ControlFlowGraph graph) {
        assertEquals(graph.decisions() + 1, graph.cyclomaticComplexity());
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("graphs")
    void nodesDoNotOverlap(String name, ControlFlowGraph graph) {
        assertEquals(graph.nodes().size(),
                graph.nodes().stream().map(node -> node.row() + "," + node.column()).distinct().count());
    }

    @Test
    void expectedComplexities() {
        Map<String, Long> expected = Map.of("search", 4L, "leg-price", 5L, "trip-price", 3L, "book", 3L);
        RailwayGraphs.all().forEach((name, graph) -> assertEquals(expected.get(name), graph.cyclomaticComplexity(), name));
        assertTrue(RailwayGraphs.all().values().stream()
                .allMatch(graph -> graph.nodes().stream().anyMatch(node -> node.kind() == Kind.EXIT)));
    }
}
