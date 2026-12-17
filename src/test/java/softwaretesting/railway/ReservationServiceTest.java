package softwaretesting.railway;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/**
 * Tests the reservation rules together with the real customer, discount, price and booking
 * services. All trains are 200 km: 08:00 is rush hour (20.00 EUR), 12:00 is saver (19.00 EUR).
 */
@DisplayName("ReservationService")
class ReservationServiceTest {

    static final String MARIA = "maria@example.com";
    static final String GEORGI = "georgi@example.com";
    static final LocalDate TODAY = LocalDate.of(2026, 11, 10);
    static final LocalDate TOMORROW = TODAY.plusDays(1);

    static final Train RUSH = TestTrains.sofiaToPlovdiv("08:00");
    static final Train SAVER = TestTrains.sofiaToPlovdiv("12:00");
    static final Train FULL = TestTrains.train("FULL", "Sofia", "Plovdiv", "13:00");
    static final Train BACK = TestTrains.plovdivToSofia("18:00");

    MutableClock clock;
    RailwayServices services;
    ReservationService reservations;

    @BeforeEach
    void createServices() {
        clock = new MutableClock("2026-11-10T10:00:00");
        services = RailwayServices.create(clock, List.of(RUSH, SAVER, FULL, BACK), Map.of(
                RUSH.number(), 2, SAVER.number(), 2, "FULL", 0, BACK.number(), 2));
        reservations = services.reservations();
        LocalDate adult = TODAY.minusYears(30);
        services.customers().register(
                new CustomerProfile(MARIA, "Maria", "1", adult, Language.ENGLISH, RailCard.NONE));
        services.customers().register(
                new CustomerProfile(GEORGI, "Georgi", "2", TODAY.minusYears(70), Language.GERMAN, RailCard.OVER_60S));
    }

    static BookingRequest oneWay(Train train) {
        return BookingRequest.oneWay(train, RailCard.NONE, false);
    }

    static TravelPlan plan(Train train, LocalDate date) {
        return TravelPlan.oneWay(oneWay(train), date);
    }

    Reservation book(Train train) {
        return reservations.create(MARIA, plan(train, TOMORROW), BookingChannel.WEB, null);
    }

    void assertRejected(String message, Runnable action) {
        BookingException error = assertThrows(BookingException.class, action::run);
        assertEquals(message, error.getMessage());
    }

    @Nested
    @DisplayName("Create")
    class Create {

        @Test
        @DisplayName("A new reservation is active, has a price and takes a seat")
        void createdReservation() {
            Reservation reservation = book(RUSH);

            assertAll(
                    () -> assertEquals("RT-000001", reservation.reference()),
                    () -> assertEquals(MARIA, reservation.customerEmail()),
                    () -> assertEquals(new BigDecimal("20.00"), reservation.price()),
                    () -> assertEquals(ReservationStatus.ACTIVE, reservation.status()),
                    () -> assertEquals(1, services.bookings().freeSeats(RUSH)));
        }

        @Test
        @DisplayName("A round trip takes a seat on both trains")
        void roundTrip() {
            TravelPlan plan = new TravelPlan(
                    BookingRequest.roundTrip(RUSH, BACK, RailCard.NONE, false), TOMORROW, TOMORROW);

            Reservation reservation = reservations.create(MARIA, plan, BookingChannel.WEB, null);

            assertEquals(new BigDecimal("40.00"), reservation.price());
            assertEquals(1, services.bookings().freeSeats(BACK));
        }

        @Test
        @DisplayName("Promotion and coupon reduce the price and count as used")
        void promotionAndCoupon() {
            services.discounts().addPromotion(Promotion.of(
                    "Senior", "10", TODAY, TODAY, 5, Set.of(PassengerType.SENIOR)));
            services.discounts().addCoupon(new Coupon("SAVE", new BigDecimal("5.00"), TODAY, false));
            BookingRequest request = oneWay(RUSH).forPassenger(PassengerType.SENIOR);

            Reservation reservation =
                    reservations.create(MARIA, TravelPlan.oneWay(request, TOMORROW), BookingChannel.WEB, "SAVE");

            assertAll(
                    () -> assertEquals(new BigDecimal("13.00"), reservation.price()),
                    () -> assertEquals(new BigDecimal("7.00"), reservation.discount()),
                    () -> assertEquals(1, services.discounts().promotions().get(0).uses()),
                    () -> assertTrue(services.discounts().coupons().get(0).used()));
        }

