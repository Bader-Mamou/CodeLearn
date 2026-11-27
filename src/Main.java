import controller.ApplicationController;
import javafx.application.Application;
import javafx.stage.Stage;

/** JavaFX entry point. */
public class Main extends Application {

    @Override
    public void start(Stage stage) {
        new ApplicationController(stage).start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
