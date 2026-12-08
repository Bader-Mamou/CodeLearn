package model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Application-level model shared by the controllers. */
public final class AppState {

    private final List<UserAccount> users = new ArrayList<>();
    private final List<CourseItem> courses = new ArrayList<>();
    private final List<ExerciseItem> exercises = new ArrayList<>();
    private final Map<String, List<TestQuestion>> questions = new HashMap<>();
    private final Map<String, StudentProgress> progress = new HashMap<>();
    private final Map<String, Subscription> subscriptions = new HashMap<>();
    private final Map<String, String> levelNames = new HashMap<>();
    private final Map<String, String> levelDescriptions = new HashMap<>();
    private final Map<String, Integer> levelThresholds = new HashMap<>();
    private final Map<String, TestConfig> testConfigs = new HashMap<>();

    private Session session;

    public AppState() {
        seedUsers();
        seedCourses();
        seedExercises();
        seedQuestions();
        seedProgress();
        seedSubscriptions();
    }

    /* --------------------------------------------------------------- session */

    public Session session() {
        return session;
    }

    public void setSession(Session session) {
        this.session = session;
    }

    public void clearSession() {
        this.session = null;
    }

    /* ----------------------------------------------------------------- users */

    public List<UserAccount> users() {
        return List.copyOf(users);
    }

    public List<UserAccount> students() {
        return users.stream().filter(user -> user.role() == Role.STUDENT).toList();
    }

    public UserAccount user(String username) {
        for (UserAccount user : users) {
            if (user.username().equalsIgnoreCase(username == null ? "" : username)) {
                return user;
            }
        }
        return null;
    }

    /** Authenticates an account and infers its role from the stored account. */
    public Session authenticate(String username, String password) {
        return authenticate(username, password, null);
    }

    public Session authenticate(String username, String password, Role role) {
        UserAccount user = user(username);
        if (user == null || !user.active()) {
            return null;
        }
        if (role != null && user.role() != role) {
            return null;
        }
        if (password == null || !user.password().equals(password)) {
            return null;
        }
        return new Session(user.role(), user.username(), user.name(),
                user.language(), user.track());
    }

    /**
     * Self-registration is reserved to students. Teacher and administrator
     * accounts are always created from the administrator workspace.
     */
    public String registerStudent(String name, String username, String password) {
        String error = addUser(name, username, password, Role.STUDENT, "java", List.of());
        if (error != null) {
            return error;
        }
        UserAccount account = user(username);
        if (account != null) {
            account.setLanguage("fr");
        }
        return null;
    }

    /** Basic email shape check used for every account created in the app. */
    public static boolean isEmail(String value) {
        return value != null && value.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    }

    /** Adds an account, returning an error message or {@code null} on success. */
    public String addUser(String name, String username, String password, Role role,
                          String track, List<String> languages) {
        String trimmedName = name == null ? "" : name.trim();
        String trimmedUsername = username == null ? "" : username.trim();
        if (trimmedName.isEmpty()) {
            return "Le nom est obligatoire.";
        }
        if (trimmedUsername.isEmpty()) {
            return "L'email est obligatoire.";
        }
        if (!isEmail(trimmedUsername)) {
            return "Saisissez une adresse email valide.";
        }
        if (user(trimmedUsername) != null) {
            return "L'email \u00ab " + trimmedUsername + " \u00bb est d\u00e9j\u00e0 utilis\u00e9.";
        }
        if (password == null || password.isBlank()) {
            return "Le mot de passe est obligatoire.";
        }
        if (password.length() < 8) {
            return "Le mot de passe doit contenir au moins 8 caract\u00e8res.";
        }
        if (role == null) {
            return "Le r\u00f4le est obligatoire.";
        }
        if (role == Role.TEACHER && (languages == null || languages.isEmpty())) {
            return "S\u00e9lectionnez au moins un langage enseign\u00e9.";
        }

        UserAccount account = new UserAccount(trimmedUsername, password, trimmedName, role,
                "Actif", "fr", track == null || track.isBlank() ? "java" : track,
                languages == null ? List.of() : languages);
        users.add(account);
        return null;
    }

    /** Updates an existing account; role and username are immutable. */
    public String updateUser(String username, String name, String password,
                             String status, String track, List<String> languages) {
        UserAccount user = user(username);
        if (user == null) {
            return "Utilisateur introuvable.";
        }
        String trimmedName = name == null ? "" : name.trim();
        if (trimmedName.isEmpty()) {
            return "Le nom est obligatoire.";
        }
        if (user.role() == Role.TEACHER && (languages == null || languages.isEmpty())) {
            return "S\u00e9lectionnez au moins un langage enseign\u00e9.";
        }
        boolean changesPassword = password != null && !password.isBlank();
        if (changesPassword && password.length() < 8) {
            return "Le mot de passe doit contenir au moins 8 caract\u00e8res.";
        }
        user.setName(trimmedName);
        if (changesPassword) {
            user.setPassword(password);
        }
        user.setStatus(status == null || status.isBlank() ? "Actif" : status);
        if (track != null && !track.isBlank()) {
            user.setTrack(track);
        }
        if (user.role() == Role.TEACHER) {
            user.setLanguages(languages);
        }
        return null;
    }

    public String deleteUser(String username) {
        UserAccount user = user(username);
        if (user == null) {
            return "Utilisateur introuvable.";
        }
        if (user.role() == Role.ADMIN && adminCount() <= 1) {
            return "Impossible de supprimer le dernier administrateur.";
        }
        users.remove(user);
        progress.remove(user.username());
        ProgressStore.delete(user.username());
        SectionStore.delete(user.username());
        if (user.role() == Role.TEACHER) {
            courses.removeIf(course -> sameUsername(course.ownerUsername(), user.username()));
            exercises.removeIf(exercise -> sameUsername(exercise.ownerUsername(), user.username()));
            String prefix = (user.username() == null ? "" : user.username().toLowerCase()) + "|";
            questions.keySet().removeIf(key -> key.startsWith(prefix));
        }
        subscriptions.entrySet().removeIf(entry ->
                sameUsername(entry.getKey(), user.username())
                        || sameUsername(entry.getValue().teacherUsername(), user.username()));
        for (UserAccount other : users) {
            if (sameUsername(other.teacherUsername(), user.username())) {
                other.setTeacherUsername(null);
            }
        }
        return null;
    }

    private long adminCount() {
        return users.stream().filter(user -> user.role() == Role.ADMIN).count();
    }

