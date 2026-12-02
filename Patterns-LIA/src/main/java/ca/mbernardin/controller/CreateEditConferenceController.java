package ca.mbernardin.controller;
import ca.mbernardin.model.Conference;
import javafx.event.ActionEvent;
import java.time.LocalDate;
import java.util.Locale;
import ca.mbernardin.model.Session;
import ca.mbernardin.model.User;
import ca.mbernardin.service.ConferenceService;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.control.Alert;

/**
 * Manages the creation and editing of conferences.
 * @author Manal
 */

public class CreateEditConferenceController {
	private int conferenceId = -1;


    @FXML
    private ChoiceBox<Locale> LangChoiceBox;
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
    
    
    /**
     * Initializes the language and time selection options.
     * Default conference creation
     */
    @FXML
    public void initialize() {
    	LangChoiceBox.getItems().addAll(Locale.CANADA, Locale.CANADA_FRENCH);
    	LangChoiceBox.setValue(Session.getLocale());
        createButton.setDisable(false);
        saveButton.setDisable(true);
    }
	/**
	 * Creates a new conference in the database.
	 * * @param event the create button event
	 */
	@FXML
	void CreateConference(ActionEvent event) {
		if (!isAdmin()) {
		    showError("Access denied.");
		    return;
		}
	    if (!validateFields()) {
	        return;
	    }
	    String title = titleTextField.getText().trim();
	    String location = locTextField.getText().trim();
	      int capacity = Integer.parseInt(capTextField.getText().trim());
	    LocalDate startDate = sDatePicker.getValue();
	     LocalDate endDate = eDatePicker.getValue();
	    boolean success = ConferenceService.createConference(title, capacity, startDate, endDate, location);

	    if (success) {
	        Alert alert = new Alert(Alert.AlertType.INFORMATION);
	         alert.setTitle("Success");
	        alert.setHeaderText(null);
	       alert.setContentText("Conference created successfully.");
	       alert.showAndWait();
	    } else {
	        showError("Unable to create conference.");
	    }
	}
	/**
	 * Saves changes to an existing conference.
	 */
    @FXML
    void SaveConference(ActionEvent event) {
    	if (!isAdmin()) {
    	    showError("Access denied.");
    	    return;
    	}	if (!validateFields()) {
            return;
        }
     if (conferenceId == -1) {
            showError("No conference selected.");
            return;
        }
        String title = titleTextField.getText().trim();
          String location = locTextField.getText().trim();
        int capacity = Integer.parseInt(capTextField.getText().trim());
      LocalDate startDate = sDatePicker.getValue();
        LocalDate endDate = eDatePicker.getValue();

        boolean success = ConferenceService.updateConference(conferenceId, title, capacity, startDate, endDate, location);
        if (success) {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Success");
           alert.setHeaderText(null);
            alert.setContentText("Conference updated successfully.");
           alert.showAndWait();
        } else {
            showError("Unable to update all conference details.");  }
  }

    /**
     * Loads an existing conference for editing.
     * @param conference the selected conference
     */
    public void loadConference(Conference conference) {
    	if ( conference ==null) {
    		showError("No conference selected");
    		return ;
    	}
	    conferenceId = conference.getConferenceId();
      titleTextField.setText(conference.getTitle());
      capTextField.setText(String.valueOf(conference.getCapacity()));
   	    locTextField.setText(conference.getLocation());
      sDatePicker.setValue(conference.getStartDate().toLocalDate());
	    eDatePicker.setValue(conference.getEndDate().toLocalDate());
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
            || sDatePicker.getValue() == null|| eDatePicker.getValue() == null) {
            showError("Please complete all fields.");
            return false;
        }
        // Validate dates
        if (!ConferenceService.isValidDate(sDatePicker.getValue(), eDatePicker.getValue())) {
            showError("End date cannot be before the start date.");
            return false;
        }
        // Check capacity
        try {
            int capacity = Integer.parseInt(capTextField.getText().trim());
            if (!ConferenceService.isValidCapacity(capacity)) {
                showError("Capacity must be greater than zero.");
                return false;
            }
        } catch (NumberFormatException e) {
            showError("Capacity must be a whole number.");
            return false;
        }
        return true;
    }
    /**
     * Checks whether the current user is an administrator.
     */
    private boolean isAdmin() {
        User user = Session.getCurrentUser();
     boolean admin = user != null && "Administrator".equals(user.getUsertype());
        return admin;
    }
    /**
     * Displays an error message.
     * @param message the error message
     */
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Conference Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

}
 