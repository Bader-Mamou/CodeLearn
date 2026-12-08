package view;

import javafx.beans.property.ReadOnlyDoubleWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Spinner;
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
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Screen;
import javafx.stage.Window;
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
import model.TestConfig;
import model.TestQuestion;
import model.Tone;
import view.components.Alerts;
import view.components.Icons;
import view.components.TopBar;
import view.components.Ui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Teacher workspace: dashboard, courses, exercises, levels, tests and follow-up. */
public class TeacherView extends BorderPane {

    public interface Listener {
        void onNavigate(String page);

        void onLogout();

        void onSaveCourse(String id, String track, int level, String title, String description, String content);

        void onDeleteCourse(String id);

        void onSaveQuestion(String track, int questionIndex, int level, String prompt,
                            String hint, List<String> options, int correctIndex,
                            TestConfig config);

        void onSaveTestConfig(String track, int level, int durationMinutes,
                              int passThreshold, int maxHearts, int heartRefillHours);

        void onDeleteQuestion(String track, int questionIndex);

        void onSaveExercise(String id, String track, int level, String title,
                             String description, String difficulty, String expectedKeyword,
                             String expectedOutput, List<String> hints, String courseId);

        void onDeleteExercise(String id);

        void onSaveSubscriptionOffer(boolean free, String price);

        void onSaveLevelSettings(String track, int level, String title, String description, int passThreshold);
        void onRemoveStudent(String username);
    }

    private final TopBar topBar;
    private Listener listener;
    private final Set<String> expandedLanguages = new LinkedHashSet<>();
    private final Set<String> expandedLevels = new LinkedHashSet<>();
    private final Map<String, String> levelActiveSection = new HashMap<>();
    private Map<String, TestConfig> lastTestConfigs = new HashMap<>();

    public TeacherView() {
        getStyleClass().add("app-bg");
        topBar = new TopBar("Enseignant",
                new String[]{"Tableau de bord", "Niveaux", "Suivi des apprenants", "Mon profil"},
                new String[]{"Accueil", "Niveaux", "Suivi", "Profil"},
                new String[]{"home", "layers", "users", "user"},
                "Apprendre. Pratiquer. Progresser.", this::requestNavigate, this::requestLogout);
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
        ((Label) avatar.getChildren().get(0)).setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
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

        Button manage = Ui.button("Gérer mes niveaux", "wheat-button");
        manage.setGraphic(Icons.icon("edit", 15, "#1A1210"));
        manage.setOnAction(e -> requestNavigate("Niveaux"));

        Button follow = Ui.button("Suivre les étudiants");
        follow.setStyle("-fx-background-color: rgba(252,250,245,0.16); -fx-text-fill: #F5F0E8;");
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
                Ui.secondary("Gérer niveaux & contenus", "layers",
                        () -> requestNavigate("Niveaux")),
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
                        Ui.textButton("Tout gérer", () -> requestNavigate("Niveaux"))),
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
        FilteredList<CourseItem> filteredCourses = new FilteredList<>(
                FXCollections.observableArrayList(courses), course -> true);
        table.setItems(filteredCourses);

        ComboBox<String> courseLanguageFilter = new ComboBox<>();
        courseLanguageFilter.getItems().add("Tous les langages");
        courseLanguageFilter.getItems().addAll(languages.stream().map(LanguageInfo::label).toList());
        courseLanguageFilter.setValue("Tous les langages");
        courseLanguageFilter.setMaxWidth(Double.MAX_VALUE);
        courseLanguageFilter.setPrefWidth(180);
        courseLanguageFilter.getStyleClass().add("field");

        ComboBox<String> courseLevelFilter = new ComboBox<>();
        courseLevelFilter.getItems().addAll("Tous les niveaux", "1", "2", "3");
        courseLevelFilter.setValue("Tous les niveaux");
        courseLevelFilter.setMaxWidth(Double.MAX_VALUE);
        courseLevelFilter.setPrefWidth(180);
        courseLevelFilter.getStyleClass().add("field");

        TextField courseSearch = Ui.searchField("Rechercher un titre ou une description…", query -> filteredCourses
                .setPredicate(course -> matchesCourseFilter(course, query, courseLanguageFilter.getValue(), courseLevelFilter.getValue())));
        courseLanguageFilter.valueProperty().addListener((observable, oldValue, newValue) -> filteredCourses
                .setPredicate(course -> matchesCourseFilter(course, courseSearch.getText(), newValue, courseLevelFilter.getValue())));
        courseLevelFilter.valueProperty().addListener((observable, oldValue, newValue) -> filteredCourses
                .setPredicate(course -> matchesCourseFilter(course, courseSearch.getText(), courseLanguageFilter.getValue(), newValue)));
        filteredCourses.setPredicate(course -> matchesCourseFilter(course, courseSearch.getText(), courseLanguageFilter.getValue(), courseLevelFilter.getValue()));
        HBox filters = Ui.filterBar(courseSearch, courseLanguageFilter, courseLevelFilter);

