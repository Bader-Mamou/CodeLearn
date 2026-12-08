package model;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

/** Local-only tracking of the course sections a student marked as understood. */
public final class SectionStore {

    private static final Preferences PREFS = Preferences.userNodeForPackage(SectionStore.class);

    private SectionStore() {
    }

    public static boolean isDone(String username, String track, String courseId, int index) {
        return PREFS.getBoolean(key(username, track, courseId, index), false);
    }

    public static void setDone(String username, String track, String courseId, int index,
                               boolean done) {
        String key = key(username, track, courseId, index);
        if (done) {
            PREFS.putBoolean(key, true);
        } else {
            PREFS.remove(key);
        }
    }

    /** Removes every section mark belonging to an account (used when the account is deleted). */
    public static void delete(String username) {
        if (username == null) {
            return;
        }
        String prefix = username + "|";
        try {
            for (String key : PREFS.keys()) {
                if (!key.startsWith("section.")) {
                    continue;
                }
                try {
                    String raw = new String(Base64.getUrlDecoder().decode(
                            key.substring("section.".length())), StandardCharsets.UTF_8);
                    if (raw.startsWith(prefix)) {
                        PREFS.remove(key);
                    }
                } catch (IllegalArgumentException ignored) {
                    // Not one of our keys: leave it untouched.
                }
            }
        } catch (BackingStoreException exception) {
            // Preferences are best-effort local storage.
        }
    }

    private static String key(String username, String track, String courseId, int index) {
        String raw = (username == null ? "local" : username) + "|"
                + (track == null ? "" : track) + "|" + (courseId == null ? "" : courseId)
                + "|" + index;
        return "section." + Base64.getUrlEncoder().withoutPadding()
                .encodeToString(raw.getBytes(StandardCharsets.UTF_8));
    }
}
