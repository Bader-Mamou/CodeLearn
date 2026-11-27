package model;

/** An exercise available to the student. */
public record ExerciseInfo(String id, int level, String title, String description,
                           String difficulty, Tone tone, boolean completed,
                           String expectedKeyword) {
}
