package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import view.components.Ui;

/**
 * Login screen. The role is inferred from the account: the user only enters an
 * identifier and a password. Self-registration is offered for students only.
 * The form is centered on the page, with a back button at the top left.
 */
public class LoginView extends BorderPane {

    public interface Listener {
        void onLogin(String username, String password);

        void onOpenSignUp();

        void onBack();
    }

    private final TextField username = new TextField();
    private final PasswordField password = new PasswordField();
    private final Label error = Ui.label("", "error-banner");
    private Listener listener;

    public LoginView() {
        getStyleClass().add("app-bg");
        HBox topBar = new HBox(10);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(20, 32, 0, 32));
        topBar.getChildren().add(backButton());
        setTop(topBar);
        setCenter(formPanel());
        getChildren().add(0, Ui.codeDecorations());
    }

    private Button backButton() {
        return Ui.secondary("Retour", "arrow-left", () -> {
            if (listener != null) {
                listener.onBack();
            }
        });
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void showError(String message) {
        error.setText(message);
        error.setVisible(true);
        error.setManaged(true);
    }

    private VBox formPanel() {
        Label title = Ui.label("Bon retour !", "title-xl");
        title.setStyle("-fx-font-size: 34px;");
        Label subtitle = Ui.label("Connectez-vous pour reprendre votre parcours. "
                + "Votre rôle est reconnu automatiquement.", "muted");
        subtitle.setWrapText(true);
        subtitle.setStyle("-fx-font-size: 14px; -fx-line-spacing: 3;");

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
        hint.setStyle("-fx-font-size: 10px; -fx-padding: 8 0 0 0;");

        StackPane mark = new StackPane(new CodiscoLogo(64));
        mark.getStyleClass().add("logo-mark");
        mark.setMinSize(64, 56);
        mark.setPrefSize(64, 56);
        mark.setMaxSize(64, 56);

        HBox logoRow = Ui.hbox(0, mark);
        logoRow.setAlignment(Pos.CENTER);

        VBox card = Ui.vbox(16,
                logoRow,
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
        wrapper.setStyle("-fx-background-color: transparent;");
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
