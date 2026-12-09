package ca.mbernardin.controller;

import ca.mbernardin.dao.ConferenceDatabaseAccessObject;
import ca.mbernardin.dao.SubscriptionDatabaseAccessObject;
import ca.mbernardin.i18n.I18n;
import ca.mbernardin.model.Conference;
import ca.mbernardin.model.Session;
import ca.mbernardin.model.Subscription;
import ca.mbernardin.model.SubscriptionRow;
import ca.mbernardin.service.SceneManager;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.sql.Date;
import java.util.Comparator;
import java.util.Set;

/**
 * MySubscriptionsController
 * Controller class for mySubscription.fxml.
 * @author Mohammad
 */
public class MySubscriptionsController {
    @FXML private TableView<SubscriptionRow> subsTable;
    @FXML private TableColumn<SubscriptionRow, String> idCol;
    @FXML private TableColumn<SubscriptionRow, String> conferencesCol;
    @FXML private TableColumn<SubscriptionRow, java.sql.Date> startDateCol;
    @FXML private TableColumn<SubscriptionRow, java.sql.Date> endDateCol;
    @FXML private TableColumn<SubscriptionRow, String> statusCol;

    @FXML private Label titleLbl;
    @FXML private Label tableTitleLbl;
    @FXML private Button cancelBttn;
    @FXML private Button backBttn;
    @FXML private Button refreshBttn;
    @FXML private Button lang;

    private final ObservableList<SubscriptionRow> subscriptions = FXCollections.observableArrayList();

    /**
     * Initializes this controller: sets up the table, populates text,
     * and loads the current user's subscriptions.
     */
    @FXML
    void initialize() {
        idCol.setCellValueFactory(new PropertyValueFactory<>("conferenceId"));
        conferencesCol.setCellValueFactory(new PropertyValueFactory<>("conference"));
        startDateCol.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        endDateCol.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        showDateTime(startDateCol);
        showDateTime(endDateCol);

        subsTable.setItems(subscriptions.sorted(Comparator.comparingInt(SubscriptionRow::getConferenceId)));

        populateText();
        refreshButton();
    }

    /**
     * Toggles the displayed language and refreshes all text on the page.
     * Called when the user clicks on {@link #lang}.
     */
    @FXML
    public void switchLang() {
        Session.toggleLocale();
        populateText();
    }

    /**
     * Populates all static text on the page, based on current Locale.
     */
    private void populateText() {
        titleLbl.setText(I18n.translate("mySubscriptions.titleLbl"));
        tableTitleLbl.setText(I18n.translate("mySubscriptions.tableTitleLbl"));
        idCol.setText(I18n.translate("mySubscriptions.idCol"));
        conferencesCol.setText(I18n.translate("mySubscriptions.conferencesCol"));
        startDateCol.setText(I18n.translate("mySubscriptions.startDateCol"));
        endDateCol.setText(I18n.translate("mySubscriptions.endDateCol"));
        statusCol.setText(I18n.translate("mySubscriptions.statusCol"));
        cancelBttn.setText(I18n.translate("mySubscriptions.cancelBttn"));
        backBttn.setText(I18n.translate("mySubscriptions.backBttn"));
        refreshBttn.setText(I18n.translate("mySubscriptions.refreshBttn"));
        lang.setText(I18n.translate("mySubscriptions.langBttn"));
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
     * Reloads the current user's subscriptions from the database.
     * Called at initialization and by {@link #refreshBttn}.
     */
    @FXML
    public void refreshButton() {
        subscriptions.setAll(loadRows());
    }

    /**
     * Cancels the selected waiting-list subscription.
     * Called when the user clicks on {@link #cancelBttn}.
     */
    @FXML
    public void cancelSubscriptionButton() {
        SubscriptionRow selected = subsTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            SceneManager.showError(
                    I18n.translate("mySubscriptions.selectSubscription"),
                    I18n.translate("mySubscriptions.errorTitle"));
            return;
        }
        int userId = Session.getCurrentUserId();
        if (userId < 0) {
            SceneManager.showError(
                    I18n.translate("mySubscriptions.notLoggedIn"),
                    I18n.translate("mySubscriptions.errorTitle"));
            return;
        }

        int conferenceId = selected.getConferenceId();

        if (!isOnWaitlist(userId, conferenceId)) {
            SceneManager.showError(
                    I18n.translate("mySubscriptions.cancelConfirmedNotAllowed"),
                    I18n.translate("mySubscriptions.errorTitle"));
            return;
        }

        boolean removed = SubscriptionDatabaseAccessObject
                .removeFromWaitingList(userId, conferenceId);
        if (removed) {
            SceneManager.showInfo(
                    I18n.translate("mySubscriptions.cancelSuccess"),
                    I18n.translate("mySubscriptions.infoTitle"));
        } else {
            SceneManager.showError(
                    I18n.translate("mySubscriptions.cancelFailure"),
                    I18n.translate("mySubscriptions.errorTitle"));
        }
        refreshButton();
    }

    /**
     * Checks whether the given user is on the waiting list for the given conference.
     */
    private boolean isOnWaitlist(int userId, int conferenceId) {
        Set<Subscription> all = SubscriptionDatabaseAccessObject.getAll();
        if (all == null) return false;
        for (Subscription s : all) {
            if (s.getUser_id() == userId
                    && s.getConference_id() == conferenceId
                    && s.isWaitinglist_status()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Builds a list of subscription rows for the current user.
     */
    private ObservableList<SubscriptionRow> loadRows() {
        ObservableList<SubscriptionRow> rows = FXCollections.observableArrayList();
        int userId = Session.getCurrentUserId();
        if (userId < 0) return rows;

        Set<Subscription> all = SubscriptionDatabaseAccessObject.getAll();
        if (all == null) return rows;
        for (Subscription subscription : all) {
            if (subscription.getUser_id() != userId) continue;
            Conference conference =
                    ConferenceDatabaseAccessObject.getById(subscription.getConference_id());
            if (conference != null) rows.add(new SubscriptionRow(subscription, conference));
        }
        return rows;
    }
    // ned this for date hour thing.

    /**
     * Displays the date that is formatted in the yyyy-mm-dd then hh-mm format. Need one for every controller that has date in table.
     * @param column - the table column to format.
     * @param <T> - the row type of the table.
     */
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