package softwaretesting.reqlint;

import java.util.List;
import java.util.Objects;

/** The findings of one specification document. */
public record LintResult(String label, List<Requirement> requirements, List<Finding> findings) {

    public static LintResult of(String label, String markdown) {
        List<Requirement> requirements = RequirementParser.parse(markdown);
        return new LintResult(label, requirements, Checklist.lint(requirements));
    }

    /** Number of distinct requirements that fail the given check. */
    public long failingCount(String check) {
        return findings.stream()
                .filter(finding -> finding.check().equals(check))
                .map(Finding::requirementId)
                .filter(Objects::nonNull)
                .distinct()
                .count();
    }

    public double failingShare(String check) {
        return requirements.isEmpty() ? 0 : (double) failingCount(check) / requirements.size();
    }

    public List<Finding> documentFindings() {
        return findings.stream().filter(finding -> finding.requirementId() == null).toList();
    }
}
