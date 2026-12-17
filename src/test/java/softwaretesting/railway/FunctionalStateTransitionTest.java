package softwaretesting.railway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static softwaretesting.railway.FunctionalFixture.MARIA;
import static softwaretesting.railway.FunctionalFixture.RUSH;
import static softwaretesting.railway.FunctionalFixture.SAVER;
import static softwaretesting.railway.FunctionalFixture.TODAY;
import static softwaretesting.railway.FunctionalFixture.TOMORROW;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/**
 * Lab 6: state transition tests. The reservation life cycle (ST-1) and the rail card in a customer
 * profile (ST-2). See docs/lab06-functional-testing.md, section 6.
 */
@Tag("functional")
@Tag("ST")
@DisplayName("Functional tests: state transitions")
class FunctionalStateTransitionTest {

    enum State { ACTIVE, TRAVELLING, COMPLETED, CANCELLED }

    FunctionalFixture fixture;
    ReservationService reservations;

    @BeforeEach
    void createFixture() {
        fixture = new FunctionalFixture();
        reservations = fixture.services.reservations();
    }

    /** The state as the customer sees it: status, change buttons, upcoming or previous list. */
    State stateOf(String reference) {
        Reservation reservation = reservations.reservationsOf(MARIA).stream()
                .filter(r -> r.reference().equals(reference))
                .findFirst()
                .orElseThrow();
        if (reservation.status() == ReservationStatus.CANCELLED) {
            return State.CANCELLED;
        }
        if (reservations.canChange(reservation)) {
            return State.ACTIVE;
        }
        return reservations.upcoming(MARIA).contains(reservation) ? State.TRAVELLING : State.COMPLETED;
    }

    void assertRejected(String message, Runnable event) {
        BookingException error = assertThrows(BookingException.class, event::run);
        assertEquals(message, error.getMessage());
    }

    @Nested
    @DisplayName("ST-1: reservation, valid transitions")
    class ValidTransitions {

        @Test
        @DisplayName("ST1-T1: [none] create -> ACTIVE")
        void create() {
            assertEquals(State.ACTIVE, stateOf(fixture.book(MARIA, RUSH, TOMORROW).reference()));
        }

        @Test
        @DisplayName("ST1-T2: ACTIVE change -> ACTIVE")
        void change() {
            String reference = fixture.book(MARIA, RUSH, TOMORROW).reference();

            reservations.change(MARIA, reference, FunctionalFixture.plan(SAVER, TOMORROW));

            assertEquals(State.ACTIVE, stateOf(reference));
        }

        @Test
        @DisplayName("ST1-T3: ACTIVE cancel -> CANCELLED")
        void cancel() {
            String reference = fixture.book(MARIA, RUSH, TOMORROW).reference();

            reservations.cancel(MARIA, reference);

            assertEquals(State.CANCELLED, stateOf(reference));
        }

        @Test
        @DisplayName("ST1-T4: ACTIVE one-way train departs -> COMPLETED")
        void oneWayDeparts() {
            String reference = fixture.book(MARIA, RUSH, TOMORROW).reference();

            fixture.clock.set("2026-11-11T08:00:00");

            assertEquals(State.COMPLETED, stateOf(reference));
        }

        @Test
        @DisplayName("ST1-T5: ACTIVE outbound train of a round trip departs -> TRAVELLING")
        void roundTripDeparts() {
            String reference = fixture.bookRoundTrip(TOMORROW).reference();

            fixture.clock.set("2026-11-11T08:00:00");

            assertEquals(State.TRAVELLING, stateOf(reference));
        }

        @Test
        @DisplayName("ST1-T6: TRAVELLING return train departs -> COMPLETED")
        void returnDeparts() {
            String reference = fixture.bookRoundTrip(TOMORROW).reference();
            fixture.clock.set("2026-11-11T08:00:00");

            fixture.clock.set("2026-11-11T18:00:00");

            assertEquals(State.COMPLETED, stateOf(reference));
        }

        @Test
        @DisplayName("ST1-P1: path create -> change -> change -> cancel")
        void fullPath() {
            String reference = fixture.book(MARIA, RUSH, TOMORROW).reference();
            reservations.change(MARIA, reference, FunctionalFixture.plan(SAVER, TOMORROW));
            reservations.change(MARIA, reference, FunctionalFixture.plan(RUSH, TOMORROW.plusDays(1)));
            assertEquals(State.ACTIVE, stateOf(reference));

            reservations.cancel(MARIA, reference);

            assertEquals(State.CANCELLED, stateOf(reference));
            assertEquals(10, fixture.services.bookings().freeSeats(RUSH));
            assertEquals(10, fixture.services.bookings().freeSeats(SAVER));
        }
    }

    @Nested
    @DisplayName("ST-1: reservation, invalid transitions")
    class InvalidTransitions {

        @Test
        @DisplayName("ST1-N1: [none] create for a departed train -> rejected")
        void createDeparted() {
            assertRejected("The selected train has already departed", () -> fixture.book(MARIA, RUSH, TODAY));
        }

