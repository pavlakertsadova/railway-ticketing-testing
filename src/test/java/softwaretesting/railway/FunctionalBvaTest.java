package softwaretesting.railway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static softwaretesting.railway.FunctionalFixture.MARIA;
import static softwaretesting.railway.FunctionalFixture.ONE_SEAT;
import static softwaretesting.railway.FunctionalFixture.RUSH;
import static softwaretesting.railway.FunctionalFixture.TODAY;
import static softwaretesting.railway.FunctionalFixture.TOMORROW;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * Lab 6: test cases from boundary value analysis, with the value on each boundary and its two
 * neighbours. See docs/lab06-functional-testing.md, section 4.
 */
@Tag("functional")
@Tag("BVA")
@DisplayName("Functional tests: boundary value analysis")
class FunctionalBvaTest {

    FunctionalFixture fixture;

    @BeforeEach
    void createFixture() {
        fixture = new FunctionalFixture();
    }

    @ParameterizedTest(name = "{0}: departure {1} -> {2} EUR")
    @CsvSource({
        "BVA-01, 00:00, 20.00",
        "BVA-02, 09:29, 20.00",
        "BVA-03, 09:30, 19.00",
        "BVA-04, 09:31, 19.00",
        "BVA-05, 15:59, 19.00",
        "BVA-06, 16:00, 19.00",
        "BVA-07, 16:01, 20.00",
        "BVA-08, 19:29, 20.00",
        "BVA-09, 19:30, 20.00",
        "BVA-10, 19:31, 19.00",
        "BVA-11, 23:59, 19.00",
    })
    void departureTime(String id, String departure, BigDecimal expected) {
        assertEquals(expected, fixture.price(departure, RailCard.NONE, false));
    }

    @ParameterizedTest(name = "{0}: born {1} days after the 60th birthday date -> over 60s card valid = {2}")
    @CsvSource({
        "BVA-12,  1, false", // turns 60 tomorrow
        "BVA-13,  0, true",  // turns 60 today
        "BVA-14, -1, true",  // turned 60 yesterday
    })
    void over60sAge(String id, long daysAfter, boolean valid) {
        LocalDate born = TODAY.minusYears(60).plusDays(daysAfter);
        assertProfile(born, RailCard.OVER_60S, valid);
    }

    @ParameterizedTest(name = "{0}: date of birth today {1} days -> valid = {2}")
    @CsvSource({
        "BVA-15, -1, true",  // yesterday
        "BVA-16,  0, true",  // today
        "BVA-17,  1, false", // tomorrow
    })
    void dateOfBirth(String id, long days, boolean valid) {
        assertProfile(TODAY.plusDays(days), RailCard.NONE, valid);
    }

    void assertProfile(LocalDate born, RailCard card, boolean valid) {
        CustomerProfile profile = new CustomerProfile("new@example.com", "New", "1", born, Language.ENGLISH, card);
        if (valid) {
            assertEquals(born, fixture.services.customers().register(profile).dateOfBirth());
        } else {
            assertThrows(CustomerException.class, () -> fixture.services.customers().register(profile));
        }
    }

    @ParameterizedTest(name = "{0}: promotion of {1} % -> valid = {2}")
    @CsvSource({
        "BVA-18, 0,      false",
        "BVA-19, 0.01,   true",
        "BVA-20, 99.99,  true",
        "BVA-21, 100,    true",
        "BVA-22, 100.01, false",
    })
    void promotionPercent(String id, String percent, boolean valid) {
        Set<PassengerType> senior = Set.of(PassengerType.SENIOR);
        if (valid) {
            assertEquals(new BigDecimal(percent), Promotion.of("P", percent, TODAY, TODAY, 1, senior).percent());
        } else {
            assertThrows(IllegalArgumentException.class, () -> Promotion.of("P", percent, TODAY, TODAY, 1, senior));
        }
    }

    @ParameterizedTest(name = "{0}: promotion valid {1} to {2}, today 2026-11-10 -> {3} EUR")
    @CsvSource({
        "BVA-23, 2026-11-11, 2026-11-30, 20.00", // starts tomorrow
        "BVA-24, 2026-11-10, 2026-11-30, 18.00", // starts today
        "BVA-25, 2026-11-01, 2026-11-10, 18.00", // ends today
        "BVA-26, 2026-11-01, 2026-11-09, 20.00", // ended yesterday
    })
    void promotionPeriod(String id, LocalDate from, LocalDate until, BigDecimal expected) {
        fixture.services.discounts().addPromotion(
                Promotion.of("P", "10", from, until, 5, Set.of(PassengerType.SENIOR)));

        assertEquals(expected, fixture.quote(PassengerType.SENIOR, null).total());
    }

