package softwaretesting.reqlint;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** Reads requirements from the markdown tables of a specification. */
public final class RequirementParser {

    static final Pattern ID = Pattern.compile("N?FR-\\d+(\\.\\d+)*");
    private static final Pattern SEPARATOR_CELL = Pattern.compile(":?-+:?");

    private RequirementParser() {}

    /**
     * Returns every table row whose first cell is a requirement ID (FR-x.y or NFR-x).
     * Column names come from the table header and are stored lower-case.
     */
    public static List<Requirement> parse(String markdown) {
        List<Requirement> requirements = new ArrayList<>();
        List<String> header = null;
        String[] lines = markdown.split("\\R");
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].strip();
            if (!line.startsWith("|")) {
                header = null;
                continue;
            }
            List<String> cells = cells(line);
            if (cells.stream().allMatch(cell -> SEPARATOR_CELL.matcher(cell).matches())) {
                continue;
            }
            if (header == null) {
                header = cells.stream().map(String::toLowerCase).toList();
                continue;
            }
            if (!ID.matcher(cells.get(0)).matches()) {
                continue;
            }
            Map<String, String> fields = new HashMap<>();
            for (int column = 0; column < Math.min(header.size(), cells.size()); column++) {
                fields.put(header.get(column), cells.get(column));
            }
            requirements.add(
                    new Requirement(cells.get(0), fields.getOrDefault("requirement", ""), i + 1, fields));
        }
        return requirements;
    }

    private static List<String> cells(String line) {
        String inner = line.substring(1, line.endsWith("|") && line.length() > 1 ? line.length() - 1 : line.length());
        return Arrays.stream(inner.split("\\|", -1)).map(String::strip).toList();
    }
}