        @Test
        @DisplayName("ST1-N2, ST1-N3: CANCELLED change or cancel -> rejected, stays CANCELLED")
        void fromCancelled() {
            String reference = fixture.book(MARIA, RUSH, TOMORROW).reference();
            reservations.cancel(MARIA, reference);

            assertRejected("The reservation is cancelled",
                    () -> reservations.change(MARIA, reference, FunctionalFixture.plan(SAVER, TOMORROW)));
            assertRejected("The reservation is cancelled", () -> reservations.cancel(MARIA, reference));
            assertEquals(State.CANCELLED, stateOf(reference));
        }

        @Test
        @DisplayName("ST1-N4, ST1-N5: TRAVELLING change or cancel -> rejected, stays TRAVELLING")
        void fromTravelling() {
            String reference = fixture.bookRoundTrip(TOMORROW).reference();
            fixture.clock.set("2026-11-11T09:00:00");

            assertRejected("The train has already departed",
                    () -> reservations.change(MARIA, reference, FunctionalFixture.plan(SAVER, TOMORROW)));
            assertRejected("The train has already departed", () -> reservations.cancel(MARIA, reference));
            assertEquals(State.TRAVELLING, stateOf(reference));
        }

        @Test
        @DisplayName("ST1-N6, ST1-N7: COMPLETED change or cancel -> rejected, stays COMPLETED")
        void fromCompleted() {
            String reference = fixture.book(MARIA, RUSH, TOMORROW).reference();
            fixture.clock.set("2026-11-12T10:00:00");

            assertRejected("The train has already departed",
                    () -> reservations.change(MARIA, reference, FunctionalFixture.plan(SAVER, TOMORROW.plusDays(2))));
            assertRejected("The train has already departed", () -> reservations.cancel(MARIA, reference));
            assertEquals(State.COMPLETED, stateOf(reference));
        }
    }

    @Nested
    @DisplayName("ST-2: rail card in the profile of a 70-year-old customer")
    class RailCardStates {

        static final String EMAIL = "senior@example.com";

        CustomerService customers;

        @BeforeEach
        void registerWithoutCard() {
            customers = fixture.services.customers();
            fixture.registerCustomer(EMAIL, 70, RailCard.NONE);
        }

        void changeCard(RailCard card) {
            CustomerProfile current = customers.view(EMAIL);
            customers.update(new CustomerProfile(
                    EMAIL, current.name(), current.phone(), current.dateOfBirth(), current.language(), card));
        }

        RailCard card() {
            return customers.view(EMAIL).railCard();
        }

        @Test
        @DisplayName("ST2-T1, ST2-T2: NONE add over 60s -> OVER_60S, remove -> NONE")
        void over60s() {
            changeCard(RailCard.OVER_60S);
            assertEquals(RailCard.OVER_60S, card());

            changeCard(RailCard.NONE);
            assertEquals(RailCard.NONE, card());
        }

        @Test
        @DisplayName("ST2-T3, ST2-T4: NONE add family -> FAMILY, remove -> NONE")
        void family() {
            changeCard(RailCard.FAMILY);
            assertEquals(RailCard.FAMILY, card());

            changeCard(RailCard.NONE);
            assertEquals(RailCard.NONE, card());
        }

        @Test
        @DisplayName("ST2-T5: OVER_60S save the same card -> OVER_60S")
        void sameCard() {
            changeCard(RailCard.OVER_60S);

            changeCard(RailCard.OVER_60S);

            assertEquals(RailCard.OVER_60S, card());
        }

        @Test
        @DisplayName("ST2-N1, ST2-N2: a card cannot change directly into the other card")
        void secondCard() {
            changeCard(RailCard.OVER_60S);
            CustomerException toFamily = assertThrows(CustomerException.class, () -> changeCard(RailCard.FAMILY));
            assertEquals(RailCard.OVER_60S, card());

            changeCard(RailCard.NONE);
            changeCard(RailCard.FAMILY);
            CustomerException toOver60s = assertThrows(CustomerException.class, () -> changeCard(RailCard.OVER_60S));
            assertEquals(RailCard.FAMILY, card());

            assertTrue(toFamily.getMessage().equals(toOver60s.getMessage())
                    && toFamily.getMessage().equals("You can only hold one type of rail card"));
        }

        @Test
        @DisplayName("ST2-N3: NONE add over 60s under the age of 60 -> rejected (guard)")
        void ageGuard() {
            fixture.registerCustomer("young@example.com", 59, RailCard.NONE);
            CustomerProfile young = customers.view("young@example.com");

            CustomerException error = assertThrows(CustomerException.class, () -> customers.update(new CustomerProfile(
                    young.email(), young.name(), young.phone(), young.dateOfBirth(), young.language(), RailCard.OVER_60S)));

            assertEquals("Over 60s rail card requires age 60 or older", error.getMessage());
        }
    }
}
