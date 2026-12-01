package model;

/** A course stored in the shared catalogue and editable by its owning teacher. */
public record CourseItem(String id, String track, int level, String title, String description,
                         String content, String ownerUsername) {

    public CourseItem(String id, String track, int level, String title, String description,
                      String content) {
        this(id, track, level, title, description, content, null);
    }

    public CourseItem(String id, String track, int level, String title, String description) {
        this(id, track, level, title, description,
                "Ce cours présente les concepts essentiels du niveau et propose des exemples pratiques.");
    }
}
