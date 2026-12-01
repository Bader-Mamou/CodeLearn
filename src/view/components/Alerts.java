package view.components;

import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;
import view.CodiscoLogo;

import java.util.Optional;

/** Styled information and confirmation dialogs. */
public final class Alerts {

    private Alerts() {
    }

    public static void info(Node owner, String message) {
        show(owner, Alert.AlertType.INFORMATION, "CODISCO", message);
    }

    public static void error(Node owner, String message) {
        show(owner, Alert.AlertType.ERROR, "CODISCO", message);
    }

    public static boolean confirm(Node owner, String title, String message) {
        Alert alert = base(owner, Alert.AlertType.CONFIRMATION, title, message,
                ButtonType.OK, ButtonType.CANCEL);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }

    private static void show(Node owner, Alert.AlertType type, String title, String message) {
        base(owner, type, title, message, ButtonType.OK).showAndWait();
    }

    private static Alert base(Node owner, Alert.AlertType type, String title, String message,
                              ButtonType... buttons) {
        Alert alert = new Alert(type, message, buttons);
        alert.setTitle("");
        alert.setHeaderText(null);
        alert.getDialogPane().setMaxWidth(460);
        alert.getDialogPane().getStyleClass().add("app-dialog");

        alert.setGraphic(new CodiscoLogo(48));

        if (owner != null && owner.getScene() != null) {
            Window window = owner.getScene().getWindow();
            if (window != null) {
                alert.initOwner(window);
            }
            alert.getDialogPane().getStylesheets().addAll(owner.getScene().getStylesheets());
        }
        return alert;
    }
}
