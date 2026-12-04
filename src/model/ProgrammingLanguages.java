package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Catalogue of the programming languages that can be taught on the platform.
 *
 * <p>The administrator assigns these languages to teachers. Students can then
 * only pick among the languages actually taught by at least one teacher.</p>
 *
 * <p>The catalogue lives in memory: languages added by the administrator are
 * immediately available everywhere until the application is restarted.</p>
 */
public final class ProgrammingLanguages {

    private static final List<LanguageInfo> ALL = new ArrayList<>(List.of(
            new LanguageInfo("java", "Java"),
            new LanguageInfo("python", "Python"),
            new LanguageInfo("javascript", "JavaScript"),
            new LanguageInfo("cpp", "C++")));

    private ProgrammingLanguages() {
    }

    /** Every programming language the administrator may assign. */
    public static List<LanguageInfo> all() {
        return List.copyOf(ALL);
    }

    /**
     * Adds a language to the catalogue.
     *
     * @return an error message, or {@code null} when the language was added
     */
    public static String add(String code, String label) {
        String trimmedLabel = label == null ? "" : label.trim();
        String normalizedCode = code == null ? "" : code.trim().toLowerCase(Locale.ROOT);
        if (trimmedLabel.isEmpty()) {
            return "Le nom du langage est obligatoire.";
        }
        if (normalizedCode.isEmpty()) {
            return "Le code du langage est obligatoire.";
        }
        if (!normalizedCode.matches("[a-z0-9+#.-]+")) {
            return "Le code ne peut contenir que des lettres, des chiffres et +, #, ., -.";
        }
        for (LanguageInfo language : ALL) {
            if (language.code().equalsIgnoreCase(normalizedCode)) {
                return "Le code \u00ab " + normalizedCode + " \u00bb est d\u00e9j\u00e0 utilis\u00e9.";
            }
            if (language.label().equalsIgnoreCase(trimmedLabel)) {
                return "Le langage \u00ab " + trimmedLabel + " \u00bb existe d\u00e9j\u00e0.";
            }
        }
        ALL.add(new LanguageInfo(normalizedCode, trimmedLabel));
        return null;
    }

    /** Display name of a language, falling back to Java for unknown codes. */
    public static String label(String code) {
        for (LanguageInfo language : ALL) {
            if (language.code().equals(code)) {
                return language.label();
            }
        }
        return "Java";
    }

    /** Language descriptor for a code, or {@code null} when unknown. */
    public static LanguageInfo find(String code) {
        for (LanguageInfo language : ALL) {
            if (language.code().equals(code)) {
                return language;
            }
        }
        return null;
    }
}
