package softwaretesting.railway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static softwaretesting.railway.FunctionalFixture.FULL;
import static softwaretesting.railway.FunctionalFixture.GEORGI;
import static softwaretesting.railway.FunctionalFixture.MARIA;
import static softwaretesting.railway.FunctionalFixture.RUSH;
import static softwaretesting.railway.FunctionalFixture.SAVER;
import static softwaretesting.railway.FunctionalFixture.TODAY;
import static softwaretesting.railway.FunctionalFixture.TOMORROW;

import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/** Lab 6: one test per rule of the decision tables in docs/lab06-functional-testing.md, section 5. */
@Tag("functional")
@Tag("DT")
@DisplayName("Functional tests: decision tables")
class FunctionalDecisionTableTest {

    FunctionalFixture fixture;

    @BeforeEach
    void createFixture() {
        fixture = new FunctionalFixture();
    }

    @ParameterizedTest(name = "{0}: saver={1}, card={2}, child={3} -> {4} EUR")
    @CsvSource({
        "DT1-R1,  N, NONE,     N, 20.00",
        "DT1-R2,  N, NONE,     Y, 18.00",
        "DT1-R3,  N, OVER_60S, N, 13.20",
        "DT1-R4,  N, OVER_60S, Y, 11.88",
        "DT1-R5,  N, FAMILY,   N, 20.00",
        "DT1-R6,  N, FAMILY,   Y, 10.00",
        "DT1-R7,  Y, NONE,     N, 19.00",
        "DT1-R8,  Y, NONE,     Y, 17.10",
        "DT1-R9,  Y, OVER_60S, N, 12.54",
        "DT1-R10, Y, OVER_60S, Y, 11.29",
        "DT1-R11, Y, FAMILY,   N, 19.00",
        "DT1-R12, Y, FAMILY,   Y,  9.50",
    })
    @DisplayName("DT-1: ticket price")
    void ticketPrice(String rule, char saver, RailCard card, char child, BigDecimal expected) {
        String departure = saver == 'Y' ? "12:00" : "08:00";

        assertEquals(expected, fixture.price(departure, card, child == 'Y'));
    }

    @Nested
    @DisplayName("DT-2: change a reservation")
    class ChangeReservation {

        Reservation reservation;

        @BeforeEach
        void bookForMaria() {
            reservation = fixture.book(MARIA, RUSH, TOMORROW);
        }

        void assertChangeRejected(String customer, Train newTrain, String message) {
            BookingException error = assertThrows(BookingException.class, () -> fixture.services.reservations()
                    .change(customer, reservation.reference(), FunctionalFixture.plan(newTrain, TOMORROW)));
            assertEquals(message, error.getMessage());
        }

        @Test
        @DisplayName("DT2-R1: not the customer's reservation -> Reservation not found")
        void otherCustomer() {
            assertChangeRejected(GEORGI, SAVER, "Reservation not found");
        }

        @Test
        @DisplayName("DT2-R2: own, cancelled -> The reservation is cancelled")
        void cancelled() {
            fixture.services.reservations().cancel(MARIA, reservation.reference());

            assertChangeRejected(MARIA, SAVER, "The reservation is cancelled");
        }

        @Test
        @DisplayName("DT2-R3: own, active, train departed -> The train has already departed")
        void departed() {
            fixture.clock.set("2026-11-11T08:00:00");

            assertChangeRejected(MARIA, SAVER, "The train has already departed");
        }

        @Test
        @DisplayName("DT2-R4: own, active, not departed, new train full -> No free seat")
        void newTrainFull() {
            assertChangeRejected(MARIA, FULL, "No free seat on the selected train");
        }

        @Test
        @DisplayName("DT2-R5: own, active, not departed, free seat -> changed, refund 1.00 EUR")
        void changed() {
            ReservationChange change = fixture.services.reservations()
                    .change(MARIA, reservation.reference(), FunctionalFixture.plan(SAVER, TOMORROW));

            assertEquals(new BigDecimal("-1.00"), change.difference());
        }
    }

    @Nested
    @DisplayName("DT-3: coupon at booking")
    class CouponAtBooking {

        @BeforeEach
        void addCoupons() {
            fixture.services.discounts().addCoupon(new Coupon("OK", new BigDecimal("5.00"), TODAY, false));
            fixture.services.discounts().addCoupon(new Coupon("OLD", new BigDecimal("5.00"), TODAY.minusDays(1), false));
            fixture.services.discounts().addCoupon(new Coupon("USED-OLD", new BigDecimal("5.00"), TODAY.minusDays(1), true));
        }

        void assertCouponError(String code, String message) {
            BookingException error =
                    assertThrows(BookingException.class, () -> fixture.quote(PassengerType.ADULT, code));
            assertEquals(message, error.getMessage());
        }

        @Test
        @DisplayName("DT3-R1: no code entered -> full price 20.00")
        void noCode() {
            assertEquals(new BigDecimal("20.00"), fixture.quote(PassengerType.ADULT, "").total());
        }

        @Test
        @DisplayName("DT3-R2: code does not exist -> Coupon code is unknown")
        void unknown() {
            assertCouponError("NOPE", "Coupon code is unknown");
        }

        @Test
        @DisplayName("DT3-R3: used (and expired) -> Coupon has already been used")
        void used() {
            assertCouponError("USED-OLD", "Coupon has already been used");
        }

        @Test
        @DisplayName("DT3-R4: not used, expired -> Coupon has expired")
        void expired() {
            assertCouponError("OLD", "Coupon has expired");
        }

        @Test
        @DisplayName("DT3-R5: not used, not expired -> 5.00 EUR deducted")
        void valid() {
            assertEquals(new BigDecimal("15.00"), fixture.quote(PassengerType.ADULT, "OK").total());
        }
    }
}
