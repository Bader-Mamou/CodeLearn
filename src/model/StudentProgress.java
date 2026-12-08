package model;

import java.io.Serial;
import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Mutable learning state of one student: completed courses and exercises,
 * per-level best test scores, the recent activity feed, real active days for
 * the streak and the questions scheduled for spaced review.
 */
public final class StudentProgress implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /** Minimum score required to pass a level test. */
    public static final int PASS_THRESHOLD = 60;

    /** Maximum number of hearts a student has. */
    public static final int MAX_HEARTS = 3;

    /** Time a lost heart needs to come back. */
    public static final long HEART_REFILL_MS = 8L * 60 * 60 * 1000;

    /** Delay before a missed question comes back in the review queue. */
    public static final long REVIEW_DELAY_MS = 24L * 60 * 60 * 1000;

    private final String owner;
    private final Set<String> completedCourses = new LinkedHashSet<>();
    private final Set<String> completedExercises = new LinkedHashSet<>();
    private final Set<String> activeDays = new LinkedHashSet<>();
    private final Map<Integer, Integer> bestTestScores = new LinkedHashMap<>();
    private final List<ActivityInfo> activities = new ArrayList<>();
    private final List<ReviewEntry> reviews = new ArrayList<>();
    private int hearts = MAX_HEARTS;
    private long lastHeartLossAt = 0L;

    public StudentProgress() {
        this(null);
    }

    public StudentProgress(String owner) {
        this.owner = owner;
    }

    public Set<String> completedCourses() {
        return completedCourses;
    }

    public Set<String> completedExercises() {
        return completedExercises;
    }

    /** Days (ISO date) on which the student completed at least one activity. */
    public Set<String> activeDays() {
        return activeDays;
    }

    /** Best score achieved on each level test (missing levels map to {@code null}). */
    public Map<Integer, Integer> bestTestScores() {
        return bestTestScores;
    }

    public List<Integer> testScores() {
        List<Integer> result = new ArrayList<>();
        for (int level = 1; level <= StudentModel.LEVEL_COUNT; level++) {
            Integer best = bestTestScores.get(level);
            if (best != null) {
                result.add(best);
            }
        }
        return result;
    }

    public List<ActivityInfo> activities() {
        return activities;
    }

    public List<ReviewEntry> reviews() {
        return reviews;
    }

    /** Hearts still available: lost hearts come back after {@link #HEART_REFILL_MS}. */
    public int hearts() {
        return hearts(MAX_HEARTS, HEART_REFILL_MS);
    }

    /** Hearts still available using the teacher's configured cap and refill interval. */
    public int hearts(int maxHearts, long refillMs) {
        int cap = Math.max(1, maxHearts);
        long interval = Math.max(60_000L, refillMs);
        if (lastHeartLossAt == 0L) {
            return cap;
        }
        long elapsed = Math.max(0L, System.currentTimeMillis() - lastHeartLossAt);
        int regained = (int) (elapsed / interval);
        return Math.max(0, Math.min(cap, hearts + regained));
    }

    /** Maximum hearts a student can have. */
    public int maxHearts() {
        return MAX_HEARTS;
    }

    /** Time in milliseconds before a lost heart comes back. */
    public long heartRefillMs() {
        return HEART_REFILL_MS;
    }

    /** Consumes one heart; returns the heart count available afterwards. */
    public int loseHeart() {
        return loseHeart(MAX_HEARTS, HEART_REFILL_MS);
    }

    /** Consumes one heart using the given cap and refill interval. */
    public int loseHeart(int maxHearts, long refillMs) {
        int current = hearts(maxHearts, refillMs);
        hearts = Math.max(0, current - 1);
        lastHeartLossAt = System.currentTimeMillis();
        persist();
        return hearts(maxHearts, refillMs);
    }

    /** Milliseconds left before the next lost heart comes back. */
    public long heartsRemainingMs() {
        return heartsRemainingMs(MAX_HEARTS, HEART_REFILL_MS);
    }

    /** Milliseconds left before the next lost heart comes back for the given config. */
    public long heartsRemainingMs(int maxHearts, long refillMs) {
        int cap = Math.max(1, maxHearts);
        long interval = Math.max(60_000L, refillMs);
        if (hearts(cap, interval) >= cap) {
            return 0L;
        }
        long elapsed = Math.max(0L, System.currentTimeMillis() - lastHeartLossAt);
        long remainder = elapsed % interval;
        return interval - remainder;
    }

    public boolean completeCourse(String key, ActivityInfo activity) {
        boolean added = completedCourses.add(key);
        if (added) {
            addActivity(activity);
            persist();
        }
        return added;
    }

    public boolean completeExercise(String key, ActivityInfo activity) {
        boolean added = completedExercises.add(key);
        if (added) {
            addActivity(activity);
            persist();
        }
        return added;
    }

    public void addTestScore(int level, int score, ActivityInfo activity) {
        bestTestScores.merge(level, score, Math::max);
        addActivity(activity);
        persist();
    }

    public int bestLevelScore(int level) {
        Integer best = bestTestScores.get(level);
        return best == null ? 0 : best;
    }

    public boolean levelTestPassed(int level) {
        return levelTestPassed(level, PASS_THRESHOLD);
    }

    public boolean levelTestPassed(int level, int threshold) {
        return bestLevelScore(level) >= threshold;
    }

    public void addActivity(ActivityInfo activity) {
        if (activity == null) {
            return;
        }
        activities.add(0, activity);
        while (activities.size() > 8) {
            activities.remove(activities.size() - 1);
        }
        long timestamp = activity.createdAt() > 0L
                ? activity.createdAt() : System.currentTimeMillis();
        activeDays.add(LocalDate.ofInstant(Instant.ofEpochMilli(timestamp),
                ZoneId.systemDefault()).toString());
    }

    /** Adds an activity and immediately persists it (used by reviews). */
    public void logActivity(ActivityInfo activity) {
        addActivity(activity);
        persist();
    }

    /* ---------------------------------------------------------- reviews */

    /** Adds or refreshes a missed question in the spaced-review queue. */
    public void scheduleReview(ReviewEntry entry) {
        if (entry == null) {
            return;
        }
        for (int i = 0; i < reviews.size(); i++) {
            if (reviews.get(i).key().equals(entry.key())) {
                reviews.set(i, entry);
                persist();
                return;
            }
        }
        reviews.add(entry);
        persist();
    }

    /** Due reviews for the current teacher/track, oldest first. */
    public List<ReviewEntry> dueReviews(String teacher, String track, long now) {
        return reviews.stream()
                .filter(entry -> entry != null && entry.due(now))
                .filter(entry -> teacher == null || teacher.equalsIgnoreCase(entry.teacher()))
                .filter(entry -> track == null || track.equalsIgnoreCase(entry.track()))
                .sorted((a, b) -> Long.compare(a.dueAt(), b.dueAt()))
                .toList();
    }

    /** Number of reviews due now for the current teacher/track. */
    public int dueReviewCount(String teacher, String track, long now) {
        return dueReviews(teacher, track, now).size();
    }

    /** A correct review removes the question; a mistake reschedules it tomorrow. */
    public void recordReviewAnswer(ReviewEntry entry, boolean correct) {
        if (entry == null) {
            return;
        }
        if (correct) {
            reviews.removeIf(item -> item.key().equals(entry.key()));
        } else {
            for (int i = 0; i < reviews.size(); i++) {
                if (reviews.get(i).key().equals(entry.key())) {
                    reviews.set(i, reviews.get(i).withDueAt(
                            System.currentTimeMillis() + REVIEW_DELAY_MS));
                    break;
                }
            }
        }
        persist();
    }

    /** Removes a review once the same question is answered correctly in a test. */
    public void resolveReview(String key) {
        if (key == null) {
            return;
        }
        if (reviews.removeIf(item -> item.key().equals(key))) {
            persist();
        }
    }

    /* --------------------------------------------------------- summary */

    public int averageScore() {
        if (bestTestScores.isEmpty()) {
            return 0;
        }
        int total = 0;
        for (int score : bestTestScores.values()) {
            total += score;
        }
        return total / bestTestScores.size();
    }

    public int passedTests() {
        int passed = 0;
        for (int level = 1; level <= StudentModel.LEVEL_COUNT; level++) {
            if (levelTestPassed(level)) {
                passed++;
            }
        }
        return passed;
    }

    /** Weighted completion used by the progress ring and profile level. */
    public int percent() {
        int value = completedCourses.size() * 20
                + completedExercises.size() * 10
                + passedTests() * 15
                + averageScore() / 10;
        return Math.max(0, Math.min(100, value));
    }

    public String totalTime() {
        int minutes = completedCourses.size() * 45
                + completedExercises.size() * 20
                + bestTestScores.size() * 15;
        if (minutes < 60) {
            return minutes + "min";
        }
        return (minutes / 60) + "h " + (minutes % 60) + "min";
    }

    private void persist() {
        ProgressStore.save(owner, this);
    }
}
