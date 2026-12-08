package model;

import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Learning data for the student workspace, backed by {@link AppState}. */
public final class StudentModel {

    /** Number of levels in the learning path. */
    public static final int LEVEL_COUNT = 3;

    private final Session session;
    private final AppState state;

    public StudentModel(Session session) {
        this(session, new AppState());
    }

    public StudentModel(Session session, AppState state) {
        this.session = session;
        this.state = state;
    }

    /** Interface languages offered to the student at first login. */
    public static List<LanguageInfo> availableLanguages() {
        return List.of(
                new LanguageInfo("fr", "Fran\u00e7ais"),
                new LanguageInfo("en", "English"));
    }

    /** Programming language chosen by the student (defaults to Java). */
    public String trackCode() {
        Subscription subscription = subscription();
        if (subscription != null && subscription.language() != null
                && !subscription.language().isBlank()) {
            return subscription.language();
        }
        String code = session.programmingLanguage();
        return code == null || code.isBlank() ? "java" : code;
    }

    /** Display name of the chosen programming language. */
    public String trackLabel() {
        return ProgrammingLanguages.label(trackCode());
    }

    public String userName() {
        UserAccount user = state.user(session.username());
        return user == null ? session.displayName() : user.name();
    }

    public StudentProgress progress() {
        return state.progress(session.username());
    }

    /** Teachers that can be chosen by the student, with their assigned languages. */
    public List<TeacherAccount> teachers() {
        List<TeacherAccount> teachers = new ArrayList<>();
        for (UserAccount user : state.users()) {
            if (user.role() == Role.TEACHER) {
                teachers.add(new TeacherAccount(user.name(), user.username(), user.languages(),
                        user.freeSubscription(), user.subscriptionPrice()));
            }
        }
        return teachers;
    }

    /** Active subscription of the student, or {@code null} if none exists. */
    public Subscription subscription() {
        return state.subscription(session.username());
    }

    public boolean hasSubscription() {
        return subscription() != null;
    }

    /** Username of the teacher the student is subscribed to, if any. */
    private String subscribedTeacher() {
        Subscription subscription = subscription();
        return subscription == null ? null : subscription.teacherUsername();
    }

    /** Message displayed when a level test is failed and a heart is lost. */
    public String lostHeartMessage() {
        return lostHeartMessage(currentLevel());
    }

    /** Message displayed when the given level test is failed and a heart is lost. */
    public String lostHeartMessage(int level) {
        int hours = testConfig(level).heartRefillHours();
        if (english()) {
            return "You lost a heart. It comes back in " + hours + (hours == 1 ? " hour." : " hours.");
        }
        return "Vous avez perdu un coeur. Il reviendra dans " + hours + (hours == 1 ? " heure." : " heures.");
    }

    /** Message displayed when a level test cannot be started because no heart is left. */
    public String noHeartsMessage(int level) {
        int hours = testConfig(level).heartRefillHours();
        if (english()) {
            return "You have no hearts left for this test. The next heart comes back in "
                    + hours + (hours == 1 ? " hour." : " hours.");
        }
        return "Vous n'avez plus de coeurs pour ce test. Le prochain coeur reviendra dans "
                + hours + (hours == 1 ? " heure." : " heures.");
    }

    /** Languages taught by the teacher the student is subscribed to. */
    public List<LanguageInfo> subscriptionLanguages() {
        Subscription subscription = subscription();
        if (subscription == null) {
            return List.of();
        }
        UserAccount teacher = state.user(subscription.teacherUsername());
        if (teacher == null) {
            return List.of();
        }
        List<LanguageInfo> result = new ArrayList<>();
        for (String code : teacher.languages()) {
            LanguageInfo info = ProgrammingLanguages.find(code);
            if (info != null) {
                result.add(info);
            }
        }
        return result;
    }

    public String subscribe(String teacherUsername, String languageCode) {
        return state.subscribe(session.username(), teacherUsername, languageCode);
    }

    public String unsubscribe() {
        return state.unsubscribe(session.username());
    }

