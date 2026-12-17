package softwaretesting.railway;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;

/** Ticket prices according to requirements FR-2.1 to FR-2.7 (docs/lab02-requirements-v2.md). */
public class PriceCalculator {

    static final BigDecimal RATE_PER_KM = new BigDecimal("0.10");
    static final LocalTime SAVER_START = LocalTime.of(9, 30);
    static final LocalTime SAVER_END = LocalTime.of(16, 0);
    static final LocalTime EVENING_SAVER_START = LocalTime.of(19, 30);
    static final BigDecimal SAVER_FACTOR = new BigDecimal("0.95");
    static final BigDecimal OVER_60S_FACTOR = new BigDecimal("0.66");
    static final BigDecimal FAMILY_FACTOR = new BigDecimal("0.50");
    static final BigDecimal CHILD_FACTOR = new BigDecimal("0.90");

    /** FR-2.1: distance in km multiplied by the rate per km. */
    public BigDecimal baseFare(Train train) {
        return RATE_PER_KM.multiply(BigDecimal.valueOf(train.distanceKm()));
    }

    /** Price of one train journey with the time, rail card and child discounts (FR-2.2 to FR-2.7). */
    public BigDecimal legPrice(Train train, RailCard railCard, boolean withChild) {
        BigDecimal price = baseFare(train);
        if (isSaverTime(train.departure())) {
            price = price.multiply(SAVER_FACTOR);
        }
        if (railCard == RailCard.OVER_60S) {
            price = price.multiply(OVER_60S_FACTOR);
        }
        return price.multiply(childFactor(railCard, withChild)).setScale(2, RoundingMode.HALF_UP);
    }

    /** Price of a one-way trip, or of both journeys of a round trip. */
    public BigDecimal tripPrice(BookingRequest request) {
        requireValidReturnTrain(request);
        BigDecimal total = BigDecimal.ZERO;
        for (Train leg : request.legs()) {
            total = total.add(legPrice(leg, request.railCard(), request.withChild()));
        }
        return total;
    }

    /** FR-2.2, FR-2.3: 09:30 to 16:00 and later than 19:30 are saver times, all others are rush hour. */
    private static boolean isSaverTime(LocalTime time) {
        return (!time.isBefore(SAVER_START) && !time.isAfter(SAVER_END)) || time.isAfter(EVENING_SAVER_START);
    }

    /** FR-2.5, FR-2.6: a child gives 50 % with a family rail card and 10 % otherwise. */
    private static BigDecimal childFactor(RailCard railCard, boolean withChild) {
        if (!withChild) {
            return BigDecimal.ONE;
        }
        return railCard == RailCard.FAMILY ? FAMILY_FACTOR : CHILD_FACTOR;
    }

    private static void requireValidReturnTrain(BookingRequest request) {
        if (!request.isRoundTrip()) {
            return;
        }
        if (request.inbound() == null || !request.inbound().origin().equals(request.outbound().destination())) {
            throw new IllegalArgumentException(
                    "A round trip needs a return train from " + request.outbound().destination());
        }
    }
}
