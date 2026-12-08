package model;

/** A recent activity row on the teacher dashboard. */
public record ActivityInfo(String title, String subtitle, String badge, Tone tone,
                           long createdAt) {

    public ActivityInfo(String title, String subtitle, String badge, Tone tone) {
        this(title, subtitle, badge, tone, System.currentTimeMillis());
    }
}
