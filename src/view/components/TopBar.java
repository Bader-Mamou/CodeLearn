package view.components;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;

/** Transparent navigation bar shared by the three workspaces. */
public final class TopBar extends HBox {

    private static final String ACTIVE_TEXT = "#FFFFFF";
    private static final String IDLE_TEXT = "#483A32";

    private final Map<String, Button> buttons = new LinkedHashMap<>();
    private final Map<String, String> icons = new LinkedHashMap<>();
    private final StackPane mark = new StackPane(Theme.logo(72));

    public TopBar(String role, String[] keys, String[] labels, String[] iconNames,
                  String tagline, Consumer<String> navigate, Runnable logout) {
        this(role, keys, labels, iconNames, tagline, "Déconnexion", navigate, logout);
    }

    public TopBar(String role, String[] keys, String[] labels, String[] iconNames,
                  String tagline, String logoutLabel, Consumer<String> navigate, Runnable logout) {
        super(12);
        getStyleClass().add("topbar");
        setAlignment(Pos.CENTER_LEFT);
        // Left padding matches the page content (34px) so the logo lines up
        // with the “Bonjour, …” heading underneath.
        setPadding(new Insets(8, 20, 2, 34));
        setMinHeight(72);

        mark.getStyleClass().add("logo-mark");
        mark.setMinSize(56, 56);
        mark.setPrefSize(72, 56);
        mark.setMaxSize(72, 56);

        HBox brandBox = Ui.hbox(0, mark);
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
            String lbl = labels[i];
            icons.put(key, icon);

            Button button = new Button(lbl, Icons.icon(icon, 16, IDLE_TEXT));
            button.getStyleClass().add("nav-button");
            button.setGraphicTextGap(8);
            button.setAlignment(Pos.CENTER);
            button.setTooltip(new Tooltip(lbl));
            button.setOnAction(e -> navigate.accept(key));
            buttons.put(key, button);
            nav.getChildren().add(button);
        }

        Region divider = new Region();
        divider.getStyleClass().add("topbar-separator");

        String outText = logoutLabel == null || logoutLabel.isBlank() ? "Déconnexion" : logoutLabel;
        Button out = new Button(outText, Icons.icon("logout", 16, IDLE_TEXT));
        out.getStyleClass().add("nav-button");
        out.setGraphicTextGap(8);
        out.setAlignment(Pos.CENTER);
        out.setTooltip(new Tooltip(outText));
        out.setOnAction(e -> logout.run());

        getChildren().addAll(brandBox, spacer, nav,
                Theme.themeToggle(this::refreshLogo), divider, out);
    }

    private void refreshLogo() {
        mark.getChildren().setAll(Theme.logo(72));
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

    /**
     * Ajoute un mini-séparateur vertical dans la barre de navigation après le bouton
     * à l'index {@code afterIndex} (0-based). Permet de regrouper visuellement les
     * onglets (Loi de Hick, Gestalt de proximité).
     */
    public void addNavSeparator(int afterIndex) {
        // La nav HBox commence à l'index 2 dans getChildren (brandBox, spacer, nav, ...)
        // On opère directement sur les enfants de la nav HBox
        // Chercher la HBox nav (3ème enfant)
        if (getChildren().size() < 3) return;
        // nav est le 3ème noeud (index 2)
        javafx.scene.Node navNode = getChildren().get(2);
        if (!(navNode instanceof javafx.scene.layout.HBox nav)) return;
        if (afterIndex < 0 || afterIndex >= nav.getChildren().size()) return;

        Region sep = new Region();
        sep.getStyleClass().add("topbar-separator");
        sep.setMinHeight(20);
        sep.setMaxHeight(20);
        nav.getChildren().add(afterIndex + 1, sep);
    }
}
