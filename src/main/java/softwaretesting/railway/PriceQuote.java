package softwaretesting.railway;

import java.math.BigDecimal;

/**
 * The price of a booking with all its discounts (FR-2.12).
 *
 * @param tripPrice price of the trains with time, rail card and child discounts
 * @param promotionName the applied promotion, or {@code null}
 * @param couponCode the applied coupon, or {@code null}
 * @param total what the customer pays
 */
public record PriceQuote(
        BigDecimal tripPrice,
        String promotionName,
        BigDecimal promotionDiscount,
        String couponCode,
        BigDecimal couponDiscount,
        BigDecimal total) {

    public BigDecimal discount() {
        return promotionDiscount.add(couponDiscount);
    }
}
