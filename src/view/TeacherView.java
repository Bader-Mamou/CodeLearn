package view;

import javafx.beans.property.ReadOnlyDoubleWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.util.StringConverter;
import model.ActivityInfo;
import model.CourseItem;
import model.ExerciseItem;
import model.LanguageInfo;
import model.LevelInfo;
import model.ProgrammingLanguages;
import model.StudentOverview;
import model.TeacherProfileInfo;
import model.TeacherLevelInfo;
import model.TeacherQuestion;
import model.TeacherSummary;
import model.TestQuestion;
import model.Tone;
import view.components.Alerts;
import view.components.Icons;
import view.components.TopBar;
import view.components.Ui;

import java.util.ArrayList;
import java.util.List;

/** Teacher workspace: dashboard, courses, exercises, levels, tests and follow-up. */
public class TeacherView extends BorderPane {

    public interface Listener {
        void onNavigate(String page);

        void onLogout();

        void onSaveCourse(String id, String track, int level, String title, String description, String content);

        void onDeleteCourse(String id);

        void onSaveQuestion(String track, int questionIndex, int level, String prompt,
                            String hint, List<String> options, int correctIndex);

        void onDeleteQuestion(String track, int questionIndex);

        void onSaveExercise(String id, String track, int level, String title,
                             String description, String difficulty, String expectedKeyword);

        void onDeleteExercise(String id);

        void onSaveSubscriptionOffer(boolean free, String price);

        void onSaveLevelSettings(String track, int level, String description, int passThreshold);
        void onRemoveStudent(String username);
    }

    private final TopBar topBar;
    private Listener listener;

