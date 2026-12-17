package softwaretesting.railway;

import java.util.List;
import java.util.Objects;

/**
 * What the user wants to book.
 *
 * @param inbound the return train; {@code null} for a one-way trip
 */
public record BookingRequest(
        Train outbound,
        Train inbound,
        TripType tripType,
        RailCard railCard,
        boolean withChild,
        PassengerType passengerType) {

    public BookingRequest {
        Objects.requireNonNull(outbound, "outbound");
        Objects.requireNonNull(tripType, "tripType");
        Objects.requireNonNull(railCard, "railCard");
        Objects.requireNonNull(passengerType, "passengerType");
    }

    public static BookingRequest oneWay(Train outbound, RailCard railCard, boolean withChild) {
        return new BookingRequest(outbound, null, TripType.ONE_WAY, railCard, withChild, PassengerType.ADULT);
    }

    public static BookingRequest roundTrip(Train outbound, Train inbound, RailCard railCard, boolean withChild) {
        return new BookingRequest(outbound, inbound, TripType.ROUND_TRIP, railCard, withChild, PassengerType.ADULT);
    }

    /** The same request for another passenger type. A ticket for a child means travelling with a child. */
    public BookingRequest forPassenger(PassengerType type) {
        return new BookingRequest(
                outbound, inbound, tripType, railCard, withChild || type == PassengerType.CHILD, type);
    }

    /** The same request with another outbound train and passenger details. */
    public BookingRequest changedTo(Train newOutbound, boolean child, PassengerType type) {
        return new BookingRequest(newOutbound, inbound, tripType, railCard, child, type).forPassenger(type);
    }

    public boolean isRoundTrip() {
        return tripType == TripType.ROUND_TRIP;
    }

    /** The trains of this trip. A round trip must have a return train. */
    public List<Train> legs() {
        return isRoundTrip() ? List.of(outbound, inbound) : List.of(outbound);
    }
}