    /** Teachers created by the administrator, with their assigned languages. */
    public List<TeacherAccount> teachers() {
        List<TeacherAccount> teachers = new ArrayList<>();
        for (UserAccount user : users) {
            if (user.role() == Role.TEACHER) {
                teachers.add(new TeacherAccount(user.name(), user.username(), user.languages(),
                        user.freeSubscription(), user.subscriptionPrice()));
            }
        }
        return teachers;
    }

    /**
     * Programming languages offered to students: the union of every language
     * assigned to a teacher, in the catalogue order.
     */
    public List<LanguageInfo> availableProgrammingLanguages() {
        Set<String> taught = new LinkedHashSet<>();
        for (UserAccount user : users) {
            if (user.role() == Role.TEACHER) {
                taught.addAll(user.languages());
            }
        }

        List<LanguageInfo> available = new ArrayList<>();
        for (LanguageInfo language : ProgrammingLanguages.all()) {
            if (taught.contains(language.code())) {
                available.add(language);
            }
        }
        return available;
    }

    /* ---------------------------------------------------------- subscriptions */

    /** Active subscription of a student, or {@code null} if none exists. */
    public Subscription subscription(String studentUsername) {
        UserAccount student = user(studentUsername);
        return student == null ? null : subscriptions.get(student.username());
    }

    /** Active subscriptions addressed to one teacher. */
    public List<Subscription> subscriptionsFor(String teacherUsername) {
        List<Subscription> result = new ArrayList<>();
        for (Subscription subscription : subscriptions.values()) {
            if (sameUsername(subscription.teacherUsername(), teacherUsername)) {
                result.add(subscription);
            }
        }
        return result;
    }

    /**
     * Subscribes a student to a teacher for one of the teacher's languages.
     * A new subscription replaces the student's previous one.
     */
    public String subscribe(String studentUsername, String teacherUsername, String language) {
        UserAccount student = user(studentUsername);
        if (student == null || student.role() != Role.STUDENT) {
            return "Étudiant introuvable.";
        }
        UserAccount teacher = user(teacherUsername);
        if (teacher == null || teacher.role() != Role.TEACHER) {
            return "Choisissez un enseignant valide.";
        }
        if (language == null || !teacher.languages().contains(language)) {
            return "Choisissez un langage enseigné par cet enseignant.";
        }
        boolean free = teacher.freeSubscription();
        int price = free ? 0 : teacher.subscriptionPrice();
        subscriptions.put(student.username(), new Subscription(student.username(),
                teacher.username(), language, free, price));
        student.setTeacherUsername(teacher.username());
        student.setTrack(language);
        return null;
    }

    /** Cancels the student's active subscription. */
    public String unsubscribe(String studentUsername) {
        UserAccount student = user(studentUsername);
        if (student == null) {
            return "Étudiant introuvable.";
        }
        if (subscriptions.remove(student.username()) == null) {
            return "Aucun abonnement actif.";
        }
        student.setTeacherUsername(null);
        return null;
    }

    /** Updates the free/paid offer shown to students. */
    public String updateSubscriptionOffer(String teacherUsername, boolean free,
                                          String priceText) {
        UserAccount teacher = user(teacherUsername);
        if (teacher == null || teacher.role() != Role.TEACHER) {
            return "Enseignant introuvable.";
        }
        int price = 0;
        if (!free) {
            String cleaned = priceText == null ? ""
                    : priceText.trim().replace(" ", "").replace(",", ".");
            if (cleaned.isEmpty()) {
                return "Indiquez le prix de l'abonnement.";
            }
            try {
                double value = Double.parseDouble(cleaned);
                if (value <= 0) {
                    return "Le prix doit être supérieur à 0 DA.";
                }
                if (value > 1_000_000) {
                    return "Le prix ne peut pas dépasser 1 000 000 DA.";
                }
                price = (int) Math.round(value);
            } catch (NumberFormatException exception) {
                return "Prix invalide. Utilisez un nombre en dinars algériens.";
            }
        }
        teacher.setFreeSubscription(free);
        teacher.setSubscriptionPrice(price);
        return null;
    }

    private static boolean sameUsername(String first, String second) {
        return first != null && first.equalsIgnoreCase(second == null ? "" : second);
    }

    /* --------------------------------------------------------------- courses */

    public List<CourseItem> courses() {
        return List.copyOf(courses);
    }

    /** Courses created by one teacher; a new teacher starts with none. */
    public List<CourseItem> coursesFor(String teacherUsername) {
        return courses.stream()
                .filter(course -> sameUsername(course.ownerUsername(), teacherUsername))
                .toList();
    }

    public CourseItem course(String id) {
        for (CourseItem course : courses) {
            if (course.id().equals(id)) {
                return course;
            }
        }
        return null;
    }

    public String addCourse(String ownerUsername, String track, int level, String title,
                            String description, String content) {
        String error = validateCourse(track, level, title, description);
        if (error != null) {
            return error;
        }
        courses.add(new CourseItem(UUID.randomUUID().toString(), track, level,
                title.trim(), description.trim(), content == null ? "" : content.trim(),
                ownerUsername));
        return null;
    }

    public String updateCourse(String ownerUsername, String id, String track, int level,
                               String title, String description, String content) {
        CourseItem existing = course(id);
        if (existing == null) {
            return "Cours introuvable.";
        }
        if (!sameUsername(existing.ownerUsername(), ownerUsername)) {
            return "Ce cours ne vous appartient pas.";
        }
        String error = validateCourse(track, level, title, description);
        if (error != null) {
            return error;
        }
        int index = courses.indexOf(existing);
        courses.set(index, new CourseItem(id, track, level, title.trim(), description.trim(),
                content == null ? "" : content.trim(), ownerUsername));
        // Keep exercises attached to this course aligned with its language and level.
        for (int i = 0; i < exercises.size(); i++) {
            ExerciseItem exercise = exercises.get(i);
            if (id.equals(exercise.courseId())) {
                exercises.set(i, new ExerciseItem(exercise.id(), track, level, exercise.title(),
                        exercise.description(), exercise.difficulty(),
                        exercise.expectedKeyword(), exercise.expectedOutput(), exercise.hints(),
                        exercise.ownerUsername(), exercise.courseId()));
            }
        }
        return null;
    }

    public String deleteCourse(String ownerUsername, String id) {
        CourseItem existing = course(id);
        if (existing == null) {
            return "Cours introuvable.";
        }
        if (!sameUsername(existing.ownerUsername(), ownerUsername)) {
            return "Ce cours ne vous appartient pas.";
        }
        exercises.removeIf(exercise -> id.equals(exercise.courseId()));
        courses.remove(existing);
        return null;
    }

