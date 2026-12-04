package ca.mbernardin;

import javafx.application.Application;
import javafx.stage.Stage;

import java.io.IOException;

import ca.mbernardin.service.SceneManager;

/**
 * Base {@link Application} that this app runs off of.
 * This app's Main Class.
 * @author Mathieu Bernardin
 */
public class App extends Application{
    /**
     * Entry point for this app.
     * @param args - cli arguments passed to the app.
     * @throws IOException if something goes wrong.
     */
    public static void main( String[] args ) throws IOException {
        launch(args);
    }
    /**
     * Starts the OpenJFX component of this app.
     * @param stage - the main stage.
     * @throws Exception if something goes wrong.
     */
    @Override
    public void start(Stage stage) throws Exception {
        ca.mbernardin.dao.DatabaseAccessObject.intializeDatabase();
        SceneManager.init(stage);
    }
}