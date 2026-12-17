package softwaretesting.reqlint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class RequirementParserTest {

    @Test
    void readsRequirementRowsWithTheirColumns() {
        String markdown = """
                # Spec

                | ID | Requirement | Pri |
                |----|-------------|-----|
                | FR-1.1 | The system shall search trains. | H |
                | NFR-2 | The system shall respond within 2 s. | M |
                """;

        List<Requirement> requirements = RequirementParser.parse(markdown);

        assertEquals(2, requirements.size());
        Requirement first = requirements.get(0);
        assertEquals("FR-1.1", first.id());
        assertEquals("The system shall search trains.", first.text());
        assertEquals("H", first.priority());
        assertEquals(5, first.line());
        assertEquals("NFR-2", requirements.get(1).id());
    }

    @Test
    void ignoresRowsWithoutRequirementId() {
        String markdown = """
                | ID | Assumption |
                |----|------------|
                | A-1 | Time of travel is the departure time. |
                | FR | Not an ID either |
                """;

        assertTrue(RequirementParser.parse(markdown).isEmpty());
    }

    @Test
    void usesTheHeaderOfEachTable() {
        String markdown = """
                | ID | Requirement |
                |----|-------------|
                | FR-1.1 | First table. |

                | ID | Category | Requirement |
                |----|----------|-------------|
                | NFR-1 | Performance | Second table. |
                """;

        List<Requirement> requirements = RequirementParser.parse(markdown);

        assertEquals("First table.", requirements.get(0).text());
        assertEquals("Second table.", requirements.get(1).text());
        assertEquals("Performance", requirements.get(1).field("category"));
    }

    @Test
    void missingPriorityColumnGivesEmptyPriority() {
        List<Requirement> requirements = RequirementParser.parse("""
                | ID | Requirement |
                |----|-------------|
                | FR-1 | Text. |
                """);

        assertEquals("", requirements.get(0).priority());
    }
}