    private String validateCourse(String track, int level, String title, String description) {
        if (track == null || ProgrammingLanguages.find(track) == null) {
            return "Choisissez un langage valide.";
        }
        if (level < 1 || level > 3) {
            return "Le niveau doit \u00eatre compris entre 1 et 3.";
        }
        if (title == null || title.isBlank()) {
            return "Le titre du cours est obligatoire.";
        }
        if (description == null || description.isBlank()) {
            return "La description du cours est obligatoire.";
        }
        return null;
    }

    /* ------------------------------------------------------------- exercises */

    public List<ExerciseItem> exercises() {
        return List.copyOf(exercises);
    }

    public List<ExerciseItem> exercisesFor(String teacherUsername) {
        return exercises.stream()
                .filter(exercise -> sameUsername(exercise.ownerUsername(), teacherUsername))
                .toList();
    }

    public ExerciseItem exercise(String id) {
        for (ExerciseItem exercise : exercises) {
            if (exercise.id().equals(id)) {
                return exercise;
            }
        }
        return null;
    }

    public String addExercise(String ownerUsername, String track, int level, String title,
                              String description, String difficulty, String expectedKeyword) {
        return addExercise(ownerUsername, track, level, title, description, difficulty,
                expectedKeyword, null);
    }

    public String addExercise(String ownerUsername, String track, int level, String title,
                              String description, String difficulty, String expectedKeyword,
                              String courseId) {
        return addExercise(ownerUsername, track, level, title, description, difficulty,
                expectedKeyword, "", List.of(), courseId);
    }

    public String addExercise(String ownerUsername, String track, int level, String title,
                              String description, String difficulty, String expectedKeyword,
                              String expectedOutput, List<String> hints, String courseId) {
        String linkedCourse = normalizeCourseId(courseId);
        if (linkedCourse != null) {
            CourseItem course = course(linkedCourse);
            if (course == null) {
                return "Cours introuvable.";
            }
            if (!sameUsername(course.ownerUsername(), ownerUsername)) {
                return "Ce cours ne vous appartient pas.";
            }
            track = course.track();
            level = course.level();
        }
        String error = validateExercise(track, level, title, description, difficulty,
                expectedKeyword);
        if (error != null) {
            return error;
        }
        exercises.add(new ExerciseItem(UUID.randomUUID().toString(), track, level, title.trim(),
                description.trim(), difficulty.trim(), expectedKeyword.trim(),
                expectedOutput == null ? "" : expectedOutput.trim(), normalizeHints(hints),
                ownerUsername, linkedCourse));
        return null;
    }

    public String updateExercise(String ownerUsername, String id, String track, int level,
                                 String title, String description, String difficulty,
                                 String expectedKeyword) {
        return updateExercise(ownerUsername, id, track, level, title, description, difficulty,
                expectedKeyword, null);
    }

    public String updateExercise(String ownerUsername, String id, String track, int level,
                                 String title, String description, String difficulty,
                                 String expectedKeyword, String courseId) {
        return updateExercise(ownerUsername, id, track, level, title, description, difficulty,
                expectedKeyword, "", List.of(), courseId);
    }

    public String updateExercise(String ownerUsername, String id, String track, int level,
                                 String title, String description, String difficulty,
                                 String expectedKeyword, String expectedOutput,
                                 List<String> hints, String courseId) {
        ExerciseItem existing = exercise(id);
        if (existing == null) {
            return "Exercice introuvable.";
        }
        if (!sameUsername(existing.ownerUsername(), ownerUsername)) {
            return "Cet exercice ne vous appartient pas.";
        }
        String linkedCourse = normalizeCourseId(courseId);
        if (linkedCourse != null) {
            CourseItem course = course(linkedCourse);
            if (course == null) {
                return "Cours introuvable.";
            }
            if (!sameUsername(course.ownerUsername(), ownerUsername)) {
                return "Ce cours ne vous appartient pas.";
            }
            track = course.track();
            level = course.level();
        }
        String error = validateExercise(track, level, title, description, difficulty,
                expectedKeyword);
        if (error != null) {
            return error;
        }
        int index = exercises.indexOf(existing);
        exercises.set(index, new ExerciseItem(id, track, level, title.trim(), description.trim(),
                difficulty.trim(), expectedKeyword.trim(),
                expectedOutput == null ? "" : expectedOutput.trim(), normalizeHints(hints),
                ownerUsername, linkedCourse));
        return null;
    }

    private static List<String> normalizeHints(List<String> hints) {
        if (hints == null) {
            return List.of();
        }
        return hints.stream()
                .filter(hint -> hint != null && !hint.isBlank())
                .map(String::trim)
                .toList();
    }

    /** Exercises attached to one course, in catalogue order. */
    public List<ExerciseItem> exercisesForCourse(String courseId) {
        String linkedCourse = normalizeCourseId(courseId);
        if (linkedCourse == null) {
            return List.of();
        }
        return exercises.stream()
                .filter(exercise -> linkedCourse.equals(exercise.courseId()))
                .toList();
    }

    private static String normalizeCourseId(String courseId) {
        return courseId == null || courseId.isBlank() ? null : courseId;
    }

    public String deleteExercise(String ownerUsername, String id) {
        ExerciseItem existing = exercise(id);
        if (existing == null) {
            return "Exercice introuvable.";
        }
        if (!sameUsername(existing.ownerUsername(), ownerUsername)) {
            return "Cet exercice ne vous appartient pas.";
        }
        exercises.remove(existing);
        return null;
    }

    private String validateExercise(String track, int level, String title, String description,
                                    String difficulty, String expectedKeyword) {
        if (track == null || ProgrammingLanguages.find(track) == null) {
            return "Choisissez un langage valide.";
        }
        if (level < 1 || level > 3) {
            return "Le niveau doit \u00eatre compris entre 1 et 3.";
        }
        if (title == null || title.isBlank()) {
            return "Le titre de l'exercice est obligatoire.";
        }
        if (description == null || description.isBlank()) {
            return "La description de l'exercice est obligatoire.";
        }
        if (difficulty == null || difficulty.isBlank()) {
            return "La difficult\u00e9 de l'exercice est obligatoire.";
        }
        if (expectedKeyword == null || expectedKeyword.isBlank()) {
            return "Le mot-cl\u00e9 attendu est obligatoire.";
        }
        return null;
    }

    /* ----------------------------------------------------------------- tests */

    public List<TestQuestion> questions(String teacherUsername, String track) {
        String key = questionKey(teacherUsername, track);
        List<TestQuestion> list = questions.get(key);
        return list == null ? List.of() : List.copyOf(list);
    }

