package softwaretesting.reqlint;

import java.util.Map;

/**
 * One requirement row of a specification table.
 *
 * @param fields all cells of the row, keyed by the lower-case column name
 */
public record Requirement(String id, String text, int line, Map<String, String> fields) {

    public String priority() {
        return fields.getOrDefault("pri", fields.getOrDefault("priority", ""));
    }

    public String field(String column) {
        return fields.getOrDefault(column, "");
    }
}
