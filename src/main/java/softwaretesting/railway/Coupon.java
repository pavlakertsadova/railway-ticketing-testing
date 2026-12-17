package softwaretesting.railway;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * A one-time discount code (FR-2.10).
 *
 * @param value amount in EUR that is deducted from the price
 * @param validUntil last day on which the coupon can be used
 */
public record Coupon(String code, BigDecimal value, LocalDate validUntil, boolean used) {

    public Coupon {
        Objects.requireNonNull(validUntil, "validUntil");
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("Coupon code is required");
        }
        if (value == null || value.signum() <= 0) {
            throw new IllegalArgumentException("Coupon value must be greater than 0");
        }
    }

    Coupon markedUsed() {
        return new Coupon(code, value, validUntil, true);
    }
}
