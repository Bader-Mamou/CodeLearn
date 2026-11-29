package model;

/**
 * An active subscription between a student and a teacher. The teacher's offer
 * is captured when the student subscribes, so a later price change does not
 * alter an existing subscription.
 */
public record Subscription(String studentUsername, String teacherUsername, String language,
                           boolean free, int price) {

    /** Price formatted in Algerian dinars. */
    public String priceLabel() {
        return free ? "Gratuit" : price + " DA";
    }
}
