package softwaretesting.cfg;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import softwaretesting.cfg.ControlFlowGraph.Edge;
import softwaretesting.cfg.ControlFlowGraph.Kind;
import softwaretesting.cfg.ControlFlowGraph.Node;

/**
 * Draws a control flow graph as a standalone SVG: the graph on the left, the code of each node on
 * the right. Edges to an earlier row (loops) are routed along the right side of the graph; edges
 * that would cross a node in the same column are routed along the left side.
 */
public final class CfgSvgRenderer {

    private static final int COLUMN_WIDTH = 110;
    private static final int ROW_HEIGHT = 74;
    private static final int RADIUS = 17;
    private static final int LEFT = 60;
    private static final int TOP = 92;
    private static final int LANE_GAP = 18;
    private static final int LEGEND_ROW = 24;

    private CfgSvgRenderer() {}

    public static String render(ControlFlowGraph graph) {
        int maxRow = graph.nodes().stream().mapToInt(Node::row).max().orElse(0);
        int maxColumn = graph.nodes().stream().mapToInt(Node::column).max().orElse(0);
        long backEdges = graph.edges().stream().filter(edge -> isBackEdge(graph, edge)).count();
        int graphRight = LEFT + (maxColumn + 1) * COLUMN_WIDTH + (int) backEdges * LANE_GAP + 20;
        int legendX = graphRight + 30;
        int legendWidth = 8 + 8 * graph.nodes().stream().mapToInt(node -> node.code().length()).max().orElse(0) + 40;
        int width = legendX + legendWidth;
        int height = Math.max(TOP + (maxRow + 1) * ROW_HEIGHT, TOP + 40 + graph.nodes().size() * LEGEND_ROW + 70);

        StringBuilder svg = new StringBuilder();
        svg.append(format("<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 %d %d\" width=\"%d\" height=\"%d\""
                + " font-family=\"system-ui, -apple-system, Segoe UI, sans-serif\" role=\"img\""
                + " aria-label=\"Control flow graph of %s\">%n", width, height, width, height, escape(graph.function())));
        svg.append("""
                <style>
                  .surface { fill: #fcfcfb; }
                  .node { fill: #f1f0ec; stroke: #52514e; stroke-width: 1.5; }
                  .decision { fill: #e3eefb; stroke: #2a78d6; stroke-width: 1.5; }
                  .edge { fill: none; stroke: #52514e; stroke-width: 1.5; stroke-linejoin: round; }
                  .arrow { fill: #52514e; }
                  .primary { fill: #0b0b0b; }
                  .secondary { fill: #52514e; }
                  .branch { fill: #0b0b0b; font-weight: 600; }
                  .code { fill: #0b0b0b; font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace; }
                  @media (prefers-color-scheme: dark) {
                    .surface { fill: #1a1a19; }
                    .node { fill: #2a2a28; stroke: #c3c2b7; }
                    .decision { fill: #1d2d42; stroke: #3987e5; }
                    .edge { stroke: #c3c2b7; }
                    .arrow { fill: #c3c2b7; }
                    .primary, .branch, .code { fill: #f0efec; }
                    .secondary { fill: #c3c2b7; }
                  }
                </style>
                <defs><marker id="arrow" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="7" markerHeight="7" orient="auto-start-reverse"><path class="arrow" d="M0 0 L10 5 L0 10 z"/></marker></defs>
                """);
        svg.append(format("<rect class=\"surface\" width=\"%d\" height=\"%d\"/>%n", width, height));
        svg.append(format("<text class=\"primary\" x=\"24\" y=\"34\" font-size=\"18\" font-weight=\"600\">CFG: %s</text>%n",
                escape(graph.function())));
        svg.append(format("<text class=\"secondary\" x=\"24\" y=\"58\" font-size=\"13\">"
                        + "Cyclomatic complexity V(G) = %d (%d decisions + 1)</text>%n",
                graph.cyclomaticComplexity(), graph.decisions()));

        int lane = 0;
        for (Edge edge : graph.edges()) {
            if (isBackEdge(graph, edge)) {
                double laneX = LEFT + (maxColumn + 1) * COLUMN_WIDTH + lane++ * LANE_GAP;
                drawBackEdge(svg, graph, edge, laneX);
            } else if (isBlocked(graph, edge)) {
                drawLeftDetour(svg, graph, edge);
            } else {
                drawStraightEdge(svg, graph, edge);
            }
        }
        graph.nodes().forEach(node -> drawNode(svg, node));
        drawLegend(svg, graph, legendX);
        svg.append("</svg>\n");
        return svg.toString();
    }