    /** Questions of one track restricted to a learning level. */
    public List<TestQuestion> questions(String teacherUsername, String track, int level) {
        return questions(teacherUsername, track).stream()
                .filter(question -> question.level() == level).toList();
    }

    public TestQuestion question(String teacherUsername, String track, int index) {
        List<TestQuestion> list = questions(teacherUsername, track);
        return index >= 0 && index < list.size() ? list.get(index) : null;
    }

    public String addQuestion(String teacherUsername, String track, TestQuestion question) {
        if (track == null || ProgrammingLanguages.find(track) == null) {
            return "Choisissez un langage valide.";
        }
        String error = validateQuestion(question);
        if (error != null) {
            return error;
        }
        String key = questionKey(teacherUsername, track);
        List<TestQuestion> list = new ArrayList<>(questions.getOrDefault(key, List.of()));
        list.add(question);
        questions.put(key, list);
        return null;
    }

    public String updateQuestion(String teacherUsername, String track, int index,
                                 TestQuestion question) {
        String key = questionKey(teacherUsername, track);
        List<TestQuestion> list = new ArrayList<>(questions.getOrDefault(key, List.of()));
        if (index < 0 || index >= list.size()) {
            return "Question introuvable.";
        }
        String error = validateQuestion(question);
        if (error != null) {
            return error;
        }
        list.set(index, question);
        questions.put(key, list);
        return null;
    }

    public String deleteQuestion(String teacherUsername, String track, int index) {
        String key = questionKey(teacherUsername, track);
        List<TestQuestion> list = new ArrayList<>(questions.getOrDefault(key, List.of()));
        if (index < 0 || index >= list.size()) {
            return "Question introuvable.";
        }
        list.remove(index);
        questions.put(key, list);
        return null;
    }

    private static String questionKey(String teacherUsername, String track) {
        return (teacherUsername == null ? "" : teacherUsername.toLowerCase())
                + "|" + (track == null ? "" : track.toLowerCase());
    }

    public TestConfig testConfig(String teacherUsername, String track, int level) {
        String key = testConfigKey(teacherUsername, track, level);
        TestConfig existing = testConfigs.get(key);
        if (existing != null) {
            return existing;
        }
        int threshold = levelThreshold(track, level);
        return new TestConfig(TestConfig.DEFAULT_DURATION_MINUTES, threshold,
                StudentProgress.MAX_HEARTS, TestConfig.DEFAULT_HEART_REFILL_HOURS);
    }

    public String updateTestConfig(String teacherUsername, String track, int level, TestConfig config) {
        if (track == null || ProgrammingLanguages.find(track) == null) {
            return "Choisissez un langage valide.";
        }
        if (level < 1 || level > 3) {
            return "Le niveau doit \u00eatre compris entre 1 et 3.";
        }
        if (config == null) {
            return "Configuration de test invalide.";
        }
        if (config.durationMinutes() < 1 || config.durationMinutes() > 120) {
            return "La dur\u00e9e du test doit \u00eatre comprise entre 1 et 120 minutes.";
        }
        if (config.passThreshold() < 10 || config.passThreshold() > 100) {
            return "Le seuil de r\u00e9ussite doit \u00eatre compris entre 10 % et 100 %.";
        }
        if (config.maxHearts() < 1 || config.maxHearts() > 10) {
            return "Le nombre de c\u0153urs doit \u00eatre compris entre 1 et 10.";
        }
        if (config.heartRefillHours() < TestConfig.MIN_HEART_REFILL_HOURS
                || config.heartRefillHours() > TestConfig.MAX_HEART_REFILL_HOURS) {
            return "Le temps de recharge d'un c\u0153ur doit \u00eatre compris entre 1 h et 24 h.";
        }
        testConfigs.put(testConfigKey(teacherUsername, track, level), config);
        levelThresholds.put(levelKey(track, level), config.passThreshold());
        return null;
    }

    private static String testConfigKey(String teacherUsername, String track, int level) {
        return questionKey(teacherUsername, track) + "|" + level;
    }

    private String validateQuestion(TestQuestion question) {
        if (question == null) {
            return "Question invalide.";
        }
        if (question.level() < 1 || question.level() > 3) {
            return "Le niveau doit \u00eatre compris entre 1 et 3.";
        }
        if (question.prompt() == null || question.prompt().isBlank()) {
            return "L'énoncé de la question est obligatoire.";
        }
        if (question.options() == null || question.options().size() < 2) {
            return "Ajoutez au moins deux options.";
        }
        for (String option : question.options()) {
            if (option == null || option.isBlank()) {
                return "Toutes les options doivent être remplies.";
            }
        }
        if (question.correctIndex() < 0
                || question.correctIndex() >= question.options().size()) {
            return "Sélectionnez la bonne réponse.";
        }
        return null;
    }

    /* -------------------------------------------------------------- progress */

    public StudentProgress progress(String username) {
        return progress.computeIfAbsent(username, key -> {
            StudentProgress stored = ProgressStore.load(key);
            return stored == null ? new StudentProgress(key) : stored;
        });
    }

    /* -------------------------------------------------------- level settings */

    public String levelName(String track, int level, String fallback) {
        String custom = levelNames.get(levelKey(track, level));
        return custom == null || custom.isBlank() ? fallback : custom;
    }

    public String levelDescription(String track, int level, String fallback) {
        String custom = levelDescriptions.get(levelKey(track, level));
        return custom == null || custom.isBlank() ? fallback : custom;
    }

    public int levelThreshold(String track, int level) {
        return levelThresholds.getOrDefault(levelKey(track, level), StudentProgress.PASS_THRESHOLD);
    }

    public String updateLevelSettings(String track, int level, String description, int passThreshold) {
        String currentName = levelNames.getOrDefault(levelKey(track, level), "Niveau " + level);
        return updateLevelSettings(track, level, currentName, description, passThreshold);
    }

    public String updateLevelSettings(String track, int level, String title,
                                      String description, int passThreshold) {
        if (level < 1 || level > 3) {
            return "Le niveau doit \u00eatre compris entre 1 et 3.";
        }
        if (title == null || title.isBlank()) {
            return "Le titre du niveau est obligatoire.";
        }
        if (description == null || description.isBlank()) {
            return "La description du niveau est obligatoire.";
        }
        if (passThreshold < 10 || passThreshold > 100) {
            return "Le seuil de r\u00e9ussite doit \u00eatre compris entre 10 % et 100 %.";
        }
        String key = levelKey(track, level);
        levelNames.put(key, title.trim());
        levelDescriptions.put(key, description.trim());
        levelThresholds.put(key, passThreshold);
        String suffix = "|" + (track == null ? "" : track.toLowerCase()) + "|" + level;
        for (Map.Entry<String, TestConfig> entry : testConfigs.entrySet()) {
            if (entry.getKey().endsWith(suffix)) {
                TestConfig c = entry.getValue();
                entry.setValue(new TestConfig(c.durationMinutes(), passThreshold,
                        c.maxHearts(), c.heartRefillHours()));
            }
        }
        return null;
    }

