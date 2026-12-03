package ca.mbernardin.controller;

import java.awt.Button;

import ca.mbernardin.model.ReportRow;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

/**
 * AdminReportsController
 */
public class AdminReportsController {
    @FXML private Label titleLbl;
    @FXML private Label reportSelectLbl;
    @FXML private ChoiceBox<String> reportSelector;
    @FXML private Label typeSelectLbl;
    @FXML private ChoiceBox<String> typeSelector;
    @FXML private Button loadBttn;
    @FXML private Label tableTitleLbl;
    @FXML private TableView<ReportRow> reportsTable;
    @FXML private TableColumn<ReportRow,Integer> idCol;
    @FXML private TableColumn<ReportRow,Integer> capacityCol;
    @FXML private TableColumn<ReportRow,Integer> confirmedCol;
    @FXML private TableColumn<ReportRow,Integer> availableCol;
    @FXML private Button backBttn;
    @FXML
    public void initialize(){
        loadReportSelector();
        loadTypeSelector();
        setupTable();
        loadTable();
    }
    @FXML
    public void loadReport(){}
    @FXML
    public void back(){}
}
