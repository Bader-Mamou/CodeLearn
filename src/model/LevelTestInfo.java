package model;

/** Summary of the test attached to one learning level. */
public record LevelTestInfo(int level, String label, int questionCount, int bestScore,
                            boolean passed, boolean unlocked) {

    public LevelTestInfo(int level, String label, int questionCount, int bestScore, boolean passed) {
        this(level, label, questionCount, bestScore, passed, true);
    }

    public boolean hasQuestions() {
        return questionCount > 0;
    }
}