    private String levelKey(String track, int level) {
        return (track == null ? "" : track.toLowerCase()) + ":" + level;
    }

    /* ----------------------------------------------------------------- seeds */

    private void seedUsers() {
        users.add(UserAccount.student("etudiant", "1234", "Badreddine", "fr", "java"));
        users.add(UserAccount.student("amine01", "1234", "Amine", "fr", "python"));
        users.add(UserAccount.teacher("sara02", "1234", "Sara", List.of("java", "python", "cpp")));
        users.add(UserAccount.teacher("karim03", "1234", "Karim", List.of("javascript")));
        users.add(UserAccount.admin("admin", "1234", "Admin"));
    }

    private void seedCourses() {
        for (LanguageInfo language : ProgrammingLanguages.all()) {
            String code = language.code();
            String label = language.label();
            String owner = "javascript".equals(code) ? "karim03" : "sara02";
            String[] titles = switch (code) {
                case "javascript" -> new String[]{
                        "Introduction à " + label,
                        "Conditions et boucles",
                        "Objets et prototypes"};
                case "cpp" -> new String[]{
                        "Introduction à " + label,
                        "Conditions et boucles",
                        "Classes et héritage"};
                default -> new String[]{
                        "Introduction à " + label,
                        "Conditions et boucles",
                        "Programmation orientée objet"};
            };
            String[] descriptions = switch (code) {
                case "python" -> new String[]{
                        "Variables, types et affichage avec print().",
                        "if, elif, else, for et while.",
                        "Classes, objets et héritage."};
                case "javascript" -> new String[]{
                        "Variables, types et console.log().",
                        "if, switch, for et while.",
                        "Objets, fonctions et chaînes de prototypes."};
                case "cpp" -> new String[]{
                        "Variables, types et flux iostream.",
                        "if, switch, for et while.",
                        "Classes, objets et héritage en C++."};
                default -> new String[]{
                        "Variables, types et System.out.println().",
                        "if, switch, for et while.",
                        "Classes, objets et héritage."};
            };
            String[] advancedDescriptions = {
                    "Exercices supplémentaires sur les bases.",
                    "Exercices supplémentaires sur les structures de contrôle.",
                    "Exercices supplémentaires sur la programmation objet."};
            for (int level = 1; level <= 3; level++) {
                courses.add(new CourseItem(code + "-" + level, code, level,
                        titles[level - 1], descriptions[level - 1],
                        courseContent(code, level, false), owner));
                courses.add(new CourseItem(code + "-" + level + "b", code, level,
                        "Approfondir " + label + " (niv. " + level + ")",
                        advancedDescriptions[level - 1],
                        courseContent(code, level, true), owner));
            }
        }
    }

    /** Real lesson content for the seeded courses, per language and level. */
    private String courseContent(String code, int level, boolean advanced) {
        return switch (code) {
            case "python" -> pythonContent(level, advanced);
            case "javascript" -> javascriptContent(level, advanced);
            case "cpp" -> cppContent(level, advanced);
            default -> javaContent(level, advanced);
        };
    }

    private String javaContent(int level, boolean advanced) {
        if (advanced) {
            return switch (level) {
                case 1 -> """
                        Aller plus loin avec les variables

                        - Choisis des noms explicites : totalCommande plutôt que t.
                        - Utilise final quand la valeur ne doit plus changer.
                        - String.format permet de contrôler l'affichage des nombres.

                        Exemple :
                        final double TVA = 0.19;
                        double prixHT = 100;
                        double prixTTC = prixHT * (1 + TVA);
                        System.out.println(String.format("Prix TTC : %.2f", prixTTC));

                        Mini-défi : calcule la moyenne de trois notes et affiche-la.
                        """;
                case 2 -> """
                        Maîtriser les conditions et les boucles

                        - switch choisit une action parmi plusieurs valeurs.
                        - break sort d'une boucle, continue passe au tour suivant.
                        - Une boucle do-while s'exécute au moins une fois.

                        Exemple :
                        for (int i = 1; i <= 10; i++) {
                            if (i % 2 == 0) {
                                continue;
                            }
                            System.out.println(i);
                        }

                        Mini-défi : affiche la table de multiplication d'un nombre saisi.
                        """;
                default -> """
                        Approfondir la programmation orientée objet

                        - private protège les attributs : on passe par des getters et setters.
                        - extends permet d'hériter d'une classe.
                        - @Override vérifie qu'une méthode redéfinit bien celle du parent.

                        Exemple :
                        class Animal {
                            private String nom;

                            Animal(String nom) {
                                this.nom = nom;
                            }

                            String nom() {
                                return nom;
                            }
                        }

                        class Chien extends Animal {
                            Chien(String nom) {
                                super(nom);
                            }
                        }

                        Mini-défi : crée une classe Compte avec deposer() et retirer().
                        """;
            };
        }
        return switch (level) {
            case 1 -> """
                    Variables, types et affichage

                    Une variable est une case mémoire nommée. En Java, on déclare son type :
                    int age = 20;
                    double prix = 19.99;
                    String nom = "Sara";
                    boolean actif = true;

                    Afficher une valeur dans la console :
                    System.out.println("Bonjour " + nom);
                    System.out.println("Âge : " + age);

                    Règles à retenir :
                    - int pour les entiers, double pour les décimaux, String pour le texte.
                    - Une variable doit être déclarée avant sa première utilisation.
                    - System.out.println ajoute un retour à la ligne après l'affichage.
                    """;
            case 2 -> """
                    Conditions et boucles

                    Une condition exécute du code selon un test :
                    int note = 14;
                    if (note >= 10) {
                        System.out.println("Réussi");
                    } else {
                        System.out.println("À revoir");
                    }

                    Une boucle for répète un nombre connu de fois :
                    for (int i = 1; i <= 5; i++) {
                        System.out.println("Tour " + i);
                    }

                    while répète tant que la condition est vraie :
                    int n = 0;
                    while (n < 3) {
                        n++;
                    }
                    """;
            default -> """
                    Programmation orientée objet

                    Une classe décrit un objet avec des attributs et des méthodes :
                    class Chien {
                        String nom;

                        Chien(String nom) {
                            this.nom = nom;
                        }

                        void aboyer() {
                            System.out.println(nom + " : Wouf !");
                        }
                    }

                    Créer et utiliser un objet :
                    Chien rex = new Chien("Rex");
                    rex.aboyer();
                    """;
        };
    }

