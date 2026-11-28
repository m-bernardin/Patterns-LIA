package ca.mbernardin.controller;

import java.sql.Date;

import ca.mbernardin.model.ConferenceRow;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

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
    
    @FXML public void initialize(){
        populateText();
        loadTable();
    }
    @FXML public void switchLang(){}
    @FXML public void logout(){}
    @FXML public void createConf(){}
    @FXML public void editConf(){}
    @FXML public void deleteConf(){}
    @FXML public void refreshConfs(){}
    @FXML public void openReports(){}
    private void populateText(){}
    private void loadTable(){}
}
