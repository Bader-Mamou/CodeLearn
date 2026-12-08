package model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Teacher workspace data, backed by the shared {@link AppState}. */
public final class TeacherModel {

    private final AppState state;
    private final Session session;

    public TeacherModel(AppState state, Session session) {
        this.state = state;
        this.session = session;
    }

    public List<String> languages() {
        UserAccount user = state.user(session.username());
        if (user == null || user.languages().isEmpty()) {
            return ProgrammingLanguages.all().stream().map(LanguageInfo::code).toList();
        }
        return user.languages();
    }

    /** Descriptors of the languages taught by the logged-in teacher. */
    public List<LanguageInfo> languageInfos() {
        List<LanguageInfo> infos = new ArrayList<>();
        for (String code : languages()) {
            LanguageInfo info = ProgrammingLanguages.find(code);
            if (info != null) {
                infos.add(info);
            }
        }
        return infos;
    }

    public TestQuestion question(String track, int index) {
        return state.question(session.username(), track, index);
    }

    public String addQuestion(String track, TestQuestion question) {
        if (!languages().contains(track)) {
            return "Vous n'enseignez pas ce langage.";
        }
        return state.addQuestion(session.username(), track, question);
    }

    public String updateQuestion(String track, int index, TestQuestion question) {
        if (!languages().contains(track)) {
            return "Vous n'enseignez pas ce langage.";
        }
        return state.updateQuestion(session.username(), track, index, question);
    }

    public String deleteQuestion(String track, int index) {
        if (!languages().contains(track)) {
            return "Vous n'enseignez pas ce langage.";
        }
        return state.deleteQuestion(session.username(), track, index);
    }

    public TeacherSummary summary() {
        List<StudentOverview> students = students();
        List<CourseItem> courses = courses();
        TeacherProfileInfo profile = profile();
        return new TeacherSummary(profile.name(),
                List.of(
                        new StatInfo("Étudiants", String.valueOf(students.size()), Tone.PURPLE),
                        new StatInfo("Cours", String.valueOf(courses.size()), Tone.GREEN),
                        new StatInfo("Langages", String.valueOf(languages().size()), Tone.AMBER),
                        new StatInfo("Abonnement", profile.subscriptionLabel(), Tone.AMBER)),
                activities(), languageInfos(), courses, students);
    }

    /** Data shown on the teacher profile page. */
    public TeacherProfileInfo profile() {
        UserAccount user = state.user(session.username());
        String name = user == null ? session.displayName() : user.name();
        List<String> languages = user == null ? List.of() : user.languages();
        boolean free = user == null || user.freeSubscription();
        int price = user == null ? 0 : user.subscriptionPrice();
        return new TeacherProfileInfo(name, session.username(), languages, free, price,
                state.subscriptionsFor(session.username()).size());
    }

    /** Updates the offer displayed to students before they subscribe. */
    public String updateSubscriptionOffer(boolean free, String price) {
        return state.updateSubscriptionOffer(session.username(), free, price);
    }

    public List<CourseItem> courses() {
        return state.coursesFor(session.username());
    }

    public String addCourse(String track, int level, String title, String description, String content) {
        if (!languages().contains(track)) {
            return "Vous n'enseignez pas ce langage.";
        }
        return state.addCourse(session.username(), track, level, title, description, content);
    }

    public String updateCourse(String id, String track, int level, String title,
                               String description, String content) {
        if (!languages().contains(track)) {
            return "Vous n'enseignez pas ce langage.";
        }
        return state.updateCourse(session.username(), id, track, level, title, description, content);
    }

    public String deleteCourse(String id) {
        CourseItem course = state.course(id);
        if (course == null) {
            return "Cours introuvable.";
        }
        if (!languages().contains(course.track())) {
            return "Ce cours ne fait pas partie de vos langages.";
        }
        return state.deleteCourse(session.username(), id);
    }

    public List<ExerciseItem> exercises() {
        return state.exercisesFor(session.username());
    }

    public String addExercise(String track, int level, String title, String description,
                              String difficulty, String expectedKeyword) {
        return addExercise(track, level, title, description, difficulty, expectedKeyword, null);
    }

    public String addExercise(String track, int level, String title, String description,
                              String difficulty, String expectedKeyword, String courseId) {
        return addExercise(track, level, title, description, difficulty, expectedKeyword,
                "", java.util.List.of(), courseId);
    }

