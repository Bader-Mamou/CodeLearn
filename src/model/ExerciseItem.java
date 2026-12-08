package model;

import java.util.List;

/** An exercise stored in the shared catalogue and editable by its owning teacher. */
public record ExerciseItem(String id, String track, int level, String title, String description,
                           String difficulty, String expectedKeyword, String expectedOutput,
                           List<String> hints, String ownerUsername, String courseId) {

    public ExerciseItem {
        hints = hints == null ? List.of() : List.copyOf(hints);
    }

    public ExerciseItem(String id, String track, int level, String title, String description,
                        String difficulty, String expectedKeyword, String ownerUsername,
                        String courseId) {
        this(id, track, level, title, description, difficulty, expectedKeyword, "", List.of(),
                ownerUsername, courseId);
    }

    public ExerciseItem(String id, String track, int level, String title, String description,
                        String difficulty, String expectedKeyword, String ownerUsername) {
        this(id, track, level, title, description, difficulty, expectedKeyword, "", List.of(),
                ownerUsername, null);
    }

    public ExerciseItem(String id, String track, int level, String title, String description,
                        String difficulty, String expectedKeyword, String expectedOutput,
                        List<String> hints, String ownerUsername) {
        this(id, track, level, title, description, difficulty, expectedKeyword, expectedOutput,
                hints, ownerUsername, null);
    }

    public ExerciseItem(String id, String track, int level, String title, String description,
                        String difficulty, String expectedKeyword) {
        this(id, track, level, title, description, difficulty, expectedKeyword, "", List.of(),
                null, null);
    }

    /** True when the exercise belongs to a specific course. */
    public boolean inCourse() {
        return courseId != null && !courseId.isBlank();
    }
}
