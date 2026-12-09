package ca.mbernardin.controller;

import java.util.Set;

import ca.mbernardin.i18n.I18n;
import ca.mbernardin.model.Session;
import ca.mbernardin.service.SceneManager;
import ca.mbernardin.service.UserService;
import ca.mbernardin.service.exceptions.InvalidFormatException;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 * SignupController
 * Controller class for signup.fxml.
 * @author Mathieu Bernardin
 */
public class SignupController {
    // FXML links to relevant elements on signup.fxml.
    @FXML private Button langSwitchBttn;
    @FXML private Label titleLbl;
    @FXML private Label nameLbl;
    @FXML private TextField nameField;
    @FXML private Label emailLbl;
    @FXML private TextField emailField;
    @FXML private Label ageLbl;
    @FXML private TextField ageField;
    @FXML private Label psswdLbl;
    @FXML private TextField psswdField;
    @FXML private Button backBttn;
    @FXML private Button validateBttn;

    private Session session = Session.getInstance();
    /**
     * Intializes this controller by populating the text of all elements, based on current Locale.
     * Automatically called when signup.fxml is loaded.
     */
    @FXML
    public void initialize(){
        populateText();
    }
    /**
     * Toggles the displayed lannguage.
     * Called when the user clicks on {@link #langSwitchBttn}.
     */
    @FXML
    public void switchLang(){
        session.toggleLocale();
        populateText();
    }
    /**
     * Returns to the login page.
     * Called when the user clicks on {@link #backBttn}.
     */
    @FXML
    public void back(){
        SceneManager.setMain("login",I18n.translate("login.title"));
    }
    /**
     * Validates entered user info through {@link AccountValidator.validateNewAccount()} and creates the new account with {@link UserDatabaseAccessObject.create()}, then returns to the login page. On failure to validate, displays an error box with all relevant info.
     * Called when the user clicks on {@link #validateBttn}.
     */
    @FXML
    public void validate(){
        try{
            if(UserService.serviceCreateAccount(nameField.getText(),emailField.getText(),ageField.getText(),psswdField.getText())){
                SceneManager.showInfo(I18n.translate("signup.createSuccessMessage"),I18n.translate("signup.createSuccessTitle"));
            }
            else if(UserService.emailExists(emailField.getText())) {
                SceneManager.showError(I18n.translate("signup.emailExistsMessage"), I18n.translate("signup.emailExistsTitle"));
            }
        }
        catch(InvalidFormatException e){
            String message=I18n.translate("signup.invalidMessage");
            Set<String> causes=e.getCauses();
            if(causes.contains("name"))message+=I18n.translate("signup.invalidNameMessage");
            if(causes.contains("email"))message+=I18n.translate("signup.invalidEmailMessage");
            if(causes.contains("age"))message+=I18n.translate("signup.invalidAgeMessage");
            if(causes.contains("psswd"))message+=I18n.translate("signup.invalidPsswdMessage");
            SceneManager.showError(message,I18n.translate("signup.invalidTitle"));
        }
    }
    /**
     * Populates all text on the page, based on current Locale.
     * Called at intialization and when the user switches language.
     */
    private void populateText(){
        titleLbl.setText(I18n.translate("signup.titleLbl"));
        nameLbl.setText(I18n.translate("signup.nameLbl"));
        emailLbl.setText(I18n.translate("signup.emailLbl"));
        ageLbl.setText(I18n.translate("signup.ageLbl"));
        psswdLbl.setText(I18n.translate("signup.psswdLbl"));
        backBttn.setText(I18n.translate("signup.backBttn"));
        validateBttn.setText(I18n.translate("signup.validateBttn"));
    }
}
