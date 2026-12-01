package model;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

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
        return english()
                ? "You lost a heart. It comes back in 8 hours."
                : "Vous avez perdu un coeur. Il reviendra dans 8 heures.";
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
                activities(t));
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
        return new StreakInfo(t.get("streak.title"), 12, 21,
                t.get("streak.subtitle"), t.get("streak.week"),
                List.of(
                        new StreakDay("L", true, false),
                        new StreakDay("M", true, false),
                        new StreakDay("M", true, false),
                        new StreakDay("J", true, false),
                        new StreakDay("V", true, true),
                        new StreakDay("S", false, false),
                        new StreakDay("D", false, false)));
    }

    private List<ActivityInfo> activities(Map<String, String> t) {
        List<ActivityInfo> recorded = progress().activities();
        if (!recorded.isEmpty()) {
            return recorded;
        }
        String track = trackLabel();
        return List.of(
                new ActivityInfo(t.get("activity.test"),
                        t.get("time.yesterday") + ", 14:30", "", Tone.GREEN),
                new ActivityInfo(fill(t.get("activity.exercise"), track),
                        t.get("time.yesterday") + ", 13:15", "", Tone.GREEN),
                new ActivityInfo(t.get("activity.course"),
                        t.get("time.dayBefore"), "", Tone.GREEN));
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

    /** A level is unlocked when the student still has at least one heart. */
    public boolean levelUnlocked(int level) {
        if (hearts() <= 0) {
            return false;
        }
        if (level <= 1) {
            return true;
        }
        return levelCompleted(level - 1);
    }

    /** Hearts remaining before the next test attempt. */
    public int hearts() {
        return progress().hearts();
    }

    /** Maximum number of hearts. */
    public int maxHearts() {
        return progress().maxHearts();
    }

    /** Milliseconds left before the next lost heart comes back. */
    public long heartsRemainingMs() {
        return progress().heartsRemainingMs();
    }

    /**
     * A level is completed when every course of the level, every exercise of
     * the level, and the level test (score above 60%) are done.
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
        return progress.levelTestPassed(level);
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
        return switch (level) {
            case 1 -> t.l1Name();
            case 2 -> t.l2Name();
            default -> t.l3Name();
        };
    }

    private String levelDescription(StudentTexts t, int level, String track) {
        return switch (level) {
            case 1 -> fill(t.l1Desc(), track);
            case 2 -> fill(t.l2Desc(), track);
            default -> fill(t.l3Desc(), track);
        };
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
        StudentProgress progress = progress();
        List<CourseInfo> result = new ArrayList<>();
        for (CourseItem item : state.coursesFor(teacher)) {
            if (!item.track().equals(trackCode())) {
                continue;
            }
            boolean done = progress.completedCourses().contains(courseKey(item));
            result.add(new CourseInfo(item.id(), item.level(), item.title(), item.description(),
                    done ? doneLabel() : openLabel(), done ? Tone.GREEN : Tone.AMBER, item.content()));
        }
        return result;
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
                    item.expectedKeyword()));
        }
        return result;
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
        boolean correct = code.toLowerCase().contains(expected.toLowerCase());
        if (correct) {
            String title = english() ? "Exercise completed: " + exercise.title()
                    : "Exercice r\u00e9ussi : " + exercise.title();
            progress().completeExercise(exerciseKey(exercise.id()),
                    new ActivityInfo(title, now(), "", Tone.GREEN));
            return new TestResult(true, 100,
                    "Bravo ! Votre solution contient l'instruction attendue (" + expected + ").");
        }
        return new TestResult(false, 0,
                "Votre solution doit contenir : " + expected + ".");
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
            int best = progress().bestLevelScore(level);
            boolean passed = progress().levelTestPassed(level);
            String label = "Niveau " + level + " - " + levelName(t, level);
            result.add(new LevelTestInfo(level, label, questions.size(), best, passed,
                    levelUnlocked(level)));
        }
        return result;
    }

    public TestResult submitTest(int level, List<Integer> selectedOptions) {
        if (!hasSubscription()) {
            return new TestResult(false, 0,
                    "Abonnez-vous à un enseignant pour accéder aux tests.");
        }
        List<TestQuestion> questions = testQuestions(level);
        if (questions.isEmpty()) {
            return new TestResult(false, 0, "Aucun test n'est disponible pour ce niveau.");
        }
        if (selectedOptions == null || selectedOptions.size() != questions.size()) {
            return new TestResult(false, 0, "R\u00e9pondez \u00e0 toutes les questions avant de valider.");
        }

        int correctCount = 0;
        StringBuilder corrections = new StringBuilder();
        for (int i = 0; i < questions.size(); i++) {
            Integer selected = selectedOptions.get(i);
            TestQuestion question = questions.get(i);
            if (selected == null || selected < 0 || selected >= question.options().size()) {
                return new TestResult(false, 0, "R\u00e9pondez \u00e0 toutes les questions avant de valider.");
            }
            if (selected == question.correctIndex()) {
                correctCount++;
            } else {
                corrections.append("\n\u2022 Question ").append(i + 1).append(" : ")
                        .append(question.options().get(question.correctIndex()));
            }
        }

        int score = (int) Math.round(100.0 * correctCount / questions.size());
        boolean passed = score >= StudentProgress.PASS_THRESHOLD;
        if (!passed) {
            progress().loseHeart();
        }
        String title = passed
                ? (english() ? "Test passed: " + score + "%" : "Test r\u00e9ussi : " + score + "%")
                : (english() ? "Test failed: " + score + "%" : "Test \u00e9chou\u00e9 : " + score + "%");
        progress().addTestScore(level, score, new ActivityInfo(title, now(), "",
                passed ? Tone.GREEN : Tone.AMBER));

        String message = "Score : " + score + " % (" + correctCount + " / " + questions.size() + "). "
                + (passed
                        ? "Bravo, vous ma\u00eetessez ce QCM."
                        : "Il faut au moins 60 % pour r\u00e9ussir.")
                + (corrections.length() == 0 ? "" : "\n\nCorrig\u00e9 des erreurs :" + corrections);
        if (!passed) {
            message += (english()
                    ? " You lost a heart. It comes back in 8 hours."
                    : " Vous avez perdu un coeur. Il reviendra dans 8 heures.");
        }
        return new TestResult(passed, score, message);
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
        return new ProgressInfo(percent, percent + "%", note);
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