    public TeacherView() {
        getStyleClass().add("app-bg");
        topBar = new TopBar("Enseignant",
                new String[]{"Tableau de bord", "Gestion des cours", "Niveaux", "Exercices",
                        "Tests", "Suivi des apprenants", "Mon profil"},
                new String[]{"Accueil", "Cours", "Niveaux", "Exercices", "Tests", "Suivi",
                        "Profil"},
                new String[]{"home", "book", "layers", "code", "clipboard", "users", "user"},
                "Apprendre. Pratiquer. Progresser.", this::requestNavigate, this::requestLogout);
        // Loi de Hick : grouper les onglets en 3 groupes visuels via des séparateurs
        // Groupe 1 : Accueil | Groupe 2 : Cours, Niveaux, Exercices, Tests | Groupe 3 : Suivi, Profil
        topBar.addNavSeparator(0);  // après "Accueil"
        topBar.addNavSeparator(5);  // après "Tests" (index 5 car le séparateur a décalé)
        setTop(topBar);
        getChildren().add(0, Ui.codeDecorations());
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void setSelectedPage(String page) {
        topBar.setSelected(page);
    }

    /* =========================================================== DASHBOARD */
    public void showDashboard(TeacherSummary summary) {
        HBox header = Ui.hbox(18,
                Ui.vbox(4,
                        Ui.label("Bonjour, " + summary.name() + " !", "title-xl"),
                        Ui.label("Voici l'activité de vos cours et de vos étudiants aujourd'hui.",
                                "muted")),
                Ui.grow(),
                identity(summary.name(), "Enseignant"));

        VBox hero = hero();
        HBox stats = Ui.hbox(14);
        List<String> icons = List.of("users", "book", "layers", "star", "chart");
        for (int i = 0; i < summary.stats().size(); i++) {
            HBox card = Ui.statCard(summary.stats().get(i), icons.get(Math.min(i, icons.size() - 1)));
            HBox.setHgrow(card, Priority.ALWAYS);
            stats.getChildren().add(card);
        }

        VBox activities = activitiesCard(summary.activities());
        VBox quick = quickActions();
        HBox top = Ui.hbox(16, activities, quick);
        HBox.setHgrow(activities, Priority.ALWAYS);
        quick.setMinWidth(280);
        quick.setPrefWidth(300);

        VBox page = Ui.page(null, null, null, header, hero, stats, top);
        page.setSpacing(18);
        page.setPadding(new Insets(0, 34, 34, 34));
        setPage(page);
    }

    private HBox identity(String name, String role) {
        String initials = initials(name);
        StackPane avatar = new StackPane(Ui.label(initials, "title-sm"));
        avatar.setStyle("-fx-background-color: -moss; -fx-background-radius: 999;");
        avatar.setMinSize(42, 42);
        avatar.setPrefSize(42, 42);
        avatar.setMaxSize(42, 42);
        ((Label) avatar.getChildren().get(0)).setStyle("-fx-text-fill: -paper; -fx-font-weight: bold;");
        VBox texts = Ui.vbox(1, Ui.label(name, "title-sm"), Ui.label(role, "muted"));
        HBox box = Ui.hbox(10, avatar, texts);
        box.getStyleClass().add("card-flat");
        box.setPadding(new Insets(8, 12, 8, 8));
        return box;
    }

    private String initials(String name) {
        if (name == null || name.isBlank()) {
            return "?";
        }
        String[] parts = name.trim().split("\\s+");
        String result = parts[0].substring(0, 1);
        if (parts.length > 1) {
            result += parts[parts.length - 1].substring(0, 1);
        }
        return result.toUpperCase();
    }

    private VBox hero() {
        Label eyebrow = Ui.label("ESPACE ENSEIGNANT", "on-dark-eyebrow");
        Label title = Ui.label("Faites progresser\nvos étudiants", "hero-title");
        title.setStyle("-fx-font-size: 32px; -fx-line-spacing: 2;");
        Label sub = Ui.label("Créez vos cours, ajustez vos évaluations et suivez la "
                + "progression de chaque étudiant depuis un seul espace.", "hero-sub");
        sub.setWrapText(true);
        sub.setMaxWidth(460);

        Button manage = Ui.button("Gérer mes cours", "wheat-button");
        manage.setGraphic(Icons.icon("edit", 15, "#2C2420"));
        manage.setOnAction(e -> requestNavigate("Gestion des cours"));

        Button follow = Ui.button("Suivre les étudiants");
        follow.setStyle("-fx-background-color: rgba(252,250,245,0.16); -fx-text-fill: -paper;");
        follow.setGraphic(Icons.icon("arrow-right", 15, "#FFFFFF"));
        follow.setOnAction(e -> requestNavigate("Suivi des apprenants"));

        VBox left = Ui.vbox(12, eyebrow, title, sub, Ui.hbox(10, manage, follow));
        left.setMaxWidth(560);

        VBox code = Ui.vbox(5,
                Ui.hbox(6, dot(), dot(), dot()),
                Ui.label("// vos étudiants avancent", "code-line"),
                Ui.label("cours.publier();", "code-accent"),
                Ui.label("evaluation.ajuster();", "code-line"),
                Ui.label("suivi.analyser();", "code-warm"));
        code.getStyleClass().add("code-window");
        code.setMinWidth(260);
        code.setPrefWidth(300);
        code.setMaxHeight(javafx.scene.layout.Region.USE_PREF_SIZE);

        HBox content = Ui.hbox(26, left, Ui.grow(), code);
        content.setAlignment(Pos.CENTER_LEFT);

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
        return new VBox(hero);
    }

    private Text decorText(String symbol, double opacity) {
        Text t = new Text(symbol);
        t.setFill(Color.rgb(255, 255, 255, opacity));
        t.setFont(Font.font("Consolas", FontWeight.BOLD, 96));
        return t;
    }

    private javafx.scene.shape.Circle dot() {
        return new javafx.scene.shape.Circle(4, javafx.scene.paint.Color.web("#E5A93C"));
    }

    private VBox activitiesCard(List<ActivityInfo> activities) {
        VBox card = Ui.card(
                Ui.hbox(10, Icons.icon("activity", 17, "#4A7C59"),
                        Ui.label("Activité récente", "title-sm")),
                Ui.divider());
        if (activities.isEmpty()) {
            card.getChildren().add(Ui.empty("Aucune activité récente."));
        } else {
            for (ActivityInfo activity : activities) {
                card.getChildren().add(Ui.activityRow(activity));
            }
        }
        return card;
    }

    private VBox quickActions() {
        VBox card = Ui.card(
                Ui.label("Actions rapides", "title-sm"),
                Ui.secondary("Créer un cours", "plus", () -> requestNavigate("Gestion des cours")),
                Ui.secondary("Créer un exercice", "code", () -> requestNavigate("Exercices")),
                Ui.secondary("Modifier une évaluation", "clipboard",
                        () -> requestNavigate("Tests")),
                Ui.secondary("Voir mes niveaux", "layers", () -> requestNavigate("Niveaux")),
                Ui.secondary("Suivre les étudiants", "users",
                        () -> requestNavigate("Suivi des apprenants")),
                Ui.secondary("Configurer mon abonnement", "star",
                        () -> requestNavigate("Mon profil")));
        for (Node child : card.getChildren()) {
            if (child instanceof Button button) {
                button.setMaxWidth(Double.MAX_VALUE);
            }
        }
        return card;
    }

    private VBox coursesCard(List<CourseItem> courses) {
        VBox card = Ui.card(
                Ui.hbox(10, Icons.icon("book", 17, "#4A7C59"),
                        Ui.label("Mes cours", "title-sm"), Ui.grow(),
                        Ui.textButton("Tout gérer", () -> requestNavigate("Gestion des cours"))),
                Ui.divider());
        if (courses.isEmpty()) {
            card.getChildren().add(Ui.empty("Vous n'avez pas encore créé de cours."));
        } else {
            for (CourseItem course : courses.stream().limit(4).toList()) {
                Label title = Ui.label(course.title(), "body");
                title.setStyle("-fx-font-weight: bold;");
                Label desc = Ui.label(course.description(), "muted");
                desc.setWrapText(true);
                HBox row = Ui.hbox(10,
                        Ui.badge(ProgrammingLanguages.label(course.track()), "badge-moss"),
                        Ui.vbox(1, title, desc));
                row.setPadding(new Insets(5, 0, 5, 0));
                card.getChildren().add(row);
            }
        }
        return card;
    }

    private VBox languagesCard(List<LanguageInfo> languages) {
        VBox card = Ui.card(
                Ui.hbox(10, Icons.icon("layers", 17, "#4A7C59"),
                        Ui.label("Mes langages", "title-sm")),
                Ui.divider());
        for (LanguageInfo language : languages) {
            card.getChildren().add(Ui.hbox(10,
                    Ui.toneDot(Tone.GREEN),
                    Ui.label(language.label(), "body"),
                    Ui.grow(),
                    Ui.badge("Assigné", "badge-prairie")));
        }
        return card;
    }

    /* ============================================================= COURSES */
    public void showCourses(List<CourseItem> courses, List<LanguageInfo> languages) {
        TableView<CourseItem> table = courseTable(languages);
        table.getItems().setAll(courses);

        Button add = Ui.primary("Nouveau cours", "plus", () -> courseDialog(null, languages));
        VBox page = Ui.page("Gestion des cours",
                "Créez, modifiez et supprimez les cours de vos langages.",
                add, table);
        page.setSpacing(16);
        setPage(page);
    }

    private TableView<CourseItem> courseTable(List<LanguageInfo> languages) {
        TableView<CourseItem> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setFixedCellSize(52);
        table.setPrefHeight(460);
        table.setPlaceholder(Ui.empty("Aucun cours pour le moment."));

        TableColumn<CourseItem, String> track = new TableColumn<>("LANGAGE");
        track.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                ProgrammingLanguages.label(data.getValue().track())));
        track.setPrefWidth(110);
        track.setMinWidth(100);

