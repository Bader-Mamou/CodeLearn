package view.components;

import javafx.scene.Scene;
import javafx.scene.paint.Color;
import model.Tone;

/**
 * Central palette and stylesheet entry point.
 *
 * <p>The interface is built on three core colours: coffee (ink and dark
 * surfaces), moss (primary actions) and sand (the warm page surface).
 * Prairie grass and wheat are used sparingly for success states and progress
 * highlights.</p>
 */
public final class Theme {

    public static final Color COFFEE      = Color.web("#3A2E27");
    public static final Color COFFEE_SOFT = Color.web("#55443A");
    public static final Color MOSS        = Color.web("#52683F");
    public static final Color MOSS_DARK   = Color.web("#3F5230");
    public static final Color PRAIRIE     = Color.web("#8AA66B");
    public static final Color SAND        = Color.web("#EFE7D8");
    public static final Color SAND_DEEP   = Color.web("#DED1B9");
    public static final Color WHEAT       = Color.web("#D8B36A");
    public static final Color PAPER       = Color.web("#FCFAF5");
    public static final Color MUTED       = Color.web("#7A6A5C");

    private Theme() {
    }

    /** Installs the shared stylesheet on a scene. */
    public static void install(Scene scene) {
        var url = Theme.class.getResource("/style.css");
        if (url != null) {
            scene.getStylesheets().add(url.toExternalForm());
        }
    }

    public static Color toneColor(Tone tone) {
        if (tone == null) {
            return MOSS;
        }
        return switch (tone) {
            case GREEN -> PRAIRIE;
            case AMBER -> WHEAT;
            case RED -> COFFEE;
            case MUTED -> MUTED;
            default -> MOSS;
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
}
