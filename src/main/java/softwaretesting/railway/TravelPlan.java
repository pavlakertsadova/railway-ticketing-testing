package softwaretesting.railway;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * A booking request with its travel dates.
 *
 * @param returnDate date of the return train; {@code null} for a one-way trip
 */
public record TravelPlan(BookingRequest request, LocalDate travelDate, LocalDate returnDate) {

    public TravelPlan {
        Objects.requireNonNull(request, "request");
        Objects.requireNonNull(travelDate, "travelDate");
        if (request.isRoundTrip() && returnDate == null) {
            throw new IllegalArgumentException("A round trip needs a return date");
        }
        if (request.isRoundTrip() && returnDate.isBefore(travelDate)) {
            throw new IllegalArgumentException("Return date cannot be before the outbound date");
        }
        if (request.isRoundTrip() && request.inbound() != null && returnDate.equals(travelDate)
                && !request.inbound().departure().isAfter(request.outbound().departure())) {
            throw new IllegalArgumentException("The return train must depart later than the outbound train");
        }
    }

    public static TravelPlan oneWay(BookingRequest request, LocalDate travelDate) {
        return new TravelPlan(request, travelDate, null);
    }

    public LocalDateTime firstDeparture() {
        return travelDate.atTime(request.outbound().departure());
    }

    public LocalDateTime lastDeparture() {
        return request.isRoundTrip() ? returnDate.atTime(request.inbound().departure()) : firstDeparture();
    }
}
