package softwaretesting.reqlint;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class ChecklistTest {

    private static final String GOOD_TEXT = "When the user submits a search, the system shall display matching trains.";

    private static Requirement requirement(String id, String text, String priority) {
        return new Requirement(id, text, 1, Map.of(
                "requirement", text,
                "pri", priority,
                "value", "H",
                "source", "P1",
                "rationale", "Needed for sales."));
    }

    private static Requirement requirement(String text) {
        return requirement("FR-1", text, "M");
    }

    private static List<String> checks(Requirement requirement) {
        return Checklist.checkRequirement(requirement).stream().map(Finding::check).toList();
    }

    @Test
    void wellWrittenRequirementHasNoFindings() {
        assertEquals(List.of(), Checklist.checkRequirement(requirement(GOOD_TEXT)));
    }

    @Test
    void fiftyWordsIsAllowedButFiftyOneIsNot() {
        String fifty = "The system shall" + " word".repeat(47);
        String fiftyOne = fifty + " word";

        assertEquals(List.of(), checks(requirement(fifty)));
        assertEquals(List.of("BR4"), checks(requirement(fiftyOne)));
    }

    @Test
    void twoShallStatementsAreTwoRequirements() {
        assertEquals(List.of("BR4"), checks(requirement("The system shall save the cart and shall send an e-mail.")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"etc.", "e.g. trains", "and so on"})
    void openEndedTermsAreReported(String term) {
        assertEquals(List.of("BR4"), checks(requirement("The system shall show stations, " + term)));
    }

    @ParameterizedTest
    @CsvSource({
        "The system shall respond fast., fast",
        "The system shall support 4 languages., support",
        "The system shall offer supported languages., support",
        "The system shall show prices before payment., before",
        "The system shall send an e-mail after payment., after",
        "The system shall have a user-friendly form., user friendly",
        "'The system shall accept cards, but not limited to Visa.', but not limited to",
    })
    void weakWordsAreReported(String text, String weakWord) {
        assertEquals(List.of(weakWord), Checklist.findWeakWords(text));
        assertTrue(checks(requirement(text)).contains("BR5"));
    }

    @Test
    void weakWordMustStartAtWordBoundary() {
        // "breakfast" contains "fast" and "unsupported" contains "support", but neither is the weak word.
        assertEquals(List.of(), Checklist.findWeakWords("The system shall list breakfast and unsupported cards."));
    }

    @Test
    void passiveVoiceIsReported() {
        assertEquals(List.of("BR6"), checks(requirement("The fare shall be calculated from the distance.")));
    }

    @Test
    void negativeStatementIsReported() {
        assertEquals(List.of("BR7"), checks(requirement("The system shall not store card numbers.")));
    }

    @Test
    void missingTraceabilityColumnsAreReported() {
        Requirement requirement = new Requirement("FR-1", GOOD_TEXT, 1, Map.of("requirement", GOOD_TEXT, "value", "H"));

        List<Finding> findings = Checklist.checkRequirement(requirement);

        assertEquals(List.of(new Finding("BR15", "FR-1", "missing source, rationale")), findings);
    }

    @Test
    void duplicateIdsAreReported() {
        List<Requirement> requirements = List.of(
                requirement("FR-1", GOOD_TEXT, "M"),
                requirement("FR-1", GOOD_TEXT, "M"),
                requirement("FR-2", GOOD_TEXT, "M"));

        assertEquals(List.of(new Finding("BR2", "FR-1", "ID used 2 times")), Checklist.checkDocument(requirements));
    }

    @Test
    void documentWithoutPrioritiesIsReported() {
        List<Requirement> requirements = List.of(requirement("FR-1", GOOD_TEXT, ""));

        assertEquals(List.of(new Finding("BR16", null, "no priorities assigned")), Checklist.checkDocument(requirements));
    }

    @ParameterizedTest(name = "{0} of 10 high -> {1} findings")
    @CsvSource({"5, 0", "6, 0", "7, 1", "10, 1"})
    void atMostSixtyPercentMayBeHighPriority(int highCount, int expectedFindings) {
        List<Requirement> requirements = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            requirements.add(requirement("FR-" + i, GOOD_TEXT, i < highCount ? "H" : "L"));
        }

        assertEquals(expectedFindings, Checklist.checkDocument(requirements).size());
    }
}
