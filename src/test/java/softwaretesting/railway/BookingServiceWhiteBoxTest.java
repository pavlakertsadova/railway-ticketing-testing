package softwaretesting.railway;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * Unit tests of {@link BookingService#book} with the Lab 3 test cases. The price calculator is
 * replaced by a Mockito mock, so these tests check only the booking logic. Test case IDs and CFG
 * node numbers match docs/lab03-white-box-testing.md, section 6.
 */
@DisplayName("BookingService.book")
@ExtendWith(MockitoExtension.class)
class BookingServiceWhiteBoxTest {

    static final BigDecimal STUB_PRICE = new BigDecimal("12.34");

    static final Train OUT_FREE = TestTrains.train("OUT-FREE", "Sofia", "Plovdiv", "08:00");
    static final Train OUT_FULL = TestTrains.train("OUT-FULL", "Sofia", "Plovdiv", "08:00");
    static final Train BACK_FREE = TestTrains.train("BACK-FREE", "Plovdiv", "Sofia", "10:00");
    static final Train BACK_FULL = TestTrains.train("BACK-FULL", "Plovdiv", "Sofia", "10:00");

    @Mock
    PriceCalculator calculator;

    BookingService service;

    @BeforeEach
    void createServiceWithSeats() {
        lenient().when(calculator.tripPrice(any())).thenReturn(STUB_PRICE);
        service = new BookingService(calculator, Map.of("OUT-FREE", 5, "OUT-FULL", 0, "BACK-FREE", 3, "BACK-FULL", 0));
    }

    static BookingRequest oneWay(Train train) {
        return BookingRequest.oneWay(train, RailCard.NONE, false);
    }

    static BookingRequest roundTrip(Train outbound, Train inbound) {
        return BookingRequest.roundTrip(outbound, inbound, RailCard.NONE, false);
    }

    void assertNoFreeSeat(BookingRequest request) {
        BookingException error = assertThrows(BookingException.class, () -> service.book(request));
        assertEquals("No free seat on the selected train", error.getMessage());
        assertEquals(List.of(), service.bookings(), "no booking is created");
    }

    void assertSeats(int outFree, int backFree) {
        assertAll("free seats",
                () -> assertEquals(outFree, service.freeSeats(OUT_FREE), "OUT-FREE"),
                () -> assertEquals(backFree, service.freeSeats(BACK_FREE), "BACK-FREE"));
    }

    @Nested
    @Tag("SC")
    @DisplayName("Statement coverage")
    class StatementCoverage {

        @Test
        @DisplayName("B-SC1: one-way, outbound full -> nodes 1, 2, 3")
        void fullTrainCannotBeBooked() {
            assertNoFreeSeat(oneWay(OUT_FULL));
        }

        @Test
        @DisplayName("B-SC2: round trip, both free -> nodes 1, 2, 4, 5, 6, 7")
        void roundTripTakesTwoSeats() {
            BookingRequest request = roundTrip(OUT_FREE, BACK_FREE);

            Booking booking = service.book(request);

            assertAll("booking",
                    () -> assertEquals("RT-000001", booking.reference()),
                    () -> assertEquals(STUB_PRICE, booking.price()),
                    () -> assertEquals(request, booking.request()));
            assertSeats(4, 2);
            verify(calculator).tripPrice(request);
        }
    }

    @Nested
    @Tag("DC")
    @DisplayName("Decision coverage")
    class DecisionCoverage {

        @Test
        @DisplayName("B-DC1: one-way, outbound full -> D2 true")
        void fullTrainCannotBeBooked() {
            assertNoFreeSeat(oneWay(OUT_FULL));
        }

        @Test
        @DisplayName("B-DC2: one-way, outbound free -> D2 false, D5 false")
        void oneWayTakesOneSeat() {
            service.book(oneWay(OUT_FREE));

            assertSeats(4, 3);
        }

        @Test
        @DisplayName("B-DC3: round trip, both free -> D2 false, D5 true")
        void roundTripTakesTwoSeats() {
            service.book(roundTrip(OUT_FREE, BACK_FREE));

            assertSeats(4, 2);
        }
    }

    @Nested
    @Tag("CC")
    @DisplayName("Condition coverage")
    class ConditionCoverage {

        @Test
        @DisplayName("B-CC1: one-way, outbound full -> X true")
        void outboundFull() {
            assertNoFreeSeat(oneWay(OUT_FULL));
        }

        @Test
        @DisplayName("B-CC2: one-way, outbound free -> X false, Y false")
        void oneWayFree() {
            assertEquals(STUB_PRICE, service.book(oneWay(OUT_FREE)).price());
        }

        @Test
        @DisplayName("B-CC3: round trip, return full -> X false, Y true, Z true")
        void returnFull() {
            assertNoFreeSeat(roundTrip(OUT_FREE, BACK_FULL));
            assertSeats(5, 3); // a failed booking takes no seat
        }

        @Test
        @DisplayName("B-CC4: round trip, both free -> X false, Y true, Z false")
        void roundTripFree() {
            assertEquals(STUB_PRICE, service.book(roundTrip(OUT_FREE, BACK_FREE)).price());
        }
    }

    @Nested
    @DisplayName("Additional unit tests")
    class Additional {

        @Test
        @DisplayName("References are unique and bookings are kept")
        void referencesAreUnique() {
            Booking first = service.book(oneWay(OUT_FREE));
            Booking second = service.book(oneWay(OUT_FREE));

            assertAll(
                    () -> assertEquals("RT-000001", first.reference()),
                    () -> assertEquals("RT-000002", second.reference()),
                    () -> assertEquals(List.of(first, second), service.bookings()));
        }

        @Test
        @DisplayName("The last free seat can be booked, the next booking fails")
        void lastSeat() {
            BookingService oneSeat = new BookingService(calculator, Map.of("OUT-FREE", 1));

            oneSeat.book(oneWay(OUT_FREE));

            assertEquals(0, oneSeat.freeSeats(OUT_FREE));
            assertThrows(BookingException.class, () -> oneSeat.book(oneWay(OUT_FREE)));
        }

        @Test
        @DisplayName("Train missing from the seat map has no free seats")
        void unknownTrainHasNoSeats() {
            assertNoFreeSeat(oneWay(TestTrains.sofiaToPlovdiv("11:00")));
        }

        @Test
        @DisplayName("Price error is passed on and takes no seat")
        void priceErrorTakesNoSeat() {
            when(calculator.tripPrice(any())).thenThrow(new IllegalArgumentException("A round trip needs a return train"));

            assertThrows(IllegalArgumentException.class, () -> service.book(roundTrip(OUT_FREE, null)));
            assertSeats(5, 3);
        }
    }
}
