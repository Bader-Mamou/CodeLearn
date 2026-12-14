package view.components;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.Circle;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Screen;
import javafx.stage.Window;
import model.ActivityInfo;
import model.StatInfo;
import model.Tone;

import java.util.List;
import java.util.function.Consumer;

/** Small factory methods shared by every JavaFX view. */
public final class Ui {

    private Ui() {
    }

    /* --------------------------------------------------------------- basics */
    public static Label label(String text, String... classes) {
        Label label = new Label(text == null ? "" : text);
        label.getStyleClass().addAll(classes);
        return label;
    }

    public static Label title(String text) {
        return label(text, "title-lg");
    }

    public static Label heading(String text) {
        return label(text, "title-md");
    }

    public static Label muted(String text) {
        return label(text, "muted", "body");
    }

    public static Label eyebrow(String text) {
        return label(text, "eyebrow");
    }

    public static Label wrapped(Label label) {
        label.setWrapText(true);
        return label;
    }

    public static VBox vbox(double gap, Node... children) {
        VBox box = new VBox(gap, children);
        box.setFillWidth(true);
        return box;
    }

    public static HBox hbox(double gap, Node... children) {
        HBox box = new HBox(gap, children);
        box.setAlignment(Pos.CENTER_LEFT);
        box.setFillHeight(true);
        return box;
    }

    /** Search field wired to a consumer whenever its text changes. */
    public static TextField searchField(String prompt, Consumer<String> onChange) {
        TextField field = new TextField();
        field.setPromptText(prompt);
        field.getStyleClass().add("field");
        field.setPrefWidth(280);
        field.textProperty().addListener((observable, oldValue, newValue) ->
                onChange.accept(newValue == null ? "" : newValue));
        return field;
    }

    /** Row used to group search fields and filters on every filtered screen. */
    public static HBox filterBar(Node... children) {
        HBox bar = hbox(12, children);
        bar.getStyleClass().add("filter-bar");
        return bar;
    }

    public static HBox row(Node... children) {
        return hbox(12, children);
    }

    public static Region grow() {
        Region region = new Region();
        HBox.setHgrow(region, Priority.ALWAYS);
        VBox.setVgrow(region, Priority.ALWAYS);
        return region;
    }

    public static Region gap(double width) {
        Region region = new Region();
        region.setMinWidth(width);
        region.setPrefWidth(width);
        region.setMaxWidth(width);
        return region;
    }

    public static Region divider() {
        Region line = new Region();
        line.getStyleClass().add("divider");
        line.setMaxWidth(Double.MAX_VALUE);
        return line;
    }

    public static Region verticalDivider() {
        Region line = new Region();
        line.setStyle("-fx-background-color: -sand-deep;");
        line.setMinWidth(1);
        line.setPrefWidth(1);
        line.setMaxWidth(1);
        line.setMaxHeight(Double.MAX_VALUE);
        return line;
    }

    /* -------------------------------------------------------------- buttons */
    public static Button button(String text, String... classes) {
        Button button = new Button(text);
        button.getStyleClass().addAll(classes);
        return button;
    }

    public static Button primary(String text, String icon, Runnable action) {
        Button button = button(text, "primary-button");
        if (icon != null) {
            button.setGraphic(Icons.icon(icon, 16, "#FFFFFF"));
            button.setGraphicTextGap(9);
        }
        button.setOnAction(e -> action.run());
        return button;
    }

    public static Button secondary(String text, String icon, Runnable action) {
        Button button = button(text, "secondary-button");
        if (icon != null) {
            button.setGraphic(Icons.icon(icon, 15, "#4A7C59"));
            button.setGraphicTextGap(8);
        }
        button.setOnAction(e -> action.run());
        return button;
    }

    public static Button ghost(String text, Runnable action) {
        Button button = button(text, "ghost-button");
        button.setOnAction(e -> action.run());
        return button;
    }

    public static Button danger(String text, String icon, Runnable action) {
        Button button = button(text, "danger-button");
        if (icon != null) {
            button.setGraphic(Icons.icon(icon, 15, "#C0392B"));
            button.setGraphicTextGap(7);
        }
        button.setOnAction(e -> action.run());
        return button;
    }

    public static Button textButton(String text, Runnable action) {
        Button button = button(text, "text-button");
        button.setOnAction(e -> action.run());
        return button;
    }

