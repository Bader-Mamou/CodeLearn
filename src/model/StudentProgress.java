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
        long elapsed = System.currentTimeMillis() - lastHeartLossAt;
        int regained = (int) Math.floor(elapsed / HEART_REFILL_MS);
        return Math.max(0, Math.min(MAX_HEARTS, hearts + regained));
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
        hearts = Math.max(0, hearts - 1);
        lastHeartLossAt = System.currentTimeMillis();
        return hearts();
    }

    /** Milliseconds left before the next lost heart comes back. */
    public long heartsRemainingMs() {
        if (hearts() >= MAX_HEARTS) {
            return 0L;
        }
        long nextRefill = lastHeartLossAt + HEART_REFILL_MS;
        long remaining = nextRefill - System.currentTimeMillis();
        return Math.max(0L, remaining);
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
        return bestLevelScore(level) >= PASS_THRESHOLD;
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
