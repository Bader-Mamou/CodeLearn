package view;

import javafx.application.Application;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.transform.Scale;
import javafx.stage.Stage;

/**
 * CODISCO logo drawn with pure JavaFX shapes (no image file needed).
 *
 * The node is cropped tightly around the artwork (no empty margins), so
 * its size is exactly what you ask for: new CodiscoLogo(width) is 'width' px wide
 * and about 0.77 * width px tall.
 *
 * Usage:
 *   new CodiscoLogo(200)                          // dark logo (for light backgrounds)
 *   new CodiscoLogo(200, Color.web("#F5F0E8"))    // cream logo (for dark headers)
 *
 * Do NOT put it in a container with a fixed small size or setClip(...),
 * otherwise parts of the hair get cut off. Let it size itself.
 */
public class CodiscoLogo extends Group {

    // Size of the artwork in design units (tight crop)
    private static final double ART_W = 775;
    private static final double ART_H = 600;
    // Top-left corner of the artwork in the original 1196x897 design
    private static final double ORIGIN_X = 225;
    private static final double ORIGIN_Y = 120;

    private static final Color DEFAULT_INK = Color.web("#1E1512");

    public CodiscoLogo(double width) {
        this(width, DEFAULT_INK);
    }

    public CodiscoLogo(double width, Color ink) {
        Color highlight = ink.interpolate(Color.WHITE, 0.06);

        Group content = new Group();

        // ---- Hair ----
        SVGPath hair = new SVGPath();
        hair.setContent(
            "M 420 530 " +
            "C 405 500 375 470 368 400 " +
            "C 360 320 385 240 450 190 " +
            "C 520 140 640 125 730 150 " +
            "C 770 160 800 175 812 190 " +
            "L 812 172 L 822 200 L 852 215 L 828 224 " +
            "C 850 250 868 300 862 360 " +
            "C 858 430 835 480 812 522 " +
            "C 808 470 806 420 795 380 " +
            "C 780 350 760 360 738 388 " +
            "C 745 360 765 330 780 292 " +
            "C 740 325 690 345 640 352 " +
            "L 655 312 " +
            "C 640 345 610 372 565 390 " +
            "C 535 385 500 395 478 392 " +
            "L 525 332 " +
            "C 500 360 460 390 415 395 Z");
        hair.setFill(ink);

        SVGPath patch = new SVGPath();
        patch.setContent(
            "M 395 290 C 430 210 560 165 680 170 " +
            "C 740 175 790 200 805 230 " +
            "C 740 230 700 280 650 300 " +
            "C 600 290 560 280 520 295 " +
            "C 470 310 420 320 395 290 Z");
        patch.setFill(highlight);

        content.getChildren().addAll(hair, patch);

        // ---- Eyes: {•}|{•} ----
        content.getChildren().addAll(
            brace("{", 462, 486, ink),
            new Circle(518, 455, 15, ink),
            brace("}", 560, 486, ink),
            separator(608, ink),
            brace("{", 640, 486, ink),
            new Circle(695, 455, 15, ink),
            brace("}", 738, 486, ink)
        );

        // ---- Wordmark (centered under the hair at x = 613) ----
        Text word = new Text("CODISCO");
        word.setFont(Font.font("Arial Black", FontWeight.BOLD, 150));
        word.setFill(ink);
        double w = word.getLayoutBounds().getWidth();
        word.setX(613 - w / 2.0);
        word.setY(690);
        content.getChildren().add(word);

        // Move the artwork to (0,0) so the node has no empty margins
        content.setTranslateX(-ORIGIN_X);
        content.setTranslateY(-ORIGIN_Y);

        Group art = new Group(content);
        double s = width / ART_W;
        art.getTransforms().add(new Scale(s, s, 0, 0));
        getChildren().add(art);
    }

    /** Height that matches a given width (handy for layout code). */
    public static double heightFor(double width) {
        return width * ART_H / ART_W;
    }

    private static Text brace(String ch, double x, double baselineY, Color ink) {
        Text t = new Text(x, baselineY, ch);
        t.setFont(Font.font("Serif", FontWeight.NORMAL, 100));
        t.setFill(ink);
        return t;
    }

    private static Line separator(double x, Color ink) {
        Line l = new Line(x, 432, x, 480);
        l.setStroke(ink);
        l.setStrokeWidth(5);
        return l;
    }

    // ---- Quick preview: light and dark backgrounds side by side ----
    public static class Demo extends Application {
        @Override
        public void start(Stage stage) {
            StackPane light = new StackPane(new CodiscoLogo(300));
            light.setStyle("-fx-background-color: white; -fx-padding: 20;");
            StackPane dark = new StackPane(new CodiscoLogo(300, Color.web("#F5F0E8")));
            dark.setStyle("-fx-background-color: #2B2220; -fx-padding: 20;");
            javafx.scene.layout.HBox root = new javafx.scene.layout.HBox(light, dark);
            stage.setScene(new Scene(root, 700, 300));
            stage.setTitle("Codisco Logo");
            stage.show();
        }
    }

    public static void main(String[] args) {
        Application.launch(Demo.class, args);
    }
}
