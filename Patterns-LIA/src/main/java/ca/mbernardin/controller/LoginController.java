package ca.mbernardin.controller;

import ca.mbernardin.i18n.I18n;
import ca.mbernardin.model.Session;
import ca.mbernardin.model.User;
import ca.mbernardin.service.LoginService;
import ca.mbernardin.service.SceneManager;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Controller for the login interface of the conference management application.
 * @author Manal
 */
public class LoginController {
    @FXML private TextField emailTextFeild;
    @FXML private PasswordField passwordField;
    @FXML private Button loginButton;
    @FXML private Button signupButton;
    @FXML private Button lang;

    @FXML private Label loginLable;
    @FXML private Label emailLabel;
    @FXML private Label passLabel;

    /**
     * Initializes the login interface: populates all text based on the current Locale.
     */
    @FXML
    public void initialize() {
        populateText();
    }

    /**
     * Validates user credentials and opens the appropriate panel.
     */
    @FXML
    public void Login(ActionEvent event) {
        String email = emailTextFeild.getText().trim();
        String password = passwordField.getText();
        User user = LoginService.authenticate(email, password);
        if (user == null) {
            SceneManager.showError(
                    I18n.translate("login.invalidCredentials"),
                    I18n.translate("login.errorTitle"));
            return;
        }
        Session.setCurrentUser(user);
        openWndow(user.getUsertype());
    }

    /**
     * Opens the registration screen.
     */
    @FXML
    public void SignUp(ActionEvent event) {
        SceneManager.setMain("signup", I18n.translate("signup.titleLbl"));
    }

    /**
     * Toggles the displayed language and refreshes all text.
     */
    @FXML
    public void switchLang() {
        Session.toggleLocale();
        populateText();
    }

    /**
     * Opens the appropriate panel for the user.
     * @param userType the user's role
     */
    private void openWndow(String userType) {
        if ("Administrator".equalsIgnoreCase(userType)) {
            SceneManager.setMain("adminPanel", I18n.translate("adminPanel.titleLbl"));
        } else if ("Participant".equalsIgnoreCase(userType)) {
            SceneManager.setMain("participatePanel", I18n.translate("participant.title"));
        } else {
            SceneManager.showError(
                    I18n.translate("login.invalidUserType"),
                    I18n.translate("login.errorTitle"));
        }
    }

    /**
     * Populates all text on the page based on the current Locale.
     */
    private void populateText() {
        loginLable.setText(I18n.translate("login.titleLbl"));
        emailLabel.setText(I18n.translate("login.emailLbl"));
        passLabel.setText(I18n.translate("login.passLbl"));
        loginButton.setText(I18n.translate("login.loginBttn"));
        signupButton.setText(I18n.translate("login.signupBttn"));
        lang.setText(I18n.translate("login.langBttn"));
    }
}