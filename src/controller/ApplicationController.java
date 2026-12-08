package controller;

import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import model.AdminModel;
import model.AppState;
import model.LanguageInfo;
import model.LoginModel;
import model.ProgrammingLanguages;
import model.Role;
import model.Session;
import model.StudentModel;
import model.Subscription;
import model.TeacherModel;
import model.UserAccount;
import view.AdminView;
import view.LanguageView;
import view.LandingView;
import view.LoginView;
import view.SignUpView;
import view.StudentView;
import view.TeacherView;
import view.components.Theme;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Top-level MVC controller: session, primary stage, onboarding and navigation
 * between the authentication screens and the role-specific workspaces.
 */
public final class ApplicationController implements LoginController.Listener,
        SignUpView.Listener {

    private final AppState state = new AppState();
    private final LoginModel loginModel = new LoginModel(state);
    private final StackPane root = new StackPane();
    private final Stage stage;
    private LoginController loginController;

    private StudentController studentController;
    private String studentUser;
    private String studentLanguage;
    private String studentTrack;

    private TeacherController teacherController;
    private String teacherUser;

    private AdminController adminController;

    public ApplicationController(Stage stage) {
        this.stage = stage;
        Scene scene = new Scene(root, 1320, 840);
        Theme.install(scene);
        root.getStyleClass().add("app-bg");
        stage.setScene(scene);
        stage.setTitle("CODISCO — Plateforme d'apprentissage");
        stage.setMinWidth(1100);
        stage.setMinHeight(720);
    }

    public void start() {
        showLanding();
        stage.show();
        javafx.geometry.Rectangle2D bounds =
                javafx.stage.Screen.getPrimary().getVisualBounds();
        stage.setX(bounds.getMinX() + (bounds.getWidth() - stage.getWidth()) / 2);
        stage.setY(bounds.getMinY() + (bounds.getHeight() - stage.getHeight()) / 2);
    }

    /* ============================================================= LANDING */
    private void showLanding() {
        LandingView view = new LandingView(this::showLogin);
        setView(view);
    }

    /* ============================================================= LOGIN */
    private void showLogin() {
        LoginView view = new LoginView();
        loginController = new LoginController(loginModel, view, this);
        loginController.start();
        setView(view);
    }

    @Override
    public void onLogin(String username, String password) {
        Session session = loginController.authenticate(username, password);
        if (session == null) {
            loginController.showError("Identifiants incorrects. Vérifiez votre identifiant "
                    + "et votre mot de passe.\n\nComptes de démonstration : etudiant / 1234, "
                    + "sara02 / 1234, admin / 1234.");
            return;
        }
        state.setSession(session);
        route(session.role());
    }

    @Override
    public void onOpenSignUp() {
        showSignUp();
    }

    @Override
    public void onBack() {
        showLanding();
    }

    /* ============================================================ SIGN UP */
    private void showSignUp() {
        SignUpView view = new SignUpView();
        view.setListener(this);
        setView(view);
    }

    @Override
    public void onRegister(String name, String username, String password, String confirmation) {
        if (password == null || password.length() < 8) {
            showSignUpError("Le mot de passe doit contenir au moins 8 caractères.");
            return;
        }
        if (!password.equals(confirmation)) {
            showSignUpError("Les deux mots de passe ne correspondent pas.");
            return;
        }

        String error = state.registerStudent(name, username, password);
        if (error != null) {
            showSignUpError(error);
            return;
        }

        Session session = loginController.authenticate(username, password);
        if (session == null) {
            showSignUpError("Le compte a été créé, mais la connexion a échoué. "
                    + "Réessayez depuis l'écran de connexion.");
            return;
        }

        state.setSession(session);
        showLanguageSelection();
    }

    private void showSignUpError(String message) {
        if (root.getChildren().get(0) instanceof SignUpView view) {
            view.showError(message);
        }
    }

    @Override
    public void onBackToLogin() {
        showLogin();
    }

    /* ========================================================= ONBOARDING */
    private void route(Role role) {
        switch (role) {
            case STUDENT -> showLanguageSelection();
            case TEACHER -> showTeacher();
            default -> showAdmin();
        }
    }

    private void showLanguageSelection() {
        LanguageView view = new LanguageView(StudentModel.availableLanguages());
        view.selectLanguage(state.session().language());
        view.setListener(this::showTrackSelection);
        setView(view);
    }

    /**
     * Second onboarding step: the student picks the programming language to
     * learn. Only languages assigned to at least one teacher are offered.
     */
    private void showTrackSelection(String uiLanguage) {
        List<LanguageInfo> available = subscribedLanguages(state.session().username());
        if (available.isEmpty()) {
            available = state.availableProgrammingLanguages();
        }
        if (available.isEmpty()) {
            finishOnboarding(uiLanguage, "java");
            return;
        }

        boolean english = "en".equals(uiLanguage);
        LanguageView view = new LanguageView(
                available,
                english ? "Which language to learn?" : "Quel langage apprendre\u00A0?",
                english ? "These are the languages taught by your teachers."
                        : "Voici les langages enseignés par vos enseignants.",
                english ? "Continue" : "Continuer");
        view.selectLanguage(state.session().programmingLanguage());
        view.setListener(track -> finishOnboarding(uiLanguage, track));
        setView(view);
    }

    private void finishOnboarding(String language, String track) {
        Session current = state.session();
        Subscription subscription = state.subscription(current.username());
        if (subscription != null) {
            UserAccount teacher = state.user(subscription.teacherUsername());
            if (teacher != null && !teacher.languages().contains(track)) {
                track = subscription.language();
            }
        }
        UserAccount user = state.user(current.username());
        if (user != null) {
            user.setLanguage(language);
            user.setTrack(track);
        }
        state.setSession(new Session(Role.STUDENT, current.username(), current.displayName(),
                language, track));
        showStudent();
    }

    /** Languages of the teacher a student is subscribed to, if any. */
    private List<LanguageInfo> subscribedLanguages(String username) {
        Subscription subscription = state.subscription(username);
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

    /* ========================================================== WORKSPACES */
    private void showStudent() {
        Session session = state.session();
        String user = session.username();
        String language = session.language();
        String track = session.programmingLanguage();
        if (studentController == null
                || !Objects.equals(user, studentUser)
                || !Objects.equals(language, studentLanguage)
                || !Objects.equals(track, studentTrack)) {
            String trackLabel = ProgrammingLanguages.label(track);
            StudentView view = new StudentView(user, language, trackLabel);
            studentController = new StudentController(
                    new StudentModel(session, state), view, this::logout, this::reloadStudent);
            studentController.start();
            studentUser = user;
            studentLanguage = language;
            studentTrack = track;
            setView(view);
        } else if (root.getChildren().isEmpty()) {
            setView(new StudentView(user, language, ProgrammingLanguages.label(track)));
        }
    }

    /** Rebuilds the student workspace after a profile/language change. */
    private void reloadStudent() {
        Session current = state.session();
        UserAccount user = state.user(current.username());
        if (user != null) {
            state.setSession(new Session(Role.STUDENT, current.username(), current.displayName(),
                    user.language(), user.track()));
        }
        studentController = null;
        showStudent();
        if (studentController != null) {
            studentController.onNavigate("Mon profil");
        }
    }

    private void showTeacher() {
        String user = state.session().username();
        if (teacherController == null || !Objects.equals(user, teacherUser)) {
            TeacherView view = new TeacherView();
            teacherController = new TeacherController(
                    new TeacherModel(state, state.session()), view, this::logout);
            teacherController.start();
            teacherUser = user;
            setView(view);
        } else if (root.getChildren().isEmpty()) {
            setView(new TeacherView());
        }
    }

    private void showAdmin() {
        if (adminController == null) {
            AdminView view = new AdminView();
            adminController = new AdminController(
                    new AdminModel(state, state.session()), view, this::logout);
            adminController.start();
            setView(view);
        } else if (root.getChildren().isEmpty()) {
            setView(new AdminView());
        }
    }

    private void logout() {
        state.clearSession();
        studentController = null;
        teacherController = null;
        adminController = null;
        studentUser = null;
        teacherUser = null;
        showLogin();
    }

    private void setView(Node view) {
        root.getChildren().setAll(view);
    }
}