        TableColumn<CourseItem, String> level = new TableColumn<>("NIVEAU");
        level.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                String.valueOf(data.getValue().level())));
        level.setPrefWidth(80);
        level.setMinWidth(70);

        TableColumn<CourseItem, String> title = new TableColumn<>("TITRE");
        title.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().title()));
        title.setPrefWidth(220);

        TableColumn<CourseItem, String> description = new TableColumn<>("DESCRIPTION");
        description.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                data.getValue().description()));
        description.setPrefWidth(320);

        TableColumn<CourseItem, Void> actions = new TableColumn<>("ACTIONS");
        actions.setPrefWidth(110);
        actions.setMinWidth(110);
        actions.setCellFactory(column -> new TableCell<>() {
            private final Button edit = Ui.iconButton("edit", "Modifier",
                    () -> courseDialog(item(), languages));
            private final Button delete = Ui.iconButton("trash", "Supprimer", this::confirmDelete);
            private final HBox box = Ui.hbox(4, edit, delete);

            private CourseItem item() {
                return getTableView().getItems().get(getIndex());
            }

            private void confirmDelete() {
                CourseItem course = item();
                if (course != null && Alerts.confirm(TeacherView.this, "Supprimer le cours",
                        "Supprimer « " + course.title() + " » ? Cette action est définitive.")) {
                    if (listener != null) {
                        listener.onDeleteCourse(course.id());
                    }
                }
            }

            @Override
            protected void updateItem(Void value, boolean empty) {
                super.updateItem(value, empty);
                setGraphic(empty ? null : box);
            }
        });

        table.getColumns().addAll(track, level, title, description, actions);
        return table;
    }

    private void courseDialog(CourseItem existing, List<LanguageInfo> languages) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Nouveau cours" : "Modifier le cours");
        dialog.setHeaderText(existing == null ? "Créer un cours" : "Modifier « "
                + existing.title() + " »");
        styleDialog(dialog);

        ComboBox<LanguageInfo> track = languageCombo(languages);
        if (existing != null) {
            select(track, existing.track());
        } else if (!track.getItems().isEmpty()) {
            track.setValue(track.getItems().get(0));
        }

        ComboBox<Integer> level = new ComboBox<>();
        level.getItems().setAll(1, 2, 3);
        level.setValue(existing == null ? 1 : existing.level());
        level.setMaxWidth(Double.MAX_VALUE);
        level.getStyleClass().add("field");

        TextField title = new TextField(existing == null ? "" : existing.title());
        title.setPromptText("Titre du cours");
        title.getStyleClass().add("field");

        TextArea description = new TextArea(existing == null ? "" : existing.description());
        description.setPromptText("Description du cours");
        description.setPrefRowCount(5);
        description.setWrapText(true);

        TextArea content = new TextArea(existing == null ? "" : existing.content());
        content.setPromptText("Contenu du cours");
        content.setPrefRowCount(8);
        content.setWrapText(true);

        VBox form = Ui.vbox(14,
                Ui.formField("LANGAGE", track),
                Ui.formField("NIVEAU", level),
                Ui.formField("TITRE", title),
                Ui.formField("DESCRIPTION", description),
                Ui.formField("CONTENU", content));
        form.setPadding(new Insets(12, 4, 4, 4));
        form.setPrefWidth(460);

        dialog.getDialogPane().setContent(form);
        ButtonType save = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);

        dialog.showAndWait().ifPresent(result -> {
            if (result == save && listener != null) {
                LanguageInfo language = track.getValue();
                listener.onSaveCourse(existing == null ? null : existing.id(),
                        language == null ? "" : language.code(), level.getValue(),
                        title.getText(), description.getText(), content.getText());
            }
        });
    }

    /* ============================================================== LEVELS */
    public void showLevels(List<TeacherLevelInfo> levels, List<LanguageInfo> languages) {
        VBox container = Ui.vbox(18);

        HBox filterBar = Ui.hbox(8);
        String[] selectedTrack = {"ALL"};

        Runnable render = () -> {
            container.getChildren().clear();
            for (LanguageInfo lang : languages) {
                if (!"ALL".equals(selectedTrack[0])
                        && !lang.code().equalsIgnoreCase(selectedTrack[0])) {
                    continue;
                }
                List<TeacherLevelInfo> trackLevels = levels.stream()
                        .filter(l -> l.trackCode().equalsIgnoreCase(lang.code()))
                        .toList();
                if (trackLevels.isEmpty()) {
                    continue;
                }

                int totalCourses = trackLevels.stream().mapToInt(TeacherLevelInfo::courseCount).sum();
                int totalExercises = trackLevels.stream().mapToInt(TeacherLevelInfo::exerciseCount).sum();
                int totalQuestions = trackLevels.stream().mapToInt(TeacherLevelInfo::questionCount).sum();
                int totalStudents = trackLevels.stream().mapToInt(TeacherLevelInfo::studentCount).sum();

                HBox sectionHeader = Ui.hbox(10,
                        Ui.badge(lang.label(), "badge-moss"),
                        Ui.label("Parcours " + lang.label(), "title-md"),
                        Ui.grow(),
                        Ui.label(totalCourses + " cours · " + totalExercises + " ex. · "
                                + totalQuestions + " QCM · " + totalStudents + " étudiants", "muted"));

                HBox row = Ui.hbox(14);
                for (TeacherLevelInfo level : trackLevels) {
                    VBox card = teacherLevelCard(level);
                    HBox.setHgrow(card, Priority.ALWAYS);
                    row.getChildren().add(card);
                }

                container.getChildren().addAll(sectionHeader, row);
            }
            if (container.getChildren().isEmpty()) {
                container.getChildren().add(Ui.card(Ui.empty(
                        "Aucun niveau disponible pour vos langages.")));
            }
        };

        Button allChip = Ui.button("Tous (" + languages.size() + ")", "chip", "chip-active");
        List<Button> chips = new ArrayList<>();
        chips.add(allChip);

        allChip.setOnAction(e -> {
            selectedTrack[0] = "ALL";
            activateChip(chips, allChip);
            render.run();
        });
        filterBar.getChildren().add(allChip);

        for (LanguageInfo lang : languages) {
            Button chip = Ui.button(lang.label(), "chip");
            chips.add(chip);
            chip.setOnAction(e -> {
                selectedTrack[0] = lang.code();
                activateChip(chips, chip);
                render.run();
            });
            filterBar.getChildren().add(chip);
        }

        render.run();
        setPage(Ui.page("Niveaux",
                "Suivez le contenu, les étudiants actifs et les paramètres pédagogiques par niveau.",
                filterBar, container));
    }

    private void activateChip(List<Button> chips, Button active) {
        for (Button chip : chips) {
            chip.getStyleClass().remove("chip-active");
        }
        if (!active.getStyleClass().contains("chip-active")) {
            active.getStyleClass().add("chip-active");
        }
    }

    private VBox teacherLevelCard(TeacherLevelInfo level) {
        Label statusBadge = level.ready()
                ? Ui.badge("Complet", "badge-prairie")
                : Ui.badge("À compléter", "badge-wheat");

        HBox top = Ui.hbox(8,
                Ui.badge(level.tag(), "badge-moss"),
                Ui.badge("Seuil " + level.passThreshold() + " %", "badge-muted"),
                Ui.grow(),
                statusBadge);

        Label name = Ui.label(level.name(), "title-md");
        Label desc = Ui.label(level.description(), "muted");
        desc.setWrapText(true);
        desc.setMinHeight(40);

        HBox statsRow = Ui.hbox(8,
                levelStatChip("book", level.courseCount() + " cours"),
                levelStatChip("code", level.exerciseCount() + " ex."),
                levelStatChip("clipboard", level.questionCount() + " QCM"),
                levelStatChip("users", level.studentCount() + " ét."));

        int readiness = level.readinessPercent();
        ProgressBar bar = Ui.progress(readiness, readiness == 100 ? "progress-prairie" : null);
        HBox readinessRow = Ui.hbox(8,
                Ui.label("Préparation du niveau", "muted"),
                Ui.grow(),
                Ui.label(readiness + " %", "field-label"));

        Button coursesBtn = Ui.smallSecondary("Cours", "book",
                () -> requestNavigate("Gestion des cours"));
        Button exercisesBtn = Ui.smallSecondary("Exercices", "code",
                () -> requestNavigate("Exercices"));
        Button testsBtn = Ui.smallSecondary("Tests", "clipboard",
                () -> requestNavigate("Tests"));
        Button configBtn = Ui.iconButton("sliders", "Configurer le niveau",
                () -> levelSettingsDialog(level));

        HBox actions = Ui.hbox(6, coursesBtn, exercisesBtn, testsBtn, Ui.grow(), configBtn);

        VBox card = Ui.vbox(10,
                top, name, desc, Ui.divider(),
                statsRow, readinessRow, bar,
                Ui.grow(), actions);
        card.getStyleClass().add("card");
        card.setMaxWidth(Double.MAX_VALUE);
        card.setMinHeight(265);
        return card;
    }

    private HBox levelStatChip(String icon, String text) {
        Label label = Ui.label(text, "muted");
        label.setStyle("-fx-font-size: 11px; -fx-font-weight: bold;");
        HBox box = Ui.hbox(5, Icons.icon(icon, 13, "#4A7C59"), label);
        box.setStyle("-fx-background-color: -sand-soft; -fx-background-radius: 8; -fx-padding: 5 8;");
        return box;
    }

    private void levelSettingsDialog(TeacherLevelInfo level) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Configurer le niveau");
        dialog.setHeaderText(level.tag() + " · " + level.trackLabel() + " (" + level.name() + ")");
        styleDialog(dialog);

        TextArea description = new TextArea(level.description());
        description.setPromptText("Objectifs et description du niveau");
        description.setPrefRowCount(4);
        description.setWrapText(true);

        ComboBox<Integer> threshold = new ComboBox<>();
        threshold.getItems().setAll(50, 60, 70, 75, 80, 90);
        if (!threshold.getItems().contains(level.passThreshold())) {
            threshold.getItems().add(level.passThreshold());
        }
        threshold.setValue(level.passThreshold());
        threshold.setMaxWidth(Double.MAX_VALUE);
        threshold.getStyleClass().add("field");

        VBox form = Ui.vbox(12,
                Ui.formField("DESCRIPTION PÉDAGOGIQUE", description),
                Ui.formField("SEUIL DE RÉUSSITE AU QCM (%)", threshold),
                Ui.banner("Ces paramètres s'appliquent au niveau " + level.levelNumber()
                        + " du parcours " + level.trackLabel() + ".", true));
        form.setPadding(new Insets(12, 4, 4, 4));
        form.setPrefWidth(460);

        dialog.getDialogPane().setContent(form);
        ButtonType save = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);

        Node saveButton = dialog.getDialogPane().lookupButton(save);
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            if (description.getText() == null || description.getText().isBlank()) {
                event.consume();
                Alerts.error(dialog.getDialogPane(), "La description du niveau est obligatoire.");
            }
        });

        dialog.showAndWait().ifPresent(result -> {
            if (result == save && listener != null) {
                listener.onSaveLevelSettings(level.trackCode(), level.levelNumber(),
                        description.getText(), threshold.getValue());
            }
        });
    }

    /* ========================================================= EVALUATIONS */
    public void showEvaluations(List<TeacherQuestion> questions, List<LanguageInfo> languages) {
        VBox list = Ui.vbox(12);
        if (questions.isEmpty()) {
            list.getChildren().add(Ui.card(Ui.empty("Aucun test pour le moment. "
                    + "Créez votre première question.")));
        }
        for (TeacherQuestion item : questions) {
            TestQuestion question = item.question();
            Label prompt = Ui.label(question.prompt(), "title-md");
            prompt.setWrapText(true);
            Label hint = Ui.label(question.hint(), "muted");
            hint.setWrapText(true);

            VBox options = Ui.vbox(6);
            for (int i = 0; i < question.options().size(); i++) {
                boolean correct = i == question.correctIndex();
                Label option = Ui.label((char) ('A' + i) + ". " + question.options().get(i),
                        correct ? "body" : "muted");
                option.setWrapText(true);
                if (correct) {
                    option.setStyle("-fx-font-weight: bold; -fx-text-fill: -moss-dark;");
                }
                options.getChildren().add(option);
            }

            Button edit = Ui.iconButton("edit", "Modifier la question",
                    () -> questionDialog(item, languages));
            Button delete = Ui.iconButton("trash", "Supprimer la question",
                    () -> confirmDeleteQuestion(item));
            HBox actions = Ui.hbox(4, edit, delete);

            VBox card = Ui.card(
                    Ui.hbox(8, Ui.badge(item.trackLabel(), "badge-moss"),
                            Ui.badge("Question " + (item.index() + 1) + " / " + item.total(),
                                    "badge-wheat"),
                            Ui.grow(), actions),
                    prompt, hint, Ui.divider(), options);
            list.getChildren().add(card);
        }

        Button add = Ui.primary("Nouvelle question", "plus",
                () -> questionDialog(null, languages));
        setPage(Ui.page("Évaluations",
                "Créez, modifiez et supprimez les questions des tests.",
                add, list));
    }

    private void questionDialog(TeacherQuestion existing, List<LanguageInfo> languages) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Nouvelle question" : "Modifier la question");
        dialog.setHeaderText(existing == null ? "Créer une question de test"
                : "Modifier la question " + (existing.index() + 1)
                        + " du test " + existing.trackLabel());
        styleDialog(dialog);

        ComboBox<LanguageInfo> track = languageCombo(languages);
        if (existing != null) {
            select(track, existing.track());
            track.setDisable(true);
        } else if (!track.getItems().isEmpty()) {
            track.setValue(track.getItems().get(0));
        }

        TextArea prompt = new TextArea(existing == null ? "" : existing.question().prompt());
        prompt.setPromptText("Énoncé de la question");
        prompt.setPrefRowCount(3);
        prompt.setWrapText(true);

        TextField hint = new TextField(existing == null ? "" : existing.question().hint());
        hint.setPromptText("Indice affiché à l'étudiant");
        hint.getStyleClass().add("field");

        List<TextField> optionFields = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            String value = existing != null && i < existing.question().options().size()
                    ? existing.question().options().get(i) : "";
            TextField option = new TextField(value);
            option.setPromptText("Option " + (i + 1));
            option.getStyleClass().add("field");
            optionFields.add(option);
        }

        ComboBox<Integer> correct = new ComboBox<>();
        correct.getItems().setAll(1, 2, 3, 4);
        correct.setValue(existing == null ? 1 : existing.question().correctIndex() + 1);
        correct.setMaxWidth(Double.MAX_VALUE);
        correct.getStyleClass().add("field");

        ComboBox<Integer> questionLevel = new ComboBox<>();
        questionLevel.getItems().setAll(1, 2, 3);
        questionLevel.setValue(existing == null ? 1 : existing.question().level());
        questionLevel.setMaxWidth(Double.MAX_VALUE);
        questionLevel.getStyleClass().add("field");

        VBox form = Ui.vbox(12,
                Ui.formField("LANGAGE", track),
                Ui.formField("NIVEAU", questionLevel),
                Ui.formField("ÉNONCÉ", prompt),
                Ui.formField("INDICE", hint),
                Ui.formField("OPTION 1", optionFields.get(0)),
                Ui.formField("OPTION 2", optionFields.get(1)),
                Ui.formField("OPTION 3", optionFields.get(2)),
                Ui.formField("OPTION 4", optionFields.get(3)),
                Ui.formField("BONNE RÉPONSE (1 À 4)", correct),
                Ui.formField("NIVEAU DU TEST", questionLevel));
        form.setPadding(new Insets(12, 4, 4, 4));
        form.setPrefWidth(520);

        dialog.getDialogPane().setContent(form);
        ButtonType save = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);

        Node saveButton = dialog.getDialogPane().lookupButton(save);
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            if (prompt.getText() == null || prompt.getText().isBlank()) {
                event.consume();
                Alerts.error(dialog.getDialogPane(), "L'énoncé de la question est obligatoire.");
                return;
            }
            for (TextField option : optionFields) {
                if (option.getText() == null || option.getText().isBlank()) {
                    event.consume();
                    Alerts.error(dialog.getDialogPane(), "Remplissez les quatre options.");
                    return;
                }
            }
        });

        dialog.showAndWait().ifPresent(result -> {
            if (result != save || listener == null) {
                return;
            }
            LanguageInfo language = track.getValue();
            if (language == null) {
                showError("Choisissez un langage.");
                return;
            }
            listener.onSaveQuestion(language.code(),
                    existing == null ? -1 : existing.index(),
                    questionLevel.getValue(), prompt.getText(), hint.getText(),
                    optionFields.stream().map(TextField::getText).toList(),
                    correct.getValue() - 1);
        });
    }

    private void confirmDeleteQuestion(TeacherQuestion item) {
        if (Alerts.confirm(this, "Supprimer la question",
                "Supprimer la question " + (item.index() + 1) + " du test "
                        + item.trackLabel() + " ?")) {
            if (listener != null) {
                listener.onDeleteQuestion(item.track(), item.index());
            }
        }
    }

    /* =========================================================== EXERCISES */
    public void showExercises(List<ExerciseItem> exercises, List<LanguageInfo> languages) {
        TableView<ExerciseItem> table = exerciseTable(languages);
        table.getItems().setAll(exercises);

        Button add = Ui.primary("Nouvel exercice", "plus",
                () -> exerciseDialog(null, languages));
        VBox page = Ui.page("Exercices",
                "Créez, modifiez et supprimez les exercices de vos langages.",
                add, table);
        page.setSpacing(16);
        setPage(page);
    }

    private TableView<ExerciseItem> exerciseTable(List<LanguageInfo> languages) {
        TableView<ExerciseItem> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setFixedCellSize(52);
        table.setPrefHeight(460);
        table.setPlaceholder(Ui.empty("Aucun exercice pour le moment."));

        TableColumn<ExerciseItem, String> track = new TableColumn<>("LANGAGE");
        track.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                ProgrammingLanguages.label(data.getValue().track())));
        track.setPrefWidth(110);
        track.setMinWidth(100);

        TableColumn<ExerciseItem, String> title = new TableColumn<>("TITRE");
        title.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().title()));
        title.setPrefWidth(190);

        TableColumn<ExerciseItem, String> level = new TableColumn<>("NIVEAU");
        level.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                String.valueOf(data.getValue().level())));
        level.setPrefWidth(80);
        level.setMinWidth(70);

        TableColumn<ExerciseItem, String> difficulty = new TableColumn<>("DIFFICULTÉ");
        difficulty.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                data.getValue().difficulty()));
        difficulty.setPrefWidth(110);
        difficulty.setMinWidth(90);

        TableColumn<ExerciseItem, String> expected = new TableColumn<>("MOT-CLÉ ATTENDU");
        expected.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                data.getValue().expectedKeyword()));
        expected.setPrefWidth(200);

        TableColumn<ExerciseItem, Void> actions = new TableColumn<>("ACTIONS");
        actions.setPrefWidth(110);
        actions.setMinWidth(110);
        actions.setCellFactory(column -> new TableCell<>() {
            private final Button edit = Ui.iconButton("edit", "Modifier",
                    () -> exerciseDialog(item(), languages));
            private final Button delete = Ui.iconButton("trash", "Supprimer", this::confirmDelete);
            private final HBox box = Ui.hbox(4, edit, delete);

            private ExerciseItem item() {
                return getTableView().getItems().get(getIndex());
            }

            private void confirmDelete() {
                ExerciseItem exercise = item();
                if (exercise != null && Alerts.confirm(TeacherView.this, "Supprimer l'exercice",
                        "Supprimer « " + exercise.title() + " » ? Cette action est définitive.")) {
                    if (listener != null) {
                        listener.onDeleteExercise(exercise.id());
                    }
                }
            }

            @Override
            protected void updateItem(Void value, boolean empty) {
                super.updateItem(value, empty);
                setGraphic(empty ? null : box);
            }
        });

        table.getColumns().addAll(track, title, level, difficulty, expected, actions);
        return table;
    }

    private void exerciseDialog(ExerciseItem existing, List<LanguageInfo> languages) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Nouvel exercice" : "Modifier l'exercice");
        dialog.setHeaderText(existing == null ? "Créer un exercice"
                : "Modifier « " + existing.title() + " »");
        styleDialog(dialog);

        ComboBox<LanguageInfo> track = languageCombo(languages);
        if (existing != null) {
            select(track, existing.track());
        } else if (!track.getItems().isEmpty()) {
            track.setValue(track.getItems().get(0));
        }

        TextField title = new TextField(existing == null ? "" : existing.title());
        title.setPromptText("Titre de l'exercice");
        title.getStyleClass().add("field");

        TextArea description = new TextArea(existing == null ? "" : existing.description());
        description.setPromptText("Consigne de l'exercice");
        description.setPrefRowCount(4);
        description.setWrapText(true);

        ComboBox<Integer> level = new ComboBox<>();
        level.getItems().setAll(1, 2, 3);
        level.setValue(existing == null ? 1 : existing.level());
        level.setMaxWidth(Double.MAX_VALUE);
        level.getStyleClass().add("field");

        ComboBox<String> difficulty = new ComboBox<>();
        difficulty.getItems().setAll("Facile", "Moyen", "Difficile");
        difficulty.setValue(existing == null || existing.difficulty() == null
                ? "Facile" : existing.difficulty());
        difficulty.setMaxWidth(Double.MAX_VALUE);
        difficulty.getStyleClass().add("field");

        TextField expected = new TextField(existing == null ? "" : existing.expectedKeyword());
        expected.setPromptText("Ex. System.out.println, print, console.log…");
        expected.getStyleClass().add("field");

        VBox form = Ui.vbox(12,
                Ui.formField("LANGAGE", track),
                Ui.formField("TITRE", title),
                Ui.formField("CONSIGNE", description),
                Ui.formField("NIVEAU", level),
                Ui.formField("DIFFICULTÉ", difficulty),
                Ui.formField("MOT-CLÉ ATTENDU DANS LE CODE", expected),
                Ui.banner("L'étudiant réussit si son code contient ce mot-clé "
                        + "(insensible à la casse).", true));
        form.setPadding(new Insets(12, 4, 4, 4));
        form.setPrefWidth(480);

        dialog.getDialogPane().setContent(form);
        ButtonType save = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);

        Node saveButton = dialog.getDialogPane().lookupButton(save);
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            if (title.getText() == null || title.getText().isBlank()
                    || description.getText() == null || description.getText().isBlank()
                    || expected.getText() == null || expected.getText().isBlank()) {
                event.consume();
                Alerts.error(dialog.getDialogPane(),
                        "Remplissez le titre, la consigne et le mot-clé attendu.");
            }
        });

        dialog.showAndWait().ifPresent(result -> {
            if (result != save || listener == null) {
                return;
            }
            LanguageInfo language = track.getValue();
            if (language == null) {
                showError("Choisissez un langage.");
                return;
            }
            listener.onSaveExercise(existing == null ? null : existing.id(),
                    language.code(), level.getValue(), title.getText(), description.getText(),
                    difficulty.getValue(), expected.getText());
        });
    }

    /* ============================================================ STUDENTS */
    public void showStudents(List<StudentOverview> students) {
        TableView<StudentOverview> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setFixedCellSize(52);
        table.setPrefHeight(460);
        table.setPlaceholder(Ui.empty("Aucun étudiant dans vos langages pour le moment."));

        TableColumn<StudentOverview, String> name = new TableColumn<>("ÉTUDIANT");
        name.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().name()));
        name.setPrefWidth(180);

        TableColumn<StudentOverview, String> username = new TableColumn<>("IDENTIFIANT");
        username.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().username()));
        username.setPrefWidth(130);

        TableColumn<StudentOverview, String> track = new TableColumn<>("LANGAGE");
        track.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().track()));
        track.setPrefWidth(110);

        TableColumn<StudentOverview, Number> progress = new TableColumn<>("PROGRESSION");
        progress.setCellValueFactory(data -> new ReadOnlyDoubleWrapper(data.getValue().progress()));
        progress.setPrefWidth(190);
        progress.setCellFactory(column -> new TableCell<>() {
            private final ProgressBar bar = Ui.progress(0);
            private final Label label = Ui.label("", "muted");

            @Override
            protected void updateItem(Number value, boolean empty) {
                super.updateItem(value, empty);
                if (empty || value == null) {
                    setGraphic(null);
                } else {
                    bar.setProgress(value.doubleValue() / 100.0);
                    label.setText(value.intValue() + "%");
                    HBox box = Ui.hbox(9, bar, label);
                    HBox.setHgrow(bar, Priority.ALWAYS);
                    setGraphic(box);
                }
            }
        });

        TableColumn<StudentOverview, String> last = new TableColumn<>("DERNIÈRE ACTIVITÉ");
        last.setCellValueFactory(data -> new ReadOnlyStringWrapper(data.getValue().lastActivity()));
        last.setPrefWidth(260);

        TableColumn<StudentOverview, Void> actions = new TableColumn<>("ACTIONS");
        actions.setPrefWidth(120);
        actions.setCellFactory(column -> new TableCell<>() {
            private final Button remove = Ui.secondary("Retirer", "trash",
                    () -> {
                        StudentOverview student = getTableView().getItems().get(getIndex());
                        if (student == null || listener == null) {
                            return;
                        }
                        if (Alerts.confirm(this, "Retirer l'étudiant",
                                "Retirer " + student.name() + " de vos abonnés ?")) {
                            listener.onRemoveStudent(student.username());
                        }
                    });

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : remove);
            }
        });

        table.getColumns().addAll(name, username, track, progress, last, actions);
        table.getItems().setAll(students);

        setPage(Ui.page("Suivi des apprenants",
                "La progression et la dernière activité des étudiants abonnés à votre offre.",
                null, table));
    }

    /* ============================================================= PROFILE */
    public void showProfile(TeacherProfileInfo profile) {
        VBox identityCard = Ui.card(
                identity(profile.name(), "Enseignant"),
                Ui.divider(),
                infoRow("Identifiant", profile.username()),
                infoRow("Abonnés", String.valueOf(profile.subscribers())),
                infoRow("Tarif actuel", profile.subscriptionLabel()));

        HBox languageBadges = Ui.hbox(8);
        if (profile.languages().isEmpty()) {
            languageBadges.getChildren().add(Ui.label("Aucun langage attribué", "muted"));
        } else {
            for (String code : profile.languages()) {
                languageBadges.getChildren().add(
                        Ui.badge(ProgrammingLanguages.label(code), "badge-moss"));
            }
        }
        identityCard.getChildren().addAll(Ui.divider(),
                Ui.label("Langages enseignés", "title-sm"), languageBadges);
        identityCard.setMinWidth(300);
        identityCard.setPrefWidth(320);

        ToggleGroup group = new ToggleGroup();
        RadioButton free = new RadioButton("Abonnement gratuit");
        RadioButton paid = new RadioButton("Abonnement payant");
        free.setToggleGroup(group);
        paid.setToggleGroup(group);
        if (profile.freeSubscription()) {
            free.setSelected(true);
        } else {
            paid.setSelected(true);
        }

        TextField price = new TextField(profile.freeSubscription()
                ? "" : String.valueOf(profile.subscriptionPrice()));
        price.setPromptText("Prix en dinars algériens (DA)");
        price.getStyleClass().add("field");
        price.setDisable(profile.freeSubscription());

        group.selectedToggleProperty().addListener((observable, oldValue, newValue) -> {
            boolean freeSelected = newValue == free;
            price.setDisable(freeSelected);
            if (freeSelected) {
                price.clear();
            }
        });

        Button save = Ui.primary("Enregistrer l'offre", "check", () -> {
            boolean freeOffer = group.getSelectedToggle() == null
                    || group.getSelectedToggle() == free;
            if (listener != null) {
                listener.onSaveSubscriptionOffer(freeOffer, price.getText());
            }
        });
        save.setMaxWidth(Double.MAX_VALUE);

        VBox offer = Ui.card(
                Ui.hbox(10, Icons.icon("star", 17, "#4A7C59"),
                        Ui.label("Abonnement des étudiants", "title-sm")),
                Ui.divider(),
                Ui.wrapped(Ui.label("Choisissez si l'accès à vos cours, exercices et tests "
                        + "est gratuit ou payant.", "muted")),
                Ui.hbox(20, free, paid),
                Ui.formField("PRIX (DA)", price),
                Ui.banner("Le tarif est affiché aux étudiants avant leur abonnement.", true),
                save);
        offer.setMaxWidth(Double.MAX_VALUE);

        HBox content = Ui.hbox(18, offer, identityCard);
        HBox.setHgrow(offer, Priority.ALWAYS);

        setPage(Ui.page("Mon profil",
                "Gérez votre offre d'abonnement et consultez votre compte enseignant.",
                null, content));
    }

    private HBox infoRow(String label, String value) {
        Label valueLabel = Ui.label(value, "body");
        valueLabel.setStyle("-fx-font-weight: bold;");
        return Ui.hbox(10, Ui.label(label, "muted"), Ui.grow(), valueLabel);
    }

    /* ============================================================= HELPERS */
    private ComboBox<LanguageInfo> languageCombo(List<LanguageInfo> languages) {
        ComboBox<LanguageInfo> combo = new ComboBox<>();
        combo.getItems().setAll(languages);
        combo.setConverter(new StringConverter<>() {
            @Override
            public String toString(LanguageInfo language) {
                return language == null ? "" : language.label();
            }

            @Override
            public LanguageInfo fromString(String text) {
                return null;
            }
        });
        combo.setMaxWidth(Double.MAX_VALUE);
        return combo;
    }

    private void select(ComboBox<LanguageInfo> combo, String code) {
        for (LanguageInfo item : combo.getItems()) {
            if (item.code().equals(code)) {
                combo.setValue(item);
                return;
            }
        }
        if (!combo.getItems().isEmpty()) {
            combo.setValue(combo.getItems().get(0));
        }
    }

    private void styleDialog(Dialog<?> dialog) {
        if (getScene() != null) {
            dialog.getDialogPane().getStylesheets().addAll(getScene().getStylesheets());
            dialog.initOwner(getScene().getWindow());
        }
        dialog.getDialogPane().getStyleClass().add("app-dialog");
    }

    private void requestNavigate(String page) {
        if (listener != null) {
            listener.onNavigate(page);
        }
    }

    private void requestLogout() {
        if (listener != null) {
            listener.onLogout();
        }
    }

    public void showInfo(String message) {
        Alerts.info(this, message);
    }

    public void showError(String message) {
        Alerts.error(this, message);
    }

    private void setPage(Node page) {
        setCenter(Ui.scroll(page));
    }
}
