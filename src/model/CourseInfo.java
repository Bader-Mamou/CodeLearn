package model;

/** A course available to the student. */
public record CourseInfo(String id, int level, String title, String description,
                         String state, Tone tone) {

    public CourseInfo(String title, String description, String state, Tone tone) {
        this(null, 1, title, description, state, tone);
    }
}
