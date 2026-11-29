package ca.mbernardin.controller;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import ca.mbernardin.model.Conference;
import ca.mbernardin.dao.ConferenceDatabaseAccessObject;
import ca.mbernardin.service.ParticipantService;
import ca.mbernardin.service.LoggingService;
import ca.mbernardin.model.Session;
import java.sql.Date;
import java.util.Locale;
import java.util.Set;
import javafx.collections.FXCollections;
import javafx.scene.control.Alert;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import java.io.IOException;
import java.net.URL;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;


	/**
	 * Manages the participant interface and conference registration.
	 * @author Manal
	 */
	public class ParticipantController {
		 

	    @FXML
	    private ChoiceBox<Locale> LangChoiceBox;
	    @FXML
	    private Button LogoutButton;
	    @FXML
	    private TableColumn<Conference, Integer> avalible;
	    @FXML
	    private TableColumn<Conference, Integer> capacity;
	    @FXML
	    private Button detailButton;
	    @FXML
	    private TableColumn<Conference, Date> endDateTime;
	    @FXML
	    private TableColumn<Conference, Integer> id;
	    @FXML
	    private TableColumn<Conference, String> location;
	    @FXML
	    private TableView<Conference> partTableView;
	    @FXML
	    private Button profilrButton;
	    @FXML
	    private Button refreshButton;
	    @FXML
	    private Button registerButton;
	    @FXML
	    private TableColumn<Conference, Integer> registered;
	    @FXML
	    private TableColumn<Conference, Date> startDateTime;
	    @FXML
	    private TableColumn<Conference, String> status;
	    @FXML
	    private Button subButton;
	    @FXML
	    private TableColumn<Conference, String> tiltle;
	    @FXML
	    private Button waitlistButton;
	    
	    /**
	     * Initializes the participant interface.
	     */
	    @FXML
	    public void initialize() {
	    	LangChoiceBox.getItems().addAll(Locale.CANADA, Locale.CANADA_FRENCH);
	    	LangChoiceBox.setValue(Session.getLocale());
	    	

	        id.setCellValueFactory(new PropertyValueFactory<>("conferenceId"));
	        tiltle.setCellValueFactory(new PropertyValueFactory<>("title"));
	        capacity.setCellValueFactory(new PropertyValueFactory<>("capacity"));
	        location.setCellValueFactory(new PropertyValueFactory<>("location"));
	        startDateTime.setCellValueFactory(new PropertyValueFactory<>("startDate"));
	        endDateTime.setCellValueFactory(new PropertyValueFactory<>("endDate"));
	        
	        registered.setCellValueFactory(cell -> {
	            int count = ParticipantService.countRegistered(cell.getValue().getConferenceId());
	            if(count == -1) {
	                return new ReadOnlyObjectWrapper<Integer>(null);
	            }
	            return new ReadOnlyObjectWrapper<Integer>(count);
	        });
	        avalible.setCellValueFactory(cell -> {
	            Conference conference = cell.getValue();
	            int count = ParticipantService.countRegistered(conference.getConferenceId());
	            if(count == -1) {
	             return new ReadOnlyObjectWrapper<Integer>(null);
	            }
	            return new ReadOnlyObjectWrapper<Integer>(
	                Math.max(0, conference.getCapacity() - count));
	        });

	        status.setCellValueFactory(cell -> {
	            Conference conference = cell.getValue();
	             int count = ParticipantService.countRegistered(conference.getConferenceId());
	            if(count == -1) {
	             return new SimpleStringProperty("Unavailable");
	            }
	            if(count >= conference.getCapacity()) {
	                return new SimpleStringProperty("Full");
	            }
	            return new SimpleStringProperty("Open");
	        });
	        loadConferences();
	    }
	     
	    /**
	     * Adds the participant to the waiting list.
	     * @param event the waiting list button event
	     */
	    @FXML
	    void JoinWaitingList(ActionEvent event) {
	        Conference selected =partTableView.getSelectionModel().getSelectedItem();
	        int userId = Session.getCurrentUserId();
	        if(selected == null) {
	            showError("Please select a conference.");
	            return;
	        }

	        if(userId == -1) {
	         showError("Please log in first.");
	            return;
	        }
	        if(ParticipantService.joinWaitingList(userId, selected)) {
	            showSuccess("Successfully joined the waiting list.");
	            loadConferences();

	        }else{
	            showError("Unable to join the waiting list.");
	        }
	    }
	    /**
	    * Opens the participant's profile.
	    * @param event the profile button event
	    */
	    @FXML
	    void MyProfile(ActionEvent event) {
	        try{
	            Parent root = FXMLLoader.load(getClass().getResource("/ca/mbernardin/view/myProfile.fxml"));
	            Stage stage = (Stage) profilrButton.getScene().getWindow();
	            stage.setScene(new Scene(root));
	            stage.show();

	        }catch(IOException e){
	            LoggingService.logIO(e);
	            showError("Unable to open My Profile.");
	        }
	    }
	   /**
	    * Opens the participant's subscriptions.
	    * @param event the subscription button event
	    */
	   @FXML
	   void MySubscription(ActionEvent event) {
		   try{
	           Parent root = FXMLLoader.load(getClass().getResource("/ca/mbernardin/view/MySubscription.fxml"));
	           Stage stage = (Stage) subButton.getScene().getWindow();
	           stage.setScene(new Scene(root));
	           stage.show();
	       }catch(IOException e) {
	    	   LoggingService.logIO(e);
	           showError("Unable to open My Subscription window.");
	       }
	   }

	    /**
	     * Logs out the participant and returns to login.
	     * @param event the logout button event
	     */
	    @FXML
	    void Logout(ActionEvent event) {

	        try{
	            URL location = getClass().getResource("/ca/mbernardin/view/login.fxml");
	            if(location == null) {
	                showError("Login screen is unavailable.");
	                return;
	            }
	            Parent root = FXMLLoader.load(location);
	            Stage stage = (Stage) LogoutButton.getScene().getWindow();
	            Session.clear();
	            stage.setScene(new Scene(root));
	            stage.show();
	        }catch(IOException e) {
	        	LoggingService.logIO(e);
	            showError("Unable to open the login screen.");
	        }
	    }
	   
	    /**
	     * Refreshes the conference table.
	     * @param event the refresh button event
	     */
	    @FXML
	    void Refresh(ActionEvent event) {
	        loadConferences();
	    }

	    /**
	     * Registers the participant for a conference.
	     * @param event the register button event
	     */
	    @FXML
	    void Register(ActionEvent event) {
	        Conference selected = partTableView.getSelectionModel().getSelectedItem();
	        int userId = Session.getCurrentUserId();

	        if(selected == null) {
	            showError("Please select a conference.");
	            return;
	        }
	        if(userId == -1) {
	            showError("Please log in first.");
	            return;
	        }
	        try{
	        if(ParticipantService.register(userId, selected)) {
	            showSuccess("Registration successful.");
	        loadConferences();
	            }else{
	            	showError("Unable to register. Check availability, existing subscriptions or scheduling conflicts.");
	            }

	        }catch(IllegalStateException e) {
	            showError("Unable to verify registration.");
	        }
	    }
	    /**
	     * Displays the selected conference details.
	     * @param event the detail button event
	     */
	    @FXML
	    void ViewDetail(ActionEvent event) {
	        Conference selected =partTableView.getSelectionModel().getSelectedItem();
	        if(selected == null) {
	            showError("Please select a conference.");
	            return;
	        }
	        Alert alert = new Alert(Alert.AlertType.INFORMATION);
	        alert.setTitle("Conference Details");
	        alert.setHeaderText(selected.getTitle());
	        alert.setContentText("Location: " + selected.getLocation()+ "\nCapacity: " + selected.getCapacity()+ "\nStart Date: " + selected.getStartDate()+ "\nEnd Date: " + selected.getEndDate());
	        alert.showAndWait();
	    }
	   
	    /**
	     * Displays an error message.
	     * @param message the error message
	     */
	    private void showError(String message) {
	        Alert alert = new Alert(Alert.AlertType.ERROR);
	        alert.setTitle("Participant Error");
	        alert.setHeaderText(null);
	        alert.setContentText(message);
	        alert.showAndWait();
	    }
	    /**
	     * Loads conferences from the database.
	     */
	    private void loadConferences() {
	        Set<Conference> conferences = ConferenceDatabaseAccessObject.getAll();
	        if(conferences == null) {
	            showError("Unable to load conferences.");
	            return;
	        }
	        partTableView.setItems(FXCollections.observableArrayList(conferences));
	    }
	    /**
	     * Displays a success message.
	     * @param message the success message
	     */
	    private void showSuccess(String message) {
	        Alert alert = new Alert(Alert.AlertType.INFORMATION);
	        alert.setTitle("Success");
	        alert.setHeaderText(null);
	        alert.setContentText(message);
	        alert.showAndWait();
	    }

	}