    private static double x(Node node) {
        return LEFT + node.column() * COLUMN_WIDTH + COLUMN_WIDTH / 2.0;
    }

    private static double y(Node node) {
        return TOP + node.row() * ROW_HEIGHT + ROW_HEIGHT / 2.0;
    }

    private static boolean isBackEdge(ControlFlowGraph graph, Edge edge) {
        return graph.node(edge.to()).row() <= graph.node(edge.from()).row();
    }

    /** A vertical edge that would pass through another node of the same column. */
    private static boolean isBlocked(ControlFlowGraph graph, Edge edge) {
        Node from = graph.node(edge.from());
        Node to = graph.node(edge.to());
        if (from.column() != to.column()) {
            return false;
        }
        for (int row = from.row() + 1; row < to.row(); row++) {
            if (graph.nodeAt(row, from.column()).isPresent()) {
                return true;
            }
        }
        return false;
    }

    private static void drawStraightEdge(StringBuilder svg, ControlFlowGraph graph, Edge edge) {
        Node from = graph.node(edge.from());
        Node to = graph.node(edge.to());
        double dx = x(to) - x(from);
        double dy = y(to) - y(from);
        double length = Math.hypot(dx, dy);
        double ux = dx / length;
        double uy = dy / length;
        double x1 = x(from) + ux * RADIUS;
        double y1 = y(from) + uy * RADIUS;
        double x2 = x(to) - ux * (RADIUS + 2);
        double y2 = y(to) - uy * (RADIUS + 2);
        svg.append(format("<line class=\"edge\" x1=\"%.1f\" y1=\"%.1f\" x2=\"%.1f\" y2=\"%.1f\" marker-end=\"url(#arrow)\"/>%n",
                x1, y1, x2, y2));
        // Label beside the first third of the edge, on its right-hand side.
        drawLabel(svg, edge, x1 + (x2 - x1) * 0.35 - uy * 10, y1 + (y2 - y1) * 0.35 + ux * 10 + 4);
    }

    private static void drawBackEdge(StringBuilder svg, ControlFlowGraph graph, Edge edge, double laneX) {
        Node from = graph.node(edge.from());
        Node to = graph.node(edge.to());
        List<double[]> points = List.of(
                new double[] {x(from) + RADIUS, y(from)},
                new double[] {laneX, y(from)},
                new double[] {laneX, y(to)},
                new double[] {x(to) + RADIUS + 2, y(to)});
        drawPolyline(svg, points);
        drawLabel(svg, edge, x(from) + RADIUS + 10, y(from) - 6);
    }

    private static void drawLeftDetour(StringBuilder svg, ControlFlowGraph graph, Edge edge) {
        Node from = graph.node(edge.from());
        Node to = graph.node(edge.to());
        double laneX = x(from) - COLUMN_WIDTH / 2.0 + 4;
        List<double[]> points = List.of(
                new double[] {x(from) - RADIUS, y(from)},
                new double[] {laneX, y(from)},
                new double[] {laneX, y(to)},
                new double[] {x(to) - RADIUS - 2, y(to)});
        drawPolyline(svg, points);
        drawLabel(svg, edge, x(from) - RADIUS - 16, y(from) - 6);
    }

    private static void drawPolyline(StringBuilder svg, List<double[]> points) {
        List<String> coordinates = new ArrayList<>();
        points.forEach(point -> coordinates.add(format("%.1f,%.1f", point[0], point[1])));
        svg.append(format("<polyline class=\"edge\" points=\"%s\" marker-end=\"url(#arrow)\"/>%n",
                String.join(" ", coordinates)));
    }

