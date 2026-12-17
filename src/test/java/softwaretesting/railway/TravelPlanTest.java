package softwaretesting.railway;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("TravelPlan and BookingRequest")
class TravelPlanTest {

    static final LocalDate DAY = LocalDate.of(2026, 11, 20);
    static final Train OUT = TestTrains.sofiaToPlovdiv("08:00");

    static BookingRequest roundTrip(String returnTime) {
        return BookingRequest.roundTrip(OUT, TestTrains.plovdivToSofia(returnTime), RailCard.NONE, false);
    }

    @Test
    @DisplayName("One-way: first and last departure are the same")
    void oneWayDepartures() {
        TravelPlan plan = TravelPlan.oneWay(BookingRequest.oneWay(OUT, RailCard.NONE, false), DAY);

        assertEquals(LocalDateTime.of(2026, 11, 20, 8, 0), plan.firstDeparture());
        assertEquals(plan.firstDeparture(), plan.lastDeparture());
    }

    @Test
    @DisplayName("Round trip: the last departure is the return train")
    void roundTripDepartures() {
        TravelPlan plan = new TravelPlan(roundTrip("10:00"), DAY, DAY.plusDays(2));

        assertEquals(LocalDateTime.of(2026, 11, 22, 10, 0), plan.lastDeparture());
    }

    @ParameterizedTest(name = "Return on +{0} days at {1}: valid = {2}")
    @CsvSource({
        "-1, 10:00, false", // FR-1.3: earlier date
        " 0, 07:00, false", // same day, earlier train
        " 0, 08:00, false", // same day, same time
        " 0, 08:01, true",
        " 1, 07:00, true",
    })
    void returnDateAndTime(long days, String returnTime, boolean valid) {
        if (valid) {
            assertEquals(DAY.plusDays(days), new TravelPlan(roundTrip(returnTime), DAY, DAY.plusDays(days)).returnDate());
        } else {
            assertThrows(IllegalArgumentException.class,
                    () -> new TravelPlan(roundTrip(returnTime), DAY, DAY.plusDays(days)));
        }
    }

    @Test
    @DisplayName("A round trip needs a return date")
    void missingReturnDate() {
        assertThrows(IllegalArgumentException.class, () -> new TravelPlan(roundTrip("10:00"), DAY, null));
    }

    @Test
    @DisplayName("A ticket for a child means travelling with a child")
    void childPassenger() {
        BookingRequest adult = BookingRequest.oneWay(OUT, RailCard.NONE, false);

        assertTrue(adult.forPassenger(PassengerType.CHILD).withChild());
        assertFalse(adult.forPassenger(PassengerType.SENIOR).withChild());
        assertEquals(PassengerType.SENIOR, adult.forPassenger(PassengerType.SENIOR).passengerType());
    }

    @Test
    @DisplayName("A passenger type keeps an existing child")
    void childStays() {
        BookingRequest withChild = BookingRequest.oneWay(OUT, RailCard.NONE, true);

        assertTrue(withChild.forPassenger(PassengerType.ADULT).withChild());
    }

    @Test
    @DisplayName("A round trip without a return train is rejected by the price, not by the dates")
    void noReturnTrain() {
        BookingRequest noTrain = BookingRequest.roundTrip(OUT, null, RailCard.NONE, false);
        TravelPlan plan = new TravelPlan(noTrain, DAY, DAY);

        assertThrows(IllegalArgumentException.class, () -> new PriceCalculator().tripPrice(plan.request()));
    }

    @Test
    @DisplayName("A changed request keeps the return train and rail card")
    void changedRequest() {
        Train other = TestTrains.sofiaToPlovdiv("11:00");
        BookingRequest changed = roundTrip("18:00").changedTo(other, false, PassengerType.SENIOR);

        assertEquals(other, changed.outbound());
        assertEquals(TestTrains.plovdivToSofia("18:00"), changed.inbound());
        assertEquals(RailCard.NONE, changed.railCard());
        assertEquals(PassengerType.SENIOR, changed.passengerType());
    }
}
