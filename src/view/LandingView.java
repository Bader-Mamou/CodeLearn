package view;

import javafx.animation.Interpolator;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.util.Duration;
import view.components.Icons;
import view.components.Theme;
import view.components.Ui;

import java.util.ArrayList;
import java.util.List;

/**
 * Landing page of the platform: welcome header, hero banner with interactive
 * code preview, features, 3-step guide, roles overview and CTA footer.
 */
public class LandingView extends StackPane {

    public interface Listener {
        void onGoToLogin();
    }

    private final Listener listener;
    private final ScrollPane scrollPane;
    private StackPane brandMark;

    public LandingView(Listener listener) {
        this.listener = listener;
        getStyleClass().add("app-bg");
        setAlignment(Pos.TOP_CENTER);

        Pane decorations = new Pane();
        decorations.setPickOnBounds(false);
        decorations.setMouseTransparent(true);
        Text d1 = decorTextDark("{ }", 0.07);
        d1.setLayoutX(40); d1.setLayoutY(120);
        d1.setRotate(-5);
        Text d2 = decorTextDark("</>", 0.06);
        d2.setLayoutX(900); d2.setLayoutY(80);
        d2.setRotate(8);
        Text d3 = decorTextDark(";", 0.08);
        d3.setLayoutX(950); d3.setLayoutY(400);
        d3.setRotate(15);
        Text d4 = decorTextDark("{", 0.06);
        d4.setLayoutX(60); d4.setLayoutY(600);
        d4.setRotate(-8);
        Text d5 = decorTextDark("}", 0.06);
        d5.setLayoutX(900); d5.setLayoutY(580);
        d5.setRotate(10);
        Text d6 = decorTextDark("</>", 0.05);
        d6.setLayoutX(480); d6.setLayoutY(650);
        d6.setRotate(5);
        Text d7 = decorTextDark("{ }", 0.05);
        d7.setLayoutX(200); d7.setLayoutY(300);
        d7.setRotate(-3);
        Text d8 = decorTextDark("</>", 0.05);
        d8.setLayoutX(700); d8.setLayoutY(500);
        d8.setRotate(6);
        Text d9 = decorTextDark(";", 0.05);
        d9.setLayoutX(300); d9.setLayoutY(500);
        d9.setRotate(9);
        decorations.getChildren().addAll(d1, d2, d3, d4, d5, d6, d7, d8, d9);

        VBox body = new VBox(22,
                welcomeHeader(),
                heroSection(),
                featuresSection(),
                howItWorksSection(),
                rolesSection(),
                ctaSection());
        body.setFillWidth(true);
        scrollPane = Ui.scroll(body);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        VBox column = new VBox(0, topBar(), scrollPane);
        column.setAlignment(Pos.TOP_CENTER);
        column.setFillWidth(true);
        VBox.setVgrow(scrollPane, Priority.ALWAYS);

        getChildren().addAll(decorations, column);
    }

    /* ---------------------------------------------------------------- top bar */
    private HBox topBar() {
        brandMark = new StackPane(Theme.logo(72));
        brandMark.getStyleClass().add("logo-mark");
        brandMark.setMinSize(72, 56);
        brandMark.setPrefSize(72, 56);
        brandMark.setMaxSize(72, 56);

        HBox topBar = new HBox(14);
        topBar.getStyleClass().add("landing-topbar");
        topBar.setAlignment(Pos.CENTER_LEFT);
        // Same 34px left inset as the welcome header below, so the logo aligns
        // with the “Bienvenue sur CODISCO !” heading.
        topBar.setStyle("-fx-padding: 12 24 12 34;");
        topBar.getChildren().addAll(brandMark, Ui.grow(),
                Theme.themeToggle(this::refreshLogo), connect());
        return topBar;
    }

    private void refreshLogo() {
        if (brandMark != null) {
            brandMark.getChildren().setAll(Theme.logo(72));
        }
    }

    /* ---------------------------------------------------------- welcome header */
    private VBox welcomeHeader() {
        Label greeting = Ui.label("Bienvenue sur CODISCO !", "title-xl");
        greeting.setWrapText(true);
        Label subtitle = Ui.label("La plateforme interactive conçue pour apprendre la programmation "
                + "étape par étape, à votre rythme. Suivez des cours structurés, entraînez-vous "
                + "avec des exercices pratiques et validez chaque palier grâce aux tests de niveau.",
                "muted");
        subtitle.setWrapText(true);
        subtitle.setMaxWidth(760);
        subtitle.setStyle("-fx-font-size: 16px; -fx-line-spacing: 4;");

        VBox header = Ui.vbox(8, greeting, subtitle);
        header.setPadding(new Insets(32, 34, 14, 34));
        return header;
    }

