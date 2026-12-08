package view;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.RadioButton;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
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
import javafx.util.StringConverter;
import model.ActivityInfo;
import model.CourseInfo;
import model.DraftStore;
import model.ExerciseInfo;
import model.LanguageInfo;
import model.LevelInfo;
import model.LevelTestInfo;
import model.NextStep;
import model.ProfileInfo;
import model.ProgrammingLanguages;
import model.ProgressInfo;
import model.ReviewEntry;
import model.SectionStore;
import model.Subscription;
import model.TeacherAccount;
import model.StreakDay;
import model.StreakInfo;
import model.StudentProgress;
import model.StudentSummary;
import model.StudentTexts;
import model.TestAnswer;
import model.TestConfig;
import model.TestQuestion;
import model.TestResult;
import view.components.Alerts;
import view.components.HeartsBar;
import view.components.Icons;
import view.components.Theme;
import view.components.TopBar;
import view.components.Ui;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Student dashboard: home, courses, exercises, tests, progress and profile.
 * The view only renders data and raises events for {@code StudentController}.
 */
public class StudentView extends BorderPane {

    public interface Listener {
        void onNavigate(String page);

        void onLogout();

        void onOpenCourse(CourseInfo course);

        void onOpenCourseById(String courseId);

        void onCompleteCourse(CourseInfo course);

        void onOpenExercise(ExerciseInfo exercise);

        void onSubmitExercise(ExerciseInfo exercise, String code);

        void onOpenNextStep(NextStep step);

        void onOpenReview();

        void onReviewAnswer(ReviewEntry entry, int selectedIndex);

        void onOpenTest(int level);

        void onSubmitTest(int level, List<Integer> selectedOptions, boolean timedOut);

        void onSaveProfile(String name, String language, String track);

        void onSubscribe(String teacherUsername, String languageCode);

        void onUnsubscribe();
    }

    private final TopBar topBar;
    private final StudentTexts texts;
    private final boolean english;
    private final String trackLabel;
    private final String username;
    private Listener listener;
    private int hearts = StudentProgress.MAX_HEARTS;
    private int maxHearts = StudentProgress.MAX_HEARTS;
    private long heartsRemainingMs;
    private HeartsBar heartsBar;
    private List<CourseInfo> currentCourses = new ArrayList<>();
    private List<ExerciseInfo> currentExercises = new ArrayList<>();
    private CourseInfo currentCourseDetail;
    private boolean currentCourseCompleted;
    private List<ExerciseInfo> currentCourseExercises = new ArrayList<>();
    private int currentLevel = 1;

    /* ----------------------------------------------------------- quiz state */
    private Timeline quizTimer;
    private int quizLevel;
    private TestConfig quizConfig = TestConfig.defaults();
    private List<TestQuestion> quizQuestions = List.of();
    private List<Integer> quizAnswers = new ArrayList<>();
    private int quizIndex;
    private boolean quizFinished;
    private long quizSecondsLeft;
    private Label quizCounter;
    private Label quizRemaining;
    private Label quizTimerLabel;
    private ProgressBar quizProgress;
    private VBox quizQuestionBox;
    private Button quizPrev;
    private Button quizNext;
    private Button quizSubmit;

    public StudentView() {
        this("fr", "Java");
    }

    public StudentView(String language) {
        this(language, "Java");
    }

    public StudentView(String language, String trackLabel) {
        this(null, language, trackLabel);
    }

    public StudentView(String username, String language, String trackLabel) {
        this.username = username;
        this.texts = StudentTexts.forLanguage(language);
        this.english = "en".equals(language);
        this.trackLabel = trackLabel == null || trackLabel.isBlank() ? "Java" : trackLabel;

        getStyleClass().add("app-bg");
        topBar = new TopBar(texts.roleLabel(),
                new String[]{"Accueil", "Mes cours", "Exercices", "Tests",
                        "Ma progression", "Mon profil"},
                new String[]{texts.navHome(), texts.navCourses(), texts.navExercises(),
                        texts.navTests(), texts.navProgress(), texts.navProfile()},
                new String[]{"home", "book", "code", "check", "chart", "user"},
                texts.brandTagline(), texts.logout(), this::requestNavigate, this::requestLogout);
        setTop(topBar);
        getChildren().add(0, Ui.codeDecorations());
    }