    private String pythonContent(int level, boolean advanced) {
        if (advanced) {
            return switch (level) {
                case 1 -> """
                        Aller plus loin avec les variables

                        - Choisis des noms explicites : total_commande plutôt que t.
                        - Convertis les saisies avec int() ou float() avant de calculer.
                        - Utilise une f-string pour un affichage lisible.

                        Exemple :
                        nom = input("Ton nom : ")
                        age = int(input("Ton âge : "))
                        print(f"{nom} a {age} ans.")

                        Mini-défi : demande deux nombres et affiche leur moyenne.
                        """;
                case 2 -> """
                        Maîtriser les conditions et les boucles

                        - break sort immédiatement de la boucle.
                        - continue passe directement au tour suivant.
                        - range(1, 10, 2) parcourt 1, 3, 5, 7, 9.

                        Exemple :
                        for nombre in range(1, 11):
                            if nombre % 2 == 0:
                                continue
                            print(nombre)

                        Mini-défi : affiche la table de multiplication d'un nombre saisi.
                        """;
                default -> """
                        Approfondir la programmation orientée objet

                        - Héritage : class Chien(Animal) réutilise les attributs du parent.
                        - super().__init__(...) appelle le constructeur du parent.
                        - __str__ définit l'affichage lisible d'un objet.

                        Exemple :
                        class Animal:
                            def __init__(self, nom):
                                self.nom = nom

                        class Chien(Animal):
                            def parler(self):
                                return f"{self.nom} : Wouf !"

                        Mini-défi : crée une classe Compte avec deposer() et retirer().
                        """;
            };
        }
        return switch (level) {
            case 1 -> """
                    Variables, types et affichage

                    En Python, aucun type n'est à déclarer :
                    age = 20
                    prix = 19.99
                    nom = "Sara"
                    actif = True

                    Afficher une valeur :
                    print("Bonjour", nom)
                    print(f"Âge : {age}")

                    Règles à retenir :
                    - int pour les entiers, float pour les décimaux, str pour le texte.
                    - Les noms de variables sont sensibles à la casse.
                    - print() ajoute automatiquement un retour à la ligne.
                    """;
            case 2 -> """
                    Conditions et boucles

                    if, elif et else :
                    note = 14
                    if note >= 16:
                        print("Très bien")
                    elif note >= 10:
                        print("Réussi")
                    else:
                        print("À revoir")

                    for parcourt une séquence :
                    for i in range(1, 6):
                        print("Tour", i)

                    while répète tant que la condition est vraie :
                    n = 0
                    while n < 3:
                        n += 1
                    """;
            default -> """
                    Programmation orientée objet

                    Une classe regroupe des données et des méthodes :
                    class Chien:
                        def __init__(self, nom):
                            self.nom = nom

                        def aboyer(self):
                            print(f"{self.nom} : Wouf !")

                    Créer et utiliser un objet :
                    rex = Chien("Rex")
                    rex.aboyer()
                    """;
        };
    }

    private String javascriptContent(int level, boolean advanced) {
        if (advanced) {
            return switch (level) {
                case 1 -> """
                        Aller plus loin avec les variables

                        - Choisis des noms explicites : totalCommande plutôt que t.
                        - Utilise const par défaut, let seulement si la valeur change.
                        - Préfère === à == pour comparer sans conversion de type.

                        Exemple :
                        const prixHT = 100;
                        const TVA = 0.19;
                        const prixTTC = prixHT * (1 + TVA);
                        console.log(`Prix TTC : ${prixTTC.toFixed(2)}`);

                        Mini-défi : calcule la moyenne de trois notes et affiche-la.
                        """;
                case 2 -> """
                        Maîtriser les conditions et les boucles

                        - switch choisit une action parmi plusieurs valeurs.
                        - break sort d'une boucle, continue passe au tour suivant.
                        - for...of parcourt directement les valeurs d'un tableau.

                        Exemple :
                        const nombres = [1, 2, 3, 4, 5];
                        for (const nombre of nombres) {
                            if (nombre % 2 === 0) {
                                continue;
                            }
                            console.log(nombre);
                        }

                        Mini-défi : affiche la table de multiplication d'un nombre saisi.
                        """;
                default -> """
                        Approfondir les objets et les prototypes

                        - Object.create permet de créer un objet à partir d'un prototype.
                        - Le prototype d'une classe se définit avec la syntaxe class.
                        - extends et super réutilisent le comportement d'une classe parente.

                        Exemple :
                        class Animal {
                            constructor(nom) {
                                this.nom = nom;
                            }
                        }

                        class Chien extends Animal {
                            parler() {
                                return `${this.nom} : Wouf !`;
                            }
                        }

                        Mini-défi : crée une classe Compte avec deposer() et retirer().
                        """;
            };
        }
        return switch (level) {
            case 1 -> """
                    Variables, types et affichage

                    let pour une variable modifiable, const pour une valeur fixe :
                    let age = 20;
                    const prix = 19.99;
                    let nom = "Sara";
                    let actif = true;

                    Afficher une valeur dans la console :
                    console.log("Bonjour " + nom);
                    console.log(`Âge : ${age}`);

                    Règles à retenir :
                    - string, number et boolean sont les types de base.
                    - const empêche de réaffecter la variable.
                    - console.log affiche une valeur dans la console.
                    """;
            case 2 -> """
                    Conditions et boucles

                    Une condition exécute du code selon un test :
                    let note = 14;
                    if (note >= 10) {
                        console.log("Réussi");
                    } else {
                        console.log("À revoir");
                    }

                    Une boucle for répète un nombre connu de fois :
                    for (let i = 1; i <= 5; i++) {
                        console.log("Tour " + i);
                    }

                    while répète tant que la condition est vraie :
                    let n = 0;
                    while (n < 3) {
                        n++;
                    }
                    """;
            default -> """
                    Objets et prototypes

                    Un objet regroupe des propriétés et des méthodes :
                    const chien = {
                        nom: "Rex",
                        aboyer() {
                            console.log(this.nom + " : Wouf !");
                        }
                    };
                    chien.aboyer();

                    Une classe est une écriture moderne des prototypes :
                    class Chien {
                        constructor(nom) {
                            this.nom = nom;
                        }

                        aboyer() {
                            console.log(this.nom + " : Wouf !");
                        }
                    }

                    const rex = new Chien("Rex");
                    rex.aboyer();
                    """;
        };
    }

