package ca.mbernardin.service;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import ca.mbernardin.App;
import ca.mbernardin.service.exceptions.DuplicateStageException;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.stage.Stage;

/**
 * SceneManager
 * Manages all scene/stage activity.
 * Allows controllers to display {@link Alert}s.
 * @author Mathieu Bernardin
 */
public class SceneManager{
    /**
     * Stores all active stages. Keys should be the fxml name.
     */
    private static Map<String,Stage> activeStages=new HashMap<>();
    /**
     * Stores references to the controllers for all active stages.
     */
    private static Map<String,Object> activeControllers=new HashMap<>();
    // This class should never be instantiated, and so the constructor is made private.
    private SceneManager(){}
    /**
     * Sets up the first stage.
     * @param main - the main stage.
     */
    public static void init(Stage main){
        activeStages.put("main",main);
        setMain("login","Login");
    }
    /**
     * Sets the main stage to the provided fxml.
     * @param target - the name of the fxml to be loaded.
     * @param title - the new title for the stage.
     */
    public static void setMain(String target,String title){
        activeStages.get("main").setScene(new javafx.scene.Scene(loadScene(target)));
        activeStages.get("main").setTitle(title);
        activeStages.get("main").show();
    }
    /**
     * Opens a new window with provided fxml.
     * @param target - the name of the fxml to be loaded.
     * @param title - the title for the new stage.
     */
    public static void openWindow(String target,String title)throws DuplicateStageException{
        if(activeStages.containsKey(target))throw new DuplicateStageException();
        Stage stage=new Stage();
        stage.setScene(new javafx.scene.Scene(loadScene(target)));
        stage.setTitle(title);
        stage.setOnHidden(e->{
            activeStages.remove(target);
            activeControllers.remove(target);
        });
        activeStages.put(target,stage);
        stage.show();
    }
    /**
     * Closes the window with the provided name.
     * @param target - the name of the window to be closed.
     */
    public static void closeWindow(String target){
        if(!activeStages.containsKey(target))return;
        Stage targetStage=activeStages.get(target);
        targetStage.close();   // the onHidden handler removes it from activeStages
    }
    /**
     * Loads into a {@link Parent} the fxml with the provided name.
     * @param target - the name of the fxml to be loaded.
     */
    public static Parent loadScene(String target){
        try{
            FXMLLoader loader=new FXMLLoader(App.class.getResource("view/"+target+".fxml"));
            Parent root=loader.load();
            activeControllers.put(target,loader.getController());
            return root;
        }
        catch(IOException e){
            e.printStackTrace();
            LoggingService.logIO(e);
            return null;
        }
    }
    /**
     * Gets the controller of the provided fxml.
     * @param target - the name of the fxml to get controller of.
     */
    public static Object getController(String target){
        return activeControllers.get(target);
    }
    /**
     * Shows an {@link Alert} to the user.
     * @param message - the message of the alert.
     * @param title - the title of the alert.
     * @param type - the {@link javafx.scene.control.Alert.AlertType} of the alert.
     */
    private static void showAlert(String message,String title,AlertType type){
        Alert alert=new Alert(type);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
    /**
     * Shows an {@link AlertType.Error} to the user.
     * @param message - the message of the error alert.
     * @param title - the title of the error alert.
     */
    public static void showError(String message,String title){showAlert(message,title,AlertType.ERROR);}
    /**
     * Shows an {@link AlertType.INFORMATION} to the user.
     * @param message - the message of the information alert.
     * @param title - the title of the information alert.
     */
    public static void showInfo(String message,String title){showAlert(message,title,AlertType.INFORMATION);}
}