package ca.mbernardin.controller;

import java.sql.Date;

import ca.mbernardin.i18n.I18n;
import ca.mbernardin.model.ConferenceRow;
import ca.mbernardin.model.Session;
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
        loadTable();
    }
    @FXML public void switchLang(){
        Session.toggleLocale();
        initialize();
    }
    @FXML public void logout(){}
    @FXML public void createConf(){}
    @FXML public void editConf(){}
    @FXML public void deleteConf(){}
    @FXML public void refreshConfs(){}
    @FXML public void openReports(){}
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
    private void loadTable(){
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));
        capacityCol.setCellValueFactory(new PropertyValueFactory<>("capacity"));
        startCol.setCellValueFactory(new PropertyValueFactory<>("startDate"));
        endCol.setCellValueFactory(new PropertyValueFactory<>("endDate"));
        locationCol.setCellValueFactory(new PropertyValueFactory<>("location"));
    }
}
