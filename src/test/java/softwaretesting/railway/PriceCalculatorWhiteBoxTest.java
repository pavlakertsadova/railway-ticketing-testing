package softwaretesting.railway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static softwaretesting.railway.TestTrains.plovdivToSofia;
import static softwaretesting.railway.TestTrains.sofiaToPlovdiv;
import static softwaretesting.railway.TestTrains.train;

import java.math.BigDecimal;
import java.time.LocalTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Unit tests of {@link PriceCalculator#legPrice} and {@link PriceCalculator#tripPrice} with the
 * Lab 3 test cases. Every train is 200 km long, so the base fare is 20.00 EUR. Test case IDs and
 * CFG node numbers match docs/lab03-white-box-testing.md, sections 4 and 5.
 */
@DisplayName("PriceCalculator")
class PriceCalculatorWhiteBoxTest {

    PriceCalculator calculator;

    @BeforeEach
    void createCalculator() {
        calculator = new PriceCalculator();
    }

    BigDecimal legPrice(String departure, RailCard railCard, boolean withChild) {
        return calculator.legPrice(sofiaToPlovdiv(departure), railCard, withChild);
    }

    @Nested
    @DisplayName("legPrice")
    class LegPrice {

        @Nested
        @Tag("SC")
        @DisplayName("Statement coverage")
        class StatementCoverage {

            @ParameterizedTest(name = "{0}: {1}, {2}, child={3} -> {4} EUR")
            @CsvSource({
                "P-SC1, 10:00, OVER_60S, true, 11.29", // 1-2-3-4-5-6-8-9-10
                "P-SC2, 10:00, FAMILY,   true,  9.50", // 1-2-3-4-6-7-10
            })
            void price(String id, String departure, RailCard card, boolean child, BigDecimal expected) {
                assertEquals(expected, legPrice(departure, card, child));
            }
        }

        @Nested
        @Tag("DC")
        @DisplayName("Decision coverage")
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

        @Nested
        @Tag("CC")
        @DisplayName("Condition coverage")
        class ConditionCoverage {

            @ParameterizedTest(name = "{0}: {1}, {2}, child={3} -> {4} EUR")
            @CsvSource({
                "P-CC1, 08:00, NONE,     false, 20.00", // A F, C F; F F; D F; G F
                "P-CC2, 12:00, FAMILY,   true,   9.50", // A T, B T; F F; D T, E T
                "P-CC3, 20:00, OVER_60S, true,  11.29", // A T, B F, C T; F T; D T, E F; G T
            })
            void price(String id, String departure, RailCard card, boolean child, BigDecimal expected) {
                assertEquals(expected, legPrice(departure, card, child));
            }
        }

        @Nested
        @DisplayName("Additional unit tests")
        class Additional {

            @ParameterizedTest(name = "Saver boundary {0} -> {1} EUR")
            @CsvSource({
                "09:29, 20.00", "09:30, 19.00", "16:00, 19.00", "16:01, 20.00",
                "19:30, 20.00", "19:31, 19.00", "00:00, 20.00", "23:59, 19.00",
            })
            void saverBoundaries(String departure, BigDecimal expected) {
                assertEquals(expected, legPrice(departure, RailCard.NONE, false));
            }

            @Test
            @DisplayName("Price is rounded half-up to 0.01 EUR")
            void priceIsRoundedHalfUp() {
                // 157 km: 15.70 * 0.95 * 0.50 = 7.4575 -> 7.46
                Train train = new Train("X", "Sofia", "Plovdiv", LocalTime.NOON, 157);
                assertEquals(new BigDecimal("7.46"), calculator.legPrice(train, RailCard.FAMILY, true));
            }
        }
    }

    @Nested
    @DisplayName("tripPrice")
    class TripPrice {

        final Train outbound = sofiaToPlovdiv("08:00"); // 20.00
        final Train validReturn = plovdivToSofia("10:00"); // 19.00 (saver)
        final Train wrongReturn = train("BS-10:00", "Burgas", "Sofia", "10:00");

        BigDecimal roundTrip(Train inbound) {
            return calculator.tripPrice(BookingRequest.roundTrip(outbound, inbound, RailCard.NONE, false));
        }

        BigDecimal oneWay() {
            return calculator.tripPrice(BookingRequest.oneWay(outbound, RailCard.NONE, false));
        }

        void assertRoundTripRejected(Train inbound) {
            IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> roundTrip(inbound));
            assertEquals("A round trip needs a return train from Plovdiv", error.getMessage());
        }

        @Nested
        @Tag("SC")
        @DisplayName("Statement coverage")
        class StatementCoverage {

            @Test
            @DisplayName("R-SC1: round trip with valid return -> nodes 1, 2, 3, 5, 6")
            void roundTripAddsBothJourneys() {
                assertEquals(new BigDecimal("39.00"), roundTrip(validReturn));
            }

            @Test
            @DisplayName("R-SC2: round trip without return -> nodes 1, 2, 3, 4")
            void roundTripWithoutReturnIsRejected() {
                assertRoundTripRejected(null);
            }
        }

        @Nested
        @Tag("DC")
        @DisplayName("Decision coverage")
        class DecisionCoverage {

            @Test
            @DisplayName("R-DC1: one-way -> D2 false")
            void oneWayHasOneJourney() {
                assertEquals(new BigDecimal("20.00"), oneWay());
            }

            @Test
            @DisplayName("R-DC2: round trip with valid return -> D2 true, D3 false")
            void roundTripAddsBothJourneys() {
                assertEquals(new BigDecimal("39.00"), roundTrip(validReturn));
            }

            @Test
            @DisplayName("R-DC3: round trip without return -> D3 true")
            void roundTripWithoutReturnIsRejected() {
                assertRoundTripRejected(null);
            }
        }

        @Nested
        @Tag("CC")
        @DisplayName("Condition coverage")
        class ConditionCoverage {

            @Test
            @DisplayName("R-CC1: one-way -> R false")
            void oneWay() {
                assertEquals(new BigDecimal("20.00"), TripPrice.this.oneWay());
            }

            @Test
            @DisplayName("R-CC2: round trip, no return train -> R true, N true")
            void noReturnTrain() {
                assertRoundTripRejected(null);
            }

            @Test
            @DisplayName("R-CC3: round trip, return from another station -> N false, M true")
            void returnFromWrongStation() {
                assertRoundTripRejected(wrongReturn);
            }

            @Test
            @DisplayName("R-CC4: round trip, valid return -> N false, M false")
            void validReturn() {
                assertEquals(new BigDecimal("39.00"), roundTrip(validReturn));
            }
        }
    }
}
