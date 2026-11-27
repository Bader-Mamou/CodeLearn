package model;

/** An exercise stored in the shared catalogue and editable by teachers. */
public record ExerciseItem(String id, String track, int level, String title, String description,
                           String difficulty, String expectedKeyword) {
}