        @Test
        @DisplayName("A failed booking uses neither promotion nor coupon")
        void failedBookingKeepsDiscounts() {
            services.discounts().addPromotion(Promotion.of(
                    "Adult", "10", TODAY, TODAY, 5, Set.of(PassengerType.ADULT)));
            services.discounts().addCoupon(new Coupon("SAVE", new BigDecimal("5.00"), TODAY, false));

            assertRejected("No free seat on the selected train", () ->
                    reservations.create(MARIA, plan(FULL, TOMORROW), BookingChannel.WEB, "SAVE"));

            assertAll(
                    () -> assertEquals(0, services.discounts().promotions().get(0).uses()),
                    () -> assertFalse(services.discounts().coupons().get(0).used()),
                    () -> assertEquals(List.of(), reservations.reservationsOf(MARIA)));
        }

        @Test
        @DisplayName("An invalid coupon stops the booking and takes no seat")
        void invalidCoupon() {
            assertRejected("Coupon code is unknown", () ->
                    reservations.create(MARIA, plan(RUSH, TOMORROW), BookingChannel.WEB, "NOPE"));

            assertEquals(2, services.bookings().freeSeats(RUSH));
        }

        @Test
        @DisplayName("An unknown customer cannot book")
        void unknownCustomer() {
            assertThrows(CustomerException.class, () ->
                    reservations.create("nobody@example.com", plan(RUSH, TOMORROW), BookingChannel.WEB, null));
        }

        @Test
        @DisplayName("The rail card discount needs the card in the profile")
        void railCardMustBeHeld() {
            TravelPlan withCard = TravelPlan.oneWay(BookingRequest.oneWay(RUSH, RailCard.OVER_60S, false), TOMORROW);

            assertRejected("The customer does not hold this rail card",
                    () -> reservations.create(MARIA, withCard, BookingChannel.WEB, null));
            assertEquals(new BigDecimal("13.20"),
                    reservations.create(GEORGI, withCard, BookingChannel.WEB, null).price());
        }

        @Test
        @DisplayName("A train that departs now or earlier cannot be booked, one minute later can")
        void departureBoundary() {
            clock.set("2026-11-11T08:00:00");
            assertRejected("The selected train has already departed", () -> book(RUSH));

            clock.set("2026-11-11T07:59:00");
            assertEquals(ReservationStatus.ACTIVE, book(RUSH).status());
        }
    }

    @Nested
    @DisplayName("See reservations")
    class See {

        @Test
        @DisplayName("FR-4.1: all channels, earliest departure first, only of this customer")
        void allChannels() {
            Reservation later = reservations.create(MARIA, plan(RUSH, TOMORROW.plusDays(1)), BookingChannel.CALL_CENTRE, null);
            Reservation earlier = reservations.create(MARIA, plan(RUSH, TOMORROW), BookingChannel.TICKET_OFFICE, null);
            reservations.create(GEORGI, plan(SAVER, TOMORROW), BookingChannel.WEB, null);

            assertEquals(List.of(earlier, later), reservations.reservationsOf(MARIA));
        }

        @Test
        @DisplayName("A cancelled reservation is previous")
        void cancelledIsPrevious() {
            Reservation kept = book(RUSH);
            String cancelledReference = book(SAVER).reference();

            Reservation cancelled = reservations.cancel(MARIA, cancelledReference).reservation();

            assertEquals(List.of(kept), reservations.upcoming(MARIA));
            assertEquals(List.of(cancelled), reservations.previous(MARIA));
        }

        @Test
        @DisplayName("A reservation is previous from the departure of its last train")
        void departedIsPrevious() {
            Reservation reservation = book(RUSH);

            clock.set("2026-11-11T07:59:00");
            assertEquals(List.of(reservation), reservations.upcoming(MARIA));

            clock.set("2026-11-11T08:00:00");
            assertEquals(List.of(reservation), reservations.previous(MARIA));
        }

