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
import view.components.Icons;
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
    private final Label error = Ui.label("", "error-banner");
    private Listener listener;

    public SignUpView() {
        setAlignment(Pos.CENTER);
        getStyleClass().add("app-bg");
        HBox panels = new HBox();
        panels.setFillHeight(true);
        panels.getChildren().addAll(infoPanel(), formPanel());
        HBox.setHgrow(panels.getChildren().get(1), Priority.ALWAYS);
        getChildren().addAll(Ui.codeDecorations(), panels);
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
        StackPane mark = new StackPane(new CodiscoLogo(56));
        mark.getStyleClass().add("brand-mark");
        mark.setStyle("-fx-background-color: #EFE7D8; -fx-background-radius: 18;");
        mark.setMinSize(56, 56);
        mark.setPrefSize(56, 56);
        mark.setMaxSize(56, 56);

        Label brand = Ui.label("CODISCO", "brand-title");
        brand.setStyle("-fx-font-size: 24px;");
        HBox brandRow = Ui.hbox(12, mark, brand);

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
        username.setPromptText("Ex. amine01");
        password.setPromptText("4 caractères minimum");
        confirmation.setPromptText("Confirmez le mot de passe");
        name.getStyleClass().add("field");
        username.getStyleClass().add("field");
        password.getStyleClass().add("field");
        confirmation.getStyleClass().add("field");

        error.setVisible(false);
        error.setManaged(false);
        error.setWrapText(true);

        Button create = Ui.primary("Créer mon compte", "arrow-right", this::submit);
        create.setMaxWidth(Double.MAX_VALUE);
        create.setPrefHeight(46);

        Button back = Ui.textButton("← Retour à la connexion", () -> {
            if (listener != null) {
                listener.onBackToLogin();
            }
        });

        VBox card = Ui.vbox(14,
                title,
                subtitle,
                Ui.formField("NOM COMPLET", name),
                Ui.formField("IDENTIFIANT", username),
                Ui.formField("MOT DE PASSE", password),
                Ui.formField("CONFIRMATION", confirmation),
                error,
                create,
                back);
        card.getStyleClass().add("auth-card");
        card.setMaxWidth(440);

        VBox wrapper = new VBox(card);
        wrapper.getStyleClass().add("auth-right");
        wrapper.setStyle("-fx-background-color: transparent;");
        wrapper.setAlignment(Pos.CENTER);
        wrapper.setMaxHeight(Double.MAX_VALUE);
        wrapper.setMaxWidth(Double.MAX_VALUE);

        name.textProperty().addListener((obs, old, value) -> hideError());
        username.textProperty().addListener((obs, old, value) -> hideError());
        password.textProperty().addListener((obs, old, value) -> hideError());
        confirmation.textProperty().addListener((obs, old, value) -> hideError());
        confirmation.setOnAction(e -> submit());
        return wrapper;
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
            showError("Le nom, l'identifiant et le mot de passe sont obligatoires.");
            return;
        }
        if (listener != null) {
            listener.onRegister(fullName, login, pass, confirm);
        }
    }
}
