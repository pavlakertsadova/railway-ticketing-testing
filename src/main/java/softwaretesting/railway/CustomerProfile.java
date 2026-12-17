package softwaretesting.railway;

import java.time.LocalDate;
import java.util.Objects;

/** A customer. The e-mail address identifies the customer and cannot be changed. */
public record CustomerProfile(
        String email, String name, String phone, LocalDate dateOfBirth, Language language, RailCard railCard) {

    public CustomerProfile {
        Objects.requireNonNull(email, "email");
        Objects.requireNonNull(name, "name");
        Objects.requireNonNull(phone, "phone");
        Objects.requireNonNull(dateOfBirth, "dateOfBirth");
        Objects.requireNonNull(language, "language");
        Objects.requireNonNull(railCard, "railCard");
    }
}
