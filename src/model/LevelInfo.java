package model;

/** A level in the student learning path. */
public record LevelInfo(String level, String name, String description,
                        String status, boolean unlocked, int progress) {

    public LevelInfo(String level, String name, String description,
                     String status, boolean unlocked) {
        this(level, name, description, status, unlocked, 0);
    }
}