    public static Button iconButton(String icon, String tooltip, Runnable action) {
        Button button = button("", "icon-button");
        button.setGraphic(Icons.icon(icon, 17, "#2C2420"));
        button.setTooltip(new javafx.scene.control.Tooltip(tooltip));
        button.setOnAction(e -> action.run());
        return button;
    }

    public static Button smallSecondary(String text, String icon, Runnable action) {
        Button button = secondary(text, icon, action);
        button.getStyleClass().add("small-button");
        return button;
    }

    /* --------------------------------------------------------------- badges */
    public static Label badge(String text, String variant) {
        return label(text, "badge", variant);
    }

    public static Label toneBadge(String text, Tone tone) {
        return badge(text, Theme.toneClass(tone));
    }

    public static Node toneDot(Tone tone) {
        Circle circle = new Circle(4.5);
        circle.getStyleClass().add(Theme.toneDotClass(tone));
        StackPane holder = new StackPane(circle);
        holder.setMinSize(10, 10);
        holder.setPrefSize(10, 10);
        holder.setMaxSize(10, 10);
        return holder;
    }

    /* --------------------------------------------------------------- cards */
    public static VBox card(Node... children) {
        VBox box = vbox(12, children);
        box.getStyleClass().add("card");
        return box;
    }

    public static VBox cardFlat(Node... children) {
        VBox box = vbox(10, children);
        box.getStyleClass().add("card-flat");
        return box;
    }

    /** Applies the greyed-out visual state of a locked card or row to the whole node. */
    public static void setLocked(Node node) {
        if (node != null) {
            node.getStyleClass().add("card-locked");
        }
    }

    public static VBox formField(String labelText, Node field) {
        return formField(labelText, field, true);
    }

    /** Same as {@link #formField(String, Node)} without the required marker. */
    public static VBox optionalFormField(String labelText, Node field) {
        return formField(labelText, field, false);
    }

    public static VBox formField(String labelText, Node field, boolean required) {
        Label label = label(labelText, "field-label");
        Label star = label("*", "field-label", "required-star");
        star.setVisible(required);
        star.setManaged(required);
        HBox labelRow = hbox(3, label, star);
        labelRow.setAlignment(Pos.CENTER_LEFT);
        VBox box = vbox(6, labelRow, field);
        if (field instanceof Region region) {
            region.setMaxWidth(Double.MAX_VALUE);
        }
        return box;
    }

    /** Shows or hides the required marker of a field built with {@link #formField}. */
    public static void setRequired(VBox field, boolean required) {
        if (field == null) {
            return;
        }
        for (Node child : field.getChildren()) {
            if (child instanceof HBox row) {
                for (Node node : row.getChildren()) {
                    if (node.getStyleClass().contains("required-star")) {
                        node.setVisible(required);
                        node.setManaged(required);
                    }
                }
            }
        }
    }

    public static VBox banner(String message, boolean success) {
        Label label = wrapped(label(message, "body"));
        VBox box = vbox(0, label);
        box.getStyleClass().addAll("banner", success ? "banner-success" : "banner-warning");
        return box;
    }

    /* ------------------------------------------------------------- progress */
    public static ProgressBar progress(double percent) {
        return progress(percent, null);
    }

    public static ProgressBar progress(double percent, String variant) {
        ProgressBar bar = new ProgressBar(Math.max(0, Math.min(1, percent / 100.0)));
        bar.setMaxWidth(Double.MAX_VALUE);
        if (variant != null) {
            bar.getStyleClass().add(variant);
        }
        return bar;
    }

    /** Circular progress ring with its percentage in the middle. */
    public static StackPane ring(int percent, double size) {
        double stroke = Math.max(7, size * 0.075);
        double radius = size / 2 - stroke;
        double centerX = size / 2;
        double centerY = size / 2;

        Circle track = new Circle(centerX, centerY, radius);
        track.setFill(Color.TRANSPARENT);
        track.getStyleClass().add("ring-track");
        track.setStrokeWidth(stroke);

        Arc value = new Arc(centerX, centerY, radius, radius, 90, -3.6 * Math.max(0, Math.min(100, percent)));
        value.setType(ArcType.OPEN);
        value.setFill(Color.TRANSPARENT);
        value.getStyleClass().add("ring-value");
        value.setStrokeWidth(stroke);
        value.setStrokeLineCap(StrokeLineCap.ROUND);

        Label number = label(percent + "%", "title-md");
        number.setStyle("-fx-font-size: " + Math.round(size * 0.24) + "px; -fx-font-weight: bold;");
        Label caption = label("global", "muted");
        caption.setStyle("-fx-font-size: 10px;");

        VBox center = vbox(0, number, caption);
        center.setAlignment(Pos.CENTER);

        StackPane pane = new StackPane(track, value, center);
        pane.setMinSize(size, size);
        pane.setPrefSize(size, size);
        pane.setMaxSize(size, size);
        return pane;
    }

