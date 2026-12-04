package model;

/** Pedagogical, timing and hearts configuration for a level's quiz. */
public record TestConfig(int durationMinutes, int passThreshold, int maxHearts, int heartRefillHours) {

    public static final int DEFAULT_DURATION_MINUTES = 5;
    public static final int MIN_HEART_REFILL_HOURS = 1;
    public static final int MAX_HEART_REFILL_HOURS = 24;
    public static final int DEFAULT_HEART_REFILL_HOURS = 8;

    public static TestConfig defaults() {
        return new TestConfig(
                DEFAULT_DURATION_MINUTES,
                StudentProgress.PASS_THRESHOLD,
                StudentProgress.MAX_HEARTS,
                DEFAULT_HEART_REFILL_HOURS);
    }

    public long heartRefillMs() {
        return (long) heartRefillHours * 60L * 60L * 1000L;
    }
}