    private static void drawLabel(StringBuilder svg, Edge edge, double x, double y) {
        if (!edge.label().isEmpty()) {
            svg.append(format("<text class=\"branch\" x=\"%.1f\" y=\"%.1f\" font-size=\"12\" text-anchor=\"middle\">%s</text>%n",
                    x, y, edge.label()));
        }
    }

    private static void drawNode(StringBuilder svg, Node node) {
        double cx = x(node);
        double cy = y(node);
        switch (node.kind()) {
            case DECISION -> svg.append(format(
                    "<polygon class=\"decision\" points=\"%.1f,%.1f %.1f,%.1f %.1f,%.1f %.1f,%.1f\"/>%n",
                    cx, cy - RADIUS - 4, cx + RADIUS + 4, cy, cx, cy + RADIUS + 4, cx - RADIUS - 4, cy));
            case EXIT -> svg.append(format(
                    "<circle class=\"node\" cx=\"%.1f\" cy=\"%.1f\" r=\"%d\"/><circle class=\"node\" cx=\"%.1f\" cy=\"%.1f\" r=\"%d\"/>%n",
                    cx, cy, RADIUS, cx, cy, RADIUS - 4));
            case STATEMENT -> svg.append(format("<circle class=\"node\" cx=\"%.1f\" cy=\"%.1f\" r=\"%d\"/>%n",
                    cx, cy, RADIUS));
        }
        svg.append(format("<text class=\"primary\" x=\"%.1f\" y=\"%.1f\" font-size=\"13\" font-weight=\"600\" text-anchor=\"middle\">%d</text>%n",
                cx, cy + 4.5, node.id()));
    }

    private static void drawLegend(StringBuilder svg, ControlFlowGraph graph, int legendX) {
        int y = TOP + 18;
        svg.append(format("<text class=\"secondary\" x=\"%d\" y=\"%d\" font-size=\"12\" font-weight=\"600\">NODE</text>"
                + "<text class=\"secondary\" x=\"%d\" y=\"%d\" font-size=\"12\" font-weight=\"600\">CODE</text>%n",
                legendX, y, legendX + 44, y));
        for (Node node : graph.nodes()) {
            y += LEGEND_ROW;
            svg.append(format("<text class=\"primary\" x=\"%d\" y=\"%d\" font-size=\"13\" font-weight=\"600\">%d</text>"
                            + "<text class=\"code\" x=\"%d\" y=\"%d\" font-size=\"12\">%s</text>%n",
                    legendX + 8, y, node.id(), legendX + 44, y, escape(node.code())));
        }
        y += 40;
        double cx = legendX + 14;
        svg.append(format("<polygon class=\"decision\" points=\"%.1f,%d %.1f,%d %.1f,%d %.1f,%d\"/>"
                        + "<text class=\"secondary\" x=\"%.1f\" y=\"%d\" font-size=\"12\">decision</text>%n",
                cx, y - 10, cx + 10, y, cx, y + 10, cx - 10, y, cx + 18, y + 4));
        svg.append(format("<circle class=\"node\" cx=\"%.1f\" cy=\"%d\" r=\"9\"/>"
                        + "<text class=\"secondary\" x=\"%.1f\" y=\"%d\" font-size=\"12\">statement</text>%n",
                cx + 100, y, cx + 118, y + 4));
        svg.append(format("<circle class=\"node\" cx=\"%.1f\" cy=\"%d\" r=\"9\"/><circle class=\"node\" cx=\"%.1f\" cy=\"%d\" r=\"5\"/>"
                        + "<text class=\"secondary\" x=\"%.1f\" y=\"%d\" font-size=\"12\">exit (return / throw)</text>%n",
                cx + 210, y, cx + 210, y, cx + 228, y + 4));
    }

    private static String format(String pattern, Object... args) {
        return String.format(Locale.ROOT, pattern, args);
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
