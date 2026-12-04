package model;

/** An exercise available to the student. */
public record ExerciseInfo(String id, int level, String title, String description,
                           String difficulty, Tone tone, boolean completed,
                           String expectedKeyword, String courseId) {

    public ExerciseInfo(String id, int level, String title, String description,
                        String difficulty, Tone tone, boolean completed,
                        String expectedKeyword) {
        this(id, level, title, description, difficulty, tone, completed, expectedKeyword, null);
    }

    /** True when the exercise belongs to a specific course. */
    public boolean inCourse() {
        return courseId != null && !courseId.isBlank();
    }
}
