package softwaretesting.reqlint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Runs the linter on the real specification documents in docs/. */
class SpecificationDocumentsTest {

    private static LintResult lint(String file) throws IOException {
        return LintResult.of(file, Files.readString(Path.of("docs", file)));
    }

    @Test
    void currentBaselinePassesAllAutomatedChecks() throws IOException {
        LintResult v2 = lint("lab02-requirements-v2.md");

        assertTrue(v2.requirements().size() > 80, "all requirement tables are read");
        assertEquals(List.of(), v2.findings());
    }

    @Test
    void labOneVersionFailsTheChecklist() throws IOException {
        LintResult v1 = lint("lab01-requirements.md");

        assertFalse(v1.findings().isEmpty());
        assertEquals(v1.requirements().size(), v1.failingCount("BR15"), "v1 has no value, source or rationale");
        assertTrue(v1.findings().stream().anyMatch(finding -> finding.check().equals("BR16")));
    }
}
