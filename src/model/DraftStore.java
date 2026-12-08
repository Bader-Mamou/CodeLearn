package model;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.prefs.Preferences;

/**
 * Local-only draft storage for the exercise editor. Drafts never leave the
 * machine: they are kept in the user preferences of the desktop app.
 */
public final class DraftStore {

    private static final Preferences PREFS = Preferences.userNodeForPackage(DraftStore.class);

    private DraftStore() {
    }

    public static String load(String username, String track, String exerciseId) {
        return PREFS.get(key(username, track, exerciseId), "");
    }

    public static void save(String username, String track, String exerciseId, String code) {
        String key = key(username, track, exerciseId);
        if (code == null || code.isBlank()) {
            PREFS.remove(key);
        } else {
            PREFS.put(key, code);
        }
    }

    public static void clear(String username, String track, String exerciseId) {
        PREFS.remove(key(username, track, exerciseId));
    }

    private static String key(String username, String track, String exerciseId) {
        String raw = (username == null ? "local" : username) + "|"
                + (track == null ? "" : track) + "|" + (exerciseId == null ? "" : exerciseId);
        return "draft." + Base64.getUrlEncoder().withoutPadding()
                .encodeToString(raw.getBytes(StandardCharsets.UTF_8));
    }
}
