package model;

import java.util.List;

/** Progress summary for the student. */
public record ProgressInfo(int percent, String label, String note, List<String> tips) {

    public ProgressInfo {
        tips = tips == null ? List.of() : List.copyOf(tips);
    }

    public ProgressInfo(int percent, String label, String note) {
        this(percent, label, note, List.of());
    }
}
