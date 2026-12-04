package view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import model.LanguageInfo;
import view.components.Icons;
import view.components.Theme;
import view.components.Ui;

import java.util.List;

/**
 * Choice screen used during onboarding for the interface language and the
 * programming language the student wants to learn.
 */
public class LanguageView extends StackPane {

    public interface Listener {
        void onLanguageChosen(String language);
    }

    private final List<LanguageInfo> languages;
    private final ToggleGroup group = new ToggleGroup();
    private final Button continueButton;
    private final String continueLabel;
    private StackPane brandMark;
    private String selected;
    private Listener listener;

    public LanguageView(List<LanguageInfo> languages) {
        this(languages, "Choisissez votre langue",
                "Cette langue sera utilisée dans votre tableau de bord.", null);
    }

    public LanguageView(List<LanguageInfo> languages, String titleText,
                        String subtitleText, String continueLabel) {
        this.languages = List.copyOf(languages);
        this.continueLabel = continueLabel;

        setAlignment(Pos.CENTER);
        setPadding(new javafx.geometry.Insets(40));
        getStyleClass().add("app-bg");

        brandMark = new StackPane(Theme.logo(64));
        brandMark.getStyleClass().add("logo-mark");
        brandMark.setMinSize(64, 56);
        brandMark.setPrefSize(64, 56);
        brandMark.setMaxSize(64, 56);
        Label title = Ui.label(titleText, "title-xl");
        title.setWrapText(true);
        Label subtitle = Ui.label(subtitleText, "muted");
        subtitle.setWrapText(true);

        VBox options = Ui.vbox(9);
        for (LanguageInfo language : languages) {
            ToggleButton option = new ToggleButton(language.label(),
                    Icons.icon("book", 17, "#52683F"));
            option.getStyleClass().add("option-toggle");
            option.setToggleGroup(group);
            option.setMaxWidth(Double.MAX_VALUE);
            option.setUserData(language.code());
            option.setOnAction(e -> {
                option.setSelected(true);
                selected = language.code();
                updateContinueLabel();
            });
            options.getChildren().add(option);
        }

        continueButton = Ui.primary("Continuer", "arrow-right", this::submit);
        continueButton.setMaxWidth(Double.MAX_VALUE);
        continueButton.setPrefHeight(46);

        Label note = Ui.label("Vous pourrez modifier ce choix plus tard depuis votre profil.",
                "muted-soft");
        note.setWrapText(true);

        HBox logoRow = Ui.hbox(0, brandMark);
        logoRow.setAlignment(Pos.CENTER);

        VBox card = Ui.vbox(16,
                logoRow,
                title,
                subtitle,
                options,
                continueButton,
                note);
        card.getStyleClass().add("auth-card");
        card.setMaxWidth(520);
        card.setMaxHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        card.setPadding(new javafx.geometry.Insets(34, 38, 32, 38));

        Button themeToggle = Theme.themeToggle(this::refreshLogo);
        StackPane.setAlignment(themeToggle, Pos.TOP_RIGHT);
        StackPane.setMargin(themeToggle, new Insets(18));

        getChildren().add(Ui.codeDecorations());
        getChildren().add(card);
        getChildren().add(themeToggle);
        pick(0);
    }

    private void refreshLogo() {
        if (brandMark != null) {
            brandMark.getChildren().setAll(Theme.logo(64));
        }
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    /** Preselects an option by its code, keeping the first option as fallback. */
    public void selectLanguage(String code) {
        for (int i = 0; i < languages.size(); i++) {
            if (languages.get(i).code().equals(code)) {
                pick(i);
                return;
            }
        }
        pick(0);
    }

    private void pick(int index) {
        if (index < 0 || index >= languages.size()) {
            return;
        }
        selected = languages.get(index).code();
        group.getToggles().forEach(toggle -> {
            if (languages.get(index).code().equals(toggle.getUserData())) {
                toggle.setSelected(true);
            }
        });
        updateContinueLabel();
    }

    private void updateContinueLabel() {
        if (continueLabel != null) {
            continueButton.setText(continueLabel);
        } else {
            continueButton.setText("en".equals(selected) ? "Continue" : "Continuer");
        }
    }

    private void submit() {
        if (listener != null && selected != null) {
            listener.onLanguageChosen(selected);
        }
    }
}
