package softwaretesting.railway;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.Set;

/**
 * A percentage discount for some passenger types (FR-6.2).
 *
 * @param percent discount in percent, greater than 0 and at most 100
 * @param validFrom first day of the promotion
 * @param validUntil last day of the promotion
 * @param uses number of bookings that have used the promotion
 */
public record Promotion(
        String name,
        BigDecimal percent,
        LocalDate validFrom,
        LocalDate validUntil,
        int maxUses,
        Set<PassengerType> passengerTypes,
        int uses,
        boolean active) {

    private static final BigDecimal HUNDRED = new BigDecimal("100");

    public Promotion {
        Objects.requireNonNull(validFrom, "validFrom");
        Objects.requireNonNull(validUntil, "validUntil");
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Promotion name is required");
        }
        if (percent == null || percent.signum() <= 0 || percent.compareTo(HUNDRED) > 0) {
            throw new IllegalArgumentException("Discount percentage must be greater than 0 and at most 100");
        }
        if (validUntil.isBefore(validFrom)) {
            throw new IllegalArgumentException("Validity period ends before it starts");
        }
        if (maxUses < 1) {
            throw new IllegalArgumentException("Maximum number of uses must be at least 1");
        }
        if (passengerTypes == null || passengerTypes.isEmpty()) {
            throw new IllegalArgumentException("Select at least one passenger type");
        }
        passengerTypes = Set.copyOf(passengerTypes);
    }

    /** A new, active promotion that nobody has used yet. */
    public static Promotion of(
            String name, String percent, LocalDate from, LocalDate until, int maxUses, Set<PassengerType> types) {
        return new Promotion(name, new BigDecimal(percent), from, until, maxUses, types, 0, true);
    }

    public boolean appliesTo(PassengerType type, LocalDate date) {
        return active
                && uses < maxUses
                && passengerTypes.contains(type)
                && !date.isBefore(validFrom)
                && !date.isAfter(validUntil);
    }

    public BigDecimal fractionOff() {
        return percent.divide(HUNDRED);
    }

    Promotion withOneMoreUse() {
        return new Promotion(name, percent, validFrom, validUntil, maxUses, passengerTypes, uses + 1, active);
    }

    Promotion deactivated() {
        return new Promotion(name, percent, validFrom, validUntil, maxUses, passengerTypes, uses, false);
    }
}
