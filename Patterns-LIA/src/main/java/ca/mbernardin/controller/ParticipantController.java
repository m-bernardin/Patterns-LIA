package ca.mbernardin.controller;
import ca.mbernardin.service.SceneManager;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import ca.mbernardin.model.Conference;
import ca.mbernardin.dao.ConferenceDatabaseAccessObject;
import ca.mbernardin.service.ParticipantService;
import ca.mbernardin.model.Session;
import java.sql.Date;
import java.util.Locale;
import java.util.Set;
import javafx.collections.FXCollections;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;


	/**
	 * Manages the participant interface and conference registration.
	 * @author Manal
	 */
	public class ParticipantController {
		private Session session = Session.getInstance();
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
	    private TableColumn<Conference, String> locationCol;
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
	    	LangChoiceBox.setValue(session.getLocale());
	    	
	        id.setCellValueFactory(new PropertyValueFactory<>("conferenceId"));
	        tiltle.setCellValueFactory(new PropertyValueFactory<>("title"));
	        capacity.setCellValueFactory(new PropertyValueFactory<>("capacity"));
	        locationCol.setCellValueFactory(new PropertyValueFactory<>("location"));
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
	        int userId = session.getCurrentUserId();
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
	    SceneManager.setMain("myProfile", "My Profile");
	    }
	   /**
	    * Opens the participant's subscriptions.
	    * @param event the subscription button event
	    */
	   @FXML
	    void MySubscription(ActionEvent event) {
		 SceneManager.setMain("mySubscription", "My Subscriptions");   
	   }

	    /**
	     * Logs out the participant and returns to login.
	     * @param event the logout button event
	     */
	    @FXML
	    void Logout(ActionEvent event) {
	       session.clear();
	       SceneManager.setMain("login", "Login");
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
	        int userId = session.getCurrentUserId();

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
	        SceneManager.showInfo("Title: " + selected.getTitle()+ "\nLocation: "  + selected.getLocation() + "\nCapacity: " + selected.getCapacity()+"\nStart Date: "+ selected.getStartDate()+"\nEnd Date: " + selected.getEndDate(), "Conference Details");;
	    }
	   
	    /**
	     * Displays an error message.
	     * @param message the error message
	     */
	    private void showError(String message) {
	        SceneManager.showError(message, "Participant Error");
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
	        SceneManager.showError(message, "Successs");
	    }

	}


