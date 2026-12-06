package ca.mbernardin.controller;

import ca.mbernardin.dao.UserDatabaseAccessObject;
import ca.mbernardin.i18n.I18n;
import ca.mbernardin.model.Session;
import ca.mbernardin.model.User;
import ca.mbernardin.service.SceneManager;
import ca.mbernardin.service.UserService;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 * MyProfileController
 * Controller class for myProfile.fxml.
 * @author Mohammad
 */
public class MyProfileController {
    @FXML private TextField fullname_tf;
    @FXML private TextField email_tf;
    @FXML private TextField age_tf;

    @FXML private Label titleLbl;
    @FXML private Label introLbl;
    @FXML private Label nameLbl;
    @FXML private Label emailLbl;
    @FXML private Label ageLbl;
    @FXML private Button backBttn;
    @FXML private Button saveBttn;

    private Session session = Session.getInstance();
    /**
     * Initializes this controller: populates all text (based on current Locale)
     * and fills the fields with the current user's data.
     */
    @FXML
    public void initialize() {
        populateText();
        populateFields();
    }

    /**
     * Populates all static text on the page, based on current Locale.
     */
    private void populateText() {
        titleLbl.setText(I18n.translate("myProfile.titleLbl"));
        introLbl.setText(I18n.translate("myProfile.introLbl"));
        nameLbl.setText(I18n.translate("myProfile.nameLbl"));
        emailLbl.setText(I18n.translate("myProfile.emailLbl"));
        ageLbl.setText(I18n.translate("myProfile.ageLbl"));
        backBttn.setText(I18n.translate("myProfile.backBttn"));
        saveBttn.setText(I18n.translate("myProfile.saveBttn"));
    }

    /**
     * Loads the current user's data into the text fields.
     */
    private void populateFields() {
        User u = UserDatabaseAccessObject.getById(session.getCurrentUserId());
        if (u == null) {
            SceneManager.showError(
                    I18n.translate("myProfile.loadError"),
                    I18n.translate("myProfile.errorTitle"));
            return;
        }
        fullname_tf.setText(u.getFullName());
        email_tf.setText(u.getEmail());
        age_tf.setText(String.valueOf(u.getAge()));
    }

    /**
     * Returns to the participant panel.
     * Called when the user clicks on {@link #backBttn}.
     */
    @FXML
    public void backButton(ActionEvent actionEvent) {
        SceneManager.setMain("participatePanel", I18n.translate("participant.title"));
    }

    /**
     * Validates and saves changes to the current user's profile.
     * Called when the user clicks on {@link #saveBttn}.
     */
    @FXML
    public void saveChangesButton(ActionEvent actionEvent) {
        String name  = fullname_tf.getText().trim();
        String email = email_tf.getText().trim();
        String age   = age_tf.getText().trim();

        boolean nameOk  = UserService.isValidName(name);
        boolean emailOk = UserService.isValidEmail(email);
        boolean ageOk   = UserService.isRightAge(age);

        if (nameOk && emailOk && ageOk) {
            UserService.serviceModifyName(name);
            UserService.serviceModifyEmail(email);
            UserService.serviceModifyAge(age);
            SceneManager.showInfo(
                    I18n.translate("myProfile.saveSuccess"),
                    I18n.translate("myProfile.infoTitle"));
            populateFields();
        } else {
            String message = I18n.translate("myProfile.saveFailure");
            if (!nameOk)  message += I18n.translate("myProfile.invalidName");
            if (!emailOk) message += I18n.translate("myProfile.invalidEmail");
            if (!ageOk)   message += I18n.translate("myProfile.invalidAge");
            SceneManager.showError(message, I18n.translate("myProfile.errorTitle"));
        }
    }
}