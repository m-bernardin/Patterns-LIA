package ca.mbernardin.controller;
import ca.mbernardin.i18n.I18n;
import ca.mbernardin.model.Conference;
import ca.mbernardin.service.SceneManager;
import javafx.event.ActionEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.sql.Timestamp;
import ca.mbernardin.model.Session;
import ca.mbernardin.model.User;
import ca.mbernardin.service.ConferenceService;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;

/**
 * Manages the creation and editing of conferences.
 * @author Manal
 */

public class CreateEditConferenceController {
    private Session session = Session.getInstance();
    private int conferenceId = -1;
    private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");
    @FXML
    private TextField capTextField;
    @FXML
    private Button createButton;
    @FXML
    private DatePicker eDatePicker;
    @FXML
    private DatePicker sDatePicker;
    @FXML
    private TextField locTextField;
    @FXML
    private Button saveButton;
    @FXML
    private TextField titleTextField;
    @FXML
    private TextField startTime;
    @FXML
    private TextField endTime;
    @FXML
    private Button backButton;
    @FXML
    private Label mainLabel;
    @FXML
    private Label titleLabel;
    @FXML
    private Label capacityLabel;
    @FXML
    private Label sDateLabel;
    @FXML
    private Label eDateLabel;
    @FXML
    private Label locLabel;
    @FXML
    private Label sTimeLabel;
    @FXML
    private Label eTimeLabel;


    /**
     * Initializes the selection options.
     * Default conference creation
     */
    @FXML
    public void initialize() {
        populateText();
        createButton.setDisable(false);
        saveButton.setDisable(true);
    }
    /**
     * Populates all text on the window, based on current Locale.
     * Called at initialization.
     */
    private void populateText() {
        mainLabel.setText(I18n.translate("createEditConference.title"));
        titleLabel.setText(I18n.translate("createEditConference.titleLabel"));
        capacityLabel.setText(I18n.translate("createEditConference.capacityLabel"));
        sDateLabel.setText(I18n.translate("createEditConference.sDateLabel"));
        eDateLabel.setText(I18n.translate("createEditConference.eDateLabel"));
        sTimeLabel.setText(I18n.translate("createEditConference.sTimeLabel"));
        eTimeLabel.setText(I18n.translate("createEditConference.eTimeLabel"));
        locLabel.setText(I18n.translate("createEditConference.locLabel"));
        createButton.setText(I18n.translate("createEditConference.createBttn"));
        saveButton.setText(I18n.translate("createEditConference.saveBttn"));
        backButton.setText(I18n.translate("createEditConference.backBttn"));
        startTime.setPromptText(I18n.translate("createEditConference.timePrompt"));
        endTime.setPromptText(I18n.translate("createEditConference.timePrompt"));
    }
    /**
     * Creates a new conference in the database.
     * * @param event the create button event
     */
    @FXML
    void CreateConference(ActionEvent event) {
        if (!isAdmin()) {
            showError(I18n.translate("createEditConference.accessDenied"));
            return;
        }
        if (!validateFields()) {
            return;
        }
        String title = titleTextField.getText().trim();
        String location = locTextField.getText().trim();
        int capacity = Integer.parseInt(capTextField.getText().trim());
        LocalDateTime startDate = LocalDateTime.of(sDatePicker.getValue(), parseTime(startTime));
        LocalDateTime endDate = LocalDateTime.of(eDatePicker.getValue(), parseTime(endTime));
        boolean success = ConferenceService.createConference(title, capacity, startDate, endDate, location);

        if (success) {
            SceneManager.showInfo(I18n.translate("createEditConference.createSuccess"), I18n.translate("createEditConference.successTitle"));
        } else {
            showError(I18n.translate("createEditConference.createFailure"));
        }
    }
    /**
     * Saves changes to an existing conference.
     */
    @FXML
    void SaveConference(ActionEvent event) {
        if (!isAdmin()) {
            showError(I18n.translate("createEditConference.accessDenied"));
            return;
        }	if (!validateFields()) {
            return;
        }
        if (conferenceId == -1) {
            showError(I18n.translate("createEditConference.noConference"));
            return;
        }
        String title = titleTextField.getText().trim();
        String location = locTextField.getText().trim();
        int capacity = Integer.parseInt(capTextField.getText().trim());
        LocalDateTime startDate = LocalDateTime.of(sDatePicker.getValue(), parseTime(startTime));
        LocalDateTime endDate = LocalDateTime.of(eDatePicker.getValue(), parseTime(endTime));

        boolean success = ConferenceService.updateConference(conferenceId, title, capacity, startDate, endDate, location);
        if (success) {
            SceneManager.showInfo(I18n.translate("createEditConference.updateSuccess"), I18n.translate("createEditConference.successTitle"));
        } else {
            showError(I18n.translate("createEditConference.updateFailure"));  }
    }

