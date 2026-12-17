package softwaretesting.railway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Unit tests of {@link TrainSearch#search} with the Lab 3 test cases. Test case IDs and CFG node
 * numbers match docs/lab03-white-box-testing.md, section 3.
 */
@DisplayName("TrainSearch.search")
class TrainSearchWhiteBoxTest {

    static final Train IC101 = new Train("IC101", "Sofia", "Plovdiv", LocalTime.of(7, 10), 156);
    static final Train IC103 = new Train("IC103", "Sofia", "Plovdiv", LocalTime.of(12, 0), 156);
    static final Train IC201 = new Train("IC201", "Sofia", "Burgas", LocalTime.of(6, 45), 440);
    static final LocalTime EIGHT = LocalTime.of(8, 0);

    TrainSearch search;

    @BeforeEach
    void createSearchWithTestTimetable() {
        search = new TrainSearch(List.of(IC101, IC103, IC201));
    }

    void assertRejected(String destination) {
        IllegalArgumentException error =
                assertThrows(IllegalArgumentException.class, () -> search.search(destination, EIGHT));
        assertEquals("Destination is required", error.getMessage());
    }

    @Nested
    @Tag("SC")
    @DisplayName("Statement coverage")
    class StatementCoverage {

        @Test
        @DisplayName("S-SC1: empty destination -> nodes 1, 2")
        void emptyDestinationIsRejected() {
            assertRejected("");
        }

        @Test
        @DisplayName("S-SC2: Plovdiv from 08:00 -> nodes 1, 3, 4, 5, 6, 7")
        void matchingTrainIsFound() {
            assertEquals(List.of(IC103), search.search("Plovdiv", EIGHT));
        }
    }

    @Nested
    @Tag("DC")
    @DisplayName("Decision coverage")
    class DecisionCoverage {

        @Test
        @DisplayName("S-DC1: empty destination -> D1 true")
        void emptyDestinationIsRejected() {
            assertRejected("");
        }

        @Test
        @DisplayName("S-DC2: Plovdiv from 08:00 -> D1 false, D4 true/false, D5 true (IC103) and false (IC101, IC201)")
        void onlyMatchingTrainsAreReturned() {
            assertEquals(List.of(IC103), search.search("Plovdiv", EIGHT));
        }
    }

    @Nested
    @Tag("CC")
    @DisplayName("Condition coverage")
    class ConditionCoverage {

        @ParameterizedTest(name = "{0}: destination [{1}] -> {2}")
        @CsvSource(nullValues = "null", value = {
            "S-CC1, null, 'C1 true'",
            "S-CC2, '   ', 'C1 false, C2 true'",
        })
        void missingDestinationIsRejected(String id, String destination, String outcomes) {
            assertRejected(destination);
        }

        @Test
        @DisplayName("S-CC3: 'plovdiv' from 08:00 -> C1, C2 false; C3 true/false; C4 true/false")
        void destinationAndTimeAreBothChecked() {
            // IC103: C3 true, C4 true. IC101: C3 true, C4 false (07:10). IC201: C3 false.
            assertEquals(List.of(IC103), search.search("plovdiv", EIGHT));
        }
    }

    @Nested
    @DisplayName("Additional unit tests")
    class Additional {

        @Test
        @DisplayName("Results are sorted by departure time and include the boundary time")
        void resultsAreSortedAndBoundaryIsIncluded() {
            assertEquals(List.of(IC101, IC103), search.search("Plovdiv", LocalTime.of(7, 10)));
        }

        @Test
        @DisplayName("Unknown destination gives an empty list")
        void unknownDestinationGivesEmptyList() {
            assertEquals(List.of(), search.search("Varna", EIGHT));
        }

        @Test
        @DisplayName("Missing earliest departure is rejected")
        void missingTimeIsRejected() {
            assertThrows(NullPointerException.class, () -> search.search("Plovdiv", null));
        }
    }
}
