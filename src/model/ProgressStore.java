package model;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Base64;

/**
 * Local-only persistence for a student's learning progress. Everything stays on
 * this machine; the application has no server-side storage.
 */
public final class ProgressStore {

    private static final Path ROOT = Path.of(System.getProperty("user.home"),
            ".codisco", "progress");

    private ProgressStore() {
    }

    public static synchronized StudentProgress load(String username) {
        Path file = file(username);
        if (!Files.isRegularFile(file)) {
            return null;
        }
        try (ObjectInputStream input = new ObjectInputStream(Files.newInputStream(file))) {
            Object value = input.readObject();
            return value instanceof StudentProgress progress ? progress : null;
        } catch (IOException | ClassNotFoundException | RuntimeException exception) {
            return null;
        }
    }

    public static synchronized void save(String username, StudentProgress progress) {
        if (username == null || username.isBlank() || progress == null) {
            return;
        }
        try {
            Files.createDirectories(ROOT);
            Path target = file(username);
            Path temp = target.resolveSibling(target.getFileName() + ".tmp");
            try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(temp))) {
                output.writeObject(progress);
            }
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException exception) {
            // A learning app must keep working even if local storage is unavailable.
        }
    }

    public static synchronized void delete(String username) {
        try {
            Files.deleteIfExists(file(username));
        } catch (IOException exception) {
            // Ignore: the in-memory account is still removed.
        }
    }

    private static Path file(String username) {
        String encoded = Base64.getUrlEncoder().withoutPadding()
                .encodeToString((username == null ? "" : username).getBytes(StandardCharsets.UTF_8));
        return ROOT.resolve(encoded + ".ser");
    }
}
