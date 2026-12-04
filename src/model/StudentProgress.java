package model;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Mutable learning state of one student: completed courses and exercises,
 * per-level best test scores and the recent activity feed.
 */
public final class StudentProgress {

    /** Minimum score required to pass a level test. */
    public static final int PASS_THRESHOLD = 60;

    /** Maximum number of hearts a student has. */
    public static final int MAX_HEARTS = 3;

    /** Time a lost heart needs to come back. */
    public static final long HEART_REFILL_MS = 8L * 60 * 60 * 1000;

    private final Set<String> completedCourses = new LinkedHashSet<>();
    private final Set<String> completedExercises = new LinkedHashSet<>();
    private final Map<Integer, Integer> bestTestScores = new LinkedHashMap<>();
    private final List<ActivityInfo> activities = new ArrayList<>();
    private int hearts = MAX_HEARTS;
    private long lastHeartLossAt = 0L;

    public Set<String> completedCourses() {
        return completedCourses;
    }

    public Set<String> completedExercises() {
        return completedExercises;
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
        }
        return added;
    }

    public boolean completeExercise(String key, ActivityInfo activity) {
        boolean added = completedExercises.add(key);
        if (added) {
            addActivity(activity);
        }
        return added;
    }

    public void addTestScore(int level, int score, ActivityInfo activity) {
        bestTestScores.merge(level, score, Math::max);
        addActivity(activity);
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
    }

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
}
