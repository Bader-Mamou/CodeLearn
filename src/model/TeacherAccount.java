package model;

import java.util.List;

/**
 * A teacher account created by the administrator, with the programming
 * languages that teacher is allowed to teach.
 */
public record TeacherAccount(String name, String username, List<String> languages,
                             boolean free, int price) {

    public TeacherAccount {
        languages = List.copyOf(languages);
    }

    public TeacherAccount(String name, String username, List<String> languages) {
        this(name, username, languages, true, 0);
    }

    /** Subscription offer formatted for display. */
    public String subscriptionLabel() {
        return free ? "Gratuit" : price + " DA";
    }
}
