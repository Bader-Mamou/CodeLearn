package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import model.AppState;
import view.components.Icons;
import view.components.Theme;
import view.components.Ui;

/**
 * Self-registration screen, reserved to students. Teacher and administrator
 * accounts are always created from the administrator workspace.
 */
public class SignUpView extends StackPane {

    public interface Listener {
        void onRegister(String name, String username, String password, String confirmation);

        void onBackToLogin();
    }

    private final TextField name = new TextField();
    private final TextField username = new TextField();
    private final PasswordField password = new PasswordField();
    private final PasswordField confirmation = new PasswordField();
    private final TextField passwordVisible = new TextField();
    private final TextField confirmationVisible = new TextField();
    private final Label error = Ui.label("", "error-banner");
    private StackPane brandMark;
    private Listener listener;

    public SignUpView() {
        setAlignment(Pos.CENTER);
        getStyleClass().add("app-bg");
        getChildren().addAll(Ui.codeDecorations(), formPanel());
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void showError(String message) {
        error.setText(message);
        error.setVisible(true);
        error.setManaged(true);
    }

    private VBox infoPanel() {
        StackPane mark = new StackPane(Theme.logoOnDark(64));
        mark.getStyleClass().add("logo-mark");
        mark.setMinSize(64, 56);
        mark.setPrefSize(64, 56);
        mark.setMaxSize(64, 56);

        HBox brandRow = Ui.hbox(0, mark);
        brandRow.setAlignment(Pos.CENTER);

        Label kicker = Ui.label("INSCRIPTION ÉTUDIANT", "on-dark-eyebrow");
        Label headline = Ui.label("Votre parcours\ncommence ici.", "hero-title");
        headline.setStyle("-fx-font-size: 38px; -fx-line-spacing: 6;");
        Label sub = Ui.label("Créez votre compte, choisissez votre langage et suivez "
                + "votre progression niveau après niveau.", "auth-quote");
        sub.setWrapText(true);
        sub.setMaxWidth(420);

        VBox steps = Ui.vbox(14,
                step("1", "Créez votre compte étudiant"),
                step("2", "Choisissez la langue de l'interface"),
                step("3", "Sélectionnez votre langage de programmation"));

        Label infoText = Ui.label("Ce compte vous donnera accès aux cours, exercices, tests "
                + "et à votre progression.", "info-banner");
        infoText.setWrapText(true);
        VBox info = Ui.vbox(10, infoText);
        info.setMaxWidth(420);

        VBox intro = Ui.vbox(12, kicker, headline, sub);
        intro.setPadding(new Insets(28, 0, 24, 0));

        VBox panel = Ui.vbox(0, brandRow, intro,
                Ui.label("Comment ça marche ?", "on-dark-eyebrow"),
                steps,
                Ui.grow(),
                info);
        panel.getStyleClass().add("auth-left");
        panel.setMinWidth(440);
        panel.setPrefWidth(540);
        panel.setMaxWidth(600);
        panel.setMaxHeight(Double.MAX_VALUE);
        return panel;
    }

    private HBox step(String number, String text) {
        Label badge = Ui.label(number, "badge", "badge-wheat");
        Label label = Ui.label(text, "on-dark");
        label.setWrapText(true);
        HBox row = Ui.hbox(12, badge, label);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private VBox formPanel() {
        Label title = Ui.label("Créer un compte étudiant", "title-xl");
        title.setWrapText(true);
        Label subtitle = Ui.label("L'inscription en ligne est réservée aux étudiants. "
                + "Les comptes enseignants et administrateurs sont créés par l'administration.",
                "muted");
        subtitle.setWrapText(true);

        name.setPromptText("Ex. Amine Ben Salah");
        username.setPromptText("Ex. amine01@exemple.com");
        password.setPromptText("8 caractères minimum");
        confirmation.setPromptText("Confirmez le mot de passe");

        // Hauteur uniforme sur tous les champs (TextField et PasswordField
        // ont des hauteurs internes différentes dans JavaFX — on les fixe explicitement)
        for (javafx.scene.control.Control field :
                new javafx.scene.control.Control[]{name, username, password, confirmation,
                        passwordVisible, confirmationVisible}) {
            field.setPrefHeight(46);
            field.setMinHeight(46);
            field.setMaxHeight(46);
        }

        name.getStyleClass().add("field");
        username.getStyleClass().add("field");
        password.getStyleClass().add("field");
        confirmation.getStyleClass().add("field");
        passwordVisible.getStyleClass().add("field");
        confirmationVisible.getStyleClass().add("field");
        passwordVisible.setManaged(false);
        passwordVisible.setVisible(false);
        confirmationVisible.setManaged(false);
        confirmationVisible.setVisible(false);

        password.textProperty().addListener((obs, old, value) -> {
            if (!passwordVisible.isFocused()) passwordVisible.setText(value);
        });
        passwordVisible.textProperty().addListener((obs, old, value) -> {
            if (!password.isFocused()) password.setText(value);
        });
        confirmation.textProperty().addListener((obs, old, value) -> {
            if (!confirmationVisible.isFocused()) confirmationVisible.setText(value);
        });
        confirmationVisible.textProperty().addListener((obs, old, value) -> {
            if (!confirmation.isFocused()) confirmation.setText(value);
        });

        Button eye1 = Ui.textButton("👁", () -> {
            boolean show = !passwordVisible.isVisible();
            passwordVisible.setVisible(show);
            passwordVisible.setManaged(show);
            password.setVisible(!show);
            password.setManaged(!show);
        });
        StackPane passwordStack = new StackPane(password, passwordVisible);
        HBox.setHgrow(passwordStack, Priority.ALWAYS);
        passwordStack.setMaxWidth(Double.MAX_VALUE);
        StackPane.setAlignment(eye1, Pos.CENTER_RIGHT);
        passwordStack.getChildren().add(eye1);
        password.setStyle(password.getStyle() + "; -fx-padding: 0 34 0 12;");
        passwordVisible.setStyle(passwordVisible.getStyle() + "; -fx-padding: 0 34 0 12;");
        HBox passwordRow = Ui.hbox(0, passwordStack);
        HBox.setHgrow(passwordRow, Priority.ALWAYS);
        passwordRow.setMaxWidth(Double.MAX_VALUE);

        Button eye2 = Ui.textButton("👁", () -> {
            boolean show = !confirmationVisible.isVisible();
            confirmationVisible.setVisible(show);
            confirmationVisible.setManaged(show);
            confirmation.setVisible(!show);
            confirmation.setManaged(!show);
        });
        StackPane confirmationStack = new StackPane(confirmation, confirmationVisible);
        HBox.setHgrow(confirmationStack, Priority.ALWAYS);
        confirmationStack.setMaxWidth(Double.MAX_VALUE);
        StackPane.setAlignment(eye2, Pos.CENTER_RIGHT);
        confirmationStack.getChildren().add(eye2);
        confirmation.setStyle(confirmation.getStyle() + "; -fx-padding: 0 34 0 12;");
        confirmationVisible.setStyle(confirmationVisible.getStyle() + "; -fx-padding: 0 34 0 12;");
        HBox confirmationRow = Ui.hbox(0, confirmationStack);
        HBox.setHgrow(confirmationRow, Priority.ALWAYS);
        confirmationRow.setMaxWidth(Double.MAX_VALUE);

        error.setVisible(false);
        error.setManaged(false);
        error.setWrapText(true);

        Button create = Ui.primary("Créer mon compte", "arrow-right", this::submit);
        create.setMaxWidth(Double.MAX_VALUE);
        create.setPrefHeight(46);
        create.setTooltip(new javafx.scene.control.Tooltip("Créer votre compte étudiant"));

        Button back = Ui.textButton("← Retour à la connexion", () -> {
            if (listener != null) {
                listener.onBackToLogin();
            }
        });

        Button helpBtn = Ui.textButton("? Aide", () -> Ui.showHelp("Inscription",
                "Remplissez votre nom complet, email et mot de passe (8 caractères min.).",
                "Le bouton « Créer mon compte » s'active automatiquement quand les champs sont valides.",
                "Le champ mot de passe devient rouge si votre saisie est trop courte.",
                "L'email doit être unique (ex. amine01@exemple.com).",
                "Une fois inscrit, choisissez votre langue et votre parcours de programmation."));

        brandMark = new StackPane(Theme.logo(80).withEyeTracking());
        brandMark.getStyleClass().add("logo-mark");

        HBox logoRow = Ui.hbox(0, brandMark);
        logoRow.setAlignment(Pos.CENTER);

        HBox titleRow = Ui.hbox(10, title, Ui.grow(),
                Theme.themeToggle(this::refreshLogo));
        titleRow.setAlignment(Pos.CENTER_LEFT);

        VBox card = Ui.vbox(11,
                logoRow,
                titleRow,
                subtitle,
                Ui.formField("NOM COMPLET", name),
                Ui.formField("EMAIL", username),
                Ui.formField("MOT DE PASSE", passwordRow),
                Ui.formField("CONFIRMATION", confirmationRow),
                error,
                create,
                Ui.hbox(12, back, helpBtn));
        card.getStyleClass().add("auth-card");
        card.setStyle("-fx-padding: 26 38;");
        card.setMaxWidth(440);

        VBox wrapper = new VBox(card);
        wrapper.getStyleClass().add("auth-right");
        wrapper.setStyle("-fx-background-color: transparent; -fx-padding: 20 32;");
        wrapper.setAlignment(Pos.CENTER);
        wrapper.setMaxHeight(Double.MAX_VALUE);
        wrapper.setMaxWidth(Double.MAX_VALUE);

        // Validation en temps réel : désactiver le bouton si les champs requis sont vides
        Runnable updateState = () -> {
            boolean ok = !name.getText().trim().isEmpty()
                    && !username.getText().trim().isEmpty()
                    && password.getText().length() >= 8;
            create.setDisable(!ok);
            if (!password.getText().isEmpty() && password.getText().length() < 8) {
                password.setStyle("-fx-border-color: -danger; -fx-border-width: 1.5; -fx-border-radius: 10;");
            } else {
                password.setStyle("");
            }
        };
        create.setDisable(true);
        name.textProperty().addListener((obs, old, v) -> { hideError(); updateState.run(); });
        username.textProperty().addListener((obs, old, v) -> { hideError(); updateState.run(); });
        password.textProperty().addListener((obs, old, v) -> { hideError(); updateState.run(); });
        confirmation.textProperty().addListener((obs, old, v) -> hideError());
        confirmation.setOnAction(e -> submit());
        return wrapper;
    }

    private void refreshLogo() {
        if (brandMark != null) {
            brandMark.getChildren().setAll(Theme.logo(80).withEyeTracking());
        }
    }

    private void hideError() {
        if (error.isVisible()) {
            error.setVisible(false);
            error.setManaged(false);
        }
    }

    private void submit() {
        String fullName = name.getText() == null ? "" : name.getText().trim();
        String login = username.getText() == null ? "" : username.getText().trim();
        String pass = password.getText() == null ? "" : password.getText();
        String confirm = confirmation.getText() == null ? "" : confirmation.getText();

        if (fullName.isEmpty() || login.isEmpty() || pass.isEmpty()) {
            showError("Le nom, l'email et le mot de passe sont obligatoires.");
            return;
        }
        if (!AppState.isEmail(login)) {
            showError("Saisissez une adresse email valide.");
            return;
        }
        if (listener != null) {
            listener.onRegister(fullName, login, pass, confirm);
        }
    }
}
