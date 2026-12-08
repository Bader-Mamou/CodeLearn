package model;

import java.util.List;

/** An exercise available to the student. */
public record ExerciseInfo(String id, int level, String title, String description,
                           String difficulty, Tone tone, boolean completed,
                           String expectedKeyword, String expectedOutput,
                           List<String> hints, String courseId) {

    public ExerciseInfo {
        hints = hints == null ? List.of() : List.copyOf(hints);
    }

    public ExerciseInfo(String id, int level, String title, String description,
                        String difficulty, Tone tone, boolean completed,
                        String expectedKeyword, String courseId) {
        this(id, level, title, description, difficulty, tone, completed,
                expectedKeyword, "", List.of(), courseId);
    }

    public ExerciseInfo(String id, int level, String title, String description,
                        String difficulty, Tone tone, boolean completed,
                        String expectedKeyword) {
        this(id, level, title, description, difficulty, tone, completed,
                expectedKeyword, "", List.of(), null);
    }

    /** True when the exercise belongs to a specific course. */
    public boolean inCourse() {
        return courseId != null && !courseId.isBlank();
    }
}