    /* ----------------------------------------------------------- stat cards */
    public static HBox statCard(StatInfo stat, String icon) {
        StackPane iconBox = new StackPane(Icons.icon(icon, 19, "#4A7C59"));
        iconBox.getStyleClass().add("stat-icon");
        iconBox.setMinSize(40, 40);
        iconBox.setPrefSize(40, 40);
        iconBox.setMaxSize(40, 40);

        Label value = label(stat.value(), "title-lg");
        value.getStyleClass().add(Theme.toneTextClass(stat.tone()));
        value.setStyle("-fx-font-size: 22px;");
        Label caption = label(stat.label(), "muted");
        caption.setStyle("-fx-font-size: 11px;");

        VBox texts = vbox(1, value, caption);
        HBox box = hbox(12, iconBox, texts);
        box.getStyleClass().add("card-flat");
        box.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    public static HBox activityRow(ActivityInfo activity) {
        Node dot = toneDot(activity.tone());
        Label title = label(activity.title(), "body");
        title.setWrapText(true);
        VBox texts = vbox(1, title, label(activity.subtitle(), "muted"));
        HBox row = hbox(10, dot, texts);
        row.setAlignment(Pos.TOP_LEFT);
        row.setPadding(new Insets(6, 0, 6, 0));
        HBox.setHgrow(texts, Priority.ALWAYS);
        if (activity.badge() != null && !activity.badge().isBlank()) {
            row.getChildren().addAll(grow(), toneBadge(activity.badge(), activity.tone()));
        }
        return row;
    }

    /* --------------------------------------------------------------- pages */
    public static VBox pageHeader(String title, String subtitle, Node actions) {
        Label titleLabel = label(title, "title-lg");
        Label subtitleLabel = wrapped(label(subtitle, "muted", "body"));
        VBox texts = vbox(4, titleLabel, subtitleLabel);
        HBox header = hbox(16, texts);
        if (actions != null) {
            header.getChildren().addAll(grow(), actions);
        }
        return vbox(0, header);
    }

    public static VBox page(String title, String subtitle, Node actions, Node... blocks) {
        VBox page = vbox(20);
        page.setPadding(new Insets(28, 34, 34, 34));
        page.getChildren().add(pageHeader(title, subtitle, actions));
        page.getChildren().addAll(blocks);
        page.setAlignment(Pos.TOP_LEFT);
        return page;
    }

    public static ScrollPane scroll(Node content) {
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setPannable(true);
        scroll.getStyleClass().add("content-scroll");
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");
        return scroll;
    }

    /**
     * Wraps a dialog form in a scroll pane whose height is capped to the screen.
     * This keeps the validation buttons of long forms visible on small displays.
     */
    public static StackPane dialogContent(Node content) {
        if (content instanceof Region region) {
            region.setMaxWidth(Double.MAX_VALUE);
        }
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        scroll.setMinHeight(0);
        scroll.getStyleClass().add("dialog-scroll");
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        Screen screen = Screen.getPrimary();
        double screenHeight = screen == null ? 900 : screen.getVisualBounds().getHeight();
        double cap = Math.max(420, screenHeight * 0.78);
        double width = content instanceof Region region && region.getPrefWidth() > 0
                ? region.getPrefWidth() : 460;
        scroll.setPrefViewportWidth(width + 18);
        scroll.setPrefWidth(width + 18);
        double contentHeight = content.prefHeight(width);
        double viewport = contentHeight > 0 ? Math.min(contentHeight + 16, cap) : cap;
        scroll.setPrefHeight(viewport);
        scroll.setPrefViewportHeight(viewport);

        StackPane wrapper = new StackPane(scroll);
        wrapper.setAlignment(Pos.TOP_CENTER);
        wrapper.setMinHeight(0);
        return wrapper;
    }

    /**
     * Applies the app stylesheets, enables resizing, measures the styled form
     * height so dialogs open tall enough without manual resizing, and centers
     * the dialog on its owner window.
     */
    public static void styleDialog(Dialog<?> dialog, Node ownerNode) {
        if (ownerNode != null && ownerNode.getScene() != null) {
            dialog.getDialogPane().getStylesheets().addAll(ownerNode.getScene().getStylesheets());
            Window owner = ownerNode.getScene().getWindow();
            if (owner != null) {
                dialog.initOwner(owner);
                dialog.setOnShowing(event -> sizeDialogContent(dialog, owner));
                dialog.setOnShown(event -> finishDialogLayout(dialog, owner));
            }
        }
        dialog.setResizable(true);
        dialog.getDialogPane().getStyleClass().add("app-dialog");
    }

    /** Recomputes dialog height after dynamic form fields change visibility. */
    public static void refreshDialogSize(Dialog<?> dialog, Node ownerNode) {
        if (dialog == null || !dialog.isShowing() || ownerNode == null || ownerNode.getScene() == null) {
            return;
        }
        Window owner = ownerNode.getScene().getWindow();
        if (owner == null) {
            return;
        }
        Platform.runLater(() -> {
            sizeDialogContent(dialog, owner);
            finishDialogLayout(dialog, owner);
        });
    }

    private static void sizeDialogContent(Dialog<?> dialog, Window owner) {
        DialogPane pane = dialog.getDialogPane();
        pane.applyCss();
        pane.layout();

        Rectangle2D bounds = screenBoundsFor(owner);
        double maxWidth = Math.max(360, bounds.getWidth() - 48);
        double maxHeight = Math.max(360, bounds.getHeight() - 48);

        ScrollPane scroll = findDialogScroll(pane.getContent());
        if (scroll != null && scroll.getContent() != null) {
            Node inner = scroll.getContent();
            double width = inner instanceof Region region && region.getPrefWidth() > 0
                    ? region.getPrefWidth() : scroll.getPrefViewportWidth();
            if (width <= 0) {
                width = 460;
            }
            double viewportWidth = Math.min(width + 18, maxWidth - 48);
            scroll.setPrefViewportWidth(viewportWidth);
            scroll.setPrefWidth(viewportWidth);

            inner.applyCss();
            double contentHeight = inner.prefHeight(width);
            double otherHeight = pane.prefHeight(viewportWidth) - scroll.getPrefViewportHeight();
            double chrome = otherHeight > 40 ? otherHeight : 160;
            double maxViewport = Math.max(280, maxHeight - chrome - 40);
            double viewportHeight = contentHeight > 0
                    ? Math.min(contentHeight + 16, maxViewport)
                    : maxViewport;
            scroll.setPrefViewportHeight(viewportHeight);
            scroll.setPrefHeight(viewportHeight);
            pane.setPrefWidth(Region.USE_COMPUTED_SIZE);
            pane.setPrefHeight(Region.USE_COMPUTED_SIZE);
            pane.requestLayout();
        }
    }

    private static void finishDialogLayout(Dialog<?> dialog, Window owner) {
        DialogPane pane = dialog.getDialogPane();
        pane.applyCss();
        pane.layout();
        Window dialogWindow = pane.getScene() == null ? null : pane.getScene().getWindow();
        if (dialogWindow != null) {
            dialogWindow.sizeToScene();
        }
        clampDialogToScreen(dialog, owner);
        centerDialog(dialog, owner);
    }

    private static ScrollPane findDialogScroll(Node node) {
        if (node instanceof ScrollPane scroll) {
            return scroll;
        }
        if (node instanceof Parent parent) {
            for (Node child : parent.getChildrenUnmodifiable()) {
                ScrollPane found = findDialogScroll(child);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }

    private static Rectangle2D screenBoundsFor(Window owner) {
        List<Screen> screens = Screen.getScreensForRectangle(
                owner.getX(), owner.getY(), owner.getWidth(), owner.getHeight());
        Screen screen = screens.isEmpty() ? Screen.getPrimary() : screens.get(0);
        return screen.getVisualBounds();
    }

    private static void clampDialogToScreen(Dialog<?> dialog, Window owner) {
        Rectangle2D bounds = screenBoundsFor(owner);
        double maxWidth = Math.max(360, bounds.getWidth() - 48);
        double maxHeight = Math.max(360, bounds.getHeight() - 48);
        dialog.setWidth(Math.min(dialog.getWidth(), maxWidth));
        dialog.setHeight(Math.min(dialog.getHeight(), maxHeight));
    }

    private static void centerDialog(Dialog<?> dialog, Window owner) {
        double width = dialog.getWidth();
        double height = dialog.getHeight();
        double x = owner.getX() + (owner.getWidth() - width) / 2;
        double y = owner.getY() + (owner.getHeight() - height) / 2;

        Rectangle2D bounds = screenBoundsFor(owner);
        x = Math.max(bounds.getMinX(), Math.min(x, bounds.getMaxX() - width));
        y = Math.max(bounds.getMinY(), Math.min(y, bounds.getMaxY() - height));

        dialog.setX(x);
        dialog.setY(y);
    }

    public static VBox sectionTitle(String title, String actionText, Runnable action) {
        HBox row = hbox(12, label(title, "title-md"));
        if (actionText != null) {
            row.getChildren().addAll(grow(), textButton(actionText, action));
        }
        return vbox(10, row);
    }

    public static Label empty(String text) {
        Label label = wrapped(label(text, "muted"));
        label.setPadding(new Insets(18));
        return label;
    }

    /* --------------------------------------------------------------- helpers */
    public static String hex(Color color) {
        return String.format("#%02X%02X%02X",
                (int) Math.round(color.getRed() * 255),
                (int) Math.round(color.getGreen() * 255),
                (int) Math.round(color.getBlue() * 255));
    }

    public static void fillWidth(Region region) {
        region.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(region, Priority.ALWAYS);
    }

    /** Faint code-themed decoration for the app background (low-opacity texture). */
    public static Pane codeDecorations() {
        Pane p = new Pane();
        p.setPickOnBounds(false);
        p.setMouseTransparent(true);
        String[] symbols = {"{ }", "</>", ";", "{", "}", "</>", "{ }", "</>", ";"};
        double[] opacities = {0.07, 0.06, 0.08, 0.06, 0.06, 0.05, 0.05, 0.05, 0.05};
        double[][] positions = {{40, 120, -5}, {900, 80, 8}, {950, 400, 15}, {60, 600, -8}, {900, 580, 10}, {480, 650, 5}, {200, 300, -3}, {700, 500, 6}, {300, 500, 9}};
        for (int i = 0; i < symbols.length; i++) {
            Text t = new Text(symbols[i]);
            t.getStyleClass().add("code-decoration");
            t.setOpacity(opacities[i]);
            t.setFont(Font.font("Consolas", FontWeight.BOLD, 96));
            t.setLayoutX(positions[i][0]);
            t.setLayoutY(positions[i][1]);
            t.setRotate(positions[i][2]);
            p.getChildren().add(t);
        }
        return p;
    }

    /**
     * Crée un overlay de chargement semi-transparent avec un spinner.
     * Utilisé pour signaler à l'utilisateur qu'une opération est en cours
     * (critère Bastien & Scapin : feedback, charge mentale).
     * Ajoutez-le sur un StackPane parent, puis retirez-le quand l'opération est terminée.
     */
    public static StackPane loadingOverlay(String message) {
        ProgressIndicator spinner = new ProgressIndicator();
        spinner.setMaxSize(48, 48);
        spinner.setStyle("-fx-progress-color: -moss;");

        Label msg = label(message == null ? "Chargement…" : message, "muted");
        msg.setStyle("-fx-font-size: 13px;");

        VBox box = vbox(12, spinner, msg);
        box.setAlignment(Pos.CENTER);
        box.getStyleClass().add("loading-card");
        box.setMaxSize(200, 140);

        StackPane overlay = new StackPane(box);
        overlay.getStyleClass().add("loading-shade");
        overlay.setAlignment(Pos.CENTER);
        return overlay;
    }

    /**
     * Affiche une boîte de dialogue d'aide contextuelle.
     * Paramètres : titre de la section, liste des raccourcis/règles à afficher.
     * (Heuristique Nielsen 10 : aide & documentation)
     */
    public static void showHelp(String title, String... lines) {
        javafx.scene.control.Alert alert =
                new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle("Aide — " + title);
        alert.setHeaderText(title);
        alert.setGraphic(Theme.logo(40));
        alert.getDialogPane().getStylesheets().setAll(Theme.stylesheets());

        VBox content = vbox(8);
        for (String line : lines) {
            Label l = label("• " + line, "body");
            l.setWrapText(true);
            content.getChildren().add(l);
        }
        content.setPadding(new Insets(8));
        content.setMaxWidth(400);

        ScrollPane scroll = scroll(content);
        scroll.setMaxHeight(300);
        scroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        alert.getDialogPane().setContent(scroll);
        alert.getDialogPane().setMinWidth(460);
        alert.showAndWait();
    }
}