        Button add = Ui.primary("Nouveau cours", "plus", () -> courseDialog(null, languages));
        VBox page = Ui.page("Gestion des cours",
                "Créez, modifiez et supprimez les cours de vos langages.",
                add, filters, table);
        page.setSpacing(16);
        setPage(page);
    }

    private boolean matchesCourseFilter(CourseItem course, String query, String language, String level) {
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase();
        if (!normalizedQuery.isEmpty()) {
            String haystack = (course.title() + " " + course.description()).toLowerCase();
            if (!haystack.contains(normalizedQuery)) {
                return false;
            }
        }
        if (language != null && !"Tous les langages".equals(language)) {
            String courseLanguage = course.track() == null ? "" : ProgrammingLanguages.label(course.track());
            if (courseLanguage == null || !courseLanguage.equalsIgnoreCase(language)) {
                return false;
            }
        }
        if (level != null && !"Tous les niveaux".equals(level)) {
            try {
                if (course.level() != Integer.parseInt(level)) {
                    return false;
                }
            } catch (NumberFormatException exception) {
                return false;
            }
        }
        return true;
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
        courseDialog(existing, languages, null, 1);
    }

    private void courseDialog(CourseItem existing, List<LanguageInfo> languages,
                              String defaultTrack, int defaultLevel) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Nouveau cours" : "Modifier le cours");
        dialog.setHeaderText(existing == null ? "Créer un cours" : "Modifier « "
                + existing.title() + " »");
        styleDialog(dialog);

        ComboBox<LanguageInfo> track = languageCombo(languages);
        if (existing != null) {
            select(track, existing.track());
        } else if (defaultTrack != null) {
            select(track, defaultTrack);
        } else if (!track.getItems().isEmpty()) {
            track.setValue(track.getItems().get(0));
        }

        ComboBox<Integer> level = new ComboBox<>();
        level.getItems().setAll(1, 2, 3);
        level.setValue(existing == null ? defaultLevel : existing.level());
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
                Ui.optionalFormField("CONTENU", content));
        form.setPadding(new Insets(12, 4, 4, 4));
        form.setPrefWidth(460);

        dialog.getDialogPane().setContent(centeredContent(form));
        ButtonType save = new ButtonType("Enregistrer", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(save, ButtonType.CANCEL);

        Node saveButton = dialog.getDialogPane().lookupButton(save);
        saveButton.addEventFilter(ActionEvent.ACTION, event -> {
            if (title.getText() == null || title.getText().isBlank()
                    || description.getText() == null || description.getText().isBlank()) {
                event.consume();
                Alerts.error(dialog.getDialogPane(),
                        "Le titre et la description du cours sont obligatoires.");
            }
        });

        dialog.showAndWait().ifPresent(result -> {
            if (result == save && listener != null) {
                LanguageInfo language = track.getValue();
                String trackCode = language == null ? "" : language.code();
                expandedLanguages.add(trackCode.toLowerCase());
                expandedLevels.add(trackCode.toLowerCase() + ":" + level.getValue());
                levelActiveSection.put(trackCode.toLowerCase() + ":" + level.getValue(), "COURS");
                listener.onSaveCourse(existing == null ? null : existing.id(),
                        trackCode, level.getValue(),
                        title.getText(), description.getText(), content.getText());
            }
        });
    }

    /* ============================================================== LEVELS */
    public void showLevels(List<TeacherLevelInfo> levels, List<LanguageInfo> languages,
                           List<CourseItem> courses, List<ExerciseItem> exercises,
                           List<TeacherQuestion> questions, Map<String, TestConfig> testConfigs) {
        this.lastTestConfigs = testConfigs == null ? new HashMap<>() : new HashMap<>(testConfigs);
        VBox container = Ui.vbox(14);
        for (LanguageInfo lang : languages) {
            List<TeacherLevelInfo> trackLevels = levels.stream()
                    .filter(l -> l.trackCode().equalsIgnoreCase(lang.code()))
                    .toList();
            if (trackLevels.isEmpty()) {
                continue;
            }
            List<CourseItem> langCourses = courses.stream()
                    .filter(c -> c.track().equalsIgnoreCase(lang.code()))
                    .toList();
            List<ExerciseItem> langExercises = exercises.stream()
                    .filter(e -> e.track().equalsIgnoreCase(lang.code()))
                    .toList();
            List<TeacherQuestion> langQuestions = questions.stream()
                    .filter(q -> q.track().equalsIgnoreCase(lang.code()))
                    .toList();

            container.getChildren().add(languageDropdown(
                    lang, trackLevels, languages, langCourses, langExercises, langQuestions,
                    this.lastTestConfigs));
        }
        if (container.getChildren().isEmpty()) {
            container.getChildren().add(Ui.card(Ui.empty(
                    "Aucun niveau disponible pour vos langages.")));
        }

        setPage(Ui.page("Niveaux",
                "Sélectionnez un langage puis un niveau pour gérer ses cours, exercices, tests et paramètres.",
                null, container));
    }

    private VBox languageDropdown(LanguageInfo lang,
                                  List<TeacherLevelInfo> trackLevels,
                                  List<LanguageInfo> allLanguages,
                                  List<CourseItem> langCourses,
                                  List<ExerciseItem> langExercises,
                                  List<TeacherQuestion> langQuestions,
                                  Map<String, TestConfig> testConfigs) {
        String langKey = lang.code().toLowerCase();
        boolean expanded = expandedLanguages.contains(langKey);

        StackPane chevron = new StackPane(
                Icons.icon(expanded ? "chevron-down" : "chevron-right", 16, "#483A32"));
        Label summary = Ui.label(
                trackLevels.size() + " niveaux · " + langCourses.size() + " cours · "
                        + langExercises.size() + " ex. · " + langQuestions.size() + " QCM",
                "muted");
        HBox header = Ui.hbox(10,
                chevron,
                Ui.badge(lang.label(), "badge-moss"),
                Ui.label("Parcours " + lang.label(), "title-md"),
                Ui.grow(),
                summary);
        header.setCursor(Cursor.HAND);

        VBox levelsBox = Ui.vbox(10);
        levelsBox.setPadding(new Insets(10, 0, 0, 12));
        for (TeacherLevelInfo level : trackLevels) {
            List<CourseItem> levelCourses = langCourses.stream()
                    .filter(c -> c.level() == level.levelNumber())
                    .toList();
            List<ExerciseItem> levelExercises = langExercises.stream()
                    .filter(e -> e.level() == level.levelNumber())
                    .toList();
            List<TeacherQuestion> levelQuestions = langQuestions.stream()
                    .filter(q -> q.question().level() == level.levelNumber())
                    .toList();
            TestConfig cfg = testConfigs.getOrDefault(
                    langKey + ":" + level.levelNumber(), TestConfig.defaults());
            levelsBox.getChildren().add(levelDropdown(
                    level, allLanguages, levelCourses, levelExercises, levelQuestions, cfg));
        }
        levelsBox.setVisible(expanded);
        levelsBox.setManaged(expanded);

        header.setOnMouseClicked(e -> {
            boolean nowExpanded = !expandedLanguages.contains(langKey);
            if (nowExpanded) {
                expandedLanguages.add(langKey);
            } else {
                expandedLanguages.remove(langKey);
            }
            levelsBox.setVisible(nowExpanded);
            levelsBox.setManaged(nowExpanded);
            chevron.getChildren().setAll(
                    Icons.icon(nowExpanded ? "chevron-down" : "chevron-right", 16, "#483A32"));
        });

        VBox card = Ui.card(header, levelsBox);
        card.setSpacing(6);
        return card;
    }

    private VBox levelDropdown(TeacherLevelInfo level,
                               List<LanguageInfo> allLanguages,
                               List<CourseItem> levelCourses,
                               List<ExerciseItem> levelExercises,
                               List<TeacherQuestion> levelQuestions,
                               TestConfig testConfig) {
        String levelKey = level.trackCode().toLowerCase() + ":" + level.levelNumber();
        boolean expanded = expandedLevels.contains(levelKey);

        StackPane chevron = new StackPane(
                Icons.icon(expanded ? "chevron-down" : "chevron-right", 15, "#483A32"));
        Label statusBadge = level.ready()
                ? Ui.badge("Complet", "badge-prairie")
                : Ui.badge("À compléter", "badge-wheat");
        Label counts = Ui.label(
                levelCourses.size() + " cours · " + levelExercises.size()
                        + " ex. · " + levelQuestions.size() + " QCM",
                "muted");

        HBox header = Ui.hbox(8,
                chevron,
                Ui.badge(level.tag(), "badge-moss"),
                Ui.label(level.name(), "title-sm"),
                Ui.badge("Seuil " + level.passThreshold() + " %", "badge-muted"),
                Ui.grow(),
                counts,
                statusBadge);
        header.setCursor(Cursor.HAND);

        Button coursTab = Ui.button("Cours (" + levelCourses.size() + ")", "chip");
        Button exTab = Ui.button("Exercices (" + levelExercises.size() + ")", "chip");
        Button testsTab = Ui.button("Tests (" + levelQuestions.size() + ")", "chip");
        Button settingsTab = Ui.button("Paramètres", "chip");
        List<Button> tabs = List.of(coursTab, exTab, testsTab, settingsTab);
        HBox tabBar = Ui.hbox(8, coursTab, exTab, testsTab, settingsTab);

        VBox sectionContent = Ui.vbox(10);
        Runnable renderSection = () -> {
            String active = levelActiveSection.getOrDefault(levelKey, "COURS");
            switch (active) {
                case "EXERCICES" -> {
                    activateChip(tabs, exTab);
                    sectionContent.getChildren().setAll(
                            levelExercisesSection(level, allLanguages, levelExercises));
                }
                case "TESTS" -> {
                    activateChip(tabs, testsTab);
                    sectionContent.getChildren().setAll(
                            levelTestsSection(level, allLanguages, levelQuestions, testConfig));
                }
                case "SETTINGS" -> {
                    activateChip(tabs, settingsTab);
                    sectionContent.getChildren().setAll(levelSettingsSection(level));
                }
                default -> {
                    activateChip(tabs, coursTab);
                    sectionContent.getChildren().setAll(
                            levelCoursesSection(level, allLanguages, levelCourses, levelExercises));
                }
            }
        };

        coursTab.setOnAction(e -> { levelActiveSection.put(levelKey, "COURS"); renderSection.run(); });
        exTab.setOnAction(e -> { levelActiveSection.put(levelKey, "EXERCICES"); renderSection.run(); });
        testsTab.setOnAction(e -> { levelActiveSection.put(levelKey, "TESTS"); renderSection.run(); });
        settingsTab.setOnAction(e -> { levelActiveSection.put(levelKey, "SETTINGS"); renderSection.run(); });

        renderSection.run();

        VBox body = Ui.vbox(12, Ui.divider(), tabBar, sectionContent);
        body.setVisible(expanded);
        body.setManaged(expanded);

        header.setOnMouseClicked(e -> {
            boolean nowExpanded = !expandedLevels.contains(levelKey);
            if (nowExpanded) {
                expandedLevels.add(levelKey);
            } else {
                expandedLevels.remove(levelKey);
            }
            body.setVisible(nowExpanded);
            body.setManaged(nowExpanded);
            chevron.getChildren().setAll(
                    Icons.icon(nowExpanded ? "chevron-down" : "chevron-right", 15, "#483A32"));
        });

        VBox card = Ui.vbox(10, header, body);
        card.getStyleClass().add("card-sand");
        card.setMaxWidth(Double.MAX_VALUE);
        return card;
    }

    private Node levelCoursesSection(TeacherLevelInfo level, List<LanguageInfo> languages,
                                     List<CourseItem> courses, List<ExerciseItem> exercises) {
        HBox top = Ui.hbox(10,
                Ui.label("Cours du niveau " + level.levelNumber(), "title-sm"),
                Ui.grow(),
                Ui.smallSecondary("Nouveau cours", "plus",
                        () -> courseDialog(null, languages, level.trackCode(), level.levelNumber())));
        VBox box = Ui.vbox(10, top);
        if (courses.isEmpty()) {
            box.getChildren().add(Ui.muted("Aucun cours pour ce niveau."));
            return box;
        }
        for (CourseItem course : courses) {
            List<ExerciseItem> courseExercises = exercises.stream()
                    .filter(exercise -> course.id().equals(exercise.courseId()))
                    .toList();

            Label title = Ui.label(course.title(), "body");
            title.setStyle("-fx-font-weight: bold;");
            Label desc = Ui.wrapped(Ui.label(course.description(), "muted"));
            Button addExercise = Ui.smallSecondary("Ajouter un exercice", "plus",
                    () -> exerciseDialog(null, languages, course.track(), course.level(),
                            course.id()));
            Button edit = Ui.iconButton("edit", "Modifier le cours",
                    () -> courseDialog(course, languages));
            Button delete = Ui.iconButton("trash", "Supprimer le cours", () -> {
                if (Alerts.confirm(TeacherView.this, "Supprimer le cours",
                        "Supprimer « " + course.title() + " » et ses exercices ? "
                                + "Cette action est définitive.")) {
                    if (listener != null) {
                        listener.onDeleteCourse(course.id());
                    }
                }
            });
            VBox info = Ui.vbox(2, title, desc);
            HBox.setHgrow(info, Priority.ALWAYS);
            HBox row = Ui.hbox(10, info,
                    Ui.badge(courseExercises.size() + (courseExercises.size() > 1
                            ? " exercices" : " exercice"), "badge-muted"),
                    addExercise, edit, delete);

            VBox courseCard = Ui.vbox(8, row);
            if (courseExercises.isEmpty()) {
                courseCard.getChildren().add(Ui.muted("Aucun exercice lié à ce cours."));
            } else {
                VBox exerciseList = Ui.vbox(6);
                for (ExerciseItem exercise : courseExercises) {
                    Label exerciseTitle = Ui.label(exercise.title(), "body");
                    exerciseTitle.setStyle("-fx-font-weight: bold;");
                    Label exerciseDetail = Ui.wrapped(Ui.label(
                            exercise.difficulty() + " · " + exercise.description(), "muted"));
                    Button exerciseEdit = Ui.iconButton("edit", "Modifier l'exercice",
                            () -> exerciseDialog(exercise, languages));
                    Button exerciseDelete = Ui.iconButton("trash", "Supprimer l'exercice", () -> {
                        if (Alerts.confirm(TeacherView.this, "Supprimer l'exercice",
                                "Supprimer « " + exercise.title() + " » ? "
                                        + "Cette action est définitive.")) {
                            if (listener != null) {
                                listener.onDeleteExercise(exercise.id());
                            }
                        }
                    });
                    VBox exerciseInfo = Ui.vbox(2, exerciseTitle, exerciseDetail);
                    HBox.setHgrow(exerciseInfo, Priority.ALWAYS);
                    HBox exerciseRow = Ui.hbox(10, exerciseInfo, exerciseEdit, exerciseDelete);
                    exerciseRow.getStyleClass().add("card-sand");
                    exerciseRow.setPadding(new Insets(8, 12, 8, 12));
                    exerciseList.getChildren().add(exerciseRow);
                }
                courseCard.getChildren().add(exerciseList);
            }
            courseCard.getStyleClass().add("card-flat");
            courseCard.setPadding(new Insets(10, 14, 10, 14));
            box.getChildren().add(courseCard);
        }
        return box;
    }

    private Node levelExercisesSection(TeacherLevelInfo level, List<LanguageInfo> languages,
                                       List<ExerciseItem> exercises) {
        HBox top = Ui.hbox(10,
                Ui.label("Exercices du niveau " + level.levelNumber(), "title-sm"),
                Ui.grow(),
                Ui.smallSecondary("Nouvel exercice", "plus",
                        () -> exerciseDialog(null, languages, level.trackCode(), level.levelNumber())));
        VBox box = Ui.vbox(8, top);
        if (exercises.isEmpty()) {
            box.getChildren().add(Ui.muted("Aucun exercice pour ce niveau."));
            return box;
        }
        for (ExerciseItem exercise : exercises) {
            Label title = Ui.label(exercise.title(), "body");
            title.setStyle("-fx-font-weight: bold;");
            Label diff = Ui.badge(exercise.difficulty(), "badge-muted");
            Label detail = Ui.wrapped(Ui.label(
                    exercise.description() + " · Mot-clé : " + exercise.expectedKeyword(), "muted"));
            Button edit = Ui.iconButton("edit", "Modifier l'exercice",
                    () -> exerciseDialog(exercise, languages));
            Button delete = Ui.iconButton("trash", "Supprimer l'exercice", () -> {
                if (Alerts.confirm(TeacherView.this, "Supprimer l'exercice",
                        "Supprimer « " + exercise.title() + " » ? Cette action est définitive.")) {
                    if (listener != null) {
                        listener.onDeleteExercise(exercise.id());
                    }
                }
            });
            HBox titleRow = Ui.hbox(8, title, diff);
            if (exercise.courseId() != null) {
                titleRow.getChildren().add(Ui.badge("Cours", "badge-wheat"));
            }
            VBox info = Ui.vbox(3, titleRow, detail);
            HBox.setHgrow(info, Priority.ALWAYS);
            HBox row = Ui.hbox(10, info, edit, delete);
            row.getStyleClass().add("card-flat");
            row.setPadding(new Insets(10, 14, 10, 14));
            box.getChildren().add(row);
        }
        return box;
    }

    private Node levelTestsSection(TeacherLevelInfo level, List<LanguageInfo> languages,
                                   List<TeacherQuestion> questions, TestConfig config) {
        HBox top = Ui.hbox(10,
                Ui.label("Questions QCM du niveau " + level.levelNumber(), "title-sm"),
                Ui.grow(),
                Ui.smallSecondary("Nouvelle question", "plus",
                        () -> questionDialog(null, languages, level.trackCode(), level.levelNumber())));
        VBox box = Ui.vbox(8, testCriteriaCard(level, config), top);
        if (questions.isEmpty()) {
            box.getChildren().add(Ui.muted("Aucune question QCM pour ce niveau."));
            return box;
        }
        for (TeacherQuestion item : questions) {
            TestQuestion q = item.question();
            Label prompt = Ui.wrapped(Ui.label(q.prompt(), "body"));
            prompt.setStyle("-fx-font-weight: bold;");
            String answerText = q.correctIndex() >= 0 && q.correctIndex() < q.options().size()
                    ? (char) ('A' + q.correctIndex()) + ". " + q.options().get(q.correctIndex())
                    : "";
            Label answer = Ui.wrapped(Ui.label("Réponse : " + answerText, "muted"));
            Button edit = Ui.iconButton("edit", "Modifier la question",
                    () -> questionDialog(item, languages));
            Button delete = Ui.iconButton("trash", "Supprimer la question",
                    () -> confirmDeleteQuestion(item));
            VBox info = Ui.vbox(3, Ui.hbox(8, Ui.badge("Q" + (item.index() + 1), "badge-wheat"), prompt),
                    answer);
            HBox.setHgrow(info, Priority.ALWAYS);
            HBox row = Ui.hbox(10, info, edit, delete);
            row.getStyleClass().add("card-flat");
            row.setPadding(new Insets(10, 14, 10, 14));
            box.getChildren().add(row);
        }
        return box;
    }

    private Node testCriteriaCard(TeacherLevelInfo level, TestConfig config) {
        ComboBox<Integer> duration = choiceCombo(
                List.of(1, 2, 5, 10, 15, 20, 30, 45, 60, 90, 120), config.durationMinutes());
        ComboBox<Integer> threshold = choiceCombo(
                List.of(10, 20, 30, 40, 50, 60, 70, 75, 80, 90, 100), config.passThreshold());
        ComboBox<Integer> hearts = choiceCombo(
                List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10), config.maxHearts());
        ComboBox<Integer> refill = choiceCombo(
                List.of(1, 2, 3, 4, 6, 8, 12, 18, 24), config.heartRefillHours());

        VBox durationBox = Ui.formField("DURÉE (MINUTES)", duration);
        VBox thresholdBox = Ui.formField("SEUIL DE RÉUSSITE (%)", threshold);
        VBox heartsBox = Ui.formField("NOMBRE DE CŒURS", hearts);
        VBox refillBox = Ui.formField("RECHARGE D'UN CŒUR (HEURES)", refill);
        for (VBox field : List.of(durationBox, thresholdBox, heartsBox, refillBox)) {
            HBox.setHgrow(field, Priority.ALWAYS);
            field.setMaxWidth(Double.MAX_VALUE);
        }

        Button save = Ui.primary("Enregistrer les critères", "check", () -> {
            if (listener != null) {
                listener.onSaveTestConfig(level.trackCode(), level.levelNumber(),
                        duration.getValue(), threshold.getValue(),
                        hearts.getValue(), refill.getValue());
            }
        });

        VBox card = Ui.vbox(12,
                Ui.hbox(10, Icons.icon("sliders", 17, "#4A7C59"),
                        Ui.label("Critères du test", "title-sm"), Ui.grow(),
                        Ui.badge("Niveau " + level.levelNumber(), "badge-moss")),
                Ui.wrapped(Ui.label("Ces réglages s'appliquent au QCM de ce niveau : durée, "
                        + "seuil de réussite, cœurs disponibles et temps de recharge.", "muted")),
                Ui.hbox(12, durationBox, thresholdBox, heartsBox, refillBox),
                Ui.hbox(0, Ui.grow(), save));
        card.getStyleClass().add("card-flat");
        card.setPadding(new Insets(14));
        return card;
    }

    private ComboBox<Integer> choiceCombo(List<Integer> values, int value) {
        ComboBox<Integer> combo = new ComboBox<>();
        combo.getItems().setAll(values);
        if (!combo.getItems().contains(value)) {
            combo.getItems().add(value);
        }
        combo.setValue(value);
        combo.setMaxWidth(Double.MAX_VALUE);
        combo.getStyleClass().add("field");
        return combo;
    }

    private Node levelSettingsSection(TeacherLevelInfo level) {
        TextField titleField = new TextField(level.name());
        titleField.setPromptText("Ex. Découverte");
        titleField.getStyleClass().add("field");

        ComboBox<Integer> threshold = new ComboBox<>();
        threshold.getItems().setAll(50, 60, 70, 75, 80, 90);
        if (!threshold.getItems().contains(level.passThreshold())) {
            threshold.getItems().add(level.passThreshold());
        }
        threshold.setValue(level.passThreshold());
        threshold.setMaxWidth(Double.MAX_VALUE);
        threshold.getStyleClass().add("field");

        TextArea description = new TextArea(level.description());
        description.setPromptText("Objectifs et description du niveau");
        description.setPrefRowCount(2);
        description.setWrapText(true);

        VBox titleBox = Ui.formField("TITRE DU NIVEAU", titleField);
        HBox.setHgrow(titleBox, Priority.ALWAYS);
        VBox thresholdBox = Ui.formField("SEUIL DE RÉUSSITE (%)", threshold);
        thresholdBox.setMinWidth(190);
        HBox topFields = Ui.hbox(12, titleBox, thresholdBox);

        Button save = Ui.primary("Enregistrer les paramètres", "check", () -> {
            if (titleField.getText() == null || titleField.getText().isBlank()) {
                showError("Le titre du niveau est obligatoire.");
                return;
            }
            if (description.getText() == null || description.getText().isBlank()) {
                showError("La description du niveau est obligatoire.");
                return;
            }
            if (listener != null) {
                listener.onSaveLevelSettings(level.trackCode(), level.levelNumber(),
                        titleField.getText(), description.getText(), threshold.getValue());
            }
        });

        VBox box = Ui.vbox(12, topFields,
                Ui.formField("DESCRIPTION PÉDAGOGIQUE", description),
                Ui.hbox(0, Ui.grow(), save));
        box.getStyleClass().add("card-flat");
        box.setPadding(new Insets(14));
        return box;
    }

    private void activateChip(List<Button> chips, Button active) {
        for (Button chip : chips) {
            chip.getStyleClass().remove("chip-active");
        }
        if (!active.getStyleClass().contains("chip-active")) {
            active.getStyleClass().add("chip-active");
        }
    }

    /* ========================================================= EVALUATIONS */
    public void showEvaluations(List<TeacherQuestion> questions, List<LanguageInfo> languages) {
        FilteredList<TeacherQuestion> filteredQuestions = new FilteredList<>(
                FXCollections.observableArrayList(questions), question -> true);
        VBox list = Ui.vbox(12);

        ComboBox<String> questionLanguageFilter = new ComboBox<>();
        questionLanguageFilter.getItems().add("Tous les langages");
        questionLanguageFilter.getItems().addAll(languages.stream().map(LanguageInfo::label).toList());
        questionLanguageFilter.setValue("Tous les langages");
        questionLanguageFilter.setMaxWidth(Double.MAX_VALUE);
        questionLanguageFilter.setPrefWidth(180);
        questionLanguageFilter.getStyleClass().add("field");

        ComboBox<String> questionLevelFilter = new ComboBox<>();
        questionLevelFilter.getItems().addAll("Tous les niveaux", "1", "2", "3");
        questionLevelFilter.setValue("Tous les niveaux");
        questionLevelFilter.setMaxWidth(Double.MAX_VALUE);
        questionLevelFilter.setPrefWidth(180);
        questionLevelFilter.getStyleClass().add("field");

        TextField questionSearch = Ui.searchField("Rechercher une question ou une réponse…", query -> filteredQuestions
                .setPredicate(question -> matchesQuestionFilter(question, query,
                        questionLanguageFilter.getValue(), questionLevelFilter.getValue())));
        questionLanguageFilter.valueProperty().addListener((observable, oldValue, newValue) -> filteredQuestions
                .setPredicate(question -> matchesQuestionFilter(question, questionSearch.getText(), newValue,
                        questionLevelFilter.getValue())));
        questionLevelFilter.valueProperty().addListener((observable, oldValue, newValue) -> filteredQuestions
                .setPredicate(question -> matchesQuestionFilter(question, questionSearch.getText(),
                        questionLanguageFilter.getValue(), newValue)));
        filteredQuestions.setPredicate(question -> matchesQuestionFilter(question, questionSearch.getText(),
                questionLanguageFilter.getValue(), questionLevelFilter.getValue()));
        HBox filters = Ui.filterBar(questionSearch, questionLanguageFilter, questionLevelFilter);

        Runnable renderQuestions = () -> {
            list.getChildren().clear();
            if (filteredQuestions.isEmpty()) {
                list.getChildren().add(Ui.card(Ui.empty("Aucun test pour le moment. "
                        + "Créez votre première question.")));
            }
            for (TeacherQuestion item : filteredQuestions) {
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
        };
        renderQuestions.run();

        Button add = Ui.primary("Nouvelle question", "plus",
                () -> questionDialog(null, languages));
        setPage(Ui.page("Évaluations",
                "Créez, modifiez et supprimez les questions des tests.",
                add, filters, list));
    }

    private boolean matchesQuestionFilter(TeacherQuestion item, String query, String language, String level) {
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase();
        if (!normalizedQuery.isEmpty()) {
            StringBuilder haystack = new StringBuilder(item.question().prompt());
            for (String option : item.question().options()) {
                haystack.append(" ").append(option);
            }
            if (!haystack.toString().toLowerCase().contains(normalizedQuery)) {
                return false;
            }
        }
        if (language != null && !"Tous les langages".equals(language)) {
            String itemLanguage = item.track() == null ? "" : ProgrammingLanguages.label(item.track());
            if (itemLanguage == null || !itemLanguage.equalsIgnoreCase(language)) {
                return false;
            }
        }
        if (level != null && !"Tous les niveaux".equals(level)) {
            try {
                if (item.question().level() != Integer.parseInt(level)) {
                    return false;
                }
            } catch (NumberFormatException exception) {
                return false;
            }
        }
        return true;
    }

    private void questionDialog(TeacherQuestion existing, List<LanguageInfo> languages) {
        questionDialog(existing, languages, null, 1);
    }

    private void questionDialog(TeacherQuestion existing, List<LanguageInfo> languages,
                                String defaultTrack, int defaultLevel) {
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
        } else if (defaultTrack != null) {
            select(track, defaultTrack);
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
        questionLevel.setValue(existing == null ? defaultLevel : existing.question().level());
        questionLevel.setMaxWidth(Double.MAX_VALUE);
        questionLevel.getStyleClass().add("field");

        VBox form = Ui.vbox(12,
                Ui.formField("LANGAGE", track),
                Ui.formField("NIVEAU", questionLevel),
                Ui.formField("ÉNONCÉ", prompt),
                Ui.optionalFormField("INDICE", hint),
                Ui.formField("OPTION 1", optionFields.get(0)),
                Ui.formField("OPTION 2", optionFields.get(1)),
                Ui.formField("OPTION 3", optionFields.get(2)),
                Ui.formField("OPTION 4", optionFields.get(3)),
                Ui.formField("BONNE RÉPONSE (1 À 4)", correct));
        form.setPadding(new Insets(12, 4, 4, 4));
        form.setPrefWidth(520);

        dialog.getDialogPane().setContent(centeredContent(form));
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
            String trackCode = language.code();
            expandedLanguages.add(trackCode.toLowerCase());
            expandedLevels.add(trackCode.toLowerCase() + ":" + questionLevel.getValue());
            levelActiveSection.put(trackCode.toLowerCase() + ":" + questionLevel.getValue(), "TESTS");
            listener.onSaveQuestion(trackCode,
                    existing == null ? -1 : existing.index(),
                    questionLevel.getValue(), prompt.getText(), hint.getText(),
                    optionFields.stream().map(TextField::getText).toList(),
                    correct.getValue() - 1, null);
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
        FilteredList<ExerciseItem> filteredExercises = new FilteredList<>(
                FXCollections.observableArrayList(exercises), exercise -> true);
        table.setItems(filteredExercises);

        TextField exerciseSearch = new TextField();
        exerciseSearch.setPromptText("Rechercher un titre, une consigne ou un mot-clé…");
        exerciseSearch.getStyleClass().add("field");
        ComboBox<String> exerciseDifficultyFilter = new ComboBox<>();
        exerciseDifficultyFilter.getItems().addAll("Toutes les difficultés", "Facile", "Moyen", "Difficile");
        exerciseDifficultyFilter.setValue("Toutes les difficultés");
        exerciseDifficultyFilter.setMaxWidth(Double.MAX_VALUE);
        exerciseDifficultyFilter.setPrefWidth(200);
        exerciseDifficultyFilter.getStyleClass().add("field");

        ComboBox<String> exerciseLevelFilter = new ComboBox<>();
        exerciseLevelFilter.getItems().addAll("Tous les niveaux", "1", "2", "3");
        exerciseLevelFilter.setValue("Tous les niveaux");
        exerciseLevelFilter.setMaxWidth(Double.MAX_VALUE);
        exerciseLevelFilter.setPrefWidth(180);
        exerciseLevelFilter.getStyleClass().add("field");

        ComboBox<String> exerciseLanguageFilter = new ComboBox<>();
        exerciseLanguageFilter.getItems().add("Tous les langages");
        exerciseLanguageFilter.getItems().addAll(languages.stream().map(LanguageInfo::label).toList());
        exerciseLanguageFilter.setValue("Tous les langages");
        exerciseLanguageFilter.setMaxWidth(Double.MAX_VALUE);
        exerciseLanguageFilter.setPrefWidth(180);
        exerciseLanguageFilter.getStyleClass().add("field");

        exerciseSearch.textProperty().addListener((observable, oldValue, newValue) -> filteredExercises
                .setPredicate(exercise -> matchesExerciseFilter(exercise, newValue, exerciseLanguageFilter.getValue(), exerciseLevelFilter.getValue(), exerciseDifficultyFilter.getValue())));
        exerciseDifficultyFilter.valueProperty().addListener((observable, oldValue, newValue) -> filteredExercises
                .setPredicate(exercise -> matchesExerciseFilter(exercise, exerciseSearch.getText(), exerciseLanguageFilter.getValue(), exerciseLevelFilter.getValue(), newValue)));
        exerciseLevelFilter.valueProperty().addListener((observable, oldValue, newValue) -> filteredExercises
                .setPredicate(exercise -> matchesExerciseFilter(exercise, exerciseSearch.getText(), exerciseLanguageFilter.getValue(), newValue, exerciseDifficultyFilter.getValue())));
        exerciseLanguageFilter.valueProperty().addListener((observable, oldValue, newValue) -> filteredExercises
                .setPredicate(exercise -> matchesExerciseFilter(exercise, exerciseSearch.getText(), newValue, exerciseLevelFilter.getValue(), exerciseDifficultyFilter.getValue())));
        filteredExercises.setPredicate(exercise -> matchesExerciseFilter(exercise, exerciseSearch.getText(), exerciseLanguageFilter.getValue(), exerciseLevelFilter.getValue(), exerciseDifficultyFilter.getValue()));
        HBox filters = Ui.filterBar(exerciseSearch, exerciseLanguageFilter, exerciseLevelFilter,
                exerciseDifficultyFilter);

        Button add = Ui.primary("Nouvel exercice", "plus",
                () -> exerciseDialog(null, languages));
        VBox page = Ui.page("Exercices",
                "Créez, modifiez et supprimez les exercices de vos langages.",
                add, filters, table);
        page.setSpacing(16);
        setPage(page);
    }

    private boolean matchesExerciseFilter(ExerciseItem exercise, String query, String language,
                                         String level, String difficulty) {
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase();
        if (!normalizedQuery.isEmpty()) {
            String haystack = (exercise.title() + " " + exercise.description() + " "
                    + exercise.expectedKeyword() + " " + exercise.expectedOutput() + " "
                    + String.join(" ", exercise.hints())).toLowerCase();
            if (!haystack.contains(normalizedQuery)) {
                return false;
            }
        }
        if (language != null && !"Tous les langages".equals(language)) {
            String exerciseLanguage = exercise.track() == null ? "" : ProgrammingLanguages.label(exercise.track());
            if (exerciseLanguage == null || !exerciseLanguage.equalsIgnoreCase(language)) {
                return false;
            }
        }
        if (level != null && !"Tous les niveaux".equals(level)) {
            try {
                if (exercise.level() != Integer.parseInt(level)) {
                    return false;
                }
            } catch (NumberFormatException exception) {
                return false;
            }
        }
        if (difficulty != null && !"Toutes les difficultés".equals(difficulty)
                && exercise.difficulty() != null && !exercise.difficulty().equalsIgnoreCase(difficulty)) {
            return false;
        }
        return true;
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

        TableColumn<ExerciseItem, String> expected = new TableColumn<>("MOT-CLÉ / SORTIE");
        expected.setCellValueFactory(data -> new ReadOnlyStringWrapper(
                data.getValue().expectedKeyword()
                        + (data.getValue().expectedOutput() == null
                        || data.getValue().expectedOutput().isBlank() ? ""
                        : " → " + data.getValue().expectedOutput())));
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
        exerciseDialog(existing, languages, null, 1,
                existing == null ? null : existing.courseId());
    }

    private void exerciseDialog(ExerciseItem existing, List<LanguageInfo> languages,
                                String defaultTrack, int defaultLevel) {
        exerciseDialog(existing, languages, defaultTrack, defaultLevel, null);
    }

    private void exerciseDialog(ExerciseItem existing, List<LanguageInfo> languages,
                                String defaultTrack, int defaultLevel, String courseId) {
        boolean courseExercise = courseId != null && !courseId.isBlank();
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(existing == null ? "Nouvel exercice" : "Modifier l'exercice");
        dialog.setHeaderText(existing == null ? "Créer un exercice"
                : "Modifier « " + existing.title() + " »");
        styleDialog(dialog);

        ComboBox<LanguageInfo> track = languageCombo(languages);
        if (existing != null) {
            select(track, existing.track());
        } else if (defaultTrack != null) {
            select(track, defaultTrack);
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
        level.setValue(existing == null ? defaultLevel : existing.level());
        level.setMaxWidth(Double.MAX_VALUE);
        level.getStyleClass().add("field");
        if (courseExercise) {
            track.setDisable(true);
            level.setDisable(true);
        }

        ComboBox<String> difficulty = new ComboBox<>();
        difficulty.getItems().setAll("Facile", "Moyen", "Difficile");
        difficulty.setValue(existing == null || existing.difficulty() == null
                ? "Facile" : existing.difficulty());
        difficulty.setMaxWidth(Double.MAX_VALUE);
        difficulty.getStyleClass().add("field");

        TextField expected = new TextField(existing == null ? "" : existing.expectedKeyword());
        expected.setPromptText("Ex. System.out.println, print, console.log…");
        expected.getStyleClass().add("field");

        TextField expectedOutput = new TextField(existing == null ? "" : existing.expectedOutput());
        expectedOutput.setPromptText("Ex. Bonjour (facultatif mais recommandé)");
        expectedOutput.getStyleClass().add("field");

        TextArea hints = new TextArea(existing == null ? "" : String.join("\n", existing.hints()));
        hints.setPromptText("Un indice par ligne (facultatif)");
        hints.setPrefRowCount(3);
        hints.setWrapText(true);

        VBox form = Ui.vbox(12,
                Ui.formField("LANGAGE", track),
                Ui.formField("TITRE", title),
                Ui.formField("CONSIGNE", description),
                Ui.formField("NIVEAU", level),
                Ui.formField("DIFFICULTÉ", difficulty),
                Ui.formField("MOT-CLÉ ATTENDU DANS LE CODE", expected),
                Ui.formField("SORTIE ATTENDUE (OPTIONNEL)", expectedOutput),
                Ui.formField("INDICES (OPTIONNEL)", hints),
                Ui.banner("L'étudiant réussit si son code contient ce mot-clé "
                        + "hors commentaires. La sortie attendue et les indices l'aident "
                        + "à corriger sa solution.", true));
        if (courseExercise) {
            form.getChildren().add(0, Ui.banner(
                    "Cet exercice sera ajouté au cours sélectionné.", true));
        }
        form.setPadding(new Insets(12, 4, 4, 4));
        form.setPrefWidth(480);

        dialog.getDialogPane().setContent(centeredContent(form));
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
            String trackCode = language.code();
            String linkedCourse = courseExercise ? courseId
                    : (existing == null ? null : existing.courseId());
            expandedLanguages.add(trackCode.toLowerCase());
            expandedLevels.add(trackCode.toLowerCase() + ":" + level.getValue());
            levelActiveSection.put(trackCode.toLowerCase() + ":" + level.getValue(),
                    linkedCourse != null ? "COURS" : "EXERCICES");
            listener.onSaveExercise(existing == null ? null : existing.id(),
                    trackCode, level.getValue(), title.getText(), description.getText(),
                    difficulty.getValue(), expected.getText(), expectedOutput.getText(),
                    hints.getText() == null ? List.of() : hints.getText().lines()
                            .filter(line -> !line.isBlank()).toList(),
                    linkedCourse);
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
        FilteredList<StudentOverview> filteredStudents = new FilteredList<>(
                FXCollections.observableArrayList(students), student -> true);
        table.setItems(filteredStudents);

        ComboBox<String> studentLanguageFilter = new ComboBox<>();
        studentLanguageFilter.getItems().add("Tous les langages");
        studentLanguageFilter.getItems().addAll(languagesForFilter(students));
        studentLanguageFilter.setValue("Tous les langages");
        studentLanguageFilter.setMaxWidth(Double.MAX_VALUE);
        studentLanguageFilter.setPrefWidth(180);
        studentLanguageFilter.getStyleClass().add("field");
        TextField studentSearch = Ui.searchField("Rechercher un nom ou un identifiant…", query -> filteredStudents
                .setPredicate(student -> matchesStudentFilter(student, query, studentLanguageFilter.getValue())));
        studentLanguageFilter.valueProperty().addListener((observable, oldValue, newValue) -> filteredStudents
                .setPredicate(student -> matchesStudentFilter(student, studentSearch.getText(), newValue)));
        filteredStudents.setPredicate(student -> matchesStudentFilter(student, studentSearch.getText(), studentLanguageFilter.getValue()));
        HBox filters = Ui.filterBar(studentSearch, studentLanguageFilter);

        setPage(Ui.page("Suivi des apprenants",
                "La progression et la dernière activité des étudiants abonnés à votre offre.",
                null, filters, table));
    }

    private List<String> languagesForFilter(List<StudentOverview> students) {
        List<String> labels = new ArrayList<>();
        for (StudentOverview student : students) {
            if (student.track() != null && labels.stream().noneMatch(label -> label.equalsIgnoreCase(
                    ProgrammingLanguages.label(student.track())))) {
                labels.add(ProgrammingLanguages.label(student.track()));
            }
        }
        return labels;
    }

    private boolean matchesStudentFilter(StudentOverview student, String query, String language) {
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase();
        if (!normalizedQuery.isEmpty()) {
            String haystack = (student.name() + " " + student.username() + " " + student.track()
                    + " " + student.lastActivity()).toLowerCase();
            if (!haystack.contains(normalizedQuery)) {
                return false;
            }
        }
        if (language != null && !"Tous les langages".equals(language)) {
            String studentLanguage = student.track() == null ? "" : ProgrammingLanguages.label(student.track());
            if (studentLanguage == null || !studentLanguage.equalsIgnoreCase(language)) {
                return false;
            }
        }
        return true;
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
        VBox priceField = Ui.formField("PRIX (DA)", price);
        Ui.setRequired(priceField, !profile.freeSubscription());

        group.selectedToggleProperty().addListener((observable, oldValue, newValue) -> {
            boolean freeSelected = newValue == free;
            price.setDisable(freeSelected);
            Ui.setRequired(priceField, !freeSelected);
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
                priceField,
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
            Window owner = getScene().getWindow();
            if (owner != null) {
                dialog.initOwner(owner);
                dialog.setOnShown(event -> {
                    clampDialogToScreen(dialog, owner);
                    centerDialog(dialog, owner);
                });
            }
        }
        dialog.setResizable(true);
        dialog.getDialogPane().getStyleClass().add("app-dialog");
    }

    /**
     * Wraps a dialog form in a scroll pane capped to the screen height so the
     * action buttons always stay visible on smaller displays.
     */
    private StackPane centeredContent(Node content) {
        return Ui.dialogContent(content);
    }

    /** Keeps a dialog fully inside the visible screen area. */
    private static void clampDialogToScreen(Dialog<?> dialog, Window owner) {
        List<Screen> screens = Screen.getScreensForRectangle(
                owner.getX(), owner.getY(), owner.getWidth(), owner.getHeight());
        Screen screen = screens.isEmpty() ? Screen.getPrimary() : screens.get(0);
        Rectangle2D bounds = screen.getVisualBounds();
        double maxWidth = Math.max(320, bounds.getWidth() - 48);
        double maxHeight = Math.max(280, bounds.getHeight() - 48);
        dialog.setWidth(Math.min(dialog.getWidth(), maxWidth));
        dialog.setHeight(Math.min(dialog.getHeight(), maxHeight));
    }

    /** Centers a dialog on its owner window and keeps it inside the screen. */
    private static void centerDialog(Dialog<?> dialog, Window owner) {
        double width = dialog.getWidth();
        double height = dialog.getHeight();
        double x = owner.getX() + (owner.getWidth() - width) / 2;
        double y = owner.getY() + (owner.getHeight() - height) / 2;

        List<Screen> screens = Screen.getScreensForRectangle(
                owner.getX(), owner.getY(), owner.getWidth(), owner.getHeight());
        Screen screen = screens.isEmpty() ? Screen.getPrimary() : screens.get(0);
        Rectangle2D bounds = screen.getVisualBounds();
        x = Math.max(bounds.getMinX(), Math.min(x, bounds.getMaxX() - width));
        y = Math.max(bounds.getMinY(), Math.min(y, bounds.getMaxY() - height));

        dialog.setX(x);
        dialog.setY(y);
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