    public StudentSummary summary() {
        Map<String, String> t = texts(session.language());
        String track = trackLabel();
        StudentProgress progress = progress();
        return new StudentSummary(
                t.get("greeting") + ", " + userName() + " !",
                t.get("subtitle"),
                fill(t.get("eyebrow"), track),
                fill(t.get("heroTitle"), track),
                t.get("heroSubtitle"),
                levelName(t),
                progress.percent(),
                progress.hearts(),
                progress.heartsRemainingMs(),
                streak(),
                levels(),
                List.of(
                        new StatInfo(t.get("stat.average"), progress.averageScore() + "%", Tone.PURPLE),
                        new StatInfo(t.get("stat.tests"),
                                progress.passedTests() + " / " + progress.testScores().size(), Tone.GREEN),
                        new StatInfo(t.get("stat.time"), progress.totalTime(), Tone.PURPLE)),
                activities(t),
                nextStep(),
                dueReviewCount());
    }

    private String levelName(Map<String, String> t) {
        return switch (currentLevel()) {
            case 3 -> t.get("level3");
            case 2 -> t.get("level2");
            default -> t.get("level1");
        };
    }

    private Map<String, String> texts(String language) {
        return switch (language) {
            case "en" -> Map.ofEntries(
                    Map.entry("greeting", "Hello"),
                    Map.entry("subtitle", "Continue your learning journey."),
                    Map.entry("eyebrow", "{0} COURSE"),
                    Map.entry("heroTitle", "Master {0}"),
                    Map.entry("heroSubtitle", "A complete platform to learn programming level by level, "
                            + "with courses, exercises and tests."),
                    Map.entry("level1", "Beginner"),
                    Map.entry("level2", "Intermediate"),
                    Map.entry("level3", "Advanced"),
                    Map.entry("stat.average", "Average score"),
                    Map.entry("stat.tests", "Tests passed"),
                    Map.entry("stat.time", "Total time"),
                    Map.entry("streak.title", "Learning streak"),
                    Map.entry("streak.subtitle", "Keep up the momentum!"),
                    Map.entry("streak.week", "THIS WEEK"),
                    Map.entry("activity.test", "Level 1 test: 90%"),
                    Map.entry("activity.exercise", "{0} exercise: Loops"),
                    Map.entry("activity.course", "Course: Variables"),
                    Map.entry("time.yesterday", "Yesterday"),
                    Map.entry("time.dayBefore", "Day before"),
                    Map.entry("time.now", "Just now"),
                    Map.entry("streak.record", "Record: {0} days"));
            default -> Map.ofEntries(
                    Map.entry("greeting", "Bonjour"),
                    Map.entry("subtitle", "Continuez votre parcours d'apprentissage."),
                    Map.entry("eyebrow", "PARCOURS {0}"),
                    Map.entry("heroTitle", "Ma\u00eetrisez {0}"),
                    Map.entry("heroSubtitle", "Une plateforme compl\u00e8te pour apprendre la programmation en niveau, "
                            + "avec des cours, des exercices et des tests."),
                    Map.entry("level1", "D\u00e9butant"),
                    Map.entry("level2", "Interm\u00e9diaire"),
                    Map.entry("level3", "Avanc\u00e9"),
                    Map.entry("stat.average", "Score moyen"),
                    Map.entry("stat.tests", "Tests r\u00e9ussis"),
                    Map.entry("stat.time", "Temps total"),
                    Map.entry("streak.title", "S\u00e9rie d'apprentissage"),
                    Map.entry("streak.subtitle", "Continuez sur votre lanc\u00e9e !"),
                    Map.entry("streak.week", "CETTE SEMAINE"),
                    Map.entry("activity.test", "Test du Niveau 1 r\u00e9ussi avec 90%"),
                    Map.entry("activity.exercise", "Exercice {0} : Les boucles"),
                    Map.entry("activity.course", "Cours : Les variables"),
                    Map.entry("time.yesterday", "Hier"),
                    Map.entry("time.dayBefore", "Avant-hier"),
                    Map.entry("time.now", "\u00c0 l'instant"),
                    Map.entry("streak.record", "Record : {0} jours"));
        };
    }

    private boolean english() {
        return "en".equals(session.language());
    }

    private String fill(String text, String track) {
        return text == null ? "" : text.replace("{0}", track);
    }