    public String addExercise(String track, int level, String title, String description,
                              String difficulty, String expectedKeyword, String expectedOutput,
                              java.util.List<String> hints, String courseId) {
        if (!languages().contains(track)) {
            return "Vous n'enseignez pas ce langage.";
        }
        return state.addExercise(session.username(), track, level, title, description,
                difficulty, expectedKeyword, expectedOutput, hints, courseId);
    }

    public String updateExercise(String id, String track, int level, String title,
                                 String description, String difficulty,
                                 String expectedKeyword) {
        return updateExercise(id, track, level, title, description, difficulty,
                expectedKeyword, null);
    }

    public String updateExercise(String id, String track, int level, String title,
                                 String description, String difficulty,
                                 String expectedKeyword, String courseId) {
        return updateExercise(id, track, level, title, description, difficulty,
                expectedKeyword, "", java.util.List.of(), courseId);
    }

    public String updateExercise(String id, String track, int level, String title,
                                 String description, String difficulty,
                                 String expectedKeyword, String expectedOutput,
                                 java.util.List<String> hints, String courseId) {
        ExerciseItem exercise = state.exercise(id);
        if (exercise == null) {
            return "Exercice introuvable.";
        }
        if (!languages().contains(exercise.track()) || !languages().contains(track)) {
            return "Cet exercice ne fait pas partie de vos langages.";
        }
        return state.updateExercise(session.username(), id, track, level, title, description,
                difficulty, expectedKeyword, expectedOutput, hints, courseId);
    }

    public String deleteExercise(String id) {
        ExerciseItem exercise = state.exercise(id);
        if (exercise == null) {
            return "Exercice introuvable.";
        }
        if (!languages().contains(exercise.track())) {
            return "Cet exercice ne fait pas partie de vos langages.";
        }
        return state.deleteExercise(session.username(), id);
    }

    public List<TeacherQuestion> questions() {
        List<TeacherQuestion> questions = new ArrayList<>();
        for (String code : languages()) {
            List<TestQuestion> trackQuestions = state.questions(session.username(), code);
            for (int i = 0; i < trackQuestions.size(); i++) {
                questions.add(new TeacherQuestion(code, ProgrammingLanguages.label(code), i,
                        trackQuestions.size(), trackQuestions.get(i)));
            }
        }
        return questions;
    }

    public List<StudentOverview> students() {
        List<StudentOverview> result = new ArrayList<>();
        for (UserAccount user : state.students()) {
            Subscription subscription = mySubscription(user);
            if (subscription == null) {
                continue;
            }
            StudentProgress progress = state.progress(user.username());
            List<ActivityInfo> activities = progress.activities();
            String last = activities.isEmpty()
                    ? "\u2014"
                    : activities.get(0).title();
            result.add(new StudentOverview(user.name(), user.username(),
                    ProgrammingLanguages.label(subscription.language()),
                    progress.percent(), last));
        }
        result.sort(Comparator.comparing(StudentOverview::name));
        return result;
    }

    /** Removes a student from the logged-in teacher's subscribers. */
    public String removeStudent(String studentUsername) {
        UserAccount student = state.user(studentUsername);
        if (student == null) {
            return "Étudiant introuvable.";
        }
        if (mySubscription(student) == null) {
            return "Cet étudiant n'est pas abonné à votre offre.";
        }
        return state.unsubscribe(studentUsername);
    }

    /** The student's subscription when it belongs to the logged-in teacher. */
    private Subscription mySubscription(UserAccount user) {
        Subscription subscription = state.subscription(user.username());
        if (subscription == null
                || !subscription.teacherUsername().equalsIgnoreCase(session.username())) {
            return null;
        }
        return subscription;
    }

    private List<ActivityInfo> activities() {
        List<ActivityInfo> result = new ArrayList<>();
        for (UserAccount user : state.students()) {
            if (mySubscription(user) == null) {
                continue;
            }
            for (ActivityInfo activity : state.progress(user.username()).activities()) {
                result.add(new ActivityInfo(activity.title(),
                        user.name() + " \u00b7 " + activity.subtitle(),
                        "", activity.tone()));
                if (result.size() >= 4) {
                    return result;
                }
            }
        }
        if (result.isEmpty()) {
            for (String code : languages()) {
                result.add(new ActivityInfo("Parcours " + ProgrammingLanguages.label(code),
                        "Aucune activit\u00e9 r\u00e9cente", "En attente", Tone.AMBER));
                if (result.size() >= 3) {
                    break;
                }
            }
        }
        return result;
    }