        @Test
        @DisplayName("A round trip stays upcoming until the return train departs")
        void roundTripStaysUpcoming() {
            TravelPlan plan = new TravelPlan(
                    BookingRequest.roundTrip(RUSH, BACK, RailCard.NONE, false), TOMORROW, TOMORROW);
            Reservation reservation = reservations.create(MARIA, plan, BookingChannel.WEB, null);

            clock.set("2026-11-11T09:00:00");

            assertEquals(List.of(reservation), reservations.upcoming(MARIA));
            assertFalse(reservations.canChange(reservation));
        }
    }

    @Nested
    @DisplayName("Change")
    class Change {

        @Test
        @DisplayName("FR-4.3: a cheaper train gives a refund and moves the seat")
        void cheaperTrain() {
            Reservation reservation = book(RUSH);

            ReservationChange change = reservations.change(MARIA, reservation.reference(), plan(SAVER, TOMORROW));

            assertAll(
                    () -> assertEquals(new BigDecimal("-1.00"), change.difference()),
                    () -> assertEquals(new BigDecimal("19.00"), change.reservation().price()),
                    () -> assertEquals(reservation.reference(), change.reservation().reference()),
                    () -> assertEquals(2, services.bookings().freeSeats(RUSH)),
                    () -> assertEquals(1, services.bookings().freeSeats(SAVER)));
        }

        @Test
        @DisplayName("FR-4.3: a more expensive train gives a charge")
        void moreExpensiveTrain() {
            Reservation reservation = book(SAVER);

            ReservationChange change = reservations.change(MARIA, reservation.reference(), plan(RUSH, TOMORROW));

            assertEquals(new BigDecimal("1.00"), change.difference());
        }

        @Test
        @DisplayName("FR-4.2: only the date changes, the price stays the same")
        void newDate() {
            Reservation reservation = book(RUSH);
            LocalDate later = TOMORROW.plusDays(7);

            ReservationChange change = reservations.change(MARIA, reservation.reference(), plan(RUSH, later));

            assertEquals(0, change.difference().signum());
            assertEquals(later, reservations.reservationsOf(MARIA).get(0).plan().travelDate());
        }

        @Test
        @DisplayName("FR-4.2: the passenger changes and the price follows")
        void newPassenger() {
            Reservation reservation = book(RUSH);
            TravelPlan withChild = TravelPlan.oneWay(oneWay(RUSH).forPassenger(PassengerType.CHILD), TOMORROW);

            ReservationChange change = reservations.change(MARIA, reservation.reference(), withChild);

            assertEquals(new BigDecimal("18.00"), change.reservation().price());
        }

        @Test
        @DisplayName("Promotion and coupon amounts stay after a change")
        void discountStays() {
            services.discounts().addCoupon(new Coupon("SAVE", new BigDecimal("5.00"), TODAY, false));
            Reservation reservation = reservations.create(MARIA, plan(RUSH, TOMORROW), BookingChannel.WEB, "SAVE");

            ReservationChange change = reservations.change(MARIA, reservation.reference(), plan(SAVER, TOMORROW));

            assertEquals(new BigDecimal("14.00"), change.reservation().price());
        }

        @Test
        @DisplayName("The price after a change is never below zero")
        void priceNotBelowZero() {
            services.discounts().addCoupon(new Coupon("SAVE", new BigDecimal("20.00"), TODAY, false));
            Reservation reservation = reservations.create(MARIA, plan(RUSH, TOMORROW), BookingChannel.WEB, "SAVE");

            ReservationChange change = reservations.change(MARIA, reservation.reference(), plan(SAVER, TOMORROW));

            assertEquals(new BigDecimal("0.00"), change.reservation().price());
        }

        @Test
        @DisplayName("A full train cannot be selected and the old seat stays taken")
        void fullTrain() {
            Reservation reservation = book(RUSH);

            assertRejected("No free seat on the selected train",
                    () -> reservations.change(MARIA, reservation.reference(), plan(FULL, TOMORROW)));

            assertEquals(1, services.bookings().freeSeats(RUSH));
            assertEquals(RUSH, reservations.reservationsOf(MARIA).get(0).plan().request().outbound());
        }

