package ca.mbernardin.controller;
import ca.mbernardin.model.Session;
import ca.mbernardin.model.User;
import ca.mbernardin.service.LoginService;
import ca.mbernardin.service.SceneManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import java.util.Locale;

/**
 * Controller for the login interface of the conference management application.
 * @author Manal
 */
public class LoginController{
	private Session session = Session.getInstance();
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
    	LangChoiceBox.setValue(session.getLocale());
    	
    } 
    /**
     * Validates user credentials.
     */
    @FXML
    public void Login(ActionEvent event){
     String email = emailTextFeild.getText().trim();
     String password = passwordField.getText();
     User user = LoginService.authenticate(email, password);
      if(user == null) {
            showError("Invalid email or password.");
         return;
    	    }
      session.setCurrentUser(user);
    	   openWndow(user.getUsertype());
    	}
    /**
     * Opens the registration screen.
     */
    @FXML
    public void SignUp(ActionEvent event){
    	SceneManager.setMain("signup", "Sign Up");
    }
    /**
     * Opens the appropriate panel for the user.
     * @param userType the user's role
     */
    private void openWndow(String userType){
    	if("Administrator".equalsIgnoreCase(userType)){
    	     SceneManager.setMain("adminPanel", "Administrator");
    	    }else if("Participant".equalsIgnoreCase(userType)){
    	        SceneManager.setMain("participatePanel", "Participant");
    	    }else{
    	        showError("Invalid user type.");
    	    }
    }
    /**
     * Displays an error message.
     */
    private void showError(String message){
    	SceneManager.showError(message, "Login Error");
    }

}
