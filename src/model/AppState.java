package model;

import java.util.ArrayList;
import java.util.Collection;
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
    private final Map<String, String> levelDescriptions = new HashMap<>();
    private final Map<String, Integer> levelThresholds = new HashMap<>();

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

    /** Adds an account, returning an error message or {@code null} on success. */
    public String addUser(String name, String username, String password, Role role,
                          String track, List<String> languages) {
        String trimmedName = name == null ? "" : name.trim();
        String trimmedUsername = username == null ? "" : username.trim();
        if (trimmedName.isEmpty()) {
            return "Le nom est obligatoire.";
        }
        if (trimmedUsername.isEmpty()) {
            return "L'identifiant est obligatoire.";
        }
        if (user(trimmedUsername) != null) {
            return "L'identifiant \u00ab " + trimmedUsername + " \u00bb est d\u00e9j\u00e0 utilis\u00e9.";
        }
        if (password == null || password.isBlank()) {
            return "Le mot de passe est obligatoire.";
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
        user.setName(trimmedName);
        if (password != null && !password.isBlank()) {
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

    public List<CourseItem> coursesFor(Collection<String> tracks) {
        return courses.stream().filter(course -> tracks.contains(course.track())).toList();
    }

    public CourseItem course(String id) {
        for (CourseItem course : courses) {
            if (course.id().equals(id)) {
                return course;
            }
        }
        return null;
    }

    public String addCourse(String track, int level, String title, String description, String content) {
        String error = validateCourse(track, level, title, description);
        if (error != null) {
            return error;
        }
        courses.add(new CourseItem(UUID.randomUUID().toString(), track, level,
                title.trim(), description.trim(), content == null ? "" : content.trim()));
        return null;
    }

    public String updateCourse(String id, String track, int level, String title,
                               String description, String content) {
        CourseItem existing = course(id);
        if (existing == null) {
            return "Cours introuvable.";
        }
        String error = validateCourse(track, level, title, description);
        if (error != null) {
            return error;
        }
        int index = courses.indexOf(existing);
        courses.set(index, new CourseItem(id, track, level, title.trim(), description.trim(),
                content == null ? "" : content.trim()));
        return null;
    }

    public String deleteCourse(String id) {
        CourseItem existing = course(id);
        if (existing == null) {
            return "Cours introuvable.";
        }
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

    public List<ExerciseItem> exercisesFor(Collection<String> tracks) {
        return exercises.stream().filter(exercise -> tracks.contains(exercise.track())).toList();
    }

    public ExerciseItem exercise(String id) {
        for (ExerciseItem exercise : exercises) {
            if (exercise.id().equals(id)) {
                return exercise;
            }
        }
        return null;
    }

    public String addExercise(String track, int level, String title, String description,
                              String difficulty, String expectedKeyword) {
        String error = validateExercise(track, level, title, description, difficulty,
                expectedKeyword);
        if (error != null) {
            return error;
        }
        exercises.add(new ExerciseItem(UUID.randomUUID().toString(), track, level, title.trim(),
                description.trim(), difficulty.trim(), expectedKeyword.trim()));
        return null;
    }

    public String updateExercise(String id, String track, int level, String title,
                                 String description, String difficulty,
                                 String expectedKeyword) {
        ExerciseItem existing = exercise(id);
        if (existing == null) {
            return "Exercice introuvable.";
        }
        String error = validateExercise(track, level, title, description, difficulty,
                expectedKeyword);
        if (error != null) {
            return error;
        }
        int index = exercises.indexOf(existing);
        exercises.set(index, new ExerciseItem(id, track, level, title.trim(), description.trim(),
                difficulty.trim(), expectedKeyword.trim()));
        return null;
    }

    public String deleteExercise(String id) {
        ExerciseItem existing = exercise(id);
        if (existing == null) {
            return "Exercice introuvable.";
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

    public List<TestQuestion> questions(String track) {
        List<TestQuestion> list = questions.get(track);
        if (list == null) {
            list = questions.get("java");
        }
        return list == null ? List.of() : List.copyOf(list);
    }

    /** Questions of one track restricted to a learning level. */
    public List<TestQuestion> questions(String track, int level) {
        return questions(track).stream().filter(question -> question.level() == level).toList();
    }

    public TestQuestion question(String track, int index) {
        List<TestQuestion> list = questions(track);
        return index >= 0 && index < list.size() ? list.get(index) : null;
    }

    public String addQuestion(String track, TestQuestion question) {
        if (track == null || ProgrammingLanguages.find(track) == null) {
            return "Choisissez un langage valide.";
        }
        String error = validateQuestion(question);
        if (error != null) {
            return error;
        }
        List<TestQuestion> list = new ArrayList<>(questions.getOrDefault(track, List.of()));
        list.add(question);
        questions.put(track, list);
        return null;
    }

    public String updateQuestion(String track, int index, TestQuestion question) {
        List<TestQuestion> list = new ArrayList<>(questions.getOrDefault(track, List.of()));
        if (index < 0 || index >= list.size()) {
            return "Question introuvable.";
        }
        String error = validateQuestion(question);
        if (error != null) {
            return error;
        }
        list.set(index, question);
        questions.put(track, list);
        return null;
    }

    public String deleteQuestion(String track, int index) {
        List<TestQuestion> list = new ArrayList<>(questions.getOrDefault(track, List.of()));
        if (index < 0 || index >= list.size()) {
            return "Question introuvable.";
        }
        list.remove(index);
        questions.put(track, list);
        return null;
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
        return progress.computeIfAbsent(username, key -> new StudentProgress());
    }

    /* -------------------------------------------------------- level settings */

    public String levelDescription(String track, int level, String fallback) {
        String custom = levelDescriptions.get(levelKey(track, level));
        return custom == null || custom.isBlank() ? fallback : custom;
    }

    public int levelThreshold(String track, int level) {
        return levelThresholds.getOrDefault(levelKey(track, level), StudentProgress.PASS_THRESHOLD);
    }

    public String updateLevelSettings(String track, int level, String description, int passThreshold) {
        if (level < 1 || level > 3) {
            return "Le niveau doit \u00eatre compris entre 1 et 3.";
        }
        if (description == null || description.isBlank()) {
            return "La description du niveau est obligatoire.";
        }
        if (passThreshold < 10 || passThreshold > 100) {
            return "Le seuil de r\u00e9ussite doit \u00eatre compris entre 10 % et 100 %.";
        }
        String key = levelKey(track, level);
        levelDescriptions.put(key, description.trim());
        levelThresholds.put(key, passThreshold);
        return null;
    }

    private String levelKey(String track, int level) {
        return (track == null ? "" : track.toLowerCase()) + ":" + level;
    }

    /* ----------------------------------------------------------------- seeds */

    private void seedUsers() {
        users.add(UserAccount.student("etudiant", "1234", "Badreddine", "fr", "java"));
        users.add(UserAccount.student("amine01", "1234", "Amine", "fr", "python"));
        users.add(UserAccount.teacher("sara02", "1234", "Sara", List.of("java", "python")));
        users.add(UserAccount.teacher("karim03", "1234", "Karim", List.of("javascript")));
        users.add(UserAccount.admin("admin", "1234", "Admin"));
    }

    private void seedCourses() {
        for (LanguageInfo language : ProgrammingLanguages.all()) {
            String code = language.code();
            String label = language.label();
            switch (code) {
                case "python" -> {
                    courses.add(new CourseItem(code + "-1", code, 1, "Introduction \u00e0 " + label,
                            "Variables, types et affichage avec print()."));
                    courses.add(new CourseItem(code + "-2", code, 2, "Conditions et boucles",
                            "if, elif, else, for et while."));
                    courses.add(new CourseItem(code + "-3", code, 3, "Programmation orient\u00e9e objet",
                            "Classes, objets et h\u00e9ritage."));
                }
                case "javascript" -> {
                    courses.add(new CourseItem(code + "-1", code, 1, "Introduction \u00e0 " + label,
                            "Variables, types et console.log()."));
                    courses.add(new CourseItem(code + "-2", code, 2, "Conditions et boucles",
                            "if, switch, for et while."));
                    courses.add(new CourseItem(code + "-3", code, 3, "Objets et prototypes",
                            "Objets, fonctions et cha\u00eenes de prototypes."));
                }
                case "cpp" -> {
                    courses.add(new CourseItem(code + "-1", code, 1, "Introduction \u00e0 " + label,
                            "Variables, types et flux iostream."));
                    courses.add(new CourseItem(code + "-2", code, 2, "Conditions et boucles",
                            "if, switch, for et while."));
                    courses.add(new CourseItem(code + "-3", code, 3, "Classes et h\u00e9ritage",
                            "Classes, objets et h\u00e9ritage en C++."));
                }
                default -> {
                    courses.add(new CourseItem(code + "-1", code, 1, "Introduction \u00e0 " + label,
                            "Variables, types et System.out.println()."));
                    courses.add(new CourseItem(code + "-2", code, 2, "Conditions et boucles",
                            "if, switch, for et while."));
                    courses.add(new CourseItem(code + "-3", code, 3, "Programmation orient\u00e9e objet",
                            "Classes, objets et h\u00e9ritage."));
                }
            }
            courses.add(new CourseItem(code + "-1b", code, 1, "Approfondir " + label + " (niv. 1)",
                    "Exercices suppl\u00e9mentaires sur les bases."));
            courses.add(new CourseItem(code + "-2b", code, 2, "Approfondir " + label + " (niv. 2)",
                    "Exercices suppl\u00e9mentaires sur les structures de contr\u00f4le."));
            courses.add(new CourseItem(code + "-3b", code, 3, "Approfondir " + label + " (niv. 3)",
                    "Exercices suppl\u00e9mentaires sur la programmation objet."));
        }
    }
    private void seedExercises() {
        for (LanguageInfo language : ProgrammingLanguages.all()) {
            String code = language.code();
            String level1Keyword = switch (code) {
                case "python" -> "print";
                case "javascript" -> "console.log";
                case "cpp" -> "cout";
                default -> "System.out.println";
            };
            exercises.add(new ExerciseItem(code + "-ex-1", code, 1, "Afficher Bonjour",
                    "Écrire un programme qui affiche « Bonjour » dans la console.",
                    "Facile", level1Keyword));
            exercises.add(new ExerciseItem(code + "-ex-2", code, 2, "Somme de deux nombres",
                    "Lire deux entiers saisis par l'utilisateur et afficher leur somme.",
                    "Moyen", switch (code) {
                        case "python" -> "input";
                        case "javascript" -> "prompt";
                        case "cpp" -> "cin";
                        default -> "Scanner";
                    }));
            String level3Keyword = switch (code) {
                case "python" -> "for";
                case "javascript" -> "for";
                case "cpp" -> "for";
                default -> "for";
            };
            exercises.add(new ExerciseItem(code + "-ex-3", code, 3, "Boucle de raffinage",
                    "Afficher les nombres de 1 à 10 avec une boucle.", "Difficile", level3Keyword));
            exercises.add(new ExerciseItem(code + "-ex-1b", code, 1, "Exercice supplémentaire (niv. 1)",
                    "Afficher un message personnalisé.", "Facile", level1Keyword));
            exercises.add(new ExerciseItem(code + "-ex-2b", code, 2, "Exercice supplémentaire (niv. 2)",
                    "Calculer la moyenne de plusieurs nombres.", "Moyen", switch (code) {
                        case "python" -> "input";
                        case "javascript" -> "prompt";
                        case "cpp" -> "cin";
                        default -> "Scanner";
                    }));
            exercises.add(new ExerciseItem(code + "-ex-3b", code, 3, "Exercice supplémentaire (niv. 3)",
                    "Manipuler une liste d'objets.", "Difficile", level3Keyword));
        }
    }

    private void seedQuestions() {
        questions.put("java", List.of(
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

        questions.put("python", List.of(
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

        questions.put("javascript", List.of(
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

        questions.put("cpp", List.of(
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
