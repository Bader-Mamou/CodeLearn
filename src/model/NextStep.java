package model;

/** The single best next action suggested on the student home page. */
public record NextStep(String kind, String title, String subtitle, String actionLabel,
                       String id, int level) {

    public static final String REVIEW = "review";
    public static final String COURSE = "course";
    public static final String EXERCISE = "exercise";
    public static final String TEST = "test";
}
