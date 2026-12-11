package library.service;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
/** A clock that tests can move forward, to simulate the passing of days. */
class TestClock extends Clock {
    private Instant now;
    TestClock(String isoInstant) { now = Instant.parse(isoInstant); }
    void advanceDays(long days) { now = now.plus(Duration.ofDays(days)); }
    @Override public ZoneId getZone() { return ZoneOffset.UTC; }
    @Override public Clock withZone(ZoneId zone) { return this; }
    @Override public Instant instant() { return now; }
}