    private String now() {
        return texts(session.language()).get("time.now");
    }

    private String doneLabel() {
        return english() ? "Completed" : "Termin\u00e9";
    }

    private String openLabel() {
        return english() ? "Open" : "Ouvert";
    }

    private StreakInfo streak() {
        Map<String, String> t = texts(session.language());
        Set<LocalDate> active = new HashSet<>();
        for (String day : progress().activeDays()) {
            try {
                active.add(LocalDate.parse(day));
            } catch (RuntimeException ignored) {
                // Ignore malformed dates instead of breaking the dashboard.
            }
        }

        LocalDate today = LocalDate.now();
        int currentDays = 0;
        LocalDate cursor = active.contains(today) ? today : today.minusDays(1);
        while (active.contains(cursor)) {
            currentDays++;
            cursor = cursor.minusDays(1);
        }

        int bestDays = 0;
        int run = 0;
        LocalDate previous = null;
        for (LocalDate day : active.stream().sorted().toList()) {
            run = previous != null && day.equals(previous.plusDays(1)) ? run + 1 : 1;
            bestDays = Math.max(bestDays, run);
            previous = day;
        }

        LocalDate monday = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        String[] frenchLabels = {"L", "M", "M", "J", "V", "S", "D"};
        String[] englishLabels = {"M", "T", "W", "T", "F", "S", "S"};
        String[] labels = english() ? englishLabels : frenchLabels;
        List<StreakDay> week = new ArrayList<>();
        for (int i = 0; i < 7; i++) {
            LocalDate day = monday.plusDays(i);
            week.add(new StreakDay(labels[i], active.contains(day), day.equals(today)));
        }

        String message = currentDays > 0
                ? (english() ? "Keep up the momentum!" : "Continuez sur votre lanc\u00e9e !")
                : (english() ? "Complete one activity today to start your streak."
                        : "Terminez une activit\u00e9 aujourd'hui pour d\u00e9marrer votre s\u00e9rie.");
        return new StreakInfo(t.get("streak.title"), currentDays, bestDays,
                message, t.get("streak.week"), week);
    }

    private List<ActivityInfo> activities(Map<String, String> t) {
        return progress().activities().stream()
                .map(activity -> new ActivityInfo(activity.title(),
                        formatActivityDate(activity.createdAt()), activity.badge(),
                        activity.tone(), activity.createdAt()))
                .toList();
    }

