package view.components;

import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

import java.util.Locale;
import java.util.Map;

/** Small stroke icons drawn with SVG paths, so no icon font is required. */
public final class Icons {

    private static final Map<String, String> PATHS = Map.ofEntries(
            Map.entry("home", "M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z M9 22V12h6v10"),
            Map.entry("book", "M2 3h6a4 4 0 0 1 4 4v14a3 3 0 0 0-3-3H2z M22 3h-6a4 4 0 0 0-4 4v14a3 3 0 0 1 3-3h7z"),
            Map.entry("code", "m16 18 6-6-6-6 M8 6l-6 6 6 6"),
            Map.entry("check", "M22 11.08V12a10 10 0 1 1-5.93-9.14 M22 4 12 14.01l-3-3"),
            Map.entry("chart", "M3 3v18h18 M18 17V9 M13 17V5 M8 17v-3"),
            Map.entry("user", "M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2 M12 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8"),
            Map.entry("logout", "M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4 M16 17l5-5-5-5 M21 12H9"),
            Map.entry("users", "M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2 M9 11a4 4 0 1 0 0-8 4 4 0 0 0 0 8 M23 21v-2a4 4 0 0 0-3-3.87 M16 3.13a4 4 0 0 1 0 7.75"),
            Map.entry("layers", "m12 2 9 5-9 5-9-5 9-5z M3 12l9 5 9-5 M3 17l9 5 9-5"),
            Map.entry("clipboard", "M16 4h2a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2h2 M9 2h6v4H9z"),
            Map.entry("sliders", "M4 21v-7 M4 10V3 M12 21v-9 M12 8V3 M20 21v-5 M20 12V3 M1 14h6 M9 8h6 M17 16h6"),
            Map.entry("shield", "M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"),
            Map.entry("activity", "M22 12h-4l-3 9L9 3l-3 9H2"),
            Map.entry("plus", "M12 5v14 M5 12h14"),
            Map.entry("arrow-right", "M5 12h14 M12 5l7 7-7 7"),
            Map.entry("arrow-left", "M19 12H5 M12 19l-7-7 7-7"),
            Map.entry("chevron-down", "m6 9 6 6 6-6"),
            Map.entry("chevron-right", "m9 18 6-6-6-6"),
            Map.entry("trash", "M3 6h18 M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6 M8 6V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"),
            Map.entry("edit", "M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7 M18.5 2.5a2.12 2.12 0 0 1 3 3L12 15l-4 1 1-4z"),
            Map.entry("lock", "M5 11h14v10H5z M8 11V7a4 4 0 0 1 8 0v4"),
            Map.entry("play", "M5 3l14 9-14 9z"),
            Map.entry("flame", "M8.5 14.5A2.5 2.5 0 0 0 11 12c0-1.38-.5-2-1-3-1.07-2.14-.22-4.05 2-6 .5 2.5 2 4.9 4 6.5 2 1.6 3 3.5 3 5.5a7 7 0 1 1-14 0c0-1.15.43-2.29 1-3.5z"),
            Map.entry("heart", "M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z"),
            Map.entry("star", "m12 2 3.09 6.26L22 9.27l-5 4.87L18.18 21 12 17.77 5.82 21 7 14.14 2 9.27l6.91-1.01z"),
            Map.entry("graduation", "M22 10 12 5 2 10l10 5 10-5z M6 12v5c0 1.5 3 3 6 3s6-1.5 6-3v-5"),
            Map.entry("clock", "M12 22a10 10 0 1 0 0-20 10 10 0 0 0 0 20z M12 6v6l4 2"),
            Map.entry("search", "M11 19a8 8 0 1 0 0-16 8 8 0 0 0 0 16z M21 21l-4.35-4.35"),
            Map.entry("mail", "M4 4h16a2 2 0 0 1 2 2v12a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V6a2 2 0 0 1 2-2z M22 6l-10 7L2 6"),
            Map.entry("key", "M21 2l-2 2m-7.61 7.61a5.5 5.5 0 1 1-7.778 7.778 5.5 5.5 0 0 1 7.777-7.777zm0 0L15.5 7.5m0 0 3 3L22 7l-3-3m-3.5 3.5L19 4"),
            Map.entry("moon", "M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"),
            Map.entry("sun", "M12 17a5 5 0 1 0 0-10 5 5 0 0 0 0 10z M12 1v2 M12 21v2 "
                    + "M4.22 4.22l1.42 1.42 M18.36 18.36l1.42 1.42 M1 12h2 M21 12h2 "
                    + "M4.22 19.78l1.42-1.42 M18.36 5.64l1.42-1.42")
    );

