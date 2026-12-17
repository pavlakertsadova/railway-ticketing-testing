package softwaretesting.reqlint;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.SequencedMap;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Items of the Lab 2 requirements quality checklist that can be checked automatically.
 *
 * <p>The other items (BR1, BR3, BR8-BR14, FQ1, FQ2) need human judgement and are covered by the
 * manual review in docs/lab02-requirements-review.md.
 */
public final class Checklist {

    public static final SequencedMap<String, String> CHECKS = new LinkedHashMap<>();

    static {
        CHECKS.put("BR2", "Unique identifier");
        CHECKS.put("BR4", "Single, concise statement");
        CHECKS.put("BR5", "No weak words");
        CHECKS.put("BR6", "Active voice");
        CHECKS.put("BR7", "Positive statement");
        CHECKS.put("BR15", "Value, source and rationale");
        CHECKS.put("BR16", "At most 60 % high priority");
    }

    static final int MAX_WORDS = 50;
    static final double MAX_HIGH_PRIORITY_SHARE = 0.6;
    static final List<String> TRACEABILITY_COLUMNS = List.of("value", "source", "rationale");

    /** The weak words listed in checklist item BR5. */
    static final List<String> WEAK_WORDS = List.of(
            "appropriate", "efficient", "powerful", "fast", "easy", "effective",
            "reliable", "compatible", "normal", "user friendly", "before", "after",
            "quickly", "timely", "strengthen", "enhance", "minimize", "maximize",
            "rapid", "sufficient", "adequate", "support", "but not limited to");

    /** Open-ended terms that BR4 forbids. */
    private static final Map<String, Pattern> OPEN_ENDED_TERMS = Map.of(
            "etc.", Pattern.compile("\\betc\\b", Pattern.CASE_INSENSITIVE),
            "e.g.", Pattern.compile("\\be\\.g\\.", Pattern.CASE_INSENSITIVE),
            "and so on", Pattern.compile("\\band so on\\b", Pattern.CASE_INSENSITIVE));

    // Words also match their inflections: "support" finds "supports" and "supported".
    private static final Map<String, Pattern> WEAK_WORD_PATTERNS = WEAK_WORDS.stream()
            .collect(Collectors.toMap(
                    Function.identity(),
                    word -> Pattern.compile(
                            "\\b" + word.replace(" ", "[\\s-]") + "\\w*", Pattern.CASE_INSENSITIVE),
                    (a, b) -> a,
                    LinkedHashMap::new));

    private static final Pattern SHALL = Pattern.compile("\\bshall\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern PASSIVE = Pattern.compile("\\bshall\\s+be\\b", Pattern.CASE_INSENSITIVE);
    private static final Pattern NEGATIVE = Pattern.compile("\\bshall\\s+not\\b", Pattern.CASE_INSENSITIVE);

    private Checklist() {}

    public static List<Finding> lint(List<Requirement> requirements) {
        List<Finding> findings = new ArrayList<>(checkDocument(requirements));
        requirements.forEach(requirement -> findings.addAll(checkRequirement(requirement)));
        return findings;
    }

    public static List<String> findWeakWords(String text) {
        return WEAK_WORD_PATTERNS.entrySet().stream()
                .filter(entry -> entry.getValue().matcher(text).find())
                .map(Map.Entry::getKey)
                .toList();
    }

    static List<Finding> checkRequirement(Requirement requirement) {
        String text = requirement.text();
        List<Finding> findings = new ArrayList<>();
        BiConsumer<String, String> add =
                (check, message) -> findings.add(new Finding(check, requirement.id(), message));

        int wordCount = text.isBlank() ? 0 : text.strip().split("\\s+").length;
        if (wordCount > MAX_WORDS) {
            add.accept("BR4", wordCount + " words, limit is " + MAX_WORDS);
        }
        long shallCount = SHALL.matcher(text).results().count();
        if (shallCount > 1) {
            add.accept("BR4", shallCount + " 'shall' statements in one requirement");
        }
        OPEN_ENDED_TERMS.forEach((term, pattern) -> {
            if (pattern.matcher(text).find()) {
                add.accept("BR4", "open-ended term '" + term + "'");
            }
        });
        findWeakWords(text).forEach(word -> add.accept("BR5", "weak word '" + word + "'"));
        if (PASSIVE.matcher(text).find()) {
            add.accept("BR6", "passive voice 'shall be'");
        }
        if (NEGATIVE.matcher(text).find()) {
            add.accept("BR7", "negative statement 'shall not'");
        }
        List<String> missing = TRACEABILITY_COLUMNS.stream()
                .filter(column -> requirement.field(column).isBlank())
                .toList();
        if (!missing.isEmpty()) {
            add.accept("BR15", "missing " + String.join(", ", missing));
        }
        return findings;
    }

    static List<Finding> checkDocument(List<Requirement> requirements) {
        List<Finding> findings = new ArrayList<>();
        requirements.stream()
                .collect(Collectors.groupingBy(Requirement::id, LinkedHashMap::new, Collectors.counting()))
                .forEach((id, count) -> {
                    if (count > 1) {
                        findings.add(new Finding("BR2", id, "ID used " + count + " times"));
                    }
                });

        List<String> priorities = requirements.stream()
                .map(requirement -> requirement.priority().toUpperCase())
                .toList();
        if (priorities.stream().allMatch(String::isBlank)) {
            findings.add(new Finding("BR16", null, "no priorities assigned"));
        } else {
            double highShare = (double) priorities.stream().filter("H"::equals).count() / requirements.size();
            if (highShare > MAX_HIGH_PRIORITY_SHARE) {
                findings.add(new Finding(
                        "BR16", null, Math.round(highShare * 100) + " % of requirements have priority H"));
            }
        }
        return findings;
    }
}