        @Test
        @DisplayName("The last seat of the same train can be kept in a change")
        void sameTrainWithLastSeat() {
            String first = book(RUSH).reference();
            book(RUSH);

            ReservationChange change = reservations.change(MARIA, first, plan(RUSH, TOMORROW.plusDays(1)));

            assertEquals(0, change.difference().signum());
            assertEquals(0, services.bookings().freeSeats(RUSH));
        }

        @Test
        @DisplayName("The new plan must be in the future and match the rail card")
        void newPlanIsValidated() {
            String reference = book(RUSH).reference();
            TravelPlan withCard = TravelPlan.oneWay(BookingRequest.oneWay(RUSH, RailCard.FAMILY, true), TOMORROW);

            assertRejected("The selected train has already departed",
                    () -> reservations.change(MARIA, reference, plan(RUSH, TODAY)));
            assertRejected("The customer does not hold this rail card",
                    () -> reservations.change(MARIA, reference, withCard));
        }
    }

    @Nested
    @DisplayName("Cancel")
    class Cancel {

        @Test
        @DisplayName("FR-4.5, FR-4.6: the seat is free and the price is refunded within 14 days")
        void cancellation() {
            Reservation reservation = book(RUSH);

            Cancellation cancellation = reservations.cancel(MARIA, reservation.reference());

            assertAll(
                    () -> assertEquals(ReservationStatus.CANCELLED, cancellation.reservation().status()),
                    () -> assertEquals(new BigDecimal("20.00"), cancellation.refund()),
                    () -> assertEquals(TODAY.plusDays(14), cancellation.refundDueBy()),
                    () -> assertEquals(2, services.bookings().freeSeats(RUSH)));
        }

        @Test
        @DisplayName("A round trip gives back both seats")
        void roundTrip() {
            TravelPlan plan = new TravelPlan(
                    BookingRequest.roundTrip(RUSH, BACK, RailCard.NONE, false), TOMORROW, TOMORROW);
            String reference = reservations.create(MARIA, plan, BookingChannel.WEB, null).reference();

            reservations.cancel(MARIA, reference);

            assertEquals(2, services.bookings().freeSeats(RUSH));
            assertEquals(2, services.bookings().freeSeats(BACK));
        }

        @Test
        @DisplayName("A cancelled reservation cannot be cancelled or changed again")
        void cancelledStaysCancelled() {
            Reservation reservation = book(RUSH);
            Reservation cancelled = reservations.cancel(MARIA, reservation.reference()).reservation();

            assertRejected("The reservation is cancelled", () -> reservations.cancel(MARIA, reservation.reference()));
            assertRejected("The reservation is cancelled",
                    () -> reservations.change(MARIA, reservation.reference(), plan(SAVER, TOMORROW)));
            assertEquals(2, services.bookings().freeSeats(RUSH));
            assertFalse(reservations.canChange(cancelled));
        }
    }

    @Nested
    @DisplayName("Rules for change and cancel")
    class Rules {

        @Test
        @DisplayName("FR-4.2, FR-4.4: possible one minute before departure, not at departure")
        void departureBoundary() {
            Reservation reservation = book(RUSH);

            clock.set("2026-11-11T07:59:00");
            assertTrue(reservations.canChange(reservation));

            clock.set("2026-11-11T08:00:00");
            assertFalse(reservations.canChange(reservation));
            assertRejected("The train has already departed", () -> reservations.cancel(MARIA, reservation.reference()));
            assertRejected("The train has already departed",
                    () -> reservations.change(MARIA, reservation.reference(), plan(RUSH, TOMORROW.plusDays(1))));
        }

        @Test
        @DisplayName("NFR-9: another customer and unknown references get the same error")
        void otherCustomer() {
            String reference = book(RUSH).reference();

            assertRejected("Reservation not found", () -> reservations.cancel(GEORGI, reference));
            assertRejected("Reservation not found", () -> reservations.cancel(MARIA, "RT-999999"));
            assertEquals(ReservationStatus.ACTIVE, reservations.reservationsOf(MARIA).get(0).status());
        }
    }
}