    public List<LevelInfo> levels() {
        StudentTexts t = StudentTexts.forLanguage("fr");
        List<LevelInfo> levels = new ArrayList<>();
        for (String code : languages()) {
            String track = ProgrammingLanguages.label(code);
            levels.add(new LevelInfo(t.l1Tag() + " \u00b7 " + track, t.l1Name(),
                    t.l1Desc().replace("{0}", track), t.l1Status(), true));
            levels.add(new LevelInfo(t.l2Tag() + " \u00b7 " + track, t.l2Name(),
                    t.l2Desc().replace("{0}", track), t.l2Status(), true));
            levels.add(new LevelInfo(t.l3Tag() + " \u00b7 " + track, t.l3Name(),
                    t.l3Desc().replace("{0}", track), t.l3Status(), true));
        }
        return levels;
    }

    /** Enriched level cards for the teacher "Niveaux" tab. */
    public List<TeacherLevelInfo> teacherLevels() {
        StudentTexts t = StudentTexts.forLanguage("fr");
        List<CourseItem> allCourses = courses();
        List<ExerciseItem> allExercises = exercises();
        List<TeacherLevelInfo> result = new ArrayList<>();

        for (String code : languages()) {
            String track = ProgrammingLanguages.label(code);
            String[] tags = {t.l1Tag(), t.l2Tag(), t.l3Tag()};
            String[] names = {t.l1Name(), t.l2Name(), t.l3Name()};
            String[] defaults = {
                    t.l1Desc().replace("{0}", track),
                    t.l2Desc().replace("{0}", track),
                    t.l3Desc().replace("{0}", track)
            };

            for (int lvl = 1; lvl <= 3; lvl++) {
                final int levelNumber = lvl;
                int courseCount = (int) allCourses.stream()
                        .filter(c -> c.track().equalsIgnoreCase(code) && c.level() == levelNumber)
                        .count();
                int exerciseCount = (int) allExercises.stream()
                        .filter(e -> e.track().equalsIgnoreCase(code) && e.level() == levelNumber)
                        .count();
                int questionCount = state.questions(session.username(), code, levelNumber).size();

                int studentCount = 0;
                for (UserAccount user : state.students()) {
                    Subscription sub = mySubscription(user);
                    if (sub != null && sub.language().equalsIgnoreCase(code)) {
                        StudentProgress p = state.progress(user.username());
                        int studentLevel = p.levelTestPassed(2) ? 3
                                : p.levelTestPassed(1) ? 2 : 1;
                        if (studentLevel == levelNumber) {
                            studentCount++;
                        }
                    }
                }

                String title = state.levelName(code, levelNumber, names[lvl - 1]);
                String description = state.levelDescription(code, levelNumber, defaults[lvl - 1]);
                int threshold = state.levelThreshold(code, levelNumber);

                result.add(new TeacherLevelInfo(
                        code, track, levelNumber,
                        tags[lvl - 1], title, description,
                        threshold, courseCount, exerciseCount, questionCount, studentCount));
            }
        }
        return result;
    }

    public String updateLevelSettings(String track, int level, String title,
                                      String description, int passThreshold) {
        if (!languages().contains(track)) {
            return "Vous n'enseignez pas ce langage.";
        }
        return state.updateLevelSettings(track, level, title, description, passThreshold);
    }

    public TestConfig testConfig(String track, int level) {
        return state.testConfig(session.username(), track, level);
    }

    /** Map of {@code trackCode:level} to the teacher's test configuration. */
    public Map<String, TestConfig> testConfigs() {
        Map<String, TestConfig> result = new HashMap<>();
        for (String code : languages()) {
            for (int lvl = 1; lvl <= 3; lvl++) {
                result.put(code.toLowerCase() + ":" + lvl, testConfig(code, lvl));
            }
        }
        return result;
    }

    public String updateTestConfig(String track, int level, int durationMinutes,
                                   int passThreshold, int maxHearts, int heartRefillHours) {
        if (!languages().contains(track)) {
            return "Vous n'enseignez pas ce langage.";
        }
        return state.updateTestConfig(session.username(), track, level,
                new TestConfig(durationMinutes, passThreshold, maxHearts, heartRefillHours));
    }
}