    private String formatActivityDate(long timestamp) {
        if (timestamp <= 0L) {
            return "";
        }
        LocalDateTime moment = LocalDateTime.ofInstant(Instant.ofEpochMilli(timestamp),
                ZoneId.systemDefault());
        LocalDate date = moment.toLocalDate();
        LocalDate today = LocalDate.now();
        String time = moment.format(DateTimeFormatter.ofPattern("HH:mm"));
        if (date.equals(today)) {
            return (english() ? "Today, " : "Aujourd'hui, ") + time;
        }
        if (date.equals(today.minusDays(1))) {
            return (english() ? "Yesterday, " : "Hier, ") + time;
        }
        return moment.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    /** The next course, exercise, test or review the student should work on. */
    public NextStep nextStep() {
        if (!hasSubscription()) {
            return null;
        }
        int due = dueReviewCount();
        if (due > 0) {
            return new NextStep(NextStep.REVIEW,
                    english() ? "Today's reviews" : "R\u00e9visions du jour",
                    due + (english() ? " question(s) to revise before moving on."
                            : " question(s) \u00e0 revoir avant de continuer."),
                    english() ? "Review" : "R\u00e9viser", null, 0);
        }
        String teacher = subscribedTeacher();
        int level = currentLevel();
        for (CourseItem item : state.coursesFor(teacher)) {
            if (item.track().equals(trackCode()) && item.level() == level
                    && !courseCompleted(item)) {
                return new NextStep(NextStep.COURSE,
                        english() ? "Continue with a course" : "Continuer un cours",
                        item.title(), english() ? "Open course" : "Ouvrir le cours",
                        item.id(), level);
            }
        }
        for (ExerciseInfo exercise : exercises()) {
            if (exercise.level() == level && !exercise.completed()) {
                return new NextStep(NextStep.EXERCISE,
                        english() ? "Practise what you just learned" : "Passez \u00e0 la pratique",
                        exercise.title(), english() ? "Open exercise" : "Ouvrir l'exercice",
                        exercise.id(), level);
            }
        }
        TestConfig cfg = testConfig(level);
        if (!testQuestions(level).isEmpty()
                && !progress().levelTestPassed(level, cfg.passThreshold())) {
            return new NextStep(NextStep.TEST,
                    english() ? "Validate this level" : "Validez ce niveau",
                    english() ? "Take the level test to unlock the next level."
                            : "Passez le test du niveau pour d\u00e9bloquer la suite.",
                    english() ? "Take the test" : "Passer le test", null, level);
        }
        return null;
    }

    /* ============================================================ LEVELS */

    /** Identifier of the level the student is currently working on. */
    public int currentLevel() {
        int current = 1;
        for (int level = 2; level <= LEVEL_COUNT; level++) {
            if (levelUnlocked(level)) {
                current = level;
            } else {
                break;
            }
        }
        return current;
    }

    /** Active test configuration for a specific level (from the subscribed teacher). */
    public TestConfig testConfig(int level) {
        String teacher = subscribedTeacher();
        return teacher == null
                ? TestConfig.defaults()
                : state.testConfig(teacher, trackCode(), level);
    }

    /** Configuration of the student's current active level test. */
    public TestConfig currentTestConfig() {
        return testConfig(currentLevel());
    }

    /** A level is unlocked when the student still has at least one heart. */
    public boolean levelUnlocked(int level) {
        if (heartsFor(level) <= 0) {
            return false;
        }
        if (level <= 1) {
            return true;
        }
        return levelCompleted(level - 1);
    }

    /** Hearts remaining before the next test attempt. */
    public int hearts() {
        return heartsFor(currentLevel());
    }

    /** Hearts remaining for a specific level's configured test criteria. */
    public int heartsFor(int level) {
        TestConfig cfg = testConfig(level);
        return progress().hearts(cfg.maxHearts(), cfg.heartRefillMs());
    }

    /** Maximum number of hearts. */
    public int maxHearts() {
        return currentTestConfig().maxHearts();
    }

    /** Milliseconds left before the next lost heart comes back. */
    public long heartsRemainingMs() {
        return heartsRemainingMsFor(currentLevel());
    }

    /** Milliseconds left before the next lost heart comes back for a specific level. */
    public long heartsRemainingMsFor(int level) {
        TestConfig cfg = testConfig(level);
        return progress().heartsRemainingMs(cfg.maxHearts(), cfg.heartRefillMs());
    }

    /**
     * A level is completed when every course of the level, every exercise of
     * the level, and the level test (score above configured threshold) are done.
     */
    public boolean levelCompleted(int level) {
        String teacher = subscribedTeacher();
        if (teacher == null) {
            return false;
        }
        StudentProgress progress = progress();
        List<CourseItem> levelCourses = state.coursesFor(teacher).stream()
                .filter(course -> course.track().equals(trackCode())
                        && course.level() == level)
                .toList();
        boolean allCoursesDone = levelCourses.stream().allMatch(course ->
                progress.completedCourses().contains(courseKey(course)));
        if (!allCoursesDone) {
            return false;
        }
        List<ExerciseItem> levelExercises = state.exercisesFor(teacher).stream()
                .filter(exercise -> exercise.track().equals(trackCode())
                        && exercise.level() == level)
                .toList();
        boolean allExercisesDone = levelExercises.stream().allMatch(exercise ->
                progress.completedExercises().contains(exerciseKey(exercise.id())));
        if (!allExercisesDone) {
            return false;
        }
        return progress.levelTestPassed(level, testConfig(level).passThreshold());
    }

    public List<LevelInfo> levels() {
        StudentTexts t = StudentTexts.forLanguage(session.language());
        String track = trackLabel();
        List<LevelInfo> result = new ArrayList<>();
        for (int level = 1; level <= LEVEL_COUNT; level++) {
            result.add(new LevelInfo(levelTag(t, level), levelName(t, level),
                    levelDescription(t, level, track), levelStatus(t, level),
                    levelUnlocked(level)));
        }
        return result;
    }

    private String levelTag(StudentTexts t, int level) {
        return switch (level) {
            case 1 -> t.l1Tag();
            case 2 -> t.l2Tag();
            default -> t.l3Tag();
        };
    }

    private String levelName(StudentTexts t, int level) {
        String fallback = switch (level) {
            case 1 -> t.l1Name();
            case 2 -> t.l2Name();
            default -> t.l3Name();
        };
        return state.levelName(trackCode(), level, fallback);
    }

    private String levelDescription(StudentTexts t, int level, String track) {
        String fallback = switch (level) {
            case 1 -> fill(t.l1Desc(), track);
            case 2 -> fill(t.l2Desc(), track);
            default -> fill(t.l3Desc(), track);
        };
        return state.levelDescription(trackCode(), level, fallback);
    }

    private String levelStatus(StudentTexts t, int level) {
        if (levelCompleted(level)) {
            return t.levelDone();
        }
        return levelUnlocked(level) ? t.levelUnlocked() : t.levelLocked();
    }

    /* ============================================================== COURSES */

    public List<CourseInfo> courses() {
        String teacher = subscribedTeacher();
        if (teacher == null) {
            return List.of();
        }
        List<CourseInfo> result = new ArrayList<>();
        for (CourseItem item : state.coursesFor(teacher)) {
            if (!item.track().equals(trackCode())) {
                continue;
            }
            result.add(courseInfo(item));
        }
        return result;
    }

    /** Student-facing view of one course, with its completion state. */
    public CourseInfo courseInfo(CourseItem item) {
        boolean done = courseCompleted(item);
        return new CourseInfo(item.id(), item.level(), item.title(), item.description(),
                done ? doneLabel() : openLabel(), done ? Tone.GREEN : Tone.AMBER, item.content());
    }

    public boolean courseCompleted(CourseItem item) {
        return progress().completedCourses().contains(courseKey(item));
    }

    public String courseKey(CourseItem item) {
        return trackCode() + "|" + item.id();
    }

    public boolean completeCourse(CourseItem item) {
        String title = english() ? "Course completed: " + item.title()
                : "Cours termin\u00e9 : " + item.title();
        return progress().completeCourse(courseKey(item),
                new ActivityInfo(title, now(), "", Tone.GREEN));
    }

    /* ============================================================ EXERCISES */

    public List<ExerciseInfo> exercises() {
        String teacher = subscribedTeacher();
        if (teacher == null) {
            return List.of();
        }
        StudentProgress progress = progress();
        List<ExerciseInfo> result = new ArrayList<>();
        for (ExerciseItem item : state.exercisesFor(teacher)) {
            if (!item.track().equals(trackCode())) {
                continue;
            }
            result.add(new ExerciseInfo(item.id(), item.level(), item.title(), item.description(),
                    item.difficulty(), toneForLevel(item.difficulty()),
                    progress.completedExercises().contains(exerciseKey(item.id())),
                    item.expectedKeyword(), item.expectedOutput(), item.hints(), item.courseId()));
        }
        return result;
    }

    /** Exercises attached to a specific course, in catalogue order. */
    public List<ExerciseInfo> courseExercises(CourseItem course) {
        if (course == null) {
            return List.of();
        }
        return exercises().stream()
                .filter(exercise -> course.id().equals(exercise.courseId()))
                .toList();
    }

    private Tone toneForLevel(String level) {
        if (level == null) {
            return Tone.MUTED;
        }
        String value = level.toLowerCase();
        if (value.startsWith("difficile")) {
            return Tone.RED;
        }
        if (value.startsWith("moyen")) {
            return Tone.AMBER;
        }
        return Tone.GREEN;
    }

    private String exerciseKey(String id) {
        return trackCode() + "|" + id;
    }

    public TestResult submitExercise(ExerciseInfo exercise, String code) {
        if (!hasSubscription()) {
            return new TestResult(false, 0,
                    "Abonnez-vous à un enseignant pour accéder aux exercices.");
        }
        if (code == null || code.isBlank()) {
            return new TestResult(false, 0, "\u00c9crivez votre solution avant de la v\u00e9rifier.");
        }
        if (!levelUnlocked(exercise.level())) {
            return new TestResult(false, 0, "Ce niveau n'est pas encore accessible.");
        }
        String expected = exercise.expectedKeyword();
        if (expected == null || expected.isBlank()) {
            expected = switch (trackCode()) {
                case "python" -> "print";
                case "javascript" -> "console.log";
                case "cpp" -> "cout";
                default -> "System.out.println";
            };
        }

        // Ignore les commentaires et les chaînes : un mot-clé présent seulement
        // dans un commentaire ne doit pas valider l'exercice.
        String instructions = stripCode(code, true);
        if (instructions.isBlank()) {
            return new TestResult(false, 0,
                    "\u00c9crivez une vraie instruction : un commentaire seul ne suffit pas.");
        }
        boolean keywordFound = instructions.toLowerCase().contains(expected.toLowerCase());
        if (!keywordFound) {
            return new TestResult(false, 0,
                    "Votre solution doit contenir l'instruction : " + expected + "."
                            + firstHintSuffix(exercise));
        }

        String output = exercise.expectedOutput();
        if (output != null && !output.isBlank()) {
            String codeWithoutComments = normalize(stripCode(code, false));
            if (!codeWithoutComments.contains(normalize(output))) {
                return new TestResult(false, 0,
                        "L'instruction attendue est présente, mais la sortie ne correspond pas à : "
                                + output + "." + firstHintSuffix(exercise));
            }
        }

        String title = english() ? "Exercise completed: " + exercise.title()
                : "Exercice r\u00e9ussi : " + exercise.title();
        progress().completeExercise(exerciseKey(exercise.id()),
                new ActivityInfo(title, now(), "", Tone.GREEN));
        String success = "Bravo ! Votre solution contient l'instruction attendue (" + expected + ").";
        if (output != null && !output.isBlank()) {
            success += " Sortie attendue : " + output + ".";
        }
        return new TestResult(true, 100, success);
    }

    /** Removes comments, and optionally string literals, from a code sample. */
    private static String stripCode(String code, boolean removeStrings) {
        StringBuilder result = new StringBuilder();
        boolean lineComment = false;
        boolean blockComment = false;
        char stringQuote = 0;
        boolean escaped = false;
        for (int i = 0; i < code.length(); i++) {
            char c = code.charAt(i);
            char next = i + 1 < code.length() ? code.charAt(i + 1) : 0;
            if (lineComment) {
                if (c == '\n') {
                    lineComment = false;
                    result.append(c);
                }
                continue;
            }
            if (blockComment) {
                if (c == '*' && next == '/') {
                    blockComment = false;
                    i++;
                }
                continue;
            }
            if (stringQuote != 0) {
                if (escaped) {
                    escaped = false;
                } else if (c == '\\') {
                    escaped = true;
                } else if (c == stringQuote) {
                    stringQuote = 0;
                }
                if (!removeStrings) {
                    result.append(c);
                }
                continue;
            }
            if ((c == '/' && next == '/') || c == '#') {
                lineComment = true;
                if (c == '/') {
                    i++;
                }
                continue;
            }
            if (c == '/' && next == '*') {
                blockComment = true;
                i++;
                continue;
            }
            if (c == '"' || c == '\'') {
                stringQuote = c;
                if (!removeStrings) {
                    result.append(c);
                }
                continue;
            }
            result.append(c);
        }
        return result.toString();
    }

    private static String normalize(String value) {
        return value == null ? "" : value.toLowerCase().replaceAll("\\s+", " ").trim();
    }

    private static String firstHintSuffix(ExerciseInfo exercise) {
        if (exercise == null || exercise.hints().isEmpty()) {
            return "";
        }
        return " Indice : " + exercise.hints().get(0);
    }

    /* ============================================================== TESTS */

    public List<TestQuestion> testQuestions(int level) {
        String teacher = subscribedTeacher();
        return teacher == null ? List.of() : state.questions(teacher, trackCode(), level);
    }

    public List<LevelTestInfo> levelTests() {
        if (!hasSubscription()) {
            return List.of();
        }
        StudentTexts t = StudentTexts.forLanguage(session.language());
        List<LevelTestInfo> result = new ArrayList<>();
        for (int level = 1; level <= LEVEL_COUNT; level++) {
            List<TestQuestion> questions = testQuestions(level);
            TestConfig cfg = testConfig(level);
            int best = progress().bestLevelScore(level);
            boolean passed = progress().levelTestPassed(level, cfg.passThreshold());
            String label = "Niveau " + level + " - " + levelName(t, level);
            result.add(new LevelTestInfo(level, label, questions.size(), best, passed,
                    levelUnlocked(level), cfg));
        }
        return result;
    }

    public TestResult submitTest(int level, List<Integer> selectedOptions) {
        return submitTest(level, selectedOptions, false);
    }

    public TestResult submitTest(int level, List<Integer> selectedOptions, boolean timedOut) {
        if (!hasSubscription()) {
            return new TestResult(false, 0,
                    "Abonnez-vous à un enseignant pour accéder aux tests.");
        }
        List<TestQuestion> questions = testQuestions(level);
        if (questions.isEmpty()) {
            return new TestResult(false, 0, "Aucun test n'est disponible pour ce niveau.");
        }
        if (!timedOut && (selectedOptions == null || selectedOptions.size() != questions.size())) {
            return new TestResult(false, 0, "R\u00e9pondez \u00e0 toutes les questions avant de valider.");
        }

        int correctCount = 0;
        List<TestAnswer> answers = new ArrayList<>();
        for (int i = 0; i < questions.size(); i++) {
            Integer selected = selectedOptions != null && i < selectedOptions.size()
                    ? selectedOptions.get(i) : -1;
            TestQuestion question = questions.get(i);
            if (!timedOut && (selected == null || selected < 0
                    || selected >= question.options().size())) {
                return new TestResult(false, 0,
                        "R\u00e9pondez \u00e0 toutes les questions avant de valider.");
            }
            int picked = selected == null ? -1 : selected;
            if (picked == question.correctIndex()) {
                correctCount++;
            }
            answers.add(new TestAnswer(i, question.prompt(), question.options(), picked,
                    question.correctIndex()));
        }

        TestConfig cfg = testConfig(level);
        int score = (int) Math.round(100.0 * correctCount / questions.size());
        boolean passed = score >= cfg.passThreshold();
        long reviewDue = System.currentTimeMillis();
        for (TestAnswer answer : answers) {
            String key = level + "|" + answer.index() + "|" + Integer.toHexString(
                    answer.prompt() == null ? 0 : answer.prompt().hashCode());
            if (answer.correct()) {
                progress().resolveReview(key);
                continue;
            }
            progress().scheduleReview(new ReviewEntry(key, subscribedTeacher(), trackCode(),
                    level, answer.index(), answer.prompt(), answer.options(),
                    answer.correctIndex(), reviewDue, 0));
        }
        if (!passed) {
            progress().loseHeart(cfg.maxHearts(), cfg.heartRefillMs());
        }
        String title = passed
                ? (english() ? "Test passed: " + score + "%" : "Test r\u00e9ussi : " + score + "%")
                : (english() ? "Test failed: " + score + "%" : "Test \u00e9chou\u00e9 : " + score + "%");
        progress().addTestScore(level, score, new ActivityInfo(title, now(), "",
                passed ? Tone.GREEN : Tone.AMBER));

        String prefix = timedOut
                ? (english() ? "Time is up! " : "Temps \u00e9coul\u00e9 ! ")
                : "";
        String message = prefix + "Score : " + score + " % (" + correctCount + " / "
                + questions.size() + "). "
                + (passed
                        ? (english() ? "Well done, you passed this quiz." : "Bravo, vous ma\u00eetrisez ce QCM.")
                        : (english() ? "At least " + cfg.passThreshold() + "% is required to pass."
                                : "Il faut au moins " + cfg.passThreshold() + " % pour r\u00e9ussir."));
        if (!passed) {
            message += " " + lostHeartMessage(level);
        }
        return new TestResult(passed, score, message, answers);
    }

    /* ============================================================= REVIEWS */

    /** Questions missed in previous tests and due for revision now. */
    public List<ReviewEntry> dueReviews() {
        return progress().dueReviews(subscribedTeacher(), trackCode(), System.currentTimeMillis());
    }

    /** Number of reviews due now. */
    public int dueReviewCount() {
        return dueReviews().size();
    }

    /** Records the answer to a review card; returns true when it was correct. */
    public boolean answerReview(ReviewEntry entry, int selectedIndex) {
        boolean correct = entry != null && selectedIndex == entry.correctIndex();
        if (entry != null) {
            progress().recordReviewAnswer(entry, correct);
            if (correct) {
                String title = english() ? "Review passed: " + entry.prompt()
                        : "R\u00e9vision r\u00e9ussie : " + entry.prompt();
                progress().logActivity(new ActivityInfo(title, now(), "", Tone.GREEN));
            }
        }
        return correct;
    }

    /* ============================================================= PROGRESS */

    public ProgressInfo progressInfo() {
        StudentProgress progress = progress();
        int percent = progress.percent();
        int done = 0;
        int total = 0;
        for (CourseItem item : state.coursesFor(subscribedTeacher())) {
            if (item.track().equals(trackCode())) {
                total++;
                if (progress.completedCourses().contains(courseKey(item))) {
                    done++;
                }
            }
        }
        String note = "Niveau " + currentLevel() + " sur " + LEVEL_COUNT + " \u00b7 "
                + done + " cours termin\u00e9" + (done > 1 ? "s" : "") + " sur " + total;

        List<String> tips = new ArrayList<>();
        int due = dueReviewCount();
        if (due > 0) {
            tips.add(due + " question(s) \u00e0 revoir : lancez les r\u00e9visions du jour.");
        }
        if (done == 0) {
            tips.add("Commencez par terminer un cours pour d\u00e9bloquer la pratique.");
        }
        int exercisesDone = (int) exercises().stream().filter(ExerciseInfo::completed).count();
        int exercisesTotal = exercises().size();
        if (exercisesTotal > 0 && exercisesDone < exercisesTotal) {
            tips.add("Il vous reste " + (exercisesTotal - exercisesDone)
                    + " exercice(s) \u00e0 r\u00e9ussir dans ce parcours.");
        } else if (exercisesTotal > 0) {
            tips.add("Tous les exercices sont termin\u00e9s : visez maintenant le test du niveau.");
        }
        if (progress.passedTests() == 0) {
            tips.add("Passez un test de niveau : la correction d\u00e9taill\u00e9e vous montre quoi revoir.");
        }
        if (tips.isEmpty()) {
            tips.add("Continuez au rythme actuel : r\u00e9gularit\u00e9 et pratique font la diff\u00e9rence.");
        }
        return new ProgressInfo(percent, percent + "%", note, tips);
    }

    public ProfileInfo profile() {
        StudentTexts t = StudentTexts.forLanguage(session.language());
        String currentLevelName = switch (currentLevel()) {
            case 3 -> t.l3Name();
            case 2 -> t.l2Name();
            default -> t.l1Name();
        };
        String levelName = currentLevelName;
        UserAccount user = state.user(session.username());
        return new ProfileInfo(userName(), "\u00c9tudiant", trackLabel(),
                "Niveau " + currentLevel() + " \u2014 " + levelName,
                session.language(), trackCode(),
                user == null ? null : user.teacherUsername());
    }

    /** Saves the profile fields edited from the student profile page. */
    public String updateProfile(String name, String language, String track) {
        UserAccount user = state.user(session.username());
        if (user == null) {
            return "Utilisateur introuvable.";
        }
        if (name == null || name.isBlank()) {
            return "Le nom est obligatoire.";
        }
        Subscription subscription = subscription();
        if (subscription != null && track != null && !track.isBlank()) {
            UserAccount teacher = state.user(subscription.teacherUsername());
            if (teacher != null && !teacher.languages().contains(track)) {
                return "Choisissez un langage enseigné par votre enseignant.";
            }
        }
        user.setName(name.trim());
        if (language != null && !language.isBlank()) {
            user.setLanguage(language);
        }
        if (track != null && !track.isBlank()) {
            user.setTrack(track);
        }
        return null;
    }

    public Session session() {
        return session;
    }

    public AppState state() {
        return state;
    }
}
