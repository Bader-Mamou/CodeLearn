package view.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import view.CodiscoLogo;
import model.StudentProgress;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/** Dark coffee navigation bar shared by the three workspaces. */
public final class TopBar extends HBox {

    private static final String ACTIVE_TEXT = "#FFFFFF";
    private static final String IDLE_TEXT = "rgba(255,255,255,0.72)";

    private final Map<String, Button> buttons = new LinkedHashMap<>();
    private final Map<String, String> icons = new LinkedHashMap<>();
    private HBox heartsBox;

    public TopBar(String role, String[] keys, String[] labels, String[] iconNames,
                  String tagline, Consumer<String> navigate, Runnable logout) {
        super(12);
        getStyleClass().add("topbar");
        setAlignment(Pos.CENTER_LEFT);
        setPadding(new Insets(8, 20, 2, 20));
        setMinHeight(72);

        StackPane mark = new StackPane(new CodiscoLogo(56));
        mark.setStyle("-fx-background-color: #EFE7D8; -fx-background-radius: 18;");
        mark.setMinSize(56, 56);
        mark.setPrefSize(72, 56);
        mark.setMaxSize(72, 56);

        Label roleLabel = Ui.label(role.toUpperCase(), "topbar-role");
        roleLabel.setAlignment(Pos.CENTER);
        roleLabel.setTextAlignment(javafx.scene.text.TextAlignment.CENTER);
        HBox brandBox = Ui.hbox(11, mark, roleLabel);
        brandBox.setAlignment(Pos.CENTER_LEFT);
        if (tagline != null && !tagline.isBlank()) {
            Tooltip.install(brandBox, new Tooltip(tagline));
        }

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox nav = Ui.hbox(5);
        nav.setAlignment(Pos.CENTER);
        for (int i = 0; i < keys.length; i++) {
            String key = keys[i];
            String icon = iconNames[i];
            icons.put(key, icon);

            Button button = new Button(labels[i], Icons.icon(icon, 16, IDLE_TEXT));
            button.getStyleClass().add("nav-button");
            button.setGraphicTextGap(8);
            button.setAlignment(Pos.CENTER);
            button.setOnAction(e -> navigate.accept(key));
            buttons.put(key, button);
            nav.getChildren().add(button);
        }

        Region divider = new Region();
        divider.getStyleClass().add("topbar-separator");

        Button out = new Button("Déconnexion", Icons.icon("logout", 16, IDLE_TEXT));
        out.getStyleClass().add("nav-button");
        out.setGraphicTextGap(8);
        out.setAlignment(Pos.CENTER);
        out.setOnAction(e -> logout.run());

        heartsBox = new HBox(6);
        heartsBox.setAlignment(Pos.CENTER_LEFT);
        getChildren().addAll(brandBox, spacer, nav, divider, heartsBox, out);
    }

    /** Renders the student hearts inside the top bar navigation area. */
    public void setHearts(int available, long remainingMs) {
        heartsBox.getChildren().clear();
        for (int i = 0; i < StudentProgress.MAX_HEARTS; i++) {
            boolean full = i < available;
            Node heart = Icons.heart(18, full ? "#E74C3C" : "#6E5F53", full);
            if (!full) {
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
            heartsBox.getChildren().add(heart);
        }
    }

    public void setSelected(String key) {
        for (Map.Entry<String, Button> entry : buttons.entrySet()) {
            boolean active = entry.getKey().equals(key);
            Button button = entry.getValue();
            if (active) {
                if (!button.getStyleClass().contains("nav-button-active")) {
                    button.getStyleClass().add("nav-button-active");
                }
            } else {
                button.getStyleClass().remove("nav-button-active");
            }
            button.setGraphic(Icons.icon(icons.get(entry.getKey()), 16,
                    active ? ACTIVE_TEXT : IDLE_TEXT));
        }
    }
}
