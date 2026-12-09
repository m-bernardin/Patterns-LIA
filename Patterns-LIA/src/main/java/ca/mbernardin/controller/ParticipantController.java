package ca.mbernardin.controller;

import ca.mbernardin.dao.ConferenceDatabaseAccessObject;
import ca.mbernardin.i18n.I18n;
import ca.mbernardin.model.Conference;
import ca.mbernardin.model.Session;
import ca.mbernardin.service.ParticipantService;
import ca.mbernardin.service.SceneManager;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.Set;

/**
 * Manages the participant interface and conference registration.
 * @author Manal
 */
public class ParticipantController {

	@FXML private Button LogoutButton;
	@FXML private Button detailButton;
	@FXML private Button registerButton;
	@FXML private Button waitlistButton;
	@FXML private Button subButton;
	@FXML private Button profilrButton;
	@FXML private Button refreshButton;
	@FXML private Button lang;

	@FXML private TableView<Conference> partTableView;
	@FXML private TableColumn<Conference, Integer> avalible;
	@FXML private TableColumn<Conference, Integer> capacity;
	@FXML private TableColumn<Conference, Date> endDateTime;
	@FXML private TableColumn<Conference, Integer> id;
	@FXML private TableColumn<Conference, String> locationCol;
	@FXML private TableColumn<Conference, Integer> registered;
	@FXML private TableColumn<Conference, Date> startDateTime;
	@FXML private TableColumn<Conference, String> status;
	@FXML private TableColumn<Conference, String> tiltle;

	@FXML private Label titleLbl;
	@FXML private Label welcomeLbl;
	@FXML private Label tableTitleLbl;

	private Session session = Session.getInstance();

	/**
	 * Initializes the participant interface.
	 */
	@FXML
	public void initialize() {
		id.setCellValueFactory(new PropertyValueFactory<>("conferenceId"));
		tiltle.setCellValueFactory(new PropertyValueFactory<>("title"));
		capacity.setCellValueFactory(new PropertyValueFactory<>("capacity"));
		locationCol.setCellValueFactory(new PropertyValueFactory<>("location"));
		startDateTime.setCellValueFactory(new PropertyValueFactory<>("startDate"));
		endDateTime.setCellValueFactory(new PropertyValueFactory<>("endDate"));

		showDateTime(startDateTime);
		showDateTime(endDateTime);

		registered.setCellValueFactory(cell -> {
			int count = ParticipantService.countRegistered(cell.getValue().getConferenceId());
			if (count == -1) return new ReadOnlyObjectWrapper<>(null);
			return new ReadOnlyObjectWrapper<>(count);
		});
		avalible.setCellValueFactory(cell -> {
			Conference conference = cell.getValue();
			int count = ParticipantService.countRegistered(conference.getConferenceId());
			if (count == -1) return new ReadOnlyObjectWrapper<>(null);
			return new ReadOnlyObjectWrapper<>(Math.max(0, conference.getCapacity() - count));
		});

		// Status column is localized — resolve at cell-render time so it picks up locale changes.
		status.setCellValueFactory(cell -> new SimpleStringProperty(""));
		status.setCellFactory(col -> new javafx.scene.control.TableCell<>() {
			@Override
			protected void updateItem(String item, boolean empty) {
				super.updateItem(item, empty);
				if (empty || getTableRow() == null || getTableRow().getItem() == null) {
					setText(null);
					return;
				}
				Conference conference = getTableRow().getItem();
				int count = ParticipantService.countRegistered(conference.getConferenceId());
				if (count == -1) {
					setText(I18n.translate("participant.statusUnavailable"));
				} else if (count >= conference.getCapacity()) {
					setText(I18n.translate("participant.statusFull"));
				} else {
					setText(I18n.translate("participant.statusOpen"));
				}
			}
		});

		populateText();
		loadConferences();
	}

	/**
	 * Toggles the displayed language and refreshes all text on the page.
	 */
	@FXML
	public void switchLang() {
		session.toggleLocale();
		populateText();
		loadConferences();   // reload so Status column re-renders in the new locale
	}