    /* ------------------------------------------------------------ hero section */
    private VBox heroSection() {
        Label kicker = Ui.label("APPRENDRE · PRATIQUER · PROGRESSER", "on-dark-eyebrow");

        Label headline = Ui.label("Apprenez à coder,\nun niveau à la fois.", "hero-title");
        headline.setWrapText(true);

        Label sub = Ui.label("Des cours structurés, des exercices pratiques et des tests "
                + "pour progresser pas à pas, avec un suivi clair de votre parcours.", "hero-sub");
        sub.setWrapText(true);
        sub.setMaxWidth(480);

        Button cta = new Button("Commencer maintenant");
        cta.getStyleClass().addAll("button", "wheat-button");
        cta.setGraphic(Icons.icon("arrow-right", 15, "#1A1210"));
        cta.setGraphicTextGap(8);
        cta.setOnAction(e -> goToLogin());

        Button secondary = Ui.secondary("En savoir plus", null, () -> smoothScrollTo(0.45));
        secondary.setStyle("-fx-border-color: rgba(255,255,255,0.3); -fx-text-fill: rgba(255,255,255,0.85);");

        HBox buttons = Ui.hbox(12, cta, secondary);

        VBox left = Ui.vbox(12, kicker, headline, sub, buttons);
        left.setMaxWidth(560);

        VBox code = codeWindow();
        code.setMinWidth(320);
        code.setPrefWidth(350);
        code.setMaxHeight(Region.USE_PREF_SIZE);

        HBox content = Ui.hbox(26, left, Ui.grow(), code);
        content.setAlignment(Pos.CENTER_LEFT);

        // Faint code-themed decoration in the background (low opacity texture).
        Pane decorations = new Pane();
        decorations.setPickOnBounds(false);
        decorations.setMouseTransparent(true);
        Text d1 = decorText("{ }", 0.07);
        d1.setLayoutX(30); d1.setLayoutY(60);
        d1.setRotate(-8);
        Text d2 = decorText("</>", 0.06);
        d2.setLayoutX(700); d2.setLayoutY(40);
        d2.setRotate(6);
        Text d3 = decorText(";", 0.08);
        d3.setLayoutX(760); d3.setLayoutY(180);
        d3.setRotate(12);
        decorations.getChildren().addAll(d1, d2, d3);

        StackPane hero = new StackPane(decorations, content);
        hero.getStyleClass().add("hero");
        hero.setAlignment(Pos.CENTER_LEFT);

        VBox wrapper = new VBox(hero);
        wrapper.setPadding(new Insets(0, 34, 0, 34));
        return wrapper;
    }

    private Text decorText(String symbol, double opacity) {
        Text t = new Text(symbol);
        t.setFill(Color.rgb(255, 255, 255, opacity));
        t.setFont(Font.font("Consolas", FontWeight.BOLD, 96));
        return t;
    }

    private void smoothScrollTo(double targetVvalue) {
        if (scrollPane == null) {
            return;
        }
        Timeline timeline = new Timeline(
                new KeyFrame(Duration.millis(420),
                        new KeyValue(scrollPane.vvalueProperty(), targetVvalue, Interpolator.EASE_BOTH))
        );
        timeline.play();
    }

