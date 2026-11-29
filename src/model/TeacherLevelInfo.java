package model;

/**
 * Rich level overview shown in the teacher "Niveaux" tab: combines level metadata,
 * real content counts, active student count and customizable pedagogical settings.
 */
public record TeacherLevelInfo(
        String trackCode,
        String trackLabel,
        int levelNumber,
        String tag,
        String name,
        String description,
        int passThreshold,
        int courseCount,
        int exerciseCount,
        int questionCount,
        int studentCount) {

    /** Content readiness percentage (0, 33, 67 or 100) based on courses, exercises and QCM. */
    public int readinessPercent() {
        int filled = 0;
        if (courseCount > 0) {
            filled++;
        }
        if (exerciseCount > 0) {
            filled++;
        }
        if (questionCount > 0) {
            filled++;
        }
        return (filled * 100) / 3;
    }

    public boolean ready() {
        return courseCount > 0 && questionCount > 0;
    }
}