    private String tr(String fr, String en) {
        return english ? en : fr;
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void setSelectedPage(String page) {
        topBar.setSelected(page);
    }

    /* ================================================================ HOME */
    public void showHome(StudentSummary summary, boolean subscribed) {
        Label greeting = Ui.label(summary.greeting(), "title-xl");
        greeting.setWrapText(true);
        Label subtitle = Ui.label(summary.subtitle(), "muted");
        subtitle.setWrapText(true);

        Label levelBadge = Ui.badge(texts.levelCurrent() + " · " + summary.currentLevel(), "badge-wheat");
        levelBadge.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
        ProgressBar bar = Ui.progress(summary.globalProgress());
        Ui.fillWidth(bar);
        HBox identity = Ui.hbox(14, levelBadge, bar);

        HBox header = Ui.hbox(18, Ui.vbox(4, greeting, subtitle), Ui.grow(), identity);

        VBox hero = hero(summary);

        VBox activities = Ui.card(
                Ui.hbox(10, Icons.icon("activity", 17, "#4A7C59"),
                        Ui.label(texts.activitiesTitle(), "title-sm")),
                Ui.divider());
        if (summary.activities().isEmpty()) {
            activities.getChildren().add(Ui.empty(tr(
                    "Aucune activité pour le moment. Commencez un cours pour démarrer votre série !",
                    "No activity yet. Start a course to begin your streak!")));
        } else {
            for (ActivityInfo activity : summary.activities()) {
                activities.getChildren().add(Ui.activityRow(activity));
            }
        }
        HBox.setHgrow(activities, Priority.ALWAYS);

        VBox streak = streakCard(summary.streak());

        HBox bottom = Ui.hbox(16, activities, streak);
        HBox.setHgrow(activities, Priority.ALWAYS);
        streak.setMinWidth(300);
        streak.setPrefWidth(320);

        VBox page = Ui.page(null, null, null, header, hero);
        if (summary.nextStep() != null) {
            page.getChildren().add(nextStepCard(summary.nextStep()));
        }
        page.getChildren().add(bottom);
        page.setSpacing(18);
        page.setPadding(new Insets(0, 34, 34, 34));
        if (!subscribed) {
            VBox notice = Ui.card(
                    Ui.hbox(10, Icons.icon("lock", 17, "#4A7C59"),
                            Ui.label(tr("Abonnement requis", "Subscription required"), "title-sm")),
                    Ui.wrapped(Ui.label(tr(
                            "Abonnez-vous à un enseignant depuis « Mon profil » pour débloquer les cours, exercices et tests.",
                            "Subscribe to a teacher from \"My profile\" to unlock courses, exercises and tests."),
                            "body")),
                    Ui.primary(tr("Choisir un enseignant", "Choose a teacher"), "star",
                            () -> requestNavigate("Mon profil")));
            page.getChildren().add(page.getChildren().indexOf(hero), notice);
        }
        setPage(page);
    }

    private VBox nextStepCard(NextStep step) {
        boolean review = NextStep.REVIEW.equals(step.kind());
        Label eyebrow = Ui.label(tr("PROCHAINE ÉTAPE", "NEXT STEP"), "eyebrow");
        HBox header = Ui.hbox(10,
                Icons.icon(review ? "star" : "arrow-right", 18, "#4A7C59"),
                eyebrow, Ui.grow());
        if (review) {
            header.getChildren().add(Ui.badge(tr("Révisions", "Reviews"), "badge-wheat"));
        }
        Label title = Ui.label(step.title(), "title-md");
        Label subtitle = Ui.label(step.subtitle(), "muted");
        subtitle.setWrapText(true);
        Button action = Ui.primary(step.actionLabel(), review ? "star" : "arrow-right",
                () -> requestNextStep(step));
        VBox card = Ui.card(header, title, subtitle, action);
        card.getStyleClass().add("card-wheat");
        return card;
    }

    private void requestNextStep(NextStep step) {
        if (listener != null) {
            listener.onOpenNextStep(step);
        }
    }

    private VBox hero(StudentSummary summary) {
        Label eyebrow = Ui.label(summary.eyebrow(), "on-dark-eyebrow");
        Label title = Ui.label(summary.heroTitle(), "hero-title");
        title.setWrapText(true);
        Label sub = Ui.label(summary.heroSubtitle(), "hero-sub");
        sub.setWrapText(true);
        sub.setMaxWidth(480);

        Button start = Ui.primary(texts.startNow(), "play",
                () -> requestNavigate("Mes cours"));
        start.setStyle("-fx-background-color: -wheat; -fx-text-fill: -coffee;");

        VBox left = Ui.vbox(12, eyebrow, title, sub, start);
        left.setMaxWidth(560);

        VBox code = Ui.vbox(5,
                Ui.hbox(6, dot(Theme.WHEAT), dot(Theme.PRAIRIE), dot(Theme.SAND_DEEP)),
                Ui.label("// votre parcours", "code-line"),
                Ui.label("track = \"" + trackLabel + "\";", "code-accent"),
                Ui.label("niveau = " + summary.globalProgress() + ";", "code-line"),
                Ui.label("while (curieux) {", "code-line"),
                Ui.label("    apprendre();", "code-warm"),
                Ui.label("    progresser();", "code-line"),
                Ui.label("}", "code-line"));
        code.getStyleClass().add("code-window");
        code.setMinWidth(300);
        code.setPrefWidth(330);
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

    private Circle dot(Color color) {
        return new Circle(4, color);
    }

    private VBox levelCard(LevelInfo level) {
        HBox top = Ui.hbox(8,
                Ui.badge(level.level(), "badge-moss"),
                Ui.grow(),
                level.unlocked()
                        ? Ui.badge(level.status(), "badge-prairie")
                        : Ui.badge(level.status(), "badge-muted"));

        Label name = Ui.label(level.name(), "title-md");
        Label desc = Ui.label(level.description(), "muted");
        desc.setWrapText(true);
        desc.setMinHeight(42);

        Node action;
        if (level.unlocked()) {
            action = Ui.secondary(texts.openCourse(), "arrow-right",
                    () -> requestNavigate("Mes cours"));
            ((Button) action).setMaxWidth(Double.MAX_VALUE);
        } else {
            HBox locked = Ui.hbox(7, Icons.icon("lock", 14, "#6E5F53"),
                    Ui.label(texts.locked(), "muted"));
            locked.setStyle("-fx-background-color: -sand-soft; -fx-background-radius: 10; -fx-padding: 9 12;");
            locked.setMaxWidth(Double.MAX_VALUE);
            action = locked;
        }

        VBox card = Ui.vbox(10, top, name, desc, Ui.grow(), action);
        card.getStyleClass().add(level.unlocked() ? "card" : "card-sand");
        card.setMaxWidth(Double.MAX_VALUE);
        card.setMinHeight(200);
        return card;
    }

    private Text decorText(String symbol, double opacity) {
        Text t = new Text(symbol);
        t.setFill(Color.rgb(255, 255, 255, opacity));
        t.setFont(Font.font("Consolas", FontWeight.BOLD, 96));
        return t;
    }

    private VBox streakCard(StreakInfo streak) {
        Label title = Ui.label(streak.title(), "title-sm");
        Label days = Ui.label(streak.currentDays() + " " + texts.daysUnit(), "title-lg");
        days.setStyle("-fx-text-fill: -moss; -fx-font-size: 28px;");
        Label message = Ui.label(streak.message(), "muted");
        message.setWrapText(true);

        HBox week = Ui.hbox(8);
        for (StreakDay day : streak.week()) {
            Circle circle = new Circle(15);
            circle.getStyleClass().add(day.completed() ? "streak-done"
                    : day.today() ? "streak-today" : "streak-idle");
            Label letter = Ui.label(day.label(), "body");
            letter.getStyleClass().add(day.completed() ? "streak-letter-on"
                    : day.today() ? "streak-letter-today" : "streak-letter");
            StackPane marker = new StackPane(circle, letter);
            VBox item = Ui.vbox(5, marker, Ui.label(day.label(), "muted-soft"));
            item.setAlignment(Pos.CENTER);
            item.setStyle("-fx-font-size: 9px;");
            HBox.setHgrow(item, Priority.ALWAYS);
            week.getChildren().add(item);
        }

        Label record = Ui.label(texts.recordLabel() + " : " + streak.bestDays()
                + " " + texts.daysUnit(), "muted-soft");
        record.setStyle("-fx-font-size: 10px;");

        VBox card = Ui.vbox(10,
                Ui.hbox(8, Icons.icon("flame", 17, "#E5A93C"), title),
                days, message, Ui.divider(), week, record);
        card.getStyleClass().add("card-wheat");
        return card;
    }

    /* ============================================================= COURSES */
    public void showCourses(List<CourseInfo> courses, int currentLevel) {
        this.currentLevel = currentLevel;
        currentCourses = new ArrayList<>(courses);
        currentCourses.sort(Comparator.comparingInt(CourseInfo::level));

        ComboBox<String> courseLevelFilter = new ComboBox<>();
        courseLevelFilter.getItems().addAll("Tous les niveaux", "1", "2", "3");
        courseLevelFilter.setValue("Tous les niveaux");
        courseLevelFilter.setMaxWidth(Double.MAX_VALUE);
        courseLevelFilter.setPrefWidth(180);
        courseLevelFilter.getStyleClass().add("field");

        HBox filters = Ui.filterBar();
        TextField courseSearch = Ui.searchField("Rechercher un titre ou une description…", query -> {
        });
        Runnable renderCourses = () -> {
            List<CourseInfo> visibleCourses = currentCourses.stream()
                    .filter(course -> matchesStudentCourseFilter(course, courseSearch.getText(),
                            courseLevelFilter.getValue()))
                    .toList();
            VBox newList = Ui.vbox(12);
            newList.getChildren().add(filters);
            if (visibleCourses.isEmpty()) {
                newList.getChildren().add(Ui.card(Ui.empty(tr(
                        "Aucun cours n'est disponible pour " + trackLabel + " pour le moment.",
                        "No courses are available for " + trackLabel + " yet."))));
            } else {
                int maxLevel = visibleCourses.stream().mapToInt(CourseInfo::level).max().orElse(3);
                for (int level = 1; level <= Math.max(3, maxLevel); level++) {
                    int lvl = level;
                    List<CourseInfo> levelCourses = visibleCourses.stream()
                            .filter(c -> c.level() == lvl).toList();
                    if (levelCourses.isEmpty()) {
                        continue;
                    }
                    newList.getChildren().add(Ui.label(tr("Niveau ", "Level ") + level, "title-md"));
                    for (CourseInfo course : levelCourses) {
                        Label title = Ui.label(course.title(), "title-sm");
                        Label desc = Ui.label(course.description(), "muted");
                        desc.setWrapText(true);
                        VBox texts = Ui.vbox(4, title, desc);

                        Button open = course.level() > currentLevel
                                ? Ui.secondary(this.texts.locked(), "lock", () -> {
                                })
                                : Ui.secondary(tr("Ouvrir", "Open"), "arrow-right", () -> openCourse(course));
                        if (course.level() > currentLevel) {
                            open.setDisable(true);
                        }
                        open.getStyleClass().add("small-button");

                        HBox row = Ui.hbox(14, texts, Ui.grow(),
                                Ui.badge(tr("Niveau ", "Level ") + course.level(), "badge-wheat"),
                                Ui.toneBadge(course.state(), course.tone()), open);
                        row.getStyleClass().add("card-flat");
                        newList.getChildren().add(row);
                    }
                }
            }
            VBox page = Ui.page(texts.navCourses(),
                    tr("Votre parcours " + trackLabel + ", du premier pas aux concepts avancés.",
                            "Your " + trackLabel + " path, from first steps to advanced concepts."),
                    null, newList);
            setPage(page);
        };
        courseLevelFilter.valueProperty().addListener((observable, oldValue, newValue) -> renderCourses.run());
        courseSearch.textProperty().addListener((observable, oldValue, newValue) -> renderCourses.run());
        filters.getChildren().addAll(courseSearch, courseLevelFilter);
        renderCourses.run();
    }

    private VBox courseContent(CourseInfo course, String content) {
        String courseKey = course.id() == null || course.id().isBlank()
                ? course.title() : course.id();
        List<String> blocks = new ArrayList<>();
        for (String block : content.split("\\R\\s*\\R")) {
            String text = block.trim();
            if (!text.isEmpty()) {
                blocks.add(text);
            }
        }

        VBox container = Ui.vbox(10);
        // The first block of seeded lessons is a plain title, not a section.
        if (!blocks.isEmpty() && isLessonTitle(blocks.get(0))) {
            String title = blocks.remove(0).replaceFirst("^#+\\s*", "");
            Label titleLabel = Ui.label(title, "title-sm");
            titleLabel.setWrapText(true);
            container.getChildren().add(titleLabel);
        }

        Label summary = Ui.label("", "muted");
        VBox list = Ui.vbox(10);
        Runnable updateSummary = () -> {
            int done = 0;
            for (int i = 0; i < blocks.size(); i++) {
                if (SectionStore.isDone(username, trackLabel, courseKey, i)) {
                    done++;
                }
            }
            summary.setText(tr(done + " / " + blocks.size()
                            + (blocks.size() > 1 ? " sections comprises" : " section comprise"),
                    done + " / " + blocks.size()
                            + (blocks.size() > 1 ? " sections understood" : " section understood")));
        };

        for (int i = 0; i < blocks.size(); i++) {
            int index = i;
            String text = blocks.get(i);
            boolean heading = text.startsWith("#");
            if (heading) {
                text = text.replaceFirst("^#+\\s*", "");
            }
            Label body = Ui.label(text, heading ? "title-sm" : "body");
            body.setWrapText(true);

            CheckBox understood = new CheckBox(tr("J'ai compris cette section",
                    "I understand this section"));
            understood.setSelected(SectionStore.isDone(username, trackLabel, courseKey, index));
            understood.selectedProperty().addListener((observable, oldValue, newValue) -> {
                SectionStore.setDone(username, trackLabel, courseKey, index, newValue);
                updateSummary.run();
            });

            VBox card = Ui.vbox(8,
                    Ui.hbox(8, Ui.badge(tr("Section ", "Section ") + (index + 1), "badge-muted"),
                            Ui.grow(), understood),
                    body);
            card.getStyleClass().add("card-flat");
            card.setPadding(new Insets(12, 14, 12, 14));
            list.getChildren().add(card);
        }
        if (!blocks.isEmpty()) {
            updateSummary.run();
            container.getChildren().addAll(summary, list);
        }
        return container;
    }

    /** A short single line with no bullet or code marker is treated as the lesson title. */
    private boolean isLessonTitle(String block) {
        return !block.contains("\n") && block.length() <= 90
                && !block.startsWith("-");
    }

    private boolean matchesStudentCourseFilter(CourseInfo course, String query, String level) {
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase();
        if (!normalizedQuery.isEmpty()) {
            String haystack = (course.title() + " " + course.description()).toLowerCase();
            if (!haystack.contains(normalizedQuery)) {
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

    public void showCourseDetail(CourseInfo course, boolean completed,
                                 List<ExerciseInfo> exercises) {
        this.currentCourseDetail = course;
        this.currentCourseCompleted = completed;
        this.currentCourseExercises = exercises == null
                ? new ArrayList<>() : new ArrayList<>(exercises);

        Button back = Ui.secondary(texts.navCourses(), "arrow-left",
                () -> requestNavigate("Mes cours"));

        Label title = Ui.label(course.title(), "title-xl");
        title.setWrapText(true);
        Label desc = Ui.label(course.description(), "body");
        desc.setWrapText(true);

        VBox content = Ui.vbox(14,
                Ui.hbox(8, Ui.badge("Cours", "badge-moss"),
                        Ui.badge("Niveau " + course.level(), "badge-wheat"),
                        Ui.toneBadge(course.state(), course.tone())),
                title, desc, Ui.divider());
        if (course.content() != null && !course.content().isBlank()) {
            content.getChildren().add(Ui.vbox(6,
                    Ui.label(tr("Contenu", "Content"), "field-label"),
                    courseContent(course, course.content())));
        }

        VBox courseExercises = Ui.vbox(8);
        if (currentCourseExercises.isEmpty()) {
            courseExercises.getChildren().add(Ui.muted(tr(
                    "Aucun exercice n'est encore lié à ce cours.",
                    "No exercise is attached to this course yet.")));
        } else {
            for (ExerciseInfo exercise : currentCourseExercises) {
                Label exerciseTitle = Ui.label(exercise.title(), "title-sm");
                Label exerciseDesc = Ui.label(exercise.description(), "muted");
                exerciseDesc.setWrapText(true);
                Button open = Ui.secondary(tr("Ouvrir", "Open"), "arrow-right",
                        () -> openExercise(exercise));
                open.getStyleClass().add("small-button");

                HBox row = Ui.hbox(12,
                        Ui.vbox(3, exerciseTitle, exerciseDesc), Ui.grow(),
                        Ui.toneBadge(exercise.difficulty(), exercise.tone()),
                        exercise.completed()
                                ? Ui.badge(texts.levelDone(), "badge-prairie")
                                : Ui.badge(tr("À faire", "To do"), "badge-muted"),
                        open);
                row.getStyleClass().add("card-flat");
                row.setPadding(new Insets(10, 12, 10, 12));
                courseExercises.getChildren().add(row);
            }
        }
        content.getChildren().add(Ui.vbox(6,
                Ui.label(tr("Exercices du cours", "Course exercises"), "field-label"),
                courseExercises));

        if (completed) {
            content.getChildren().add(Ui.banner(tr(
                    "Vous avez déjà terminé ce cours. Vous pouvez le revoir à tout moment.",
                    "You have already completed this course. You can review it anytime."), true));
        } else {
            Button complete = Ui.primary(tr("Terminer ce cours", "Complete this course"), "check",
                    () -> completeCourse(course));
            complete.setMaxWidth(Double.MAX_VALUE);
            content.getChildren().add(complete);
        }

        VBox card = new VBox(content);
        card.getStyleClass().add("card");
        card.setMaxWidth(760);

        VBox page = Ui.page(null, null, back, card);
        page.setAlignment(Pos.TOP_CENTER);
        page.setPadding(new Insets(28, 34, 34, 34));
        setPage(page);
    }

    /* ========================================================== EXERCISES */
    public void showExercises(List<ExerciseInfo> exercises, int currentLevel) {
        this.currentLevel = currentLevel;
        currentExercises = new ArrayList<>(exercises);
        currentExercises.sort(Comparator.comparingInt(ExerciseInfo::level));
        ComboBox<String> exerciseLevelFilter = new ComboBox<>();
        exerciseLevelFilter.getItems().addAll("Tous les niveaux", "1", "2", "3");
        exerciseLevelFilter.setValue("Tous les niveaux");
        exerciseLevelFilter.setMaxWidth(Double.MAX_VALUE);
        exerciseLevelFilter.setPrefWidth(180);
        exerciseLevelFilter.getStyleClass().add("field");

        ComboBox<String> exerciseDifficultyFilter = new ComboBox<>();
        exerciseDifficultyFilter.getItems().addAll("Toutes les difficultés", "Facile", "Moyen", "Difficile");
        exerciseDifficultyFilter.setValue("Toutes les difficultés");
        exerciseDifficultyFilter.setMaxWidth(Double.MAX_VALUE);
        exerciseDifficultyFilter.setPrefWidth(200);
        exerciseDifficultyFilter.getStyleClass().add("field");

        HBox filters = Ui.filterBar();
        TextField exerciseSearch = Ui.searchField("Rechercher un titre, une consigne ou un mot-clé…", query -> {
        });
        Runnable renderExercises = () -> {
            List<ExerciseInfo> visibleExercises = currentExercises.stream()
                    .filter(exercise -> matchesStudentExerciseFilter(exercise, exerciseSearch.getText(),
                            exerciseLevelFilter.getValue(), exerciseDifficultyFilter.getValue()))
                    .toList();
            VBox newList = Ui.vbox(12);
            newList.getChildren().add(filters);
            if (visibleExercises.isEmpty()) {
                newList.getChildren().add(Ui.card(Ui.empty(tr(
                        "Aucun exercice n'est disponible pour " + trackLabel + " pour le moment.",
                        "No exercises are available for " + trackLabel + " yet."))));
            } else {
                int maxLevel = visibleExercises.stream().mapToInt(ExerciseInfo::level).max().orElse(3);
                for (int level = 1; level <= Math.max(3, maxLevel); level++) {
                    int lvl = level;
                    List<ExerciseInfo> levelExercises = visibleExercises.stream()
                            .filter(e -> e.level() == lvl).toList();
                    if (levelExercises.isEmpty()) {
                        continue;
                    }
                    newList.getChildren().add(Ui.label(tr("Niveau ", "Level ") + level, "title-md"));
                    for (ExerciseInfo exercise : levelExercises) {
                        Label title = Ui.label(exercise.title(), "title-sm");
                        Label desc = Ui.label(exercise.description(), "muted");
                        desc.setWrapText(true);
                        VBox texts = Ui.vbox(4, title, desc);
                        Button open = exercise.level() > currentLevel
                                ? Ui.secondary(this.texts.locked(), "lock", () -> {
                                })
                                : Ui.secondary(tr("Ouvrir", "Open"), "arrow-right", () -> openExercise(exercise));
                        if (exercise.level() > currentLevel) {
                            open.setDisable(true);
                        }
                        open.getStyleClass().add("small-button");

                        HBox row = Ui.hbox(14, texts, Ui.grow(),
                                exercise.courseId() != null
                                        ? Ui.badge(tr("Cours", "Course"), "badge-wheat")
                                        : new Region(),
                                Ui.badge(tr("Niveau ", "Level ") + exercise.level(), "badge-wheat"),
                                Ui.toneBadge(exercise.difficulty(), exercise.tone()),
                                exercise.completed() ? Ui.badge(this.texts.levelDone(), "badge-prairie") : new Region(),
                                open);
                        row.getStyleClass().add("card-flat");
                        newList.getChildren().add(row);
                    }
                }
            }
            VBox page = Ui.page(texts.navExercises(),
                    tr("Mettez la théorie en pratique avec des exercices corrigés.",
                            "Put theory into practice with graded exercises."),
                    null, newList);
            setPage(page);
        };
        exerciseLevelFilter.valueProperty().addListener((observable, oldValue, newValue) -> renderExercises.run());
        exerciseDifficultyFilter.valueProperty().addListener((observable, oldValue, newValue) -> renderExercises.run());
        exerciseSearch.textProperty().addListener((observable, oldValue, newValue) -> renderExercises.run());
        filters.getChildren().addAll(exerciseSearch, exerciseLevelFilter, exerciseDifficultyFilter);
        renderExercises.run();
    }

    private boolean matchesStudentExerciseFilter(ExerciseInfo exercise, String query, String level, String difficulty) {
        String normalizedQuery = query == null ? "" : query.trim().toLowerCase();
        if (!normalizedQuery.isEmpty()) {
            String haystack = (exercise.title() + " " + exercise.description() + " "
                    + exercise.expectedKeyword() + " " + exercise.expectedOutput() + " "
                    + String.join(" ", exercise.hints())).toLowerCase();
            if (!haystack.contains(normalizedQuery)) {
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

    public void showExerciseDetail(ExerciseInfo exercise) {
        Button back = exercise.courseId() != null
                ? Ui.secondary(tr("Retour au cours", "Back to course"), "arrow-left",
                        () -> openCourseById(exercise.courseId()))
                : Ui.secondary(texts.navExercises(), "arrow-left",
                        () -> requestNavigate("Exercices"));

        Label title = Ui.label(exercise.title(), "title-xl");
        Label desc = Ui.label(exercise.description(), "body");
        desc.setWrapText(true);

        TextArea editor = new TextArea();
        editor.setPromptText(tr("// Écrivez votre solution ici… (Ctrl+Entrée pour vérifier)",
                "// Write your solution here… (Ctrl+Enter to check)"));
        editor.setPrefRowCount(12);
        editor.setStyle("-fx-font-family: 'Consolas'; -fx-font-size: 13px;");

        String savedDraft = DraftStore.load(username, trackLabel, exercise.id());
        editor.setText(savedDraft == null || savedDraft.isBlank()
                ? tr("// Langage : ", "// Language: ") + trackLabel + "\n\n"
                : savedDraft);
        editor.textProperty().addListener((observable, oldValue, newValue) ->
                DraftStore.save(username, trackLabel, exercise.id(), newValue));

        Button check = Ui.primary(tr("Vérifier ma solution", "Check my solution"), "check",
                () -> {
                    if (listener != null) {
                        listener.onSubmitExercise(exercise, editor.getText());
                    }
                });
        check.setMaxWidth(Double.MAX_VALUE);

        editor.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER && event.isControlDown()) {
                check.fire();
                event.consume();
            } else if (event.getCode() == KeyCode.TAB) {
                editor.replaceSelection("    ");
                event.consume();
            }
        });

        VBox guidance = new VBox(8);
        if (exercise.expectedOutput() != null && !exercise.expectedOutput().isBlank()) {
            Label expected = Ui.label(exercise.expectedOutput(), "code-line");
            expected.setWrapText(true);
            guidance.getChildren().add(Ui.vbox(3,
                    Ui.label(tr("SORTIE ATTENDUE", "EXPECTED OUTPUT"), "field-label"),
                    expected));
        }
        if (!exercise.hints().isEmpty()) {
            VBox hints = Ui.vbox(4);
            for (int i = 0; i < exercise.hints().size(); i++) {
                Label hint = Ui.label((i + 1) + ". " + exercise.hints().get(i), "body");
                hint.setWrapText(true);
                hints.getChildren().add(hint);
            }
            guidance.getChildren().add(Ui.vbox(4,
                    Ui.label(tr("INDICES", "HINTS"), "field-label"), hints));
        }
        Label draftNote = Ui.label(tr(
                "Votre brouillon est enregistré automatiquement sur cet ordinateur.",
                "Your draft is saved automatically on this computer."), "muted-soft");

        VBox card = Ui.vbox(14,
                Ui.hbox(8, Ui.badge(tr("Exercice", "Exercise"), "badge-moss"),
                        Ui.badge(tr("Niveau ", "Level ") + exercise.level(), "badge-wheat"),
                        Ui.badge(exercise.difficulty(), "badge-wheat")),
                title, desc, guidance, Ui.divider(),
                Ui.formField(tr("Votre code", "Your code"), editor), draftNote, check);
        card.getStyleClass().add("card");
        card.setMaxWidth(820);

        VBox page = Ui.page(null, null, back, card);
        page.setAlignment(Pos.TOP_CENTER);
        page.setPadding(new Insets(28, 34, 34, 34));
        setPage(page);
    }

    public void showExerciseResult(ExerciseInfo exercise, TestResult result) {
        if (result.correct()) {
            DraftStore.clear(username, trackLabel, exercise.id());
        }
        boolean fromCourse = exercise.courseId() != null
                && currentCourseDetail != null
                && exercise.courseId().equals(currentCourseDetail.id());
        Button back = exercise.courseId() != null
                ? Ui.secondary(tr("Retour au cours", "Back to course"), "arrow-left",
                        () -> openCourseById(exercise.courseId()))
                : Ui.secondary(texts.navExercises(), "arrow-left",
                        () -> requestNavigate("Exercices"));
        Button retry = Ui.secondary(tr("Réessayer", "Try again"), "code",
                () -> showExerciseDetail(exercise));

        ExerciseInfo nextExercise = fromCourse
                ? nextCourseExerciseAfter(exercise)
                : nextExerciseAfter(exercise);
        final ExerciseInfo nextExerciseFinal = nextExercise;

        Label title = Ui.label(result.correct()
                        ? tr("Exercice réussi !", "Exercise passed!")
                        : tr("Encore un effort", "Keep trying"),
                "title-xl");
        Label message = Ui.label(result.message(), "body");
        message.setWrapText(true);

        Button nextButton = nextExercise != null
                ? Ui.primary(tr("Exercice suivant", "Next exercise"), "arrow-right", () -> openExercise(nextExerciseFinal))
                : Ui.primary(tr("Passer le test", "Take the test"), "arrow-right", () -> requestNavigate("Tests"));

        VBox card = Ui.vbox(14,
                Ui.hbox(12, Icons.icon(result.correct() ? "check" : "code", 26,
                                result.correct() ? "#7CB66A" : "#E5A93C"), title),
                message);
        if (!result.correct() && !exercise.hints().isEmpty()) {
            VBox hints = Ui.vbox(4);
            for (String hint : exercise.hints()) {
                Label line = Ui.label("• " + hint, "body");
                line.setWrapText(true);
                hints.getChildren().add(line);
            }
            card.getChildren().add(Ui.vbox(4,
                    Ui.label(tr("INDICES", "HINTS"), "field-label"), hints));
        }
        card.getChildren().addAll(
                result.correct()
                        ? Ui.banner(tr("Votre progression a été mise à jour.", "Your progress has been updated."), true)
                        : Ui.banner(tr("Relisez l'énoncé puis corrigez votre solution.",
                                "Read the statement again and fix your solution."), false),
                result.correct()
                        ? Ui.hbox(10, retry, back, nextButton)
                        : Ui.hbox(10, retry, back));
        card.getStyleClass().add("card");
        card.setMaxWidth(680);

        VBox page = Ui.page(null, null, null, card);
        page.setAlignment(Pos.TOP_CENTER);
        page.setPadding(new Insets(40, 34, 34, 34));
        setPage(page);
    }

    /* =============================================================== TESTS */
    public void showTests(List<LevelTestInfo> tests) {
        VBox list = Ui.vbox(14);
        if (tests.isEmpty()) {
            setPage(Ui.page(texts.navTests(),
                    tr("Aucun test n'est disponible pour ce parcours pour le moment.",
                            "No tests are available for this track yet."),
                    heartsBar(), Ui.card(Ui.empty(tr(
                            "Votre enseignant n'a pas encore publié de test.",
                            "Your teacher has not published any test yet.")))));
            return;
        }
        for (LevelTestInfo test : tests) {
            list.getChildren().add(testCard(test));
        }

        setPage(Ui.page(texts.navTests(),
                tr("Choisissez le niveau que vous voulez évaluer.",
                        "Choose the level you want to assess."),
                heartsBar(), list));
    }

    private VBox testCard(LevelTestInfo test) {
        TestConfig cfg = test.config();
        HBox details = Ui.hbox(8,
                Ui.badge(tr("Durée ", "Duration ") + cfg.durationMinutes() + " min", "badge-muted"),
                Ui.badge(cfg.maxHearts() + tr(" cœurs", " hearts"), "badge-muted"),
                Ui.badge(tr("Seuil ", "Pass ") + cfg.passThreshold() + " %", "badge-muted"),
                Ui.badge(tr("Recharge ", "Refill ") + cfg.heartRefillHours() + " h", "badge-muted"));
        VBox content = Ui.vbox(10,
                Ui.hbox(8, Ui.badge(tr("Niveau ", "Level ") + test.level(), "badge-moss"),
                        Ui.badge(tr("QCM", "Quiz"), "badge-wheat"), Ui.grow(),
                        test.passed() ? Ui.badge(tr("Réussi", "Passed"), "badge-prairie")
                                : Ui.badge(tr("En attente", "Pending"), "badge-muted")),
                Ui.label(test.label(), "title-sm"),
                Ui.label(test.questionCount() + tr(" questions - Meilleur score : ",
                        " questions - Best score: ")
                        + test.bestScore() + " %", "muted"),
                details,
                Ui.divider());
        Button action = test.unlocked()
                ? Ui.secondary(test.passed() ? tr("Refaire le test", "Retake test")
                                : tr("Passer le test", "Take test"), "check",
                        () -> openTest(test.level()))
                : Ui.secondary(texts.locked(), "lock", () -> {
                });
        if (!test.unlocked()) {
            action.setDisable(true);
        }
        content.getChildren().add(action);
        return Ui.card(content);
    }

    private void openTest(int level) {
        if (listener != null) {
            listener.onOpenTest(level);
        }
    }

    public void showTest(int level, List<TestQuestion> questions, TestConfig config) {
        stopQuizTimer();
        this.quizConfig = config == null ? TestConfig.defaults() : config;
        this.quizLevel = level;
        this.maxHearts = quizConfig.maxHearts();
        if (questions.isEmpty()) {
            setPage(Ui.page("Tests",
                    tr("Aucun test n'est disponible pour ce niveau pour le moment.",
                            "No test is available for this level yet."),
                    heartsBar(quizConfig.maxHearts()),
                    Ui.card(Ui.empty(tr("Votre enseignant n'a pas encore publié de test.",
                            "Your teacher has not published a test yet.")))));
            return;
        }

        this.quizQuestions = new ArrayList<>(questions);
        this.quizAnswers = new ArrayList<>();
        for (int i = 0; i < questions.size(); i++) {
            quizAnswers.add(-1);
        }
        this.quizIndex = 0;
        this.quizFinished = false;

        quizCounter = Ui.badge("", "badge-moss");
        quizRemaining = Ui.label("", "muted");
        quizProgress = Ui.progress(0);
        Ui.fillWidth(quizProgress);

        quizTimerLabel = Ui.label("", "title-sm", "timer-label");
        HBox timerBox = Ui.hbox(6, Icons.icon("clock", 16, "#4A7C59"), quizTimerLabel);
        timerBox.setStyle("-fx-background-color: -paper; -fx-border-color: -sand-deep; "
                + "-fx-border-radius: 999; -fx-background-radius: 999; -fx-padding: 7 12;");

        quizQuestionBox = Ui.vbox(12);

        quizPrev = Ui.secondary(tr("Précédent", "Previous"), "arrow-left", () -> {
            if (quizIndex > 0) {
                quizIndex--;
                renderQuizQuestion();
            }
        });
        quizNext = Ui.primary(tr("Suivant", "Next"), "arrow-right", () -> {
            if (quizIndex < quizQuestions.size() - 1) {
                quizIndex++;
                renderQuizQuestion();
            }
        });
        quizSubmit = Ui.primary(tr("Terminer le test", "Finish test"), "check",
                () -> submitQuiz(false));

        HBox navigation = Ui.hbox(10, quizPrev, Ui.grow(), quizNext, quizSubmit);
        HBox status = Ui.hbox(10, quizCounter, quizRemaining, Ui.grow(), timerBox);
        VBox card = Ui.vbox(16,
                status,
                quizProgress,
                Ui.divider(),
                quizQuestionBox,
                Ui.divider(),
                navigation);
        card.getStyleClass().add("card");
        card.setMaxWidth(860);

        Button quit = Ui.secondary(tr("Quitter", "Quit"), "arrow-left",
                () -> requestNavigate("Tests"));

        VBox page = Ui.page(
                tr("Test du niveau " + level, "Level " + level + " test"),
                tr(questions.size() + " questions · " + quizConfig.durationMinutes()
                                + " min · seuil de réussite " + quizConfig.passThreshold() + " %",
                        questions.size() + " questions · " + quizConfig.durationMinutes()
                                + " min · " + quizConfig.passThreshold() + "% required to pass"),
                Ui.hbox(12, heartsBar(quizConfig.maxHearts()), quit),
                card);
        page.setAlignment(Pos.TOP_CENTER);
        renderQuizQuestion();
        setPage(page);
        startQuizTimer(quizConfig.durationMinutes());
    }

    /** Renders the current quiz question and updates the navigation controls. */
    private void renderQuizQuestion() {
        if (quizQuestionBox == null || quizQuestions.isEmpty()) {
            return;
        }
        TestQuestion question = quizQuestions.get(quizIndex);
        Label prompt = Ui.label(question.prompt(), "title-md");
        prompt.setWrapText(true);

        ToggleGroup group = new ToggleGroup();
        VBox options = Ui.vbox(8);
        for (int i = 0; i < question.options().size(); i++) {
            RadioButton radio = new RadioButton((char) ('A' + i) + ". "
                    + question.options().get(i));
            radio.setToggleGroup(group);
            radio.setUserData(i);
            radio.setWrapText(true);
            radio.setMaxWidth(Double.MAX_VALUE);
            radio.setStyle("-fx-background-color: -paper; -fx-border-color: -sand-deep; "
                    + "-fx-border-radius: 11; -fx-background-radius: 11; -fx-padding: 12 14;");
            if (quizAnswers.get(quizIndex) == i) {
                radio.setSelected(true);
            }
            options.getChildren().add(radio);
        }
        group.selectedToggleProperty().addListener((observable, oldToggle, newToggle) -> {
            if (newToggle != null) {
                quizAnswers.set(quizIndex, (int) newToggle.getUserData());
                updateQuizStatus();
            }
        });

        quizQuestionBox.getChildren().clear();
        quizQuestionBox.getChildren().add(prompt);
        if (question.hint() != null && !question.hint().isBlank()) {
            Label hint = Ui.label(question.hint(), "muted");
            hint.setWrapText(true);
            quizQuestionBox.getChildren().add(hint);
        }
        quizQuestionBox.getChildren().addAll(Ui.divider(), options);

        boolean last = quizIndex == quizQuestions.size() - 1;
        quizPrev.setDisable(quizIndex == 0);
        quizNext.setVisible(!last);
        quizNext.setManaged(!last);
        quizSubmit.setVisible(last);
        quizSubmit.setManaged(last);
        updateQuizStatus();
    }

    private void updateQuizStatus() {
        if (quizCounter == null || quizQuestions.isEmpty()) {
            return;
        }
        int total = quizQuestions.size();
        int answered = 0;
        for (int answer : quizAnswers) {
            if (answer >= 0) {
                answered++;
            }
        }
        int left = Math.max(0, total - quizIndex - 1);
        quizCounter.setText(tr("Question " + (quizIndex + 1) + " / " + total,
                "Question " + (quizIndex + 1) + " of " + total));
        quizRemaining.setText(tr(left + " restante" + (left > 1 ? "s" : "")
                        + " · " + answered + "/" + total + " répondue" + (answered > 1 ? "s" : ""),
                left + " left · " + answered + "/" + total + " answered"));
        quizProgress.setProgress((quizIndex + 1) / (double) total);
    }

    private void startQuizTimer(int durationMinutes) {
        quizSecondsLeft = Math.max(1, durationMinutes) * 60L;
        updateQuizTimer();
        quizTimer = new Timeline(new KeyFrame(Duration.seconds(1), event -> {
            quizSecondsLeft--;
            updateQuizTimer();
            if (quizSecondsLeft <= 0) {
                stopQuizTimer();
                submitQuiz(true);
            }
        }));
        quizTimer.setCycleCount(Timeline.INDEFINITE);
        quizTimer.play();
    }

    private void updateQuizTimer() {
        if (quizTimerLabel == null) {
            return;
        }
        long seconds = Math.max(0, quizSecondsLeft);
        quizTimerLabel.setText(String.format("%02d:%02d", seconds / 60, seconds % 60));
        quizTimerLabel.getStyleClass().remove("timer-label-warning");
        if (seconds <= 60) {
            quizTimerLabel.getStyleClass().add("timer-label-warning");
        }
    }

    private void submitQuiz(boolean timedOut) {
        if (quizQuestions.isEmpty() || quizFinished) {
            return;
        }
        if (!timedOut) {
            int firstUnanswered = -1;
            for (int i = 0; i < quizAnswers.size(); i++) {
                if (quizAnswers.get(i) < 0) {
                    firstUnanswered = i;
                    break;
                }
            }
            if (firstUnanswered >= 0) {
                quizIndex = firstUnanswered;
                renderQuizQuestion();
                showError(tr("Répondez à toutes les questions avant de terminer le test.",
                        "Please answer every question before finishing the test."));
                return;
            }
        }
        quizFinished = true;
        stopQuizTimer();
        if (listener != null) {
            listener.onSubmitTest(quizLevel, new ArrayList<>(quizAnswers), timedOut);
        }
    }

    private void stopQuizTimer() {
        if (quizTimer != null) {
            quizTimer.stop();
            quizTimer = null;
        }
    }

    public void showTestResult(int level, TestResult result) {
        Button retry = Ui.secondary(tr("Refaire le test", "Retake test"), "code",
                () -> openTest(level));
        Button back = Ui.secondary(texts.navHome(), "arrow-left",
                () -> requestNavigate("Accueil"));

        Label score = Ui.label(result.score() + "%", "value-xl");
        score.getStyleClass().add(result.correct() ? "score-pass" : "score-fail");
        score.setStyle("-fx-font-size: 44px;");
        Label title = Ui.label(result.correct()
                        ? tr("Test réussi !", "Test passed!")
                        : tr("Test échoué", "Test failed"),
                "title-xl");
        Label message = Ui.label(result.message(), "body");
        message.setWrapText(true);

        VBox summary = Ui.vbox(14,
                Ui.hbox(18, score, Ui.vbox(4, title, message)),
                Ui.divider(),
                Ui.hbox(10, retry, back));
        summary.getStyleClass().add("card");
        summary.setMaxWidth(820);

        VBox content = Ui.vbox(16, summary);
        content.setAlignment(Pos.TOP_CENTER);
        if (!result.answers().isEmpty()) {
            content.getChildren().add(testReviewCard(result));
        }

        VBox page = Ui.page(null, null, heartsBar(), content);
        page.setAlignment(Pos.TOP_CENTER);
        page.setPadding(new Insets(40, 34, 34, 34));
        setPage(page);
    }

    /** Detailed review showing the student's answers and the correct ones. */
    private VBox testReviewCard(TestResult result) {
        int correctCount = 0;
        for (TestAnswer answer : result.answers()) {
            if (answer.correct()) {
                correctCount++;
            }
        }

        VBox list = Ui.vbox(10);
        for (TestAnswer answer : result.answers()) {
            list.getChildren().add(testReviewRow(answer));
        }

        VBox card = Ui.vbox(12,
                Ui.hbox(10,
                        Ui.label(tr("Corrigé du test", "Test review"), "title-md"),
                        Ui.grow(),
                        Ui.badge(correctCount + " / " + result.answers().size()
                                        + tr(" correctes", " correct"),
                                correctCount == result.answers().size()
                                        ? "badge-prairie" : "badge-wheat")),
                Ui.divider(),
                list);
        card.getStyleClass().add("card");
        card.setMaxWidth(820);
        return card;
    }

    private VBox testReviewRow(TestAnswer answer) {
        Label status;
        if (!answer.answered()) {
            status = Ui.badge(tr("Sans réponse", "Unanswered"), "badge-wheat");
        } else if (answer.correct()) {
            status = Ui.badge(tr("Correcte", "Correct"), "badge-prairie");
        } else {
            status = Ui.badge(tr("Incorrecte", "Incorrect"), "badge-coffee");
        }

        Label prompt = Ui.label(answer.prompt(), "body");
        prompt.setWrapText(true);

        VBox details = Ui.vbox(4);
        if (answer.answered()) {
            Label selected = Ui.label(tr("Votre réponse : ", "Your answer: ")
                    + optionLetter(answer.selectedIndex()) + ". " + answer.selectedText(), "body");
            selected.setWrapText(true);
            if (!answer.correct()) {
                selected.getStyleClass().add("answer-wrong");
            }
            details.getChildren().add(selected);
        } else {
            details.getChildren().add(Ui.label(
                    tr("Vous n'avez pas répondu à cette question.",
                            "You did not answer this question."), "muted"));
        }
        if (!answer.correct()) {
            Label expected = Ui.label(tr("Bonne réponse : ", "Correct answer: ")
                    + optionLetter(answer.correctIndex()) + ". " + answer.correctText(), "body");
            expected.setWrapText(true);
            expected.getStyleClass().add("answer-correct");
            details.getChildren().add(expected);
        }

        HBox header = Ui.hbox(10,
                Ui.label(tr("Question ", "Question ") + (answer.index() + 1), "field-label"),
                Ui.grow(), status);
        VBox row = Ui.vbox(6, header, prompt, details);
        row.getStyleClass().add("card-flat");
        row.setPadding(new Insets(10, 12, 10, 12));
        return row;
    }

    private static String optionLetter(int index) {
        return index >= 0 && index < 26 ? String.valueOf((char) ('A' + index)) : "?";
    }

    /* ============================================================ PROGRESS */
    public void showProgress(ProgressInfo progress, List<LevelInfo> levels) {
        Label note = Ui.label(progress.note(), "body");
        note.setWrapText(true);

        ProgressBar bar = Ui.progress(progress.percent());
        Ui.fillWidth(bar);
        VBox summary = Ui.card(
                Ui.vbox(8,
                        Ui.label(tr("Progression globale", "Overall progress"), "eyebrow"),
                        Ui.label(progress.label(), "title-xl"),
                        note,
                        bar));

        VBox tips = Ui.card(
                Ui.hbox(10, Icons.icon("star", 18, "#E5A93C"),
                        Ui.label(tr("Comment progresser ?", "How to progress?"), "title-sm")));
        if (progress.tips().isEmpty()) {
            tips.getChildren().add(Ui.label(tr(
                    "• Terminez les cours pour gagner de la progression.",
                    "• Complete courses to increase your progress."), "body"));
        } else {
            for (String tip : progress.tips()) {
                Label line = Ui.label("• " + tip, "body");
                line.setWrapText(true);
                tips.getChildren().add(line);
            }
        }
        tips.getChildren().add(Ui.secondary(tr("Réviser mes erreurs", "Review my mistakes"),
                "star", this::requestReview));

        HBox levelsRow = Ui.hbox(14);
        for (LevelInfo level : levels) {
            VBox card = levelCard(level);
            HBox.setHgrow(card, Priority.ALWAYS);
            levelsRow.getChildren().add(card);
        }

        VBox content = Ui.vbox(16, summary, tips, levelsRow);
        setPage(Ui.page(texts.navProgress(),
                tr("Un aperçu clair de votre avancement dans le parcours " + trackLabel + ".",
                        "A clear overview of your progress in the " + trackLabel + " track."),
                null, content));
    }

    /* ============================================================= REVIEWS */
    private void requestReview() {
        if (listener != null) {
            listener.onOpenReview();
        }
    }

    public void showReview(List<ReviewEntry> entries) {
        Button back = Ui.secondary(texts.navHome(), "arrow-left",
                () -> requestNavigate("Accueil"));
        VBox list = Ui.vbox(12);
        if (entries == null || entries.isEmpty()) {
            list.getChildren().add(Ui.card(Ui.empty(tr(
                    "Aucune révision pour le moment. Les questions ratées apparaîtront ici.",
                    "No reviews right now. Missed questions will appear here."))));
        } else {
            for (ReviewEntry entry : entries) {
                list.getChildren().add(reviewCard(entry));
            }
        }
        VBox page = Ui.page(tr("Révisions du jour", "Today's reviews"),
                tr("Refaites les questions ratées pour consolider vos acquis.",
                        "Redo missed questions to consolidate what you learned."),
                back, list);
        setPage(page);
    }

    private VBox reviewCard(ReviewEntry entry) {
        Label prompt = Ui.label(entry.prompt(), "title-sm");
        prompt.setWrapText(true);

        ToggleGroup group = new ToggleGroup();
        VBox options = Ui.vbox(6);
        List<RadioButton> buttons = new ArrayList<>();
        for (int i = 0; i < entry.options().size(); i++) {
            RadioButton option = new RadioButton(optionLetter(i) + ". " + entry.options().get(i));
            option.setToggleGroup(group);
            option.setUserData(i);
            option.setWrapText(true);
            buttons.add(option);
            options.getChildren().add(option);
        }

        Label feedback = Ui.label("", "body");
        feedback.setWrapText(true);
        feedback.setVisible(false);
        feedback.setManaged(false);

        Button check = Ui.primary(tr("Vérifier", "Check"), "check", () -> {
        });
        check.setOnAction(event -> {
            if (group.getSelectedToggle() == null) {
                feedback.setText(tr("Choisissez une réponse.", "Choose an answer."));
                feedback.setVisible(true);
                feedback.setManaged(true);
                return;
            }
            int selected = (int) group.getSelectedToggle().getUserData();
            if (listener != null) {
                listener.onReviewAnswer(entry, selected);
            }
            boolean correct = selected == entry.correctIndex();
            feedback.setText(correct
                    ? tr("Bonne réponse ! Cette question est acquise.",
                            "Correct! This question is now mastered.")
                    : tr("Bonne réponse : " + optionLetter(entry.correctIndex()) + ". "
                            + entry.correctText() + ". Elle reviendra demain.",
                            "Correct answer: " + optionLetter(entry.correctIndex()) + ". "
                                    + entry.correctText() + ". It will come back tomorrow."));
            feedback.getStyleClass().removeAll("answer-correct", "answer-wrong");
            feedback.getStyleClass().add(correct ? "answer-correct" : "answer-wrong");
            feedback.setVisible(true);
            feedback.setManaged(true);
            buttons.forEach(button -> button.setDisable(true));
            check.setDisable(true);
        });

        HBox header = Ui.hbox(8,
                Ui.badge(tr("Niveau ", "Level ") + entry.level(), "badge-moss"),
                Ui.badge(tr("Question ", "Question ") + (entry.index() + 1), "badge-wheat"));
        VBox card = Ui.card(header, prompt, options, check, feedback);
        card.getStyleClass().add("card-flat");
        return card;
    }

    /* ============================================================= PROFILE */
    public void showProfile(ProfileInfo profile, List<LanguageInfo> languages,
                            List<LanguageInfo> tracks, List<TeacherAccount> teachers,
                            Subscription subscription) {
        TextField name = new TextField(profile.name());
        name.getStyleClass().add("field");

        ComboBox<LanguageInfo> language = languageCombo(languages);
        select(language, profile.language());
        language.getStyleClass().add("field");

        ComboBox<LanguageInfo> track = languageCombo(tracks);
        select(track, profile.track());
        track.getStyleClass().add("field");

        Button save = Ui.primary(tr("Enregistrer les modifications", "Save changes"), "check", () -> {
            String newName = name.getText() == null ? "" : name.getText().trim();
            if (newName.isEmpty()) {
                showError(tr("Le nom est obligatoire.", "Name is required."));
                return;
            }
            if (listener != null) {
                listener.onSaveProfile(newName,
                        language.getValue() == null ? profile.language() : language.getValue().code(),
                        track.getValue() == null ? profile.track() : track.getValue().code());
            }
        });
        save.setMaxWidth(Double.MAX_VALUE);

        VBox form = Ui.card(
                Ui.label(tr("Informations personnelles", "Personal information"), "title-sm"),
                Ui.formField(tr("NOM AFFICHÉ", "DISPLAY NAME"), name),
                Ui.formField(tr("LANGUE DE L'INTERFACE", "INTERFACE LANGUAGE"), language),
                Ui.formField(tr("LANGAGE DE PROGRAMMATION", "PROGRAMMING LANGUAGE"), track),
                save);

        VBox teacherCard = subscriptionCard(profile, teachers, subscription);

        VBox identity = Ui.card(
                Ui.label(tr("Votre profil", "Your profile"), "title-sm"),
                Ui.divider(),
                infoRow(tr("Rôle", "Role"), profile.role()),
                infoRow(tr("Parcours", "Track"), profile.path()),
                infoRow(tr("Niveau", "Level"), profile.currentLevel()),
                Ui.banner(tr("Le changement de langage conserve votre progression dans les autres langages.",
                        "Switching languages keeps your progress in other languages."), true));
        identity.setMinWidth(300);
        identity.setPrefWidth(320);

        VBox left = Ui.vbox(16, form, teacherCard);
        left.setMaxWidth(Double.MAX_VALUE);

        HBox content = Ui.hbox(18, left, identity);
        HBox.setHgrow(left, Priority.ALWAYS);

        setPage(Ui.page(texts.navProfile(),
                tr("Personnalisez votre compte et votre parcours d'apprentissage.",
                        "Customize your account and learning path."),
                null, content));
    }

    /**
     * Subscription block: the student picks a teacher and a language taught by
     * that teacher, then subscribes. Courses, exercises and tests stay hidden
     * until the subscription is active.
     */
    private VBox subscriptionCard(ProfileInfo profile, List<TeacherAccount> teachers,
                                  Subscription subscription) {
        HBox header = Ui.hbox(10, Icons.icon("star", 17, "#4A7C59"),
                Ui.label("Mon abonnement", "title-sm"), Ui.grow());
        header.getChildren().add(subscription == null
                ? Ui.badge("Aucun abonnement", "badge-muted")
                : Ui.badge("Actif", "badge-prairie"));
        VBox card = Ui.card(header, Ui.divider());

        if (subscription != null) {
            card.getChildren().addAll(
                    infoRow("Enseignant", teacherName(teachers, subscription.teacherUsername())),
                    infoRow("Langage", ProgrammingLanguages.label(subscription.language())),
                    infoRow("Tarif", subscription.priceLabel()),
                    Ui.banner("Votre abonnement est actif : les cours, exercices et tests de "
                            + "votre enseignant sont accessibles.", true));
            Button cancel = Ui.danger("Résilier l'abonnement", "trash", () -> {
                if (listener != null) {
                    listener.onUnsubscribe();
                }
            });
            cancel.setMaxWidth(Double.MAX_VALUE);
            card.getChildren().add(cancel);
        } else {
            card.getChildren().add(Ui.wrapped(Ui.label(
                    "Les cours, exercices et tests sont réservés aux étudiants abonnés.",
                    "muted")));
        }

        card.getChildren().addAll(Ui.divider(),
                Ui.label(subscription == null ? "Choisir un enseignant"
                        : "Changer d'enseignant", "title-sm"));

        if (teachers == null || teachers.isEmpty()) {
            card.getChildren().add(Ui.empty("Aucun enseignant n'est disponible pour le moment."));
            return card;
        }

        ComboBox<TeacherAccount> teacher = new ComboBox<>();
        teacher.getItems().setAll(teachers);
        teacher.setConverter(new StringConverter<TeacherAccount>() {
            @Override
            public String toString(TeacherAccount item) {
                return item == null ? ""
                        : item.name() + " · " + languageLabels(item.languages())
                                + " · " + item.subscriptionLabel();
            }

            @Override
            public TeacherAccount fromString(String text) {
                return null;
            }
        });
        teacher.getStyleClass().add("field");

        ComboBox<LanguageInfo> language = languageCombo(List.of());
        language.getStyleClass().add("field");

        Runnable fillLanguages = () -> {
            TeacherAccount selected = teacher.getValue();
            List<LanguageInfo> options = new ArrayList<>();
            if (selected != null) {
                for (String code : selected.languages()) {
                    LanguageInfo info = ProgrammingLanguages.find(code);
                    if (info != null) {
                        options.add(info);
                    }
                }
            }
            language.getItems().setAll(options);
            LanguageInfo preferred = null;
            for (LanguageInfo info : options) {
                if (info.code().equals(profile.track())) {
                    preferred = info;
                }
            }
            language.setValue(preferred != null ? preferred
                    : options.isEmpty() ? null : options.get(0));
        };

        teacher.valueProperty().addListener((observable, oldValue, newValue) -> fillLanguages.run());
        TeacherAccount initial = teachers.get(0);
        if (subscription != null) {
            for (TeacherAccount item : teachers) {
                if (item.username().equalsIgnoreCase(subscription.teacherUsername())) {
                    initial = item;
                }
            }
        }
        teacher.setValue(initial);
        fillLanguages.run();

        Button subscribe = Ui.primary(tr("S'abonner", "Subscribe"), "check", () -> {
            TeacherAccount selected = teacher.getValue();
            LanguageInfo selectedLanguage = language.getValue();
            if (selected == null || selectedLanguage == null) {
                showError(tr("Choisissez un enseignant et un langage.",
                        "Choose a teacher and a language."));
                return;
            }
            if (!selected.free() && !Alerts.confirm(this,
                    tr("Confirmer l'abonnement", "Confirm subscription"),
                    tr("S'abonner à " + selected.name() + " pour " + selected.subscriptionLabel() + " ?",
                            "Subscribe to " + selected.name() + " for " + selected.subscriptionLabel() + "?"))) {
                return;
            }
            if (listener != null) {
                listener.onSubscribe(selected.username(), selectedLanguage.code());
            }
        });
        subscribe.setMaxWidth(Double.MAX_VALUE);

        VBox changeBox = Ui.vbox(10,
                Ui.formField(tr("ENSEIGNANT", "TEACHER"), teacher),
                Ui.formField(tr("LANGAGE", "LANGUAGE"), language),
                subscribe);
        if (subscription != null) {
            changeBox.setVisible(false);
            changeBox.setManaged(false);
            Button change = Ui.secondary(tr("Changer d'enseignant", "Change teacher"), "edit", () -> {
                changeBox.setVisible(true);
                changeBox.setManaged(true);
            });
            change.setMaxWidth(Double.MAX_VALUE);
            card.getChildren().add(change);
        }
        card.getChildren().add(changeBox);
        return card;
    }

    /** Page shown instead of courses, exercises or tests without a subscription. */
    public void showSubscriptionRequired(String page) {
        VBox card = Ui.card(
                Ui.hbox(10, Icons.icon("lock", 17, "#4A7C59"),
                        Ui.label(tr("Abonnement requis", "Subscription required"), "title-sm")),
                Ui.divider(),
                Ui.wrapped(Ui.label(tr(
                        "Pour accéder à « " + page + " », vous devez d'abord vous abonner à un enseignant.",
                        "To access this section, you must first subscribe to a teacher."), "body")),
                Ui.wrapped(Ui.label(tr(
                        "Rendez-vous dans « Mon profil » pour choisir un enseignant et activer votre abonnement.",
                        "Go to \"My profile\" to choose a teacher and activate your subscription."), "muted")),
                Ui.primary(tr("Choisir un enseignant", "Choose a teacher"), "star",
                        () -> requestNavigate("Mon profil")));
        setPage(Ui.page(page, tr("Cette section est réservée aux étudiants abonnés.",
                "This section is reserved for subscribed students."),
                null, card));
    }

    private String teacherName(List<TeacherAccount> teachers, String username) {
        if (teachers != null) {
            for (TeacherAccount teacher : teachers) {
                if (teacher.username().equalsIgnoreCase(username == null ? "" : username)) {
                    return teacher.name();
                }
            }
        }
        return username == null || username.isBlank() ? "—" : username;
    }

    private String languageLabels(List<String> codes) {
        List<String> labels = new ArrayList<>();
        for (String code : codes) {
            labels.add(ProgrammingLanguages.label(code));
        }
        return String.join(", ", labels);
    }

    private HBox infoRow(String label, String value) {
        Label valueLabel = Ui.label(value, "body");
        valueLabel.setStyle("-fx-font-weight: bold;");
        return Ui.hbox(10, Ui.label(label, "muted"), Ui.grow(), valueLabel);
    }

    private ComboBox<LanguageInfo> languageCombo(List<LanguageInfo> items) {
        ComboBox<LanguageInfo> combo = new ComboBox<>();
        combo.getItems().setAll(items);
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

    /* ============================================================= HELPERS */
    private void requestNavigate(String page) {
        stopQuizTimer();
        if (listener != null) {
            listener.onNavigate(page);
        }
    }

    private void requestLogout() {
        stopQuizTimer();
        if (listener != null) {
            listener.onLogout();
        }
    }

    private void openCourse(CourseInfo course) {
        if (listener != null) {
            listener.onOpenCourse(course);
        }
    }

    public void showCourseResult(CourseInfo course) {
        CourseInfo nextCourse = nextCourseAfter(course);
        final CourseInfo next = nextCourse;

        Button nextButton;
        if (next != null) {
            nextButton = Ui.primary(tr("Cours suivant", "Next course"), "arrow-right", () -> openCourse(next));
        } else if (course.level() >= currentLevel) {
            nextButton = Ui.primary(tr("Passer le test", "Take the test"), "arrow-right",
                    () -> requestNavigate("Tests"));
        } else {
            nextButton = Ui.primary(tr("Faire des exercices", "Practice exercises"), "arrow-right",
                    () -> requestNavigate("Exercices"));
        }
        Button back = Ui.secondary(texts.navCourses(), "arrow-left", () -> requestNavigate("Mes cours"));

        String bannerText;
        if (next != null) {
            bannerText = tr("Vous pouvez passer au cours suivant ou vous entraîner avec des exercices.",
                    "You can move to the next course or practice with exercises.");
        } else if (course.level() >= currentLevel) {
            bannerText = tr("Passez le test du niveau " + course.level()
                            + " pour débloquer le niveau suivant.",
                    "Take the level " + course.level() + " test to unlock the next level.");
        } else {
            bannerText = tr("Vous pouvez vous entraîner avec des exercices.",
                    "You can practice with exercises.");
        }

        VBox card = Ui.vbox(14,
                Ui.hbox(12, Icons.icon("check", 26, "#7CB66A"),
                        Ui.label(tr("Cours terminé !", "Course completed!"), "title-xl")),
                Ui.label(tr("Votre progression a été mise à jour.", "Your progress has been updated."), "body"),
                Ui.banner(bannerText, true),
                Ui.hbox(10, back, nextButton));
        card.getStyleClass().add("card");
        card.setMaxWidth(680);

        VBox page = Ui.page(null, null, null, card);
        page.setAlignment(Pos.TOP_CENTER);
        page.setPadding(new Insets(40, 34, 34, 34));
        setPage(page);
    }
    /**
     * Picks the next course the student can actually open: another unfinished
     * course of the same level first, then a higher level that is already
     * unlocked. Never returns a course from a level that is still locked.
     */
    private CourseInfo nextCourseAfter(CourseInfo course) {
        int index = indexOfCourse(course);
        for (int i = index + 1; i < currentCourses.size(); i++) {
            CourseInfo candidate = currentCourses.get(i);
            if (candidate.level() == course.level() && !courseDone(candidate)) {
                return candidate;
            }
        }
        for (CourseInfo candidate : currentCourses) {
            if (candidate.level() == course.level() && !courseDone(candidate)
                    && !candidate.id().equals(course.id())) {
                return candidate;
            }
        }
        for (CourseInfo candidate : currentCourses) {
            if (candidate.level() > course.level() && candidate.level() <= currentLevel
                    && !courseDone(candidate)) {
                return candidate;
            }
        }
        return null;
    }

    private int indexOfCourse(CourseInfo course) {
        for (int i = 0; i < currentCourses.size(); i++) {
            CourseInfo candidate = currentCourses.get(i);
            if (candidate.id() != null && candidate.id().equals(course.id())) {
                return i;
            }
        }
        return -1;
    }

    private boolean courseDone(CourseInfo course) {
        return texts.levelDone().equals(course.state());
    }

    /**
     * Picks the next exercise the student can actually open, following the same
     * rule as {@link #nextCourseAfter(CourseInfo)}.
     */
    private ExerciseInfo nextExerciseAfter(ExerciseInfo exercise) {
        int index = indexOfExercise(exercise);
        for (int i = index + 1; i < currentExercises.size(); i++) {
            ExerciseInfo candidate = currentExercises.get(i);
            if (candidate.level() == exercise.level() && !candidate.completed()) {
                return candidate;
            }
        }
        for (ExerciseInfo candidate : currentExercises) {
            if (candidate.level() == exercise.level() && !candidate.completed()
                    && !candidate.id().equals(exercise.id())) {
                return candidate;
            }
        }
        for (ExerciseInfo candidate : currentExercises) {
            if (candidate.level() > exercise.level() && candidate.level() <= currentLevel
                    && !candidate.completed()) {
                return candidate;
            }
        }
        return null;
    }

    /** Next exercise inside the course currently displayed, if any. */
    private ExerciseInfo nextCourseExerciseAfter(ExerciseInfo exercise) {
        for (int i = 0; i < currentCourseExercises.size(); i++) {
            ExerciseInfo candidate = currentCourseExercises.get(i);
            if (candidate.id() != null && candidate.id().equals(exercise.id())) {
                return i + 1 < currentCourseExercises.size()
                        ? currentCourseExercises.get(i + 1) : null;
            }
        }
        return null;
    }

    private int indexOfExercise(ExerciseInfo exercise) {
        for (int i = 0; i < currentExercises.size(); i++) {
            ExerciseInfo candidate = currentExercises.get(i);
            if (candidate.id() != null && candidate.id().equals(exercise.id())) {
                return i;
            }
        }
        return -1;
    }

    private void completeCourse(CourseInfo course) {
        if (listener != null) {
            listener.onCompleteCourse(course);
        }
    }

    private void openExercise(ExerciseInfo exercise) {
        if (listener != null) {
            listener.onOpenExercise(exercise);
        }
    }

    private void openCourseById(String courseId) {
        if (listener != null) {
            listener.onOpenCourseById(courseId);
        }
    }

    public void showInfo(String message) {
        Alerts.info(this, message);
    }

    public void showError(String message) {
        Alerts.error(this, message);
    }

    /** Refreshes the hearts displayed in the tests pages. */
    public void refreshHearts(int available, int maxHearts, long remainingMs) {
        this.hearts = available;
        this.maxHearts = Math.max(1, maxHearts);
        this.heartsRemainingMs = remainingMs;
        if (heartsBar != null) {
            heartsBar.setHearts(available, this.maxHearts, remainingMs);
        }
    }

    /** Builds the hearts row shown in the Tests header after the latest refresh. */
    private HeartsBar heartsBar() {
        return heartsBar(maxHearts);
    }

    private HeartsBar heartsBar(int max) {
        heartsBar = new HeartsBar(hearts, Math.max(1, max), heartsRemainingMs);
        return heartsBar;
    }

    private void setPage(Node page) {
        stopQuizTimer();
        setCenter(Ui.scroll(page));
    }
}
