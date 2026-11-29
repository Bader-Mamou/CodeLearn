package model;

import java.util.List;

/** Everything the teacher profile page needs to render itself. */
public record TeacherProfileInfo(String name, String username, List<String> languages,
                                 boolean freeSubscription, int subscriptionPrice,
                                 int subscribers) {

    public TeacherProfileInfo {
        languages = List.copyOf(languages);
    }

    /** Subscription offer formatted for display. */
    public String subscriptionLabel() {
        return freeSubscription ? "Gratuit" : subscriptionPrice + " DA";
    }
}