    private VBox codeWindow() {
        HBox dots = Ui.hbox(7, dot("#E5A93C"), dot("#7CB66A"), dot("#E2D9CC"));
        Label file = Ui.label("parcours.java", "code-line");
        file.setStyle("-fx-text-fill: rgba(255,255,255,0.45); -fx-font-family: 'Cascadia Code', 'Consolas', monospace; -fx-font-size: 11px;");

        VBox linesBox = Ui.vbox(5);
        HBox tabs = Ui.hbox(6);
        List<Button> tabButtons = new ArrayList<>();

        String[][] samples = {
                {"Java", "parcours.java",
                        "public class Etudiant {",
                        "    String langage = \"Java\";",
                        "    int niveau = 1;",
                        "    // progresser chaque jour",
                        "    void apprendre() {",
                        "        niveau++;",
                        "    }",
                        "}"},
                {"Python", "parcours.py",
                        "class Etudiant:",
                        "    langage = \"Python\"",
                        "    niveau = 1",
                        "    # progresser chaque jour",
                        "    def apprendre(self):",
                        "        self.niveau += 1",
                        "",
                        ""},
                {"JS", "parcours.js",
                        "const etudiant = {",
                        "  langage: \"JavaScript\",",
                        "  niveau: 1,",
                        "  // progresser chaque jour",
                        "  apprendre() {",
                        "    this.niveau++;",
                        "  }",
                        "};"},
                {"C++", "parcours.cpp",
                        "struct Etudiant {",
                        "    string langage = \"C++\";",
                        "    int niveau = 1;",
                        "    // progresser chaque jour",
                        "    void apprendre() {",
                        "        niveau++;",
                        "    }",
                        "};"}
        };

        Runnable[] showSample = new Runnable[samples.length];
        for (int i = 0; i < samples.length; i++) {
            final int idx = i;
            String[] sample = samples[i];
            Button tab = new Button(sample[0]);
            tab.setStyle(tabStyle(i == 0));
            tabButtons.add(tab);

            showSample[i] = () -> {
                file.setText(sample[1]);
                linesBox.getChildren().clear();
                for (int l = 2; l < sample.length; l++) {
                    String text = sample[l];
                    if (text.isEmpty()) {
                        continue;
                    }
                    String cls = l == 3 ? "code-accent" : (l == 7 ? "code-warm" : "code-line");
                    linesBox.getChildren().add(Ui.label(text, cls));
                }
                for (int b = 0; b < tabButtons.size(); b++) {
                    tabButtons.get(b).setStyle(tabStyle(b == idx));
                }
            };

            tab.setOnAction(e -> showSample[idx].run());
            tabs.getChildren().add(tab);
        }

        showSample[0].run();

        HBox top = Ui.hbox(10, dots, Ui.grow(), file);
        VBox code = Ui.vbox(8, top, tabs, linesBox);
        code.getStyleClass().add("code-window");
        return code;
    }

    private String tabStyle(boolean active) {
        return active
                ? "-fx-background-color: rgba(124,182,106,0.22); -fx-text-fill: #7CB66A; "
                + "-fx-background-radius: 8; -fx-padding: 3 9; -fx-font-size: 10px; -fx-font-weight: bold;"
                : "-fx-background-color: rgba(255,255,255,0.06); -fx-text-fill: rgba(255,255,255,0.55); "
                + "-fx-background-radius: 8; -fx-padding: 3 9; -fx-font-size: 10px; -fx-font-weight: normal;";
    }

    /* -------------------------------------------------------- features section */
    private HBox featuresSection() {
        HBox features = Ui.hbox(18,
                featureCard("book", "Cours structurés",
                        "Un parcours progressif du débutant à l'avancé, organisé par niveaux et par langage."),
                featureCard("code", "Exercices pratiques",
                        "Mettez la théorie en pratique avec des exercices corrigés et un retour instantané."),
                featureCard("check", "Tests de niveau",
                        "Validez vos acquis avec des QCM et débloquez le niveau suivant à chaque réussite."),
                featureCard("chart", "Suivi détaillé",
                        "Visualisez votre progression globale, votre série de jours et votre parcours complet."));
        features.setPadding(new Insets(6, 34, 6, 34));
        features.setAlignment(Pos.CENTER);
        return features;
    }

