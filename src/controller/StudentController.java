package controller;

import model.CourseInfo;
import model.CourseItem;
import model.ExerciseInfo;
import model.LanguageInfo;
import model.NextStep;
import model.ProgrammingLanguages;
import model.ReviewEntry;
import model.StudentModel;
import model.TestConfig;
import model.TestResult;
import view.StudentView;

import java.util.List;

/** Controller of the student dashboard: mediates between the student model and view. */
public final class StudentController implements StudentView.Listener {

    private final StudentModel model;
    private final StudentView view;
    private final Runnable logout;
    private final Runnable reload;

    public StudentController(StudentModel model, StudentView view, Runnable logout,
                             Runnable reload) {
        this.model = model;
        this.view = view;
        this.logout = logout;
        this.reload = reload;
    }

    public void start() {
        view.setListener(this);
        onNavigate("Accueil");
    }

    @Override
    public void onNavigate(String page) {
        view.setSelectedPage(page);
        switch (page) {
            case "Mes cours":
                view.showCourses(model.courses(), model.currentLevel());
                break;
            case "Exercices":
                view.showExercises(model.exercises(), model.currentLevel());
                break;
            case "Tests":
                view.refreshHearts(model.hearts(), model.maxHearts(), model.heartsRemainingMs());
                view.showTests(model.levelTests());
                break;
            case "Ma progression":
                view.showProgress(model.progressInfo(), model.levels());
                break;
            case "Mon profil":
                List<LanguageInfo> tracks = model.state().availableProgrammingLanguages();
                if (tracks.isEmpty()) {
                    tracks = ProgrammingLanguages.all();
                }
                view.showProfile(model.profile(), StudentModel.availableLanguages(), tracks);
                break;
            default:
                view.showHome(model.summary());
                break;
        }
    }

    @Override
    public void onLogout() {
        logout.run();
    }

    @Override
    public void onOpenCourse(CourseInfo course) {
        if (course != null && !model.levelUnlocked(course.level())) {
            view.showInfo("Ce niveau n'est pas encore accessible. Terminez le niveau "
                    + (course.level() - 1) + " pour le débloquer.");
            return;
        }
        CourseItem item = course == null ? null : model.state().course(course.id());
        if (item == null) {
            view.showError("Ce cours n'est plus disponible.");
            onNavigate("Mes cours");
            return;
        }
        showCourseDetail(item);
    }

    @Override
    public void onOpenCourseById(String courseId) {
        CourseItem item = courseId == null ? null : model.state().course(courseId);
        if (item == null) {
            view.showError("Ce cours n'est plus disponible.");
            onNavigate("Mes cours");
            return;
        }
        if (!model.levelUnlocked(item.level())) {
            view.showInfo("Ce niveau n'est pas encore accessible. Terminez le niveau "
                    + (item.level() - 1) + " pour le débloquer.");
            return;
        }
        showCourseDetail(item);
    }

    private void showCourseDetail(CourseItem item) {
        view.showCourseDetail(model.courseInfo(item), model.courseCompleted(item),
                model.courseExercises(item));
    }

    @Override
    public void onCompleteCourse(CourseInfo course) {
        CourseItem item = course == null ? null : model.state().course(course.id());
        if (item == null) {
            view.showError("Ce cours n'est plus disponible.");
            onNavigate("Mes cours");
            return;
        }
        boolean added = model.completeCourse(item);
        if (added) {
            view.showCourseResult(course);
        } else {
            view.showInfo("Vous avez d\u00e9j\u00e0 termin\u00e9 ce cours.");
        }
    }

    @Override
    public void onOpenExercise(ExerciseInfo exercise) {
        if (exercise != null && !model.levelUnlocked(exercise.level())) {
            view.showInfo("Ce niveau n'est pas encore accessible. Terminez le niveau "
                    + (exercise.level() - 1) + " pour le débloquer.");
            return;
        }
        view.showExerciseDetail(exercise);
    }

    @Override
    public void onOpenNextStep(NextStep step) {
        if (step == null) {
            return;
        }
        switch (step.kind()) {
            case NextStep.COURSE:
                onOpenCourseById(step.id());
                break;
            case NextStep.EXERCISE:
                model.exercises().stream()
                        .filter(exercise -> exercise.id().equals(step.id()))
                        .findFirst()
                        .ifPresentOrElse(this::onOpenExercise,
                                () -> onNavigate("Exercices"));
                break;
            case NextStep.TEST:
                onOpenTest(step.level());
                break;
            case NextStep.REVIEW:
                onOpenReview();
                break;
            default:
                onNavigate("Accueil");
                break;
        }
    }

    @Override
    public void onOpenReview() {
        view.setSelectedPage("Ma progression");
        view.showReview(model.dueReviews());
    }

    @Override
    public void onReviewAnswer(ReviewEntry entry, int selectedIndex) {
        model.answerReview(entry, selectedIndex);
    }

    @Override
    public void onOpenTest(int level) {
        if (model.heartsFor(level) <= 0) {
            view.showInfo(model.noHeartsMessage(level));
            return;
        }
        if (!model.levelUnlocked(level)) {
            view.showInfo("Ce niveau n'est pas encore accessible. Terminez le niveau "
                    + (level - 1) + " pour le débloquer.");
            return;
        }
        TestConfig config = model.testConfig(level);
        view.refreshHearts(model.heartsFor(level), config.maxHearts(),
                model.heartsRemainingMsFor(level));
        view.showTest(level, model.testQuestions(level), config);
    }

    @Override
    public void onSubmitExercise(ExerciseInfo exercise, String code) {
        TestResult result = model.submitExercise(exercise, code);
        view.showExerciseResult(exercise, result);
    }

    @Override
    public void onSubmitTest(int level, List<Integer> selectedOptions, boolean timedOut) {
        TestResult result = model.submitTest(level, selectedOptions, timedOut);
        if (!result.correct()) {
            view.showInfo(model.lostHeartMessage(level));
        }
        TestConfig config = model.testConfig(level);
        view.refreshHearts(model.heartsFor(level), config.maxHearts(),
                model.heartsRemainingMsFor(level));
        view.showTestResult(level, result);
    }

    @Override
    public void onSaveProfile(String name, String language, String track) {
        String error = model.updateProfile(name, language, track);
        if (error != null) {
            view.showError(error);
            return;
        }
        view.showInfo("Profil mis \u00e0 jour.");
        reload.run();
    }
}
