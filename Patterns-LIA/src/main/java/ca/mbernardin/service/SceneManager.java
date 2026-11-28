package ca.mbernardin.service;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import ca.mbernardin.App;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Stage;

/**
 * SceneManager
 */
public class SceneManager {
    private static Map<String,Stage> activeStages=new HashMap<>();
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
    public static Parent loadScene(String target){
        try{
            return new FXMLLoader(App.class.getResource(target+".fxml")).load();
        }
        catch(IOException e){
            LoggingService.logIO(e);
            return null;
        }
    }
}