    private VBox featureCard(String icon, String title, String desc) {
        StackPane iconBox = new StackPane(Icons.icon(icon, 22, "#4A7C59"));
        iconBox.getStyleClass().add("landing-feature-icon");

        Label titleLabel = Ui.label(title, "title-sm");
        titleLabel.setStyle("-fx-font-size: 15px;");
        Label descLabel = Ui.label(desc, "muted");
        descLabel.setWrapText(true);
        descLabel.setStyle("-fx-font-size: 13px; -fx-line-spacing: 3;");

        VBox card = Ui.vbox(12, iconBox, titleLabel, descLabel);
        card.getStyleClass().add("landing-feature-card");
        card.setAlignment(Pos.TOP_LEFT);
        card.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    /* ---------------------------------------------------- how it works section */
    private VBox howItWorksSection() {
        Label eyebrow = Ui.label("COMMENT ÇA MARCHE ?", "eyebrow");
        Label title = Ui.label("Trois étapes simples pour progresser", "title-lg");

        HBox steps = Ui.hbox(18,
                stepCard("01", "Choisissez votre parcours",
                        "Sélectionnez votre langage (Java, Python, JS ou C++). Chaque langage est encadré par un enseignant dédié."),
                stepCard("02", "Apprenez et pratiquez",
                        "Suivez les cours du niveau et résolvez les exercices pratiques à votre rythme."),
                stepCard("03", "Validez votre niveau",
                        "Réussissez le QCM de fin de niveau pour débloquer l'étape suivante."));

        VBox section = Ui.vbox(12, Ui.vbox(4, eyebrow, title), steps);
        section.setPadding(new Insets(8, 34, 6, 34));
        return section;
    }

    private VBox stepCard(String number, String title, String desc) {
        Label numBadge = Ui.badge(number, "badge-wheat");
        Label titleLabel = Ui.label(title, "title-sm");
        Label descLabel = Ui.label(desc, "muted");
        descLabel.setWrapText(true);
        descLabel.setStyle("-fx-font-size: 13px; -fx-line-spacing: 3;");

        VBox card = Ui.vbox(10, numBadge, titleLabel, descLabel);
        card.getStyleClass().add("card-flat");
        card.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    /* ----------------------------------------------------------- roles section */
    private VBox rolesSection() {
        Label eyebrow = Ui.label("POUR TOUTE L'ÉQUIPE PÉDAGOGIQUE", "eyebrow");
        Label title = Ui.label("Une plateforme adaptée à chaque rôle", "title-lg");

        HBox roles = Ui.hbox(18,
                roleCard("graduation", "Étudiants", "badge-moss",
                        "Parcours guidé par niveaux, système de cœurs, séries quotidiennes et suivi de progression."),
                roleCard("book", "Enseignants", "badge-prairie",
                        "Création de cours, exercices et QCM, configuration des niveaux et suivi des apprenants."),
                roleCard("shield", "Administrateurs", "badge-wheat",
                        "Gestion centralisée des utilisateurs, attribution des langages et supervision de la plateforme."));

        VBox section = Ui.vbox(12, Ui.vbox(4, eyebrow, title), roles);
        section.setPadding(new Insets(6, 34, 10, 34));
        return section;
    }

    private VBox roleCard(String icon, String role, String badgeClass, String desc) {
        HBox header = Ui.hbox(10,
                Icons.icon(icon, 18, "#4A7C59"),
                Ui.label(role, "title-sm"),
                Ui.grow(),
                Ui.badge("Espace dédié", badgeClass));
        Label descLabel = Ui.label(desc, "muted");
        descLabel.setWrapText(true);
        descLabel.setStyle("-fx-font-size: 13px; -fx-line-spacing: 3;");

        VBox card = Ui.vbox(10, header, Ui.divider(), descLabel);
        card.getStyleClass().add("card-sand");
        card.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(card, Priority.ALWAYS);
        return card;
    }

    /* ------------------------------------------------------------- CTA footer */
    private VBox ctaSection() {
        Label headline = Ui.label("Prêt à progresser ?", "title-xl");
        headline.setStyle("-fx-font-size: 28px;");
        Label sub = Ui.label("Rejoignez CODISCO et commencez votre parcours d'apprentissage dès aujourd'hui.",
                "muted");
        sub.setWrapText(true);
        sub.setMaxWidth(500);
        sub.setStyle("-fx-text-alignment: center;");

        Button cta = Ui.primary("Se connecter", "arrow-right", this::goToLogin);
        cta.setPrefHeight(48);
        cta.setStyle("-fx-font-size: 14px; -fx-padding: 14 36;");

        Label footerNote = Ui.label("CODISCO · Plateforme d'apprentissage par niveau", "muted-soft");
        footerNote.setStyle("-fx-font-size: 11px; -fx-padding: 14 0 0 0;");

        VBox section = Ui.vbox(14, headline, sub, cta, footerNote);
        section.setAlignment(Pos.CENTER);
        section.setPadding(new Insets(34, 48, 44, 48));
        section.setStyle("-fx-background-color: -sand-soft;");
        return section;
    }

    /* ---------------------------------------------------------------- helpers */
    private Circle dot(String color) {
        return new Circle(5, Color.web(color));
    }

    private Button connect() {
        Button btn = new Button("Se connecter");
        btn.getStyleClass().addAll("button", "primary-button");
        btn.setGraphic(Icons.icon("arrow-right", 14, "#FFFFFF"));
        btn.setGraphicTextGap(8);
        btn.setStyle("-fx-padding: 10 22; -fx-font-size: 12px;");
        btn.setOnAction(e -> goToLogin());
        return btn;
    }

    private Text decorTextDark(String symbol, double opacity) {
        Text t = new Text(symbol);
        t.getStyleClass().add("code-decoration");
        t.setOpacity(opacity);
        t.setFont(Font.font("Consolas", FontWeight.BOLD, 96));
        return t;
    }

    private void goToLogin() {
        if (listener != null) {
            listener.onGoToLogin();
        }
    }
}
