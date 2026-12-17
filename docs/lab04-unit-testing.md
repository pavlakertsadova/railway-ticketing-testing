# Lab 4 — Unit Testing

Unit tests for the test cases with input data defined in [Lab 3](lab03-white-box-testing.md),
written with **JUnit 5** (Jupiter 5.13) and **Mockito** 5.23.

Execution results: [lab04-unit-test-report.md](lab04-unit-test-report.md) (generated).

## 1. Test classes

| Unit under test | Test class | Lab 3 test cases |
|-----------------|------------|------------------|
| `TrainSearch.search` | [TrainSearchWhiteBoxTest](../src/test/java/softwaretesting/railway/TrainSearchWhiteBoxTest.java) | S-SC1–2, S-DC1–2, S-CC1–3 |
| `PriceCalculator.legPrice` | [PriceCalculatorWhiteBoxTest](../src/test/java/softwaretesting/railway/PriceCalculatorWhiteBoxTest.java) `LegPrice` | P-SC1–2, P-DC1–3, P-CC1–3 |
| `PriceCalculator.tripPrice` | [PriceCalculatorWhiteBoxTest](../src/test/java/softwaretesting/railway/PriceCalculatorWhiteBoxTest.java) `TripPrice` | R-SC1–2, R-DC1–3, R-CC1–4 |
| `BookingService.book` | [BookingServiceWhiteBoxTest](../src/test/java/softwaretesting/railway/BookingServiceWhiteBoxTest.java) | B-SC1–2, B-DC1–3, B-CC1–4 |

That makes 33 Lab 3 test cases in total. Each class also has a nested group **Additional unit tests**
with checks the coverage criteria do not require, such as boundary times, rounding, the last free
seat and a train missing from the seat map.

## 2. Structure of a test class

```
BookingServiceWhiteBoxTest            @DisplayName("BookingService.book"), Mockito extension
├── @BeforeEach createServiceWithSeats  fresh service and seat map for every test
├── StatementCoverage                    @Nested @Tag("SC")
│   ├── B-SC1 …
│   └── B-SC2 …
├── DecisionCoverage                     @Nested @Tag("DC")
├── ConditionCoverage                    @Nested @Tag("CC")
└── Additional                           @Nested
```

Each Lab 3 test case is one test, and its `@DisplayName` starts with the test case ID. The IDs
therefore appear in the IDE, in the console and in the Surefire XML reports. The report generator
uses them to build the traceability table from the Lab 3 test cases to the results.

## 3. JUnit 5 and Mockito features used

| Feature | Where | Purpose |
|---------|-------|---------|
| `@Test`, `@DisplayName` | all classes | One test per test case, named with its ID. |
| `@Nested` | all classes | Groups the test cases by coverage criterion. |
| `@Tag("SC" \| "DC" \| "CC")` | nested classes | Runs one criterion only, e.g. `mvn test -Dgroups=CC`. |
| `@BeforeEach` | all classes | New object under test for each test, so tests are independent. |
| `@ParameterizedTest` + `@CsvSource` | `legPrice`, `S-CC1/2` | The Lab 3 input data table is the test data, row by row. |
| `assertEquals` on `BigDecimal` | price tests | Checks the exact amount **and** scale (`9.50`, not `9.5`). |
| `assertThrows` + message check | invalid input | Checks the exception type and its text. |
| `assertAll` | booking, seats | Reports every failing attribute, not just the first one. |
| `@Mock`, `when(…).thenReturn(…)` | `BookingServiceWhiteBoxTest` | Replaces `PriceCalculator` with a stub (see below). |
| `verify(…)` | `B-SC2` | Checks that `book` asks the calculator for the price of exactly this request. |
| `when(…).thenThrow(…)` | Additional | Checks that a price error stops the booking before any seat is taken. |
| Test data builder `TestTrains` | price and booking tests | Creates trains of 200 km (base fare 20.00 EUR) in one place. |

### Isolation of `BookingService`

`BookingService` depends on `PriceCalculator`. In Lab 3 the booking tests used the real
calculator, so a pricing bug would also have failed the booking tests. For real unit tests,
the calculator is now a Mockito mock that always returns **12.34 EUR**:

```java
@Mock PriceCalculator calculator;

@BeforeEach
void createServiceWithSeats() {
    lenient().when(calculator.tripPrice(any())).thenReturn(STUB_PRICE);
    service = new BookingService(calculator, Map.of("OUT-FREE", 5, "OUT-FULL", 0, "BACK-FREE", 3, "BACK-FULL", 0));
}
```

The booking tests now check only the booking logic: seat check, seat count, reference, and that the
booking carries the price the calculator returned. The pricing is covered by its own tests, and the
real calculator and service are used together in `BookingPanelTest`.

### Example: Lab 3 table → parameterized test

| Lab 3 (section 4) | | | | |
|---|---|---|---|---|
| P-DC1 | 10:00 | OVER_60S | true | 11.29 |
| P-DC2 | 08:00 | FAMILY | true | 10.00 |
| P-DC3 | 08:00 | NONE | false | 20.00 |

```java
@Nested @Tag("DC") @DisplayName("Decision coverage")
class DecisionCoverage {
    @ParameterizedTest(name = "{0}: {1}, {2}, child={3} -> {4} EUR")
    @CsvSource({
        "P-DC1, 10:00, OVER_60S, true,  11.29", // D2 T, D4 T, D6 F, D8 T
        "P-DC2, 08:00, FAMILY,   true,  10.00", // D2 F, D4 F, D6 T
        "P-DC3, 08:00, NONE,     false, 20.00", // D2 F, D4 F, D6 F, D8 F
    })
    void price(String id, String departure, RailCard card, boolean child, BigDecimal expected) {
        assertEquals(expected, legPrice(departure, card, child));
    }
}
```

## 4. Running the tests

```bash
mvn test                      # all tests + JaCoCo coverage report (target/site/jacoco/index.html)
mvn test -Dgroups=SC          # only the statement coverage test cases (8)
mvn test -Dgroups=DC          # only the decision coverage test cases (11)
mvn test -Dgroups=CC          # only the condition coverage test cases (14)
mvn test -Dtest=BookingServiceWhiteBoxTest   # one test class

# Regenerate the execution report after mvn test
java -cp target/classes softwaretesting.testreport.UnitTestReport target/surefire-reports docs/lab04-unit-test-report.md
```

## 5. Results

- All 33 Lab 3 test cases pass. The full table is in [lab04-unit-test-report.md](lab04-unit-test-report.md).
- `TrainSearch`, `PriceCalculator` and `BookingService` have 100 % line and branch coverage (JaCoCo).
- The generator itself (`UnitTestReport`) has unit tests (`UnitTestReportTest`). They feed it a
  Surefire XML file with a failure and check the counts.
