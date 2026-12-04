package model;

/** Summary of the test attached to one learning level. */
public record LevelTestInfo(int level, String label, int questionCount, int bestScore,
                            boolean passed, boolean unlocked, TestConfig config) {

    public LevelTestInfo(int level, String label, int questionCount, int bestScore, boolean passed) {
        this(level, label, questionCount, bestScore, passed, true, TestConfig.defaults());
    }

    public LevelTestInfo(int level, String label, int questionCount, int bestScore,
                         boolean passed, boolean unlocked) {
        this(level, label, questionCount, bestScore, passed, unlocked, TestConfig.defaults());
    }

    public boolean hasQuestions() {
        return questionCount > 0;
    }
}
