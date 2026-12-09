package ca.mbernardin.controller;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.Set;

import ca.mbernardin.dao.ConferenceDatabaseAccessObject;
import ca.mbernardin.i18n.I18n;
import ca.mbernardin.model.Conference;
import ca.mbernardin.model.ConferenceRow;
import ca.mbernardin.model.Session;
import ca.mbernardin.service.LoggingService;
import ca.mbernardin.service.SceneManager;
import ca.mbernardin.service.exceptions.DuplicateStageException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * AdminPanelController
 * Controller class for adminPanel.fxml.
 * @author Mathieu Bernardin
 */
public class AdminPanelController {
    // FXML links to relevant elements on adminPanel.fxml.
    @FXML private Button langSwitchBttn;
    @FXML private Button logoutBttn;
    @FXML private Label titleLbl;
    @FXML private Label subtitleLbl;
    @FXML private Label tableTitle;
    @FXML private TableView<ConferenceRow> confTable;
    @FXML TableColumn<ConferenceRow,String> idCol;
    @FXML TableColumn<ConferenceRow,String> titleCol;
    @FXML TableColumn<ConferenceRow,Integer> capacityCol;
    @FXML TableColumn<ConferenceRow,Date> startCol;
    @FXML TableColumn<ConferenceRow,Date> endCol;
    @FXML TableColumn<ConferenceRow,Integer> locationCol;
    @FXML Button createConfBttn;
    @FXML Button editConfBttn;
    @FXML Button deleteConfBttn;
    @FXML Button refreshConfBttn;
    @FXML Button openReportsBttn;
    /**
     * Intializes this controller by populating the text of all elements, based on current Locale, setting up the table, and loading it.
     * Automatically called when adminPanel.fxml is loaded.
     */
    @FXML public void initialize(){
        if(!Session.getCurrentUser().getUsertype().equals("Administrator")){
            SceneManager.showError(I18n.translate("alerts.accessDeniedMessage"),I18n.translate("alerts.accessDeniedTitle"));
            logout();
        }
        populateText();
        setupTable();
        loadTable();
        showDateTime(startCol);
        showDateTime(endCol);
    }
    /**
     * Toggles the displayed language.
     * Called when the user clicks on {@link #langSwitchBttn}.
     */
    @FXML public void switchLang(){
        Session.toggleLocale();
        initialize();
    }
    /**
     * Returns to the login page and logs out the current user.
     * Called when the user clicks on {@link #logoutBttn}.
     */
    @FXML public void logout(){
        Session.clear();
        SceneManager.setMain("login",I18n.translate("login.title"));
    }
    /**
     * Opens a {@link CreateEditConferenceController} to create a new conference.
     * Called when the user clicks on {@link #createConfBttn}.
     */
    @FXML public void createConf(){
        try{
            SceneManager.openWindow("createEditConference",I18n.translate("createEditConference.title"));
        }
        catch(DuplicateStageException e){
            LoggingService.logDuplicateStage(e);
            SceneManager.showError(I18n.translate("exceptions.duplicateStageMessage"),I18n.translate("exceptions.duplicateStageTitle"));
        }
    }
    /**
     * Opens a {@link CreateEditConferenceController} to edit a conference.
     * Called when the user clicks on {@link #editConfBttn}.
     */
    @FXML public void editConf(){
        try{
            SceneManager.openWindow("createEditConference",I18n.translate("createEditConference.title"));
        }
        catch(DuplicateStageException e){
            LoggingService.logDuplicateStage(e);
            SceneManager.showError(I18n.translate("exceptions.duplicateStageMessage"),I18n.translate("exceptions.duplicateStageTitle"));
        }
        CreateEditConferenceController ctrl=(CreateEditConferenceController)SceneManager.getController("createEditConference");
        ctrl.loadConference(confTable.getSelectionModel().getSelectedItem().getRaw());
    }
    /**
     * Deletes a conference from the database.
     * Called when the user clicks on {@link #deleteConfBttn}.
     */
    @FXML public void deleteConf(){
        if(!ConferenceDatabaseAccessObject.removeById(confTable.getSelectionModel().getSelectedItem().getConferenceId()))SceneManager.showError(I18n.translate("confDAO.badRemoveMessage"),I18n.translate("confDAO.badRemoveTitle"));
        loadTable();
    }
    /**
     * Refreshes the conferences visible in {@link #confTable}.
     * Extremely thin wrapper around {@link #loadTable()}.
     * Called when the user clicks on {@link #refreshConfBttn}.
     */
    @FXML public void refreshConfs(){
        loadTable();
    }
    /**
     * Opens the admin reports panel
     * Called when the user clicks on {@link #openReportsBttn}.
     */
    @FXML public void openReports(){
        SceneManager.setMain("adminReports",I18n.translate("adminReports.title"));
    }
    /**
     * Populates all text on the page, based on current Locale.
     * Called at intialization and when the user switches language.
     */
    private void populateText(){
        logoutBttn.setText(I18n.translate("adminPanel.logoutBttn"));
        titleLbl.setText(I18n.translate("adminPanel.titleLbl"));
        subtitleLbl.setText(I18n.translate("adminPanel.subtitleLbl"));
        tableTitle.setText(I18n.translate("adminPanel.tableTitle"));
        idCol.setText(I18n.translate("adminPanel.idCol"));
        titleCol.setText(I18n.translate("adminPanel.titleCol"));
        capacityCol.setText(I18n.translate("adminPanel.capacityCol"));
        startCol.setText(I18n.translate("adminPanel.startCol"));
        endCol.setText(I18n.translate("adminPanel.endCol"));
        locationCol.setText(I18n.translate("adminPanel.locationCol"));
        createConfBttn.setText(I18n.translate("adminPanel.createConfBttn"));
        editConfBttn.setText(I18n.translate("adminPanel.editConfBttn"));
        deleteConfBttn.setText(I18n.translate("adminPanel.deleteConfBttn"));
        refreshConfBttn.setText(I18n.translate("adminPanel.refreshConfBttn"));
        openReportsBttn.setText(I18n.translate("adminPanel.openReportsBttn"));
    }
    /**
     * Sets up {@link #confTable} with the proper columns.
     * Called at initialization.
     */
    private void setupTable(){
        idCol.setCellValueFactory(new PropertyValueFactory<>("conferenceId"));
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        capacityCol.setCellValueFactory(new PropertyValueFactory<>("capacity"));
        startCol.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        endCol.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        locationCol.setCellValueFactory(new PropertyValueFactory<>("location"));
    }
    /**
     * Loads {@link #confTable} with the proper info.
     * Called at initialization and by {@link #refreshConfs()}.
     */
    private void loadTable(){
        ObservableList<ConferenceRow> confs=FXCollections.observableArrayList();
        Set<Conference> prototypeConfs=ConferenceDatabaseAccessObject.getAll();
        prototypeConfs.forEach(t->confs.add(new ConferenceRow(t)));
        confs.sort(Comparator.comparingInt(ConferenceRow::getConferenceId));
        confTable.setItems(confs);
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
