package softwaretesting.testreport;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import softwaretesting.testreport.TestResult.Status;

class UnitTestReportTest {

    @Test
    void readsCaseIdFromParameterizedTestName() {
        TestResult result = new TestResult("PriceCalculatorWhiteBoxTest", "Statement coverage",
                "price(String, String) P-SC1: 10:00, OVER_60S, child=true -> 11.29 EUR", 0.002, Status.PASSED);

        assertAll(
                () -> assertEquals(Optional.of("P-SC1"), result.caseId()),
                () -> assertEquals(Optional.of("SC"), result.criterion()),
                () -> assertEquals(Optional.of("PriceCalculator.legPrice"), result.function()),
                () -> assertEquals("P-SC1: 10:00, OVER_60S, child=true -> 11.29 EUR", result.displayName()));
    }

    @Test
    void testWithoutCaseIdIsAdditional() {
        TestResult result = new TestResult("X", "Additional unit tests", "References are unique", 0, Status.PASSED);

        assertEquals(Optional.empty(), result.caseId());
    }

    @Test
    void parsesSurefireXmlAndCountsResults(@TempDir Path directory) throws IOException {
        Files.writeString(directory.resolve("TEST-softwaretesting.railway.BookingServiceWhiteBoxTest.xml"), """
                <?xml version="1.0" encoding="UTF-8"?>
                <testsuite name="BookingService.book" tests="3">
                  <testcase name="B-SC1: one-way, outbound full -&gt; nodes 1, 2, 3" classname="Statement coverage" time="0.004"/>
                  <testcase name="B-DC1: one-way, outbound full -&gt; D2 true" classname="Decision coverage" time="0.001">
                    <failure message="expected"/>
                  </testcase>
                  <testcase name="Price error is passed on" classname="Additional unit tests" time="0.001"/>
                </testsuite>
                """);
        Files.writeString(directory.resolve("not-a-report.txt"), "ignored");

        List<TestResult> results = UnitTestReport.read(directory);
        String report = UnitTestReport.render(results);

        assertEquals(3, results.size());
        assertEquals("BookingServiceWhiteBoxTest", results.get(0).testClass());
        assertEquals(Status.FAILED, results.get(1).status());
        assertTrue(report.contains("| **Total** | 3 | 2 | 1 | 0 |"), report);
        assertTrue(report.contains("| `BookingService.book` | 1 / 1 | 0 / 1 | 0 / 0 |"), report);
        assertTrue(report.contains("| B-SC1 | `BookingService.book` | B-SC1: one-way, outbound full -> nodes 1, 2, 3 | PASSED | 4.0 |"), report);
    }
}