    @Test
    @DisplayName("BVA-27, BVA-28: maximum uses 2; usable after 1 use, not after 2")
    void promotionUses() {
        fixture.services.discounts().addPromotion(
                Promotion.of("P", "10", TODAY, TODAY, 2, Set.of(PassengerType.SENIOR)));

        fixture.services.discounts().redeem(fixture.quote(PassengerType.SENIOR, null));
        assertEquals(new BigDecimal("18.00"), fixture.quote(PassengerType.SENIOR, null).total()); // BVA-27

        fixture.services.discounts().redeem(fixture.quote(PassengerType.SENIOR, null));
        assertEquals(new BigDecimal("20.00"), fixture.quote(PassengerType.SENIOR, null).total()); // BVA-28
    }

    @ParameterizedTest(name = "{0}: coupon valid until today {1} days -> {2}")
    @CsvSource({
        "BVA-29, -1, Coupon has expired",
        "BVA-30,  0, 15.00",
        "BVA-31,  1, 15.00",
    })
    void couponValidUntil(String id, long days, String expected) {
        fixture.services.discounts().addCoupon(new Coupon("C", new BigDecimal("5.00"), TODAY.plusDays(days), false));
        if (expected.startsWith("Coupon")) {
            BookingException error =
                    assertThrows(BookingException.class, () -> fixture.quote(PassengerType.ADULT, "C"));
            assertEquals(expected, error.getMessage());
        } else {
            assertEquals(new BigDecimal(expected), fixture.quote(PassengerType.ADULT, "C").total());
        }
    }

    @ParameterizedTest(name = "{0}: coupon of {1} EUR on 20.00 EUR -> {2} EUR")
    @CsvSource({
        "BVA-32, 19.99, 0.01",
        "BVA-33, 20.00, 0.00",
        "BVA-34, 20.01, 0.00",
    })
    void couponValue(String id, String value, BigDecimal expected) {
        fixture.services.discounts().addCoupon(new Coupon("C", new BigDecimal(value), TODAY, false));

        assertEquals(expected, fixture.quote(PassengerType.ADULT, "C").total());
    }

    @Test
    @DisplayName("BVA-35, BVA-36: 1 free seat can be booked, 0 free seats cannot")
    void lastSeat() {
        fixture.book(MARIA, ONE_SEAT, TOMORROW); // BVA-35
        assertEquals(0, fixture.services.bookings().freeSeats(ONE_SEAT));

        BookingException error =
                assertThrows(BookingException.class, () -> fixture.book(MARIA, ONE_SEAT, TOMORROW)); // BVA-36
        assertEquals("No free seat on the selected train", error.getMessage());
    }

    @ParameterizedTest(name = "{0}: now {1}, train departs 2026-11-11 08:00 -> can cancel = {2}")
    @CsvSource({
        "BVA-37, 2026-11-11T07:59:00, true",
        "BVA-38, 2026-11-11T08:00:00, false",
        "BVA-39, 2026-11-11T08:01:00, false",
    })
    void cancelBeforeDeparture(String id, String now, boolean canCancel) {
        Reservation reservation = fixture.book(MARIA, RUSH, TOMORROW);
        int seatsWhileBooked = fixture.services.bookings().freeSeats(RUSH);
        fixture.clock.set(now);

        if (canCancel) {
            assertEquals(ReservationStatus.CANCELLED,
                    fixture.services.reservations().cancel(MARIA, reservation.reference()).reservation().status());
            assertEquals(seatsWhileBooked + 1, fixture.services.bookings().freeSeats(RUSH), "seat released");
        } else {
            assertThrows(BookingException.class,
                    () -> fixture.services.reservations().cancel(MARIA, reservation.reference()));
            // The reservation is still valid, so its seat must stay taken.
            assertEquals(seatsWhileBooked, fixture.services.bookings().freeSeats(RUSH), "seat still taken");
        }
    }

    @ParameterizedTest(name = "{0}: return {1} days later at {2} (outbound 08:00) -> valid = {3}")
    @CsvSource({
        "BVA-40, -1, 18:00, false", // day before
        "BVA-41,  0, 08:00, false", // same day, same time
        "BVA-42,  0, 08:01, true",  // same day, one minute later
        "BVA-43,  1, 07:00, true",  // next day
    })
    void returnDate(String id, long days, String returnTime, boolean valid) {
        BookingRequest request = BookingRequest.roundTrip(
                RUSH, TestTrains.plovdivToSofia(returnTime), RailCard.NONE, false);
        if (valid) {
            assertEquals(TOMORROW.plusDays(days), new TravelPlan(request, TOMORROW, TOMORROW.plusDays(days)).returnDate());
        } else {
            assertThrows(IllegalArgumentException.class,
                    () -> new TravelPlan(request, TOMORROW, TOMORROW.plusDays(days)));
        }
    }
}
