package softwaretesting.railway;

import java.time.Clock;
import java.time.LocalDate;
import java.time.Period;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** Adds, edits and shows customer profiles (FR-5.1 to FR-5.6, FR-2.8, FR-2.9). */
public class CustomerService {

    static final int OVER_60S_MINIMUM_AGE = 60;
    private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");

    private final Clock clock;
    private final Map<String, CustomerProfile> profiles = new LinkedHashMap<>();

    public CustomerService(Clock clock) {
        this.clock = clock;
    }

    public CustomerProfile register(CustomerProfile profile) {
        validate(profile);
        if (profiles.containsKey(profile.email())) {
            throw new CustomerException("E-mail already registered");
        }
        profiles.put(profile.email(), profile);
        return profile;
    }

    /** Replaces the profile with the same e-mail address. */
    public CustomerProfile update(CustomerProfile changed) {
        CustomerProfile existing = view(changed.email());
        validate(changed);
        if (isSecondRailCard(existing.railCard(), changed.railCard())) {
            throw new CustomerException("You can only hold one type of rail card");
        }
        profiles.put(changed.email(), changed);
        return changed;
    }

    public CustomerProfile view(String email) {
        CustomerProfile profile = profiles.get(email);
        if (profile == null) {
            throw new CustomerException("Customer not found");
        }
        return profile;
    }

    public List<String> emails() {
        return List.copyOf(profiles.keySet());
    }

    private void validate(CustomerProfile profile) {
        requireContactDetails(profile);
        requireValidAge(profile, LocalDate.now(clock));
    }

    private static void requireContactDetails(CustomerProfile profile) {
        if (!EMAIL.matcher(profile.email()).matches()) {
            throw new CustomerException("Invalid e-mail address");
        }
        if (profile.name().isBlank()) {
            throw new CustomerException("Name is required");
        }
        if (profile.phone().isBlank()) {
            throw new CustomerException("Phone number is required");
        }
    }

    private static void requireValidAge(CustomerProfile profile, LocalDate today) {
        if (profile.dateOfBirth().isAfter(today)) {
            throw new CustomerException("Invalid date of birth");
        }
        if (profile.railCard() == RailCard.OVER_60S
                && Period.between(profile.dateOfBirth(), today).getYears() < OVER_60S_MINIMUM_AGE) {
            throw new CustomerException("Over 60s rail card requires age 60 or older");
        }
    }

    /** A card can be added or removed. Changing one card directly into another is a second card. */
    private static boolean isSecondRailCard(RailCard existing, RailCard changed) {
        return existing != RailCard.NONE && changed != RailCard.NONE && existing != changed;
    }
}
