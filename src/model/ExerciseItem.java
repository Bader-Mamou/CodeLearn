package model;

/** An exercise stored in the shared catalogue and editable by its owning teacher. */
public record ExerciseItem(String id, String track, int level, String title, String description,
                           String difficulty, String expectedKeyword, String ownerUsername) {

    public ExerciseItem(String id, String track, int level, String title, String description,
                        String difficulty, String expectedKeyword) {
        this(id, track, level, title, description, difficulty, expectedKeyword, null);
    }
}
