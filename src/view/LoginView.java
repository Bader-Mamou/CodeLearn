package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Circle;
import view.components.Icons;
import view.components.Theme;
import view.components.Ui;

/**
 * Login screen. The role is inferred from the account: the user only enters an
 * identifier and a password. Self-registration is offered for students only.
 */
public class LoginView extends HBox {

    public interface Listener {
        void onLogin(String username, String password);

        void onOpenSignUp();
    }

    private final TextField username = new TextField();
    private final PasswordField password = new PasswordField();
    private final Label error = Ui.label("", "error-banner");
    private Listener listener;

    public LoginView() {
        setFillHeight(true);
        setAlignment(Pos.CENTER_LEFT);
        getStyleClass().add("app-bg");

        getChildren().addAll(brandPanel(), formPanel());
        HBox.setHgrow(getChildren().get(1), Priority.ALWAYS);
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void showError(String message) {
        error.setText(message);
        error.setVisible(true);
        error.setManaged(true);
    }

    private VBox brandPanel() {
        StackPane mark = new StackPane(Icons.icon("code", 22, "#FCFAF5"));
        mark.getStyleClass().add("brand-mark");
        mark.setMinSize(42, 42);
        mark.setPrefSize(42, 42);
        mark.setMaxSize(42, 42);

        Label brand = Ui.label("CodeLearn", "brand-title");
        brand.setStyle("-fx-font-size: 24px;");
        HBox brandRow = Ui.hbox(12, mark, brand);

        Label kicker = Ui.label("APPRENDRE · PRATIQUER · PROGRESSER", "on-dark-eyebrow");
        Label headline = Ui.label("Apprenez à coder,\nun niveau à la fois.", "hero-title");
        headline.setStyle("-fx-font-size: 36px; -fx-line-spacing: 4;");
        headline.setWrapText(true);
        Label sub = Ui.label("Des cours, des exercices et des tests pour progresser "
                + "pas à pas, avec un suivi clair de votre parcours.", "auth-quote");
        sub.setWrapText(true);
        sub.setMaxWidth(430);

        VBox intro = Ui.vbox(14, kicker, headline, sub);
        intro.setPadding(new Insets(28, 0, 24, 0));

        VBox code = codeWindow();

        HBox stats = Ui.hbox(36,
                stat("3", "rôles"),
                stat("4", "langages"),
                stat("100%", "en mémoire"));

        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);

        VBox panel = Ui.vbox(0, brandRow, intro, code, spacer, stats);
        panel.getStyleClass().add("auth-left");
        panel.setMinWidth(440);
        panel.setPrefWidth(540);
        panel.setMaxWidth(600);
        panel.setMaxHeight(Double.MAX_VALUE);
        return panel;
    }

    private VBox codeWindow() {
        HBox dots = Ui.hbox(6,
                dot(Theme.WHEAT), dot(Theme.PRAIRIE), dot(Theme.SAND_DEEP));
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

    private VBox stat(String value, String caption) {
        return Ui.vbox(1, Ui.label(value, "auth-stat"), Ui.label(caption, "auth-stat-label"));
    }

    private Circle dot(javafx.scene.paint.Color color) {
        return new Circle(4, color);
    }

    private VBox formPanel() {
        Label title = Ui.label("Bon retour !", "title-xl");
        Label subtitle = Ui.label("Connectez-vous pour reprendre votre parcours. "
                + "Votre rôle est reconnu automatiquement.", "muted");
        subtitle.setWrapText(true);

        username.setPromptText("Votre identifiant");
        username.getStyleClass().add("field");
        password.setPromptText("Votre mot de passe");
        password.getStyleClass().add("field");

        error.setVisible(false);
        error.setManaged(false);
        error.setWrapText(true);

        Button connect = Ui.primary("Se connecter", "arrow-right", this::submit);
        connect.setMaxWidth(Double.MAX_VALUE);
        connect.setPrefHeight(46);

        VBox signup = Ui.vbox(2,
                Ui.label("Pas encore de compte ?", "muted"),
                Ui.textButton("Créer un compte étudiant", () -> {
                    if (listener != null) {
                        listener.onOpenSignUp();
                    }
                }));

        Label hint = Ui.label("Démo : etudiant / 1234  ·  sara02 / 1234  ·  admin / 1234",
                "muted-soft");
        hint.setStyle("-fx-font-size: 10px;");

        VBox card = Ui.vbox(16,
                title,
                subtitle,
                Ui.formField("IDENTIFIANT", username),
                Ui.formField("MOT DE PASSE", password),
                error,
                connect,
                signup,
                hint);
        card.getStyleClass().add("auth-card");
        card.setMaxWidth(440);

        VBox wrapper = new VBox(card);
        wrapper.getStyleClass().add("auth-right");
        wrapper.setAlignment(Pos.CENTER);
        wrapper.setMaxHeight(Double.MAX_VALUE);
        wrapper.setMaxWidth(Double.MAX_VALUE);

        password.setOnAction(e -> submit());
        username.textProperty().addListener((obs, old, value) -> hideError());
        password.textProperty().addListener((obs, old, value) -> hideError());
        return wrapper;
    }

    private void hideError() {
        if (error.isVisible()) {
            error.setVisible(false);
            error.setManaged(false);
        }
    }

    private void submit() {
        String user = username.getText() == null ? "" : username.getText().trim();
        String pass = password.getText() == null ? "" : password.getText();
        if (user.isEmpty() || pass.isEmpty()) {
            showError("Saisissez votre identifiant et votre mot de passe.");
            return;
        }
        if (listener != null) {
            listener.onLogin(user, pass);
        }
    }
}
