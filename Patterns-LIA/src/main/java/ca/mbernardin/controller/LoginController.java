package ca.mbernardin.controller;
import ca.mbernardin.model.Session;
import ca.mbernardin.model.User;
import ca.mbernardin.service.LoginService;
import ca.mbernardin.service.LoggingService;
import javafx.scene.control.Alert;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import java.io.IOException;
import java.util.Locale;

/**
 * Controller for the login interface of the conference management application.
 * @author Manal
 */
public class LoginController{
    @FXML
    private ChoiceBox<Locale> LangChoiceBox;
    @FXML
    private TextField emailTextFeild;
    @FXML
    private Button loginButton;
    @FXML
    private PasswordField passwordField;
    @FXML
    private Button signupButton;
  
    /**
     * Initializes the login interface by populating the language selection ComboBox and setting English as the default language.
     */
    @FXML
    public void initialize(){
    	LangChoiceBox.getItems().addAll(Locale.CANADA, Locale.CANADA_FRENCH);
    	LangChoiceBox.setValue(Session.getLocale());
    	
    } 
    /**
     * Validates user credentials.
     */
    @FXML
    void Login(ActionEvent event){
     String email = emailTextFeild.getText().trim();
     String password = passwordField.getText();
   User user = LoginService.authenticate(email, password);
      if(user == null) {
            showError("Invalid email or password.");
         return;
    	    }
         Session.setCurrentUser(user);
    	   openWndow(user.getUsertype());
    	}
    /**
     * Opens the registration screen.
     */
    @FXML
    void SignUp(ActionEvent event){
    	try{
            Parent root = FXMLLoader.load(getClass().getResource("/ca/mbernardin/view/signup.fxml"));
            Stage stage = (Stage) signupButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch(IOException e) {
        	LoggingService.logIO(e);
            showError("Unable to open the Sign Up.");
        }
    }
    /**
     * Opens the appropriate panel for the user.
     * @param userType the user's role
     */
    private void openWndow(String userType){
        try{
            FXMLLoader loader;
           if("Administrator".equalsIgnoreCase(userType)){
                loader = new FXMLLoader(getClass().getResource("/ca/mbernardin/view/adminPanel.fxml" ));
        }else if("Participant".equalsIgnoreCase(userType)){
                loader = new FXMLLoader(getClass().getResource("/ca/mbernardin/view/ParticipantPanel.fxml"));
         }else{
                showError("Invalid user type.");
                return;
            }      
           if(loader.getLocation() == null) {
                showError("Panel is unavailable.");
                return;}
            Parent root = loader.load();
            Stage stage = (Stage) loginButton.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        }catch(IOException e) {
        	LoggingService.logIO(e);
            showError("Unable to open the panel.");
        }
    }
    /**
     * Displays an error message.
     */
    private void showError(String message){
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Login Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

}