    private String cppContent(int level, boolean advanced) {
        if (advanced) {
            return switch (level) {
                case 1 -> """
                        Aller plus loin avec les variables

                        - Choisis des noms explicites : totalCommande plutôt que t.
                        - Utilise const quand la valeur ne doit plus changer.
                        - std::cin lit une valeur saisie au clavier.

                        Exemple :
                        const double TVA = 0.19;
                        double prixHT = 100;
                        double prixTTC = prixHT * (1 + TVA);
                        std::cout << "Prix TTC : " << prixTTC << std::endl;

                        Mini-défi : calcule la moyenne de trois notes et affiche-la.
                        """;
                case 2 -> """
                        Maîtriser les conditions et les boucles

                        - switch choisit une action parmi plusieurs valeurs.
                        - break sort d'une boucle, continue passe au tour suivant.
                        - Une boucle do-while s'exécute au moins une fois.

                        Exemple :
                        for (int i = 1; i <= 10; i++) {
                            if (i % 2 == 0) {
                                continue;
                            }
                            std::cout << i << std::endl;
                        }

                        Mini-défi : affiche la table de multiplication d'un nombre saisi.
                        """;
                default -> """
                        Approfondir les classes et l'héritage

                        - private protège les attributs, public expose les méthodes.
                        - class Chien : public Animal déclare un héritage public.
                        - Le mot-clé virtual permet de redéfinir une méthode.

                        Exemple :
                        class Animal {
                        private:
                            std::string nom;
                        public:
                            Animal(std::string nom) : nom(nom) {}
                            virtual void parler() const {
                                std::cout << nom << std::endl;
                            }
                        };

                        Mini-défi : crée une classe Compte avec deposer() et retirer().
                        """;
            };
        }
        return switch (level) {
            case 1 -> """
                    Variables, types et affichage

                    C++ demande de préciser le type de chaque variable :
                    int age = 20;
                    double prix = 19.99;
                    std::string nom = "Sara";
                    bool actif = true;

                    Afficher une valeur dans la console :
                    std::cout << "Bonjour " << nom << std::endl;
                    std::cout << "Âge : " << age << std::endl;

                    Règles à retenir :
                    - int pour les entiers, double pour les décimaux, std::string pour le texte.
                    - Chaque instruction se termine par un point-virgule.
                    - std::endl ajoute un retour à la ligne.
                    """;
            case 2 -> """
                    Conditions et boucles

                    Une condition exécute du code selon un test :
                    int note = 14;
                    if (note >= 10) {
                        std::cout << "Réussi" << std::endl;
                    } else {
                        std::cout << "À revoir" << std::endl;
                    }

                    Une boucle for répète un nombre connu de fois :
                    for (int i = 1; i <= 5; i++) {
                        std::cout << "Tour " << i << std::endl;
                    }

                    while répète tant que la condition est vraie :
                    int n = 0;
                    while (n < 3) {
                        n++;
                    }
                    """;
            default -> """
                    Classes et héritage

                    Une classe regroupe des attributs et des méthodes :
                    class Chien {
                    private:
                        std::string nom;
                    public:
                        Chien(std::string nom) : nom(nom) {}

                        void aboyer() const {
                            std::cout << nom << " : Wouf !" << std::endl;
                        }
                    };

                    Créer et utiliser un objet :
                    Chien rex("Rex");
                    rex.aboyer();
                    """;
        };
    }
    private void seedExercises() {
        for (LanguageInfo language : ProgrammingLanguages.all()) {
            String code = language.code();
            String owner = "javascript".equals(code) ? "karim03" : "sara02";
            String level1Keyword = switch (code) {
                case "python" -> "print";
                case "javascript" -> "console.log";
                case "cpp" -> "cout";
                default -> "System.out.println";
            };
            exercises.add(new ExerciseItem(code + "-ex-1", code, 1, "Afficher Bonjour",
                    "Écrire un programme qui affiche « Bonjour » dans la console.",
                    "Facile", level1Keyword, "Bonjour",
                    List.of("Utilisez la commande d'affichage de votre langage.",
                            "Le texte doit apparaître dans la console, pas seulement dans un commentaire."),
                    owner, code + "-1"));
            exercises.add(new ExerciseItem(code + "-ex-2", code, 2, "Somme de deux nombres",
                    "Lire deux entiers saisis par l'utilisateur et afficher leur somme.",
                    "Moyen", switch (code) {
                        case "python" -> "input";
                        case "javascript" -> "prompt";
                        case "cpp" -> "cin";
                        default -> "Scanner";
                    }, "", List.of("Lisez d'abord les deux valeurs.",
                            "Additionnez-les avant de les afficher."), owner, code + "-2"));
            exercises.add(new ExerciseItem(code + "-ex-3", code, 3, "Créer une classe",
                    "Créer une classe simple avec un attribut et une méthode, puis instancier un objet.",
                    "Difficile", "class", "",
                    List.of("Déclarez la classe avec le mot-clé class.",
                            "Ajoutez au moins un attribut et une méthode.",
                            "Créez un objet à partir de la classe pour la tester."),
                    owner, code + "-3"));
            exercises.add(new ExerciseItem(code + "-ex-1b", code, 1, "Afficher un message personnalisé",
                    "Afficher un message personnalisé dans la console.", "Facile", level1Keyword, "",
                    List.of("Choisissez un message clair et affichez-le."), owner, code + "-1b"));
            exercises.add(new ExerciseItem(code + "-ex-2b", code, 2, "Calculer une moyenne",
                    "Calculer la moyenne de plusieurs nombres.", "Moyen", switch (code) {
                        case "python" -> "input";
                        case "javascript" -> "prompt";
                        case "cpp" -> "cin";
                        default -> "Scanner";
                    }, "", List.of("Additionnez les valeurs puis divisez par leur nombre."),
                    owner, code + "-2b"));
            exercises.add(new ExerciseItem(code + "-ex-3b", code, 3, "Manipuler des objets",
                    "Créer plusieurs objets puis parcourir une liste pour les afficher.",
                    "Difficile", "class", "",
                    List.of("Parcourez la liste avec une boucle.",
                            "Affichez chaque élément ou une propriété de chaque objet."),
                    owner, code + "-3b"));
        }
    }

