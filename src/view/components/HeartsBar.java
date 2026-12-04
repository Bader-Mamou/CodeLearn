package view.components;

import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import model.StudentProgress;

/** Displays the student's remaining hearts next to the tests. */
public final class HeartsBar extends HBox {

    public HeartsBar(int available, long remainingMs) {
        this(available, StudentProgress.MAX_HEARTS, remainingMs);
    }

    public HeartsBar(int available, int maxHearts, long remainingMs) {
        super(6);
        setAlignment(Pos.CENTER_LEFT);
        setHearts(available, maxHearts, remainingMs);
    }

    /** Renders the hearts using the default maximum cap. */
    public void setHearts(int available, long remainingMs) {
        setHearts(available, StudentProgress.MAX_HEARTS, remainingMs);
    }

    /** Renders the hearts, highlighting the ones that have already been refilled. */
    public void setHearts(int available, int maxHearts, long remainingMs) {
        getChildren().clear();
        int total = Math.max(1, maxHearts);
        for (int i = 0; i < total; i++) {
            boolean full = i < available;
            Node heart = Icons.heart(18, full ? "#E74C3C" : "#6E5F53", full);
            if (full) {
                Tooltip.install(heart, new Tooltip("Cœur disponible"));
            } else {
                heart.setCursor(Cursor.HAND);
                Tooltip.install(heart, new Tooltip("Cœur en recharge — cliquez pour voir le temps restant"));
                heart.setOnMouseClicked(event -> {
                    long totalSeconds = (long) Math.ceil(remainingMs / 1000.0);
                    long hours = totalSeconds / 3600;
                    long minutes = (totalSeconds % 3600) / 60;
                    long seconds = totalSeconds % 60;
                    String message = hours > 0
                            ? ("Le cœur reviendra dans " + hours + " h " + minutes + " min.")
                            : ("Le cœur reviendra dans " + minutes + " min " + seconds + " s.");
                    Alerts.info(this, message);
                });
            }
            getChildren().add(heart);
        }
    }
}
