package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import view.components.Icons;
import view.components.Theme;
import view.components.Ui;

/**
 * Landing page of the platform: short pitch, learning code sample and a
 * single call to action that leads to the login screen.
 */
public class LandingView extends VBox {

    public interface Listener {
        void onGoToLogin();
    }

    private final Listener listener;

    public LandingView(Listener listener) {
        this.listener = listener;
        getStyleClass().add("app-bg");
        setAlignment(Pos.CENTER);
        setSpacing(18);

        StackPane mark = new StackPane(Icons.icon("code", 22, "#FCFAF5"));
        mark.getStyleClass().add("brand-mark");
        mark.setMinSize(42, 42);
        mark.setPrefSize(42, 42);
        mark.setMaxSize(42, 42);

        Label brand = Ui.label("CodeLearn", "brand-title");
        brand.setStyle("-fx-font-size: 24px; -fx-text-fill: -paper;");

        Label kicker = Ui.label("APPRENDRE · PRATIQUER · PROGRESSER", "on-dark-eyebrow");
        kicker.setStyle("-fx-font-size: 11px; -fx-text-fill: -moss; -fx-font-weight: bold;");

        Label headline = Ui.label("Apprenez à coder,\nun niveau à la fois.", "hero-title");
        headline.setStyle("-fx-font-size: 36px; -fx-line-spacing: 4; -fx-text-fill: -coffee;");
        headline.setWrapText(true);

        Label sub = Ui.label("Des cours, des exercices et des tests pour progresser "
                + "pas à pas, avec un suivi clair de votre parcours.", "auth-quote");
        sub.setWrapText(true);
        sub.setMaxWidth(430);
        sub.setStyle("-fx-text-fill: -muted; -fx-font-size: 15px; -fx-line-spacing: 4;");

        VBox intro = Ui.vbox(14, kicker, headline, sub);
        intro.setPadding(new Insets(28, 0, 24, 0));

        HBox topBar = new HBox(12);
        topBar.setStyle("-fx-background-color: -coffee; -fx-padding: 12 24;");
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.getChildren().add(mark);
        topBar.getChildren().add(brand);
        topBar.getChildren().add(Ui.grow());
        Button seConnecter = connect();
        topBar.getChildren().add(seConnecter);

        VBox content = Ui.vbox(18, topBar, intro, codeWindow(), stats(), Ui.grow());
        content.setAlignment(Pos.TOP_LEFT);
        content.setPadding(new Insets(0, 24, 0, 24));
        getChildren().add(content);
    }

    private VBox codeWindow() {
        HBox dots = Ui.hbox(6, dot(Theme.WHEAT), dot(Theme.PRAIRIE), dot(Theme.SAND_DEEP));
        Label file = Ui.label("parcours.java", "code-line");
        HBox top = Ui.hbox(10, dots, Ui.grow(), file);

        VBox code = Ui.vbox(5,
                top,
                Ui.label("public class Etudiant {", "code-line"),
                Ui.label("    String langage = \"Java\";", "code-accent"),
                Ui.label("    int niveau = 1;", "code-line"),
                Ui.label("    // progresser chaque jour", "code-line"),
                Ui.label("    void apprendre() {", "code-line"),
                Ui.label("        niveau++;", "code-warm"),
                Ui.label("    }", "code-line"),
                Ui.label("}", "code-line"));
        code.getStyleClass().add("code-window");
        code.setMaxWidth(430);
        return code;
    }

    private HBox stats() {
        HBox stats = Ui.hbox(36,
                stat("3", "rôles"),
                stat("4", "langages"),
                stat("100%", "en mémoire"));
        return stats;
    }

    private VBox stat(String value, String caption) {
        return Ui.vbox(1, Ui.label(value, "auth-stat"), Ui.label(caption, "auth-stat-label"));
    }

    private Circle dot(Color color) {
        return new Circle(4, color);
    }

    private Button connect() {
        return Ui.primary("Se connecter", "arrow-right", () -> {
            if (listener != null) {
                listener.onGoToLogin();
            }
        });
    }
}