    private Icons() {
    }

    public static Node icon(String name, double size, String color) {
        SVGPath path = new SVGPath();
        path.setContent(PATHS.getOrDefault(name, PATHS.get("code")));
        path.setFill(Color.TRANSPARENT);
        String styleClass = colorClass(color);
        if (styleClass != null) {
            path.getStyleClass().add(styleClass);
        } else {
            path.setStroke(Color.web(color));
        }
        path.setStrokeWidth(1.8);
        path.setStrokeLineCap(StrokeLineCap.ROUND);
        path.setStrokeLineJoin(StrokeLineJoin.ROUND);

        double scale = size / 24.0;
        path.setScaleX(scale);
        path.setScaleY(scale);

        StackPane holder = new StackPane(path);
        holder.setMinSize(size, size);
        holder.setPrefSize(size, size);
        holder.setMaxSize(size, size);
        holder.getStyleClass().add("icon-holder");
        return holder;
    }

    public static Node icon(String name, double size, Color color) {
        return icon(name, size, toHex(color));
    }

    /** Heart icon, optionally filled with the given colour. */
    public static Node heart(double size, String color, boolean filled) {
        SVGPath path = new SVGPath();
        path.setContent(PATHS.getOrDefault("heart", PATHS.get("code")));
        Color c = Color.web(color);
        String styleClass = colorClass(color);
        if (filled) {
            path.setFill(c);
            path.setStroke(Color.TRANSPARENT);
            path.setStrokeWidth(0);
        } else {
            path.setFill(Color.TRANSPARENT);
            if (styleClass != null) {
                path.getStyleClass().add(styleClass);
            } else {
                path.setStroke(c);
            }
            path.setStrokeWidth(1.8);
        }
        path.setStrokeLineCap(StrokeLineCap.ROUND);
        path.setStrokeLineJoin(StrokeLineJoin.ROUND);

        double scale = size / 24.0;
        path.setScaleX(scale);
        path.setScaleY(scale);

        StackPane holder = new StackPane(path);
        holder.setMinSize(size, size);
        holder.setPrefSize(size, size);
        holder.setMaxSize(size, size);
        holder.getStyleClass().add("icon-holder");
        return holder;
    }

    /**
     * Maps the historical palette hex values to CSS classes so icons follow
     * the active theme instead of being frozen to one colour.
     */
    private static String colorClass(String color) {
        if (color == null) {
            return null;
        }
        return switch (color.toUpperCase(Locale.ROOT)) {
            case "#2C2420" -> "icon-coffee";
            case "#483A32" -> "icon-coffee-soft";
            case "#1A1210", "#1E1512" -> "icon-coffee-deep";
            case "#4A7C59" -> "icon-moss";
            case "#52683F", "#366044" -> "icon-moss-dark";
            case "#E5A93C" -> "icon-wheat";
            case "#7CB66A" -> "icon-prairie";
            case "#6E5F53", "#9A887A" -> "icon-muted";
            case "#C0392B" -> "icon-danger";
            case "#FFFFFF" -> "icon-white";
            default -> null;
        };
    }

    private static String toHex(Color color) {
        return String.format("#%02X%02X%02X",
                (int) Math.round(color.getRed() * 255),
                (int) Math.round(color.getGreen() * 255),
                (int) Math.round(color.getBlue() * 255));
    }
}
