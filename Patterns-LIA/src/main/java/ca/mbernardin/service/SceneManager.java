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
 */
public class SceneManager {
    private static Map<String,Stage> activeStages=new HashMap<>();
    private static Map<String,Object> activeControllers=new HashMap<>();
    private SceneManager(){}
    public static void init(Stage main){
        activeStages.put("main",main);
        setMain("login","Login");
    }
    public static void setMain(String target,String title){
        activeStages.get("main").setScene(loadScene(target).getScene());
        activeStages.get("main").setTitle(title);
        activeStages.get("main").show();
    }
    public static void openWindow(String target,String title)throws DuplicateStageException{
        if(activeStages.containsKey(target))throw new DuplicateStageException();
        Stage stage=new Stage();
        stage.setScene(loadScene(target).getScene());
        stage.setTitle(title);
        stage.show();
        activeStages.put(target,stage);
    }
    public static void closeWindow(String target){
        if(activeStages.containsKey(target))return;
        Stage targetStage=activeStages.get(target);
        targetStage.close();
        activeStages.remove(target);
    }
    public static Parent loadScene(String target){
        try{
            FXMLLoader loader=new FXMLLoader(App.class.getResource(target+".fxml"));
            activeControllers.put(target,loader.getController());
            return loader.load();
        }
        catch(IOException e){
            LoggingService.logIO(e);
            return null;
        }
    }
    private static void showAlert(String message,String title,AlertType type){
        Alert alert=new Alert(type);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }
    public static Object getController(String target){
        return activeControllers.get(target);
    }
    public static void showError(String message,String title){showAlert(message,title,AlertType.ERROR);}
    public static void showInfo(String message,String title){showAlert(message,title,AlertType.INFORMATION);}
}
