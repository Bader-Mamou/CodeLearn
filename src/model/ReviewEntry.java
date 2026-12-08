package model;

import java.util.List;

/** A question missed in a test and scheduled for spaced review. */
public record ReviewEntry(String key, String teacher, String track, int level, int index,
                          String prompt, List<String> options, int correctIndex,
                          long dueAt, int attempts) implements java.io.Serializable {

    public ReviewEntry {
        options = options == null ? List.of() : List.copyOf(options);
    }

    public ReviewEntry withDueAt(long newDueAt) {
        return new ReviewEntry(key, teacher, track, level, index, prompt, options,
                correctIndex, newDueAt, attempts + 1);
    }

    public boolean due(long now) {
        return dueAt <= now;
    }

    public String correctText() {
        return correctIndex >= 0 && correctIndex < options.size()
                ? options.get(correctIndex) : "";
    }
}
