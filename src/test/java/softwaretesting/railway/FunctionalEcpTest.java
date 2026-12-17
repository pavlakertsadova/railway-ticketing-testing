package softwaretesting.railway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static softwaretesting.railway.FunctionalFixture.TODAY;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Lab 6: test cases from equivalence class partitioning. See docs/lab06-functional-testing.md, section 3. */
@Tag("functional")
@Tag("ECP")
@DisplayName("Functional tests: equivalence class partitioning")
class FunctionalEcpTest {

    FunctionalFixture fixture;

    @BeforeEach
    void createFixture() {
        fixture = new FunctionalFixture();
    }

    @ParameterizedTest(name = "{0}: departure {1} ({2}) -> {3} EUR")
    @CsvSource({
        "ECP-01, 06:00, morning rush hour, 20.00",
        "ECP-02, 12:00, day saver,         19.00",
        "ECP-03, 18:00, evening rush hour, 20.00",
        "ECP-04, 21:00, evening saver,     19.00",
    })
    void departureTime(String id, String departure, String partition, BigDecimal expected) {
        assertEquals(expected, fixture.price(departure, RailCard.NONE, false));
    }

    @ParameterizedTest(name = "{0}: rail card {1}, no child -> {2} EUR")
    @CsvSource({
        "ECP-05, NONE,     20.00",
        "ECP-06, OVER_60S, 13.20",
        "ECP-07, FAMILY,   20.00",
    })
    void railCard(String id, RailCard card, BigDecimal expected) {
        assertEquals(expected, fixture.price("08:00", card, false));
    }

    @ParameterizedTest(name = "{0}: destination [{1}] -> {2} trains")
    @CsvSource({
        "ECP-08, Plovdiv, 4", // existing destination
        "ECP-09, PLOVDIV, 4", // other letter case
        "ECP-10, Varna,   0", // no trains to this station
    })
    void validDestination(String id, String destination, int expectedTrains) {
        assertEquals(expectedTrains, fixture.services.trainSearch().search(destination, LocalTime.MIN).size());
    }

    @ParameterizedTest(name = "{0}: destination [{1}] is rejected")
    @CsvSource(nullValues = "null", value = {"ECP-11, ''", "ECP-12, null"})
    void invalidDestination(String id, String destination) {
        assertThrows(IllegalArgumentException.class,
                () -> fixture.services.trainSearch().search(destination, LocalTime.MIN));
    }

    @ParameterizedTest(name = "{0}: e-mail [{1}] -> {2}")
    @CsvSource({
        "ECP-13, new@example.com,  valid",
        "ECP-14, new.example.com,  no @",
        "ECP-15, new@example,      no domain ending",
        "ECP-16, ne w@example.com, contains a space",
        "ECP-17, '',               empty",
    })
    void email(String id, String email, String partition) {
        CustomerProfile profile =
                new CustomerProfile(email, "New", "1", LocalDate.of(1990, 1, 1), Language.ENGLISH, RailCard.NONE);
        if (partition.equals("valid")) {
            assertEquals(email, fixture.services.customers().register(profile).email());
        } else {
            CustomerException error =
                    assertThrows(CustomerException.class, () -> fixture.services.customers().register(profile));
            assertEquals("Invalid e-mail address", error.getMessage());
        }
    }

    @ParameterizedTest(name = "{0}: age {1} with over 60s card -> {2}")
    @CsvSource({
        "ECP-18, 30, Over 60s rail card requires age 60 or older", // below 60
        "ECP-19, 70, ok",                                          // 60 or older
        "ECP-20, -1, Invalid date of birth",                       // born in the future
    })
    void over60sCard(String id, int age, String expected) {
        CustomerProfile profile = new CustomerProfile(
                "new@example.com", "New", "1", TODAY.minusYears(age), Language.ENGLISH, RailCard.OVER_60S);
        if (expected.equals("ok")) {
            assertEquals(RailCard.OVER_60S, fixture.services.customers().register(profile).railCard());
        } else {
            CustomerException error =
                    assertThrows(CustomerException.class, () -> fixture.services.customers().register(profile));
            assertEquals(expected, error.getMessage());
        }
    }

    @Test
    @DisplayName("ECP-21 to ECP-25: coupon code classes")
    void couponCodes() {
        fixture.services.discounts().addCoupon(new Coupon("VALID", new BigDecimal("5.00"), TODAY, false));
        fixture.services.discounts().addCoupon(new Coupon("OLD", new BigDecimal("5.00"), TODAY.minusDays(1), false));
        fixture.services.discounts().addCoupon(new Coupon("USED", new BigDecimal("5.00"), TODAY, true));

        assertEquals(new BigDecimal("20.00"), fixture.quote(PassengerType.ADULT, null).total()); // ECP-21
        assertEquals(new BigDecimal("15.00"), fixture.quote(PassengerType.ADULT, "VALID").total()); // ECP-22
        assertCouponError("Coupon code is unknown", "NOPE"); // ECP-23
        assertCouponError("Coupon has expired", "OLD"); // ECP-24
        assertCouponError("Coupon has already been used", "USED"); // ECP-25
    }

    void assertCouponError(String message, String code) {
        BookingException error =
                assertThrows(BookingException.class, () -> fixture.quote(PassengerType.ADULT, code));
        assertEquals(message, error.getMessage());
    }

    @ParameterizedTest(name = "{0}: promotion of {1} % -> valid = {2}")
    @CsvSource({
        "ECP-26, -5,  false", // not above 0
        "ECP-27, 25,  true",  // above 0, at most 100
        "ECP-28, 150, false", // above 100
    })
    void promotionPercent(String id, String percent, boolean valid) {
        Set<PassengerType> senior = Set.of(PassengerType.SENIOR);
        if (valid) {
            assertEquals(new BigDecimal(percent), Promotion.of("P", percent, TODAY, TODAY, 1, senior).percent());
        } else {
            assertThrows(IllegalArgumentException.class, () -> Promotion.of("P", percent, TODAY, TODAY, 1, senior));
        }
    }

    @Test
    @DisplayName("ECP-29, ECP-30: a promotion for seniors applies to seniors only")
    void promotionPassengerType() {
        fixture.services.discounts().addPromotion(
                Promotion.of("Senior", "10", TODAY, TODAY, 5, Set.of(PassengerType.SENIOR)));

        assertEquals(new BigDecimal("18.00"), fixture.quote(PassengerType.SENIOR, null).total()); // ECP-29
        assertEquals(new BigDecimal("20.00"), fixture.quote(PassengerType.ADULT, null).total()); // ECP-30
    }

    @Test
    @DisplayName("ECP-31, ECP-32: a customer sees own reservations, not those of others")
    void ownReservations() {
        Reservation own = fixture.book(FunctionalFixture.MARIA, FunctionalFixture.RUSH, FunctionalFixture.TOMORROW);
        fixture.book(FunctionalFixture.GEORGI, FunctionalFixture.SAVER, FunctionalFixture.TOMORROW);

        assertEquals(List.of(own), fixture.services.reservations().reservationsOf(FunctionalFixture.MARIA));
        BookingException error = assertThrows(BookingException.class,
                () -> fixture.services.reservations().cancel(FunctionalFixture.GEORGI, own.reference()));
        assertEquals("Reservation not found", error.getMessage());
        assertFalse(fixture.services.reservations().reservationsOf(FunctionalFixture.MARIA).isEmpty());
    }
}
