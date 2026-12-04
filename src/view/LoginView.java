package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import view.components.Theme;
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
    private final TextField passwordVisible = new TextField();
    private final Label error = Ui.label("", "error-banner");
    private StackPane brandMark;
    private Listener listener;

    public LoginView() {
        getStyleClass().add("app-bg");
        HBox topBar = new HBox(10);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.setPadding(new Insets(20, 32, 0, 32));
        topBar.getChildren().addAll(backButton(), Ui.grow(),
                Theme.themeToggle(this::refreshLogo));
        setTop(topBar);
        setCenter(formPanel());
        getChildren().add(0, Ui.codeDecorations());
    }

    private Button backButton() {
        Button btn = Ui.secondary("Retour", "arrow-left", () -> {
            if (listener != null) {
                listener.onBack();
            }
        });
        btn.setTooltip(new javafx.scene.control.Tooltip("Retour à la page précédente (Alt+←)"));
        return btn;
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

        username.setPromptText("Votre identifiant ou email");
        username.getStyleClass().add("field");
        username.setPrefHeight(46);
        username.setMinHeight(46);
        username.setMaxHeight(46);

        password.setPromptText("Votre mot de passe");
        password.getStyleClass().add("field");
        password.setPrefHeight(46);
        password.setMinHeight(46);
        password.setMaxHeight(46);

        passwordVisible.setPromptText("Votre mot de passe");
        passwordVisible.getStyleClass().add("field");
        passwordVisible.setPrefHeight(46);
        passwordVisible.setMinHeight(46);
        passwordVisible.setMaxHeight(46);
        passwordVisible.setManaged(false);
        passwordVisible.setVisible(false);
        password.textProperty().addListener((obs, old, value) -> {
            if (!passwordVisible.isFocused()) {
                passwordVisible.setText(value);
            }
        });
        passwordVisible.textProperty().addListener((obs, old, value) -> {
            if (!password.isFocused()) {
                password.setText(value);
            }
        });

        Button eye = Ui.textButton("👁", () -> {
            boolean show = !passwordVisible.isVisible();
            passwordVisible.setVisible(show);
            passwordVisible.setManaged(show);
            password.setVisible(!show);
            password.setManaged(!show);
        });
        StackPane passwordStack = new StackPane(password, passwordVisible);
        HBox.setHgrow(passwordStack, Priority.ALWAYS);
        passwordStack.setMaxWidth(Double.MAX_VALUE);
        StackPane.setAlignment(eye, Pos.CENTER_RIGHT);
        passwordStack.getChildren().add(eye);
        password.setStyle(password.getStyle() + "; -fx-padding: 0 34 0 12;");
        passwordVisible.setStyle(passwordVisible.getStyle() + "; -fx-padding: 0 34 0 12;");
        HBox passwordRow = Ui.hbox(0, passwordStack);
        HBox.setHgrow(passwordRow, Priority.ALWAYS);
        passwordRow.setMaxWidth(Double.MAX_VALUE);

        error.setVisible(false);
        error.setManaged(false);
        error.setWrapText(true);

        Button connect = Ui.primary("Se connecter", "arrow-right", this::submit);
        connect.setMaxWidth(Double.MAX_VALUE);
        connect.setPrefHeight(46);
        connect.setTooltip(new javafx.scene.control.Tooltip("Se connecter (Entrée)"));

        // Validation en temps réel : désactiver le bouton si les champs sont vides
        Runnable updateState = () -> {
            boolean ok = !username.getText().trim().isEmpty()
                    && !password.getText().isEmpty();
            connect.setDisable(!ok);
        };
        connect.setDisable(true); // désactivé au départ
        username.textProperty().addListener((obs, old, v) -> { hideError(); updateState.run(); });
        password.textProperty().addListener((obs, old, v) -> { hideError(); updateState.run(); });

        VBox signup = Ui.vbox(2,
                Ui.label("Pas encore de compte ?", "muted"),
                Ui.textButton("Créer un compte étudiant", () -> {
                    if (listener != null) {
                        listener.onOpenSignUp();
                    }
                }));

        Button helpBtn = Ui.textButton("? Aide", () -> Ui.showHelp("Connexion",
                "Saisissez votre identifiant et mot de passe.",
                "Le bouton « Se connecter » s'active dès que les deux champs sont remplis.",
                "Appuyez sur Entrée depuis le champ mot de passe pour valider.",
                "Pas encore de compte ? Cliquez sur « Créer un compte étudiant ».",
                "Votre rôle (étudiant, enseignant, admin) est reconnu automatiquement."));

        HBox accountRow = Ui.hbox(12, signup, helpBtn);
        accountRow.setAlignment(Pos.BOTTOM_LEFT);

        brandMark = new StackPane(Theme.logo(88).withEyeTracking());
        brandMark.getStyleClass().add("logo-mark");

        HBox logoRow = Ui.hbox(0, brandMark);
        logoRow.setAlignment(Pos.CENTER);

        VBox card = Ui.vbox(16,
                logoRow,
                title,
                subtitle,
                Ui.formField("IDENTIFIANT", username),
                Ui.formField("MOT DE PASSE", passwordRow),
                error,
                connect,
                accountRow);
        card.getStyleClass().add("auth-card");
        card.setMaxWidth(440);

        VBox wrapper = new VBox(card);
        wrapper.getStyleClass().add("auth-right");
        wrapper.setStyle("-fx-background-color: transparent;");
        wrapper.setAlignment(Pos.CENTER);
        wrapper.setMaxHeight(Double.MAX_VALUE);
        wrapper.setMaxWidth(Double.MAX_VALUE);

        password.setOnAction(e -> submit());
        return wrapper;
    }

    private void refreshLogo() {
        if (brandMark != null) {
            brandMark.getChildren().setAll(Theme.logo(88).withEyeTracking());
        }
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
