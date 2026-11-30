package model;

/** A course available to the student. */
public record CourseInfo(String id, int level, String title, String description,
                         String state, Tone tone, String content) {

    public CourseInfo(String id, int level, String title, String description,
                      String state, Tone tone) {
        this(id, level, title, description, state, tone, "");
    }

    public CourseInfo(String title, String description, String state, Tone tone) {
        this(null, 1, title, description, state, tone, "");
    }
}
