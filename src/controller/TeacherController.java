package controller;

import model.TestConfig;
import model.TestQuestion;
import model.TeacherModel;
import view.TeacherView;

import java.util.List;

/** Controller of the teacher workspace. */
public final class TeacherController implements TeacherView.Listener {

    private final TeacherModel model;
    private final TeacherView view;
    private final Runnable logout;

    public TeacherController(TeacherModel model, TeacherView view, Runnable logout) {
        this.model = model;
        this.view = view;
        this.logout = logout;
    }

    public void start() {
        view.setListener(this);
        onNavigate("Tableau de bord");
    }

    @Override
    public void onNavigate(String page) {
        view.setSelectedPage(page);
        switch (page) {
            case "Gestion des cours":
                view.showCourses(model.courses(), model.languageInfos());
                break;
            case "Niveaux":
                view.showLevels(model.teacherLevels(), model.languageInfos(),
                        model.courses(), model.exercises(), model.questions(),
                        model.testConfigs());
                break;
            case "Exercices":
                view.showExercises(model.exercises(), model.languageInfos());
                break;
            case "Tests":
                view.showEvaluations(model.questions(), model.languageInfos());
                break;
            case "Mon profil":
                view.showProfile(model.profile());
                break;
            case "Suivi des apprenants":
                view.showStudents(model.students());
                break;
            default:
                view.showDashboard(model.summary());
                break;
        }
    }

    @Override
    public void onRemoveStudent(String username) {
        String error = model.removeStudent(username);
        if (error != null) {
            view.showError(error);
            return;
        }
        view.showInfo("Étudiant retiré de vos abonnés.");
        onNavigate("Suivi des apprenants");
    }

    @Override
    public void onLogout() {
        logout.run();
    }

    @Override
    public void onSaveCourse(String id, String track, int level, String title, String description, String content) {
        String error = id == null
                ? model.addCourse(track, level, title, description, content)
                : model.updateCourse(id, track, level, title, description, content);
        if (error != null) {
            view.showError(error);
            return;
        }
        view.showInfo(id == null
                ? "Cours \u00ab " + title.trim() + " \u00bb cr\u00e9\u00e9."
                : "Cours \u00ab " + title.trim() + " \u00bb mis \u00e0 jour.");
        onNavigate("Niveaux");
    }

    @Override
    public void onDeleteCourse(String id) {
        String error = model.deleteCourse(id);
        if (error != null) {
            view.showError(error);
            return;
        }
        view.showInfo("Cours supprim\u00e9.");
        onNavigate("Niveaux");
    }

    @Override
    public void onSaveQuestion(String track, int questionIndex, int level, String prompt,
                               String hint, List<String> options, int correctIndex,
                               TestConfig config) {
        if (config != null) {
            String cfgError = model.updateTestConfig(track, level,
                    config.durationMinutes(), config.passThreshold(),
                    config.maxHearts(), config.heartRefillHours());
            if (cfgError != null) {
                view.showError(cfgError);
                return;
            }
        }
        TestQuestion question = new TestQuestion(level, prompt, hint, options, correctIndex);
        String error = questionIndex < 0
                ? model.addQuestion(track, question)
                : model.updateQuestion(track, questionIndex, question);
        if (error != null) {
            view.showError(error);
            return;
        }
        view.showInfo(questionIndex < 0 ? "Question cr\u00e9\u00e9e." : "Question mise \u00e0 jour.");
        onNavigate("Niveaux");
    }

    @Override
    public void onSaveTestConfig(String track, int level, int durationMinutes,
                                 int passThreshold, int maxHearts, int heartRefillHours) {
        String error = model.updateTestConfig(track, level, durationMinutes, passThreshold,
                maxHearts, heartRefillHours);
        if (error != null) {
            view.showError(error);
            return;
        }
        view.showInfo("Crit\u00e8res du test (niveau " + level + ") enregistr\u00e9s.");
        onNavigate("Niveaux");
    }

    @Override
    public void onDeleteQuestion(String track, int questionIndex) {
        String error = model.deleteQuestion(track, questionIndex);
        if (error != null) {
            view.showError(error);
            return;
        }
        view.showInfo("Question supprim\u00e9e.");
        onNavigate("Niveaux");
    }

    @Override
    public void onSaveExercise(String id, String track, int level, String title,
                               String description, String difficulty, String expectedKeyword,
                               String expectedOutput, List<String> hints, String courseId) {
        String error = id == null
                ? model.addExercise(track, level, title, description, difficulty,
                        expectedKeyword, expectedOutput, hints, courseId)
                : model.updateExercise(id, track, level, title, description, difficulty,
                        expectedKeyword, expectedOutput, hints, courseId);
        if (error != null) {
            view.showError(error);
            return;
        }
        view.showInfo(id == null
                ? (courseId == null ? "Exercice cr\u00e9\u00e9." : "Exercice ajout\u00e9 au cours.")
                : "Exercice mis \u00e0 jour.");
        onNavigate("Niveaux");
    }

    @Override
    public void onDeleteExercise(String id) {
        String error = model.deleteExercise(id);
        if (error != null) {
            view.showError(error);
            return;
        }
        view.showInfo("Exercice supprim\u00e9.");
        onNavigate("Niveaux");
    }

    @Override
    public void onSaveSubscriptionOffer(boolean free, String price) {
        String error = model.updateSubscriptionOffer(free, price);
        if (error != null) {
            view.showError(error);
            return;
        }
        view.showInfo(free ? "Abonnement gratuit activ\u00e9."
                : "Abonnement payant mis \u00e0 jour.");
        onNavigate("Mon profil");
    }

    @Override
    public void onSaveLevelSettings(String track, int level, String title,
                                    String description, int passThreshold) {
        String error = model.updateLevelSettings(track, level, title, description, passThreshold);
        if (error != null) {
            view.showError(error);
            return;
        }
        view.showInfo("Param\u00e8tres du niveau " + level + " enregistr\u00e9s.");
        onNavigate("Niveaux");
    }
}
