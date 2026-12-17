package softwaretesting.reqlint;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Command line entry point.
 *
 * <pre>
 * java -cp target/classes softwaretesting.reqlint.Main [--report FILE] [--svg FILE] LABEL=SPEC.md ...
 * </pre>
 *
 * Exits with status 1 when the last document has findings, so it can guard the current baseline.
 */
public final class Main {

    private Main() {}

    public static void main(String[] args) throws IOException {
        Path report = null;
        Path svg = null;
        List<LintResult> results = new ArrayList<>();
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--report" -> report = Path.of(args[++i]);
                case "--svg" -> svg = Path.of(args[++i]);
                default -> {
                    String[] labelAndPath = args[i].split("=", 2);
                    Path spec = Path.of(labelAndPath[labelAndPath.length - 1]);
                    String label = labelAndPath.length == 2 ? labelAndPath[0] : spec.getFileName().toString();
                    results.add(LintResult.of(label, Files.readString(spec)));
                }
            }
        }
        if (results.isEmpty()) {
            System.err.println("Usage: Main [--report FILE] [--svg FILE] LABEL=SPEC.md ...");
            System.exit(2);
        }

        for (LintResult result : results) {
            System.out.printf("%s: %d requirements, %d findings%n",
                    result.label(), result.requirements().size(), result.findings().size());
        }
        if (report != null) {
            Files.writeString(report, LintReport.render(results));
        }
        if (svg != null) {
            Files.writeString(svg, ComparisonChart.render(results));
        }
        if (!results.getLast().findings().isEmpty()) {
            System.exit(1);
        }
    }
}
