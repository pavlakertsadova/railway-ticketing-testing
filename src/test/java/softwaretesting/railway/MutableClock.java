package softwaretesting.railway;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;

/** A clock that tests can set, for example to a moment after a train has departed. */
final class MutableClock extends Clock {

    private Instant now;

    MutableClock(String dateTime) {
        set(dateTime);
    }

    void set(String dateTime) {
        now = LocalDateTime.parse(dateTime).toInstant(ZoneOffset.UTC);
    }

    @Override
    public ZoneId getZone() {
        return ZoneOffset.UTC;
    }

    @Override
    public Clock withZone(ZoneId zone) {
        return this;
    }

    @Override
    public Instant instant() {
        return now;
    }
}