    private void seedQuestions() {
        questions.put(questionKey("sara02", "java"), List.of(
                new TestQuestion(1, "Quel résultat produit System.out.println(10 / 3); ?",
                        "Les deux opérandes sont des int.",
                        List.of("3.3333333333333335", "3", "4", "Une erreur de compilation"), 1),
                new TestQuestion(1, "Quel modificateur limite un membre à la classe elle-même ?",
                        "Il empêche aussi l'accès depuis les sous-classes.",
                        List.of("protected", "public", "private", "default"), 2),
                new TestQuestion(2, "Que s'affiche-t-il ?\nint x = 5;\nSystem.out.println(x++ + ++x);",
                        "x++ renvoie 5 puis incrémente x ; ensuite ++x incrémente avant de renvoyer.",
                        List.of("11", "12", "13", "10"), 1),
                new TestQuestion(2, "Que vaut s après ce code ?\nString s = \"Java\";\ns.substring(1, 3);",
                        "Les chaînes Java sont immuables.",
                        List.of("\"av\"", "\"va\"", "\"Java\"", "\"ava\""), 2),
                new TestQuestion(3, "Depuis Java 8, comment une interface peut-elle fournir une implémentation ?",
                        "Deux mots-clés de méthode ont été ajoutés pour cela.",
                        List.of("Uniquement avec abstract", "Avec default ou static",
                                "Avec final ou synchronized", "C'est impossible"), 1),
                new TestQuestion(3, "Quelle collection garantit l'unicité des éléments ?",
                        "Seule cette structure refuse les doublons.",
                        List.of("List", "Set", "Map", "Queue"), 1)));

        questions.put(questionKey("sara02", "python"), List.of(
                new TestQuestion(1, "Quel est le type de 3 / 2 en Python 3 ?",
                        "La division / renvoie toujours un type à virgule flottante.",
                        List.of("int", "double", "Decimal", "float"), 3),
                new TestQuestion(1, "Que vaut bool(\"False\") ?",
                        "Toute chaîne non vide est considérée comme vraie.",
                        List.of("False", "True", "None", "Une erreur"), 1),
                new TestQuestion(2, "Que s'affiche-t-il ?\nx = [1, 2]\ny = x\ny.append(3)\nprint(x)",
                        "Les listes sont mutables et y référence le même objet que x.",
                        List.of("[1, 2, 3]", "[1, 2]", "[3]", "Une erreur"), 0),
                new TestQuestion(2, "Que renvoie [1, 2, 3][::-1] ?",
                        "Le pas -1 parcourt la liste à l'envers.",
                        List.of("[1, 2, 3]", "[3, 2]", "[3, 2, 1]", "Une erreur"), 2),
                new TestQuestion(3, "Que vaut 2 ** 3 ** 2 en Python ?",
                        "L'opérateur ** est associatif à droite.",
                        List.of("64", "12", "512", "256"), 2),
                new TestQuestion(3, "Que crée une fonction contenant yield ?",
                        "yield suspend la fonction et renvoie une valeur.",
                        List.of("Une liste", "Un générateur", "Un dictionnaire", "Un set"), 1)));

        questions.put(questionKey("karim03", "javascript"), List.of(
                new TestQuestion(1, "Que vaut typeof null en JavaScript ?",
                        "C'est une particularité historique du langage.",
                        List.of("\"null\"", "\"object\"", "\"undefined\"", "\"boolean\""), 1),
                new TestQuestion(1, "Que vaut \"5\" - 3 ?",
                        "L'opérateur - convertit ses opérandes en nombre.",
                        List.of("\"53\"", "2", "NaN", "\"2\""), 1),
                new TestQuestion(2, "Que vaut 0.1 + 0.2 === 0.3 ?",
                        "Les nombres JavaScript sont des flottants binaires.",
                        List.of("false", "true", "NaN", "Une erreur"), 0),
                new TestQuestion(2, "Que s'affiche-t-il ?\nconst x = { a: 1 };\nconst y = x;\ny.a = 2;\nconsole.log(x.a);",
                        "Les objets sont copiés par référence.",
                        List.of("1", "undefined", "2", "Une erreur"), 2),
                new TestQuestion(3, "Que vaut typeof NaN ?",
                        "NaN est une valeur numérique spéciale.",
                        List.of("\"NaN\"", "\"undefined\"", "\"object\"", "\"number\""), 3),
                new TestQuestion(3, "Que fait Array.prototype.map ?",
                        "Il construit un nouveau tableau en transformant chaque élément.",
                        List.of("Modifie le tableau d'origine", "Crée un nouveau tableau transformé",
                                "Filtre les éléments", "Trie le tableau"), 1)));

        questions.put(questionKey("sara02", "cpp"), List.of(
                new TestQuestion(1, "Que s'affiche-t-il ?\nstd::cout << 7 / 2;",
                        "Les deux opérandes sont des entiers.",
                        List.of("3.5", "3", "4", "Une erreur de compilation"), 1),
                new TestQuestion(1, "Que vaut l'expression 5 & 3 ?",
                        "& est un ET binaire : 101 & 011.",
                        List.of("1", "7", "8", "2"), 0),
                new TestQuestion(2, "Que vaut a à la fin ?\nint a = 5;\na++;\n++a;\nstd::cout << a;",
                        "Les deux instructions incrémentent a.",
                        List.of("5", "6", "7", "8"), 2),
                new TestQuestion(2, "Que s'affiche-t-il ?\nint x = 10;\nint& r = x;\nr = 20;\nstd::cout << x;",
                        "r est une référence, pas une copie.",
                        List.of("10", "20", "0", "Une erreur"), 1),
                new TestQuestion(3, "Que s'affiche-t-il ?\nstd::string s = \"abc\";\ns += 'd';\nstd::cout << s;",
                        "+= ajoute un caractère à la fin de la chaîne.",
                        List.of("abc", "abcd", "abc d", "Une erreur"), 1),
                new TestQuestion(3, "Que fait le mot-clé virtual ?",
                        "Il permet la liaison dynamique des méthodes via l'héritage.",
                        List.of("Empêche l'héritage", "Permet la liaison dynamique des méthodes",
                                "Rend la méthode statique", "Alloue la mémoire"), 1)));
    }

    private void seedProgress() {
        // Fresh start: no level is completed yet, so only level 1 is unlocked and
        // levels 2 and 3 stay locked until the student succeeds in a level test.
        StudentProgress etudiant = progress("etudiant");
        StudentProgress amine01 = progress("amine01");
    }

    private void seedSubscriptions() {
        UserAccount student = user("amine01");
        UserAccount teacher = user("sara02");
        if (student != null && teacher != null) {
            subscriptions.put(student.username(), new Subscription(student.username(),
                    teacher.username(), "python", teacher.freeSubscription(),
                    teacher.freeSubscription() ? 0 : teacher.subscriptionPrice()));
            student.setTeacherUsername(teacher.username());
        }
    }
}
