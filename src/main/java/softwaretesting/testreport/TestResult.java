package softwaretesting.testreport;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * One executed test, read from a Surefire XML report.
 *
 * @param testClass simple name of the top-level test class
 * @param group display name of the nested class, e.g. "Condition coverage"
 * @param name display name of the test
 */
public record TestResult(String testClass, String group, String name, double seconds, Status status) {

    public enum Status {
        PASSED,
        FAILED,
        SKIPPED
    }

    /** Lab 3 test case IDs: S = search, P = legPrice, R = tripPrice, B = book. */
    private static final Pattern CASE_ID = Pattern.compile("\\b([SPRB])-(SC|DC|CC)(\\d+)\\b");
    /** Surefire puts "method(Type, Type) " in front of the names of parameterized tests. */
    private static final Pattern METHOD_PREFIX = Pattern.compile("^\\w+\\([^)]*\\)\\s+");

    public Optional<String> caseId() {
        Matcher matcher = CASE_ID.matcher(name);
        return matcher.find() ? Optional.of(matcher.group()) : Optional.empty();
    }

    /** "SC", "DC" or "CC" for a Lab 3 test case. */
    public Optional<String> criterion() {
        Matcher matcher = CASE_ID.matcher(name);
        return matcher.find() ? Optional.of(matcher.group(2)) : Optional.empty();
    }

    /** The function under test of a Lab 3 test case. */
    public Optional<String> function() {
        Matcher matcher = CASE_ID.matcher(name);
        if (!matcher.find()) {
            return Optional.empty();
        }
        return Optional.of(switch (matcher.group(1)) {
            case "S" -> "TrainSearch.search";
            case "P" -> "PriceCalculator.legPrice";
            case "R" -> "PriceCalculator.tripPrice";
            default -> "BookingService.book";
        });
    }

    public String displayName() {
        return METHOD_PREFIX.matcher(name).replaceFirst("");
    }
}