	/**
	 * Populates all static text on the page, based on current Locale.
	 */
	private void populateText() {
		titleLbl.setText(I18n.translate("participant.titleLbl"));
		welcomeLbl.setText(I18n.translate("participant.welcomeLbl"));
		tableTitleLbl.setText(I18n.translate("participant.tableTitleLbl"));

		LogoutButton.setText(I18n.translate("participant.logoutBttn"));
		detailButton.setText(I18n.translate("participant.viewDetailBttn"));
		registerButton.setText(I18n.translate("participant.registerBttn"));
		waitlistButton.setText(I18n.translate("participant.waitlistBttn"));
		subButton.setText(I18n.translate("participant.mySubBttn"));
		profilrButton.setText(I18n.translate("participant.myProfileBttn"));
		refreshButton.setText(I18n.translate("participant.refreshBttn"));
		lang.setText(I18n.translate("participant.langBttn"));

		id.setText(I18n.translate("participant.idCol"));
		tiltle.setText(I18n.translate("participant.titleCol"));
		locationCol.setText(I18n.translate("participant.locationCol"));
		startDateTime.setText(I18n.translate("participant.startCol"));
		endDateTime.setText(I18n.translate("participant.endCol"));
		capacity.setText(I18n.translate("participant.capacityCol"));
		registered.setText(I18n.translate("participant.registeredCol"));
		avalible.setText(I18n.translate("participant.availableCol"));
		status.setText(I18n.translate("participant.statusCol"));
	}

	/**
	 * Adds the participant to the waiting list.
	 */
	@FXML
	void JoinWaitingList(ActionEvent event) {
		Conference selected = partTableView.getSelectionModel().getSelectedItem();
		int userId = session.getCurrentUserId();
		if (selected == null) {
			showError(I18n.translate("participant.selectConference"));
			return;
		}
		if (userId == -1) {
			showError(I18n.translate("participant.notLoggedIn"));
			return;
		}
		if (ParticipantService.joinWaitingList(userId, selected)) {
			showSuccess(I18n.translate("participant.waitlistSuccess"));
			loadConferences();
		} else {
			showError(I18n.translate("participant.waitlistFailure"));
		}
	}

	/**
	 * Opens the participant's profile.
	 */
	@FXML
	void MyProfile(ActionEvent event) {
		SceneManager.setMain("myProfile", I18n.translate("myProfile.titleLbl"));
	}

	/**
	 * Opens the participant's subscriptions.
	 */
	@FXML
	void MySubscription(ActionEvent event) {
		SceneManager.setMain("mySubscription", I18n.translate("mySubscriptions.titleLbl"));
	}

	/**
	 * Logs out the participant and returns to login.
	 */
	@FXML
	void Logout(ActionEvent event) {
		session.clear();
		SceneManager.setMain("login", I18n.translate("login.title"));
	}

	/**
	 * Refreshes the conference table.
	 */
	@FXML
	void Refresh(ActionEvent event) {
		loadConferences();
	}

	/**
	 * Registers the participant for a conference.
	 */
	@FXML
	void Register(ActionEvent event) {
		Conference selected = partTableView.getSelectionModel().getSelectedItem();
		int userId = session.getCurrentUserId();

		if (selected == null) {
			showError(I18n.translate("participant.selectConference"));
			return;
		}
		if (userId == -1) {
			showError(I18n.translate("participant.notLoggedIn"));
			return;
		}
		try {
			if (ParticipantService.register(userId, selected)) {
				showSuccess(I18n.translate("participant.registerSuccess"));
				loadConferences();
			} else {
				showError(I18n.translate("participant.registerFailure"));
			}
		} catch (IllegalStateException e) {
			showError(I18n.translate("participant.verifyFailure"));
		}
	}

	/**
	 * Displays the selected conference details.
	 */
	@FXML
	void ViewDetail(ActionEvent event) {
		Conference selected = partTableView.getSelectionModel().getSelectedItem();
		if (selected == null) {
			showError(I18n.translate("participant.selectConference"));
			return;
		}
		String body = String.format(
				I18n.translate("participant.detailsHeader"),
				selected.getTitle(),
				selected.getLocation(),
				selected.getCapacity(),
				selected.getStartDate(),
				selected.getEndDate());
		SceneManager.showInfo(body, I18n.translate("participant.detailsTitle"));
	}

	private void showError(String message) {
		SceneManager.showError(message, I18n.translate("participant.errorTitle"));
	}

	private void showSuccess(String message) {
		SceneManager.showInfo(message, I18n.translate("participant.successTitle"));
	}

	/**
	 * Loads conferences from the database.
	 */
	private void loadConferences() {
		Set<Conference> conferences = ConferenceDatabaseAccessObject.getAll();
		if (conferences == null) {
			showError(I18n.translate("participant.loadFailure"));
			return;
		}
		partTableView.setItems(FXCollections.observableArrayList(conferences.stream().
				sorted(Comparator.comparingInt(Conference::getConferenceId))
				.toList()));
	}

	private static <T> void showDateTime(TableColumn<T, Date> column){
		DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
		column.setCellFactory(col -> new TableCell<T, Date>(){
			@Override
			protected void updateItem(Date item, boolean empty){
				super.updateItem(item, empty);
				setText(empty || item == null ? null : new Timestamp(item.getTime()).toLocalDateTime().format(format));
			}
		});
	}
}