package ca.mbernardin.controller;

import java.sql.Date;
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
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

/**
 * AdminPanelController
 */
public class AdminPanelController {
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
    
    @FXML public void initialize(){
        populateText();
        setupTable();
        loadTable();
    }
    @FXML public void switchLang(){
        Session.toggleLocale();
        initialize();
    }
    @FXML public void logout(){
        Session.clear();
        SceneManager.setMain("login",I18n.translate("login.title"));
    }
    @FXML public void createConf(){
        try{
            SceneManager.openWindow("createEditConference",I18n.translate("createEditConference.title"));
        }
        catch(DuplicateStageException e){
            LoggingService.logDuplicateStage(e);
            SceneManager.showError(I18n.translate("exceptions.duplicateStageMessage"),I18n.translate("exceptions.duplicateStageTitle"));
        }
    }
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
    @FXML public void deleteConf(){
        if(ConferenceDatabaseAccessObject.removeById(confTable.getSelectionModel().getSelectedItem().getConferenceId()))SceneManager.showError(I18n.translate("confDAO.badRemoveMessage"),I18n.translate("confDAO.badRemoveTitle"));
        loadTable();
    }
    @FXML public void refreshConfs(){
        loadTable();
    }
    @FXML public void openReports(){
        SceneManager.setMain("adminReports",I18n.translate("adminReports.title"));
    }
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
    private void setupTable(){
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        capacityCol.setCellValueFactory(new PropertyValueFactory<>("capacity"));
        startCol.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        endCol.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        locationCol.setCellValueFactory(new PropertyValueFactory<>("location"));
    }
    private void loadTable(){
        ObservableList<ConferenceRow> confs=FXCollections.observableArrayList();
        Set<Conference> prototypeConfs=ConferenceDatabaseAccessObject.getAll();
        prototypeConfs.forEach(t->confs.add(new ConferenceRow(t)));
        confTable.setItems(confs);
    }
}
