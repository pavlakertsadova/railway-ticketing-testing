package softwaretesting.railway;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Promotions per passenger type and discount coupons (FR-2.10, FR-2.11, FR-6.2 to FR-6.4).
 *
 * <p>A booking gets the largest promotion for its passenger type, then the coupon. The total is
 * never below 0.00 EUR.
 */
public class DiscountService {

    private static final BigDecimal NO_DISCOUNT = new BigDecimal("0.00");

    private final Clock clock;
    private final Map<String, Promotion> promotions = new LinkedHashMap<>();
    private final Map<String, Coupon> coupons = new LinkedHashMap<>();

    public DiscountService(Clock clock) {
        this.clock = clock;
    }

    public void addPromotion(Promotion promotion) {
        if (promotions.containsKey(promotion.name())) {
            throw new BookingException("A promotion with this name already exists");
        }
        promotions.put(promotion.name(), promotion);
    }

    public void deactivatePromotion(String name) {
        Promotion promotion = promotions.get(name);
        if (promotion == null) {
            throw new BookingException("Promotion not found");
        }
        promotions.put(name, promotion.deactivated());
    }

    public List<Promotion> promotions() {
        return List.copyOf(promotions.values());
    }

    public void addCoupon(Coupon coupon) {
        if (coupons.containsKey(coupon.code())) {
            throw new BookingException("A coupon with this code already exists");
        }
        coupons.put(coupon.code(), coupon);
    }

    public List<Coupon> coupons() {
        return List.copyOf(coupons.values());
    }

    /** @param couponCode the code the customer entered; {@code null} or blank means no coupon */
    public PriceQuote quote(BigDecimal tripPrice, PassengerType passengerType, String couponCode) {
        Promotion promotion = bestPromotion(passengerType);
        BigDecimal promotionDiscount = promotionDiscount(promotion, tripPrice);
        BigDecimal afterPromotion = tripPrice.subtract(promotionDiscount);
        Coupon coupon = validCoupon(couponCode);
        BigDecimal couponDiscount = couponDiscount(coupon, afterPromotion);
        return new PriceQuote(
                tripPrice,
                promotion == null ? null : promotion.name(),
                promotionDiscount,
                coupon == null ? null : coupon.code(),
                couponDiscount,
                afterPromotion.subtract(couponDiscount));
    }

    /** Counts the promotion and uses up the coupon of a quote that has been booked. */
    public void redeem(PriceQuote quote) {
        if (quote.promotionName() != null) {
            promotions.computeIfPresent(quote.promotionName(), (name, promotion) -> promotion.withOneMoreUse());
        }
        if (quote.couponCode() != null) {
            coupons.computeIfPresent(quote.couponCode(), (code, coupon) -> coupon.markedUsed());
        }
    }

    private static BigDecimal promotionDiscount(Promotion promotion, BigDecimal price) {
        return promotion == null
                ? NO_DISCOUNT
                : price.multiply(promotion.fractionOff()).setScale(2, RoundingMode.HALF_UP);
    }

    /** A coupon reduces the price at most to zero. */
    private static BigDecimal couponDiscount(Coupon coupon, BigDecimal price) {
        return coupon == null ? NO_DISCOUNT : coupon.value().min(price);
    }

    private Promotion bestPromotion(PassengerType passengerType) {
        LocalDate today = LocalDate.now(clock);
        return promotions.values().stream()
                .filter(promotion -> promotion.appliesTo(passengerType, today))
                .max(Comparator.comparing(Promotion::percent))
                .orElse(null);
    }

    private Coupon validCoupon(String code) {
        if (code == null || code.isBlank()) {
            return null;
        }
        Coupon coupon = coupons.get(code.strip());
        if (coupon == null) {
            throw new BookingException("Coupon code is unknown");
        }
        if (coupon.used()) {
            throw new BookingException("Coupon has already been used");
        }
        if (coupon.validUntil().isBefore(LocalDate.now(clock))) {
            throw new BookingException("Coupon has expired");
        }
        return coupon;
    }
}
