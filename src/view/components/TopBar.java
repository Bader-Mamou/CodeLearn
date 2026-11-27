package view.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/** Dark coffee navigation bar shared by the three workspaces. */
public final class TopBar extends HBox {

    private static final String ACTIVE_TEXT = "#FCFAF5";
    private static final String IDLE_TEXT = "#EFE7D8";

    private final Map<String, Button> buttons = new LinkedHashMap<>();
    private final Map<String, String> icons = new LinkedHashMap<>();

    public TopBar(String role, String[] keys, String[] labels, String[] iconNames,
                  String tagline, Consumer<String> navigate, Runnable logout) {
        super(12);
        getStyleClass().add("topbar");
        setAlignment(Pos.CENTER_LEFT);
        setPadding(new Insets(12, 20, 12, 20));

        StackPane mark = new StackPane(Icons.icon("code", 19, "#FCFAF5"));
        mark.getStyleClass().add("brand-mark");

        Label brand = Ui.label("CodeLearn", "brand-title");
        Label roleLabel = Ui.label(role.toUpperCase(), "topbar-role");
        VBox brandText = Ui.vbox(0, brand, roleLabel);
        HBox brandBox = Ui.hbox(11, mark, brandText);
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

        getChildren().addAll(brandBox, spacer, nav, divider, out);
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
