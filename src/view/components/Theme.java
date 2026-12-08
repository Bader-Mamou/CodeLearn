package view.components;

import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.scene.paint.Color;
import model.Tone;
import view.CodiscoLogo;

import java.util.ArrayList;
import java.util.List;

/**
 * Central palette and stylesheet entry point.
 *
 * <p>The interface is built on three core colours: coffee (ink and dark
 * surfaces), moss (primary actions) and sand (the warm page surface).
 * Prairie grass and wheat are used sparingly for success states and progress
 * highlights.</p>
 *
 * <p>A dark stylesheet is layered on top of the light one at runtime for the
 * current session only; nothing is persisted.</p>
 */
public final class Theme {

    public static final Color COFFEE      = Color.web("#2C2420");
    public static final Color COFFEE_SOFT = Color.web("#483A32");
    public static final Color MOSS        = Color.web("#4A7C59");
    public static final Color MOSS_DARK   = Color.web("#366044");
    public static final Color PRAIRIE     = Color.web("#7CB66A");
    public static final Color SAND        = Color.web("#F5F1EC");
    public static final Color SAND_DEEP   = Color.web("#E2D9CC");
    public static final Color WHEAT       = Color.web("#E5A93C");
    public static final Color PAPER       = Color.web("#FFFFFF");
    public static final Color MUTED       = Color.web("#6E5F53");

    private static final String DARK_STYLESHEET = "/dark.css";

    private static boolean dark;

    private Theme() {
    }

    /** Installs the shared stylesheet(s) on a scene. */
    public static void install(Scene scene) {
        addStylesheet(scene, "/style.css");
        if (dark) {
            addStylesheet(scene, DARK_STYLESHEET);
        }
    }

    public static boolean isDark() {
        return dark;
    }

    /** Enables or disables dark mode for the given scene (session only). */
    public static void setDark(Scene scene, boolean value) {
        dark = value;
        if (scene != null) {
            String url = stylesheet(DARK_STYLESHEET);
            if (url != null) {
                scene.getStylesheets().remove(url);
                if (value) {
                    scene.getStylesheets().add(url);
                }
            }
        }
    }

    public static boolean toggle(Scene scene) {
        setDark(scene, !dark);
        return dark;
    }

    /** Stylesheets used by secondary scenes such as custom dialogs. */
    public static List<String> stylesheets() {
        List<String> result = new ArrayList<>();
        String light = stylesheet("/style.css");
        if (light != null) {
            result.add(light);
        }
        if (dark) {
            String darkUrl = stylesheet(DARK_STYLESHEET);
            if (darkUrl != null) {
                result.add(darkUrl);
            }
        }
        return result;
    }

    /** A ready-to-use button that flips the theme and refreshes local artwork. */
    public static Button themeToggle(Runnable onChange) {
        Button button = new Button();
        button.getStyleClass().add("icon-button");
        updateThemeButton(button);
        button.setOnAction(event -> {
            setDark(button.getScene(), !dark);
            updateThemeButton(button);
            if (onChange != null) {
                onChange.run();
            }
        });
        return button;
    }

    /** Ink colour for the logo, depending on the active theme. */
    public static Color logoInk() {
        return dark ? Color.web("#F5F0E8") : Color.web("#1E1512");
    }

    public static CodiscoLogo logo(double width) {
        return new CodiscoLogo(width, logoInk());
    }

    /** Cream logo for dark hero panels. */
    public static CodiscoLogo logoOnDark(double width) {
        return new CodiscoLogo(width, Color.web("#F5F0E8"));
    }

    public static Color toneColor(Tone tone) {
        if (tone == null) {
            return dark ? Color.web("#6FAF80") : MOSS;
        }
        return switch (tone) {
            case GREEN -> dark ? Color.web("#8FD07A") : PRAIRIE;
            case AMBER -> dark ? Color.web("#F0B54E") : WHEAT;
            case RED -> dark ? Color.web("#F08A7E") : COFFEE;
            case MUTED -> dark ? Color.web("#A79E94") : MUTED;
            default -> dark ? Color.web("#6FAF80") : MOSS;
        };
    }

    public static String toneClass(Tone tone) {
        if (tone == null) {
            return "badge-moss";
        }
        return switch (tone) {
            case GREEN -> "badge-prairie";
            case AMBER -> "badge-wheat";
            case RED -> "badge-coffee";
            case MUTED -> "badge-muted";
            default -> "badge-moss";
        };
    }

    public static String toneDotClass(Tone tone) {
        if (tone == null) {
            return "tone-dot-moss";
        }
        return switch (tone) {
            case GREEN -> "tone-dot-green";
            case AMBER -> "tone-dot-amber";
            case RED -> "tone-dot-red";
            case MUTED -> "tone-dot-muted";
            default -> "tone-dot-moss";
        };
    }

    public static String toneTextClass(Tone tone) {
        if (tone == null) {
            return "tone-text-moss";
        }
        return switch (tone) {
            case GREEN -> "tone-text-green";
            case AMBER -> "tone-text-amber";
            case RED -> "tone-text-red";
            case MUTED -> "tone-text-muted";
            default -> "tone-text-moss";
        };
    }

    private static void updateThemeButton(Button button) {
        button.setGraphic(Icons.icon(dark ? "sun" : "moon", 17, "#483A32"));
        button.setTooltip(new Tooltip(dark ? "Passer en mode clair" : "Passer en mode sombre"));
    }

    private static void addStylesheet(Scene scene, String name) {
        String url = stylesheet(name);
        if (url != null && !scene.getStylesheets().contains(url)) {
            scene.getStylesheets().add(url);
        }
    }

    private static String stylesheet(String name) {
        var url = Theme.class.getResource(name);
        return url == null ? null : url.toExternalForm();
    }
}