    /**
     * Loads an existing conference for editing.
     * @param conference the selected conference
     */
    public void loadConference(Conference conference) {
        if ( conference ==null) {
            showError(I18n.translate("createEditConference.noConference"));
            return ;
        }
        conferenceId = conference.getConferenceId();
        titleTextField.setText(conference.getTitle());
        capTextField.setText(String.valueOf(conference.getCapacity()));
        locTextField.setText(conference.getLocation());
        sDatePicker.setValue(conference.getStartDate().toLocalDate());
        eDatePicker.setValue(conference.getEndDate().toLocalDate());
        startTime.setText(new Timestamp(conference.getStartDate().getTime()).toLocalDateTime().toLocalTime().format(TIME_FORMAT));
        endTime.setText(new Timestamp(conference.getEndDate().getTime()).toLocalDateTime().toLocalTime().format(TIME_FORMAT));
        createButton.setDisable(true);
        saveButton.setDisable(false);
    }

    /**
     * Validates the conference fields.
     *  @return true if all fields are valid
     */
    private boolean validateFields() {
        // Check empty fields
        if (titleTextField.getText().trim().isEmpty() || locTextField.getText().trim().isEmpty()|| capTextField.getText().trim().isEmpty()
                || sDatePicker.getValue() == null|| eDatePicker.getValue() == null
                || startTime.getText().trim().isEmpty() || endTime.getText().trim().isEmpty()) {
            showError(I18n.translate("createEditConference.completeFields"));
            return false;
        }
        // Validate times (HH:mm)
        LocalDateTime start;
        LocalDateTime end;
        try {
            start = LocalDateTime.of(sDatePicker.getValue(), parseTime(startTime));
            end = LocalDateTime.of(eDatePicker.getValue(), parseTime(endTime));
        } catch (DateTimeParseException e) {
            showError(I18n.translate("createEditConference.badTime"));
            return false;
        }
        // Validate dates
        if (!ConferenceService.isValidDate(start, end)) {
            showError(I18n.translate("createEditConference.badRange"));
            return false;
        }
        // Check capacity
        try {
            int capacity = Integer.parseInt(capTextField.getText().trim());
            if (!ConferenceService.isValidCapacity(capacity)) {
                showError(I18n.translate("createEditConference.capacityPositive"));
                return false;
            }
        } catch (NumberFormatException e) {
            showError(I18n.translate("createEditConference.capacityNumber"));
            return false;
        }
        return true;
    }
    /**
     * Reads a time from a text field in H:mm / HH:mm format.
     * @throws DateTimeParseException if the text is not a valid time.
     */
    private LocalTime parseTime(TextField field) {
        return LocalTime.parse(field.getText().trim(), DateTimeFormatter.ofPattern("H:mm"));
    }
    /**
     * Checks whether the current user is an administrator.
     */
    private boolean isAdmin() {
        User user = session.getCurrentUser();
        boolean admin = user != null && "Administrator".equals(user.getUsertype());
        return admin;
    }
    /**
     * Displays an error message.
     * @param message the error message
     */
    private void showError(String message) {
        SceneManager.showError(message, I18n.translate("createEditConference.errorTitle"));
    }

    @FXML
    private void goBack() {
        SceneManager.closeWindow("createEditConference");
    }


}