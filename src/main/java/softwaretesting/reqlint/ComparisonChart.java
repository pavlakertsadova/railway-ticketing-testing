package softwaretesting.reqlint;

import java.util.List;
import java.util.Locale;

/**
 * Renders a standalone SVG bar chart: share of requirements failing each per-requirement check,
 * one bar per document. Colors follow the light and dark themes of the viewer.
 */
public final class ComparisonChart {

    private static final List<String> CHECKS = List.of("BR2", "BR4", "BR5", "BR6", "BR7", "BR15");
    private static final int MAX_SERIES = 2;

    private static final int WIDTH = 760;
    private static final int LEFT = 220;
    private static final int RIGHT = 70;
    private static final int TOP = 96;
    private static final int BAR_HEIGHT = 14;
    private static final int BAR_GAP = 2;
    private static final int GROUP_GAP = 20;
    private static final int RADIUS = 4;

    private ComparisonChart() {}

    public static String render(List<LintResult> results) {
        if (results.isEmpty() || results.size() > MAX_SERIES) {
            throw new IllegalArgumentException("The chart compares 1 to " + MAX_SERIES + " documents");
        }
        int groupHeight = results.size() * BAR_HEIGHT + (results.size() - 1) * BAR_GAP;
        int plotHeight = CHECKS.size() * (groupHeight + GROUP_GAP) - GROUP_GAP;
        int plotWidth = WIDTH - LEFT - RIGHT;
        int height = TOP + plotHeight + 48;

        StringBuilder svg = new StringBuilder();
        svg.append(String.format(Locale.ROOT,
                "<svg xmlns=\"http://www.w3.org/2000/svg\" viewBox=\"0 0 %d %d\" width=\"%d\" height=\"%d\""
                        + " font-family=\"system-ui, -apple-system, Segoe UI, sans-serif\" role=\"img\""
                        + " aria-labelledby=\"title desc\">%n",
                WIDTH, height, WIDTH, height));
        svg.append("""
                <title id="title">Requirements failing each checklist item</title>
                <desc id="desc">Share of requirements that fail each automated check of the Lab 2 checklist, per document.</desc>
                <style>
                  .surface { fill: #fcfcfb; }
                  .primary { fill: #0b0b0b; }
                  .secondary { fill: #52514e; }
                  .grid { stroke: #e4e3de; stroke-width: 1; }
                  .axis { stroke: #b9b8b2; stroke-width: 1; }
                  .series-1 { fill: #2a78d6; }
                  .series-2 { fill: #eb6834; }
                  @media (prefers-color-scheme: dark) {
                    .surface { fill: #1a1a19; }
                    .primary { fill: #f0efec; }
                    .secondary { fill: #c3c2b7; }
                    .grid { stroke: #2f2f2d; }
                    .axis { stroke: #5a5955; }
                    .series-1 { fill: #3987e5; }
                    .series-2 { fill: #d95926; }
                  }
                </style>
                """);
        svg.append(String.format(Locale.ROOT, "<rect class=\"surface\" width=\"%d\" height=\"%d\"/>%n", WIDTH, height));
        svg.append("<text class=\"primary\" x=\"24\" y=\"34\" font-size=\"18\" font-weight=\"600\">"
                + "Requirements failing each checklist item</text>\n");
        svg.append("<text class=\"secondary\" x=\"24\" y=\"56\" font-size=\"13\">"
                + "Share of requirements in the document, automated checks only</text>\n");

        int legendX = 24;
        for (int s = 0; s < results.size(); s++) {
            svg.append(String.format(Locale.ROOT,
                    "<rect class=\"series-%d\" x=\"%d\" y=\"70\" width=\"12\" height=\"12\" rx=\"2\"/>"
                            + "<text class=\"primary\" x=\"%d\" y=\"80\" font-size=\"13\">%s</text>%n",
                    s + 1, legendX, legendX + 18, escape(results.get(s).label())));
            legendX += 30 + 8 * results.get(s).label().length();
        }

        for (int percent = 0; percent <= 100; percent += 25) {
            double x = LEFT + plotWidth * percent / 100.0;
            svg.append(String.format(Locale.ROOT,
                    "<line class=\"%s\" x1=\"%.1f\" y1=\"%d\" x2=\"%.1f\" y2=\"%d\"/>"
                            + "<text class=\"secondary\" x=\"%.1f\" y=\"%d\" font-size=\"12\" text-anchor=\"middle\">%d %%</text>%n",
                    percent == 0 ? "axis" : "grid", x, TOP - 6, x, TOP + plotHeight + 6,
                    x, TOP + plotHeight + 24, percent));
        }

        for (int c = 0; c < CHECKS.size(); c++) {
            String check = CHECKS.get(c);
            int groupTop = TOP + c * (groupHeight + GROUP_GAP);
            svg.append(String.format(Locale.ROOT,
                    "<text class=\"primary\" x=\"%d\" y=\"%d\" font-size=\"13\" text-anchor=\"end\">"
                            + "<tspan font-weight=\"600\">%s</tspan> %s</text>%n",
                    LEFT - 12, groupTop + groupHeight / 2 + 4, check, escape(Checklist.CHECKS.get(check))));
            for (int s = 0; s < results.size(); s++) {
                LintResult result = results.get(s);
                double share = result.failingShare(check);
                double width = plotWidth * share;
                int y = groupTop + s * (BAR_HEIGHT + BAR_GAP);
                String tooltip = String.format(Locale.ROOT, "%s, %s: %d of %d requirements (%.0f %%)",
                        result.label(), check, result.failingCount(check), result.requirements().size(), share * 100);
                svg.append("<g><title>").append(escape(tooltip)).append("</title>");
                if (width > 0) {
                    svg.append(String.format(Locale.ROOT, "<path class=\"series-%d\" d=\"%s\"/>",
                            s + 1, barPath(LEFT, y, width)));
                }
                // Invisible hit target, larger than the bar, so short bars still show the tooltip.
                svg.append(String.format(Locale.ROOT,
                        "<rect x=\"%d\" y=\"%d\" width=\"%d\" height=\"%d\" fill=\"transparent\"/>",
                        LEFT, y - 1, plotWidth, BAR_HEIGHT + 2));
                svg.append(String.format(Locale.ROOT,
                        "<text class=\"secondary\" x=\"%.1f\" y=\"%d\" font-size=\"12\">%.0f %%</text></g>%n",
                        LEFT + width + 6, y + BAR_HEIGHT - 3, share * 100));
            }
        }
        svg.append("</svg>\n");
        return svg.toString();
    }

    /** Horizontal bar anchored at the axis, with a rounded data end. */
    private static String barPath(double x, double y, double width) {
        double r = Math.min(RADIUS, width);
        return String.format(Locale.ROOT,
                "M%.1f %.1f h%.1f a%.1f %.1f 0 0 1 %.1f %.1f v%.1f a%.1f %.1f 0 0 1 %.1f %.1f h%.1f z",
                x, y, width - r, r, r, r, r, BAR_HEIGHT - 2 * r, r, r, -r, r, -(width - r));
    }

    private static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
