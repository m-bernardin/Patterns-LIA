package ca.mbernardin.controller;

import javafx.scene.control.Button;
import java.util.Comparator;

import ca.mbernardin.i18n.I18n;
import ca.mbernardin.model.ReportRow;
import ca.mbernardin.model.ReportType;
import ca.mbernardin.model.Session;
import ca.mbernardin.service.ConferenceService;
import ca.mbernardin.service.ReportBuilder;
import ca.mbernardin.service.SceneManager;
import ca.mbernardin.service.UserService;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.ChoiceBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;

/**
 * AdminReportsController
 */
public class AdminReportsController {
    @FXML private Label titleLbl;
    @FXML private HBox reportSelectorBox;
    @FXML private Label reportSelectLbl;
    @FXML private ChoiceBox<ReportType> reportSelector;
    @FXML private HBox typeSelectorBox;
    @FXML private Label typeSelectLbl;
    @FXML private ChoiceBox<Integer> typeSelector;
    @FXML private Button loadBttn;
    @FXML private Label tableTitleLbl;
    @FXML private TableView<ReportRow> reportsTable;
    @FXML private Button backBttn;
    private ReportBuilder reportBuilder=new ReportBuilder();
    @FXML
    public void initialize(){
        if(!Session.getCurrentUser().getUsertype().equals("Administrator")){
            SceneManager.showError(I18n.translate("alerts.accessDeniedMessage"),I18n.translate("alerts.accessDeniedTitle"));
            back();
        }
        populateText();
        loadReportSelector();
        setTable(ReportType.OVERVIEW);
    }
    @FXML
    public void loadReport(){
        setTable(reportSelector.getSelectionModel().getSelectedItem());
    }
    @FXML
    public void back(){
        SceneManager.setMain("adminPanel", I18n.translate("adminPanel.titleLbl"));
    }
    private void loadReportSelector(){
        ObservableList<ReportType> items=reportSelector.getItems();
        items.clear();
        items.add(ReportType.OVERVIEW);
        items.add(ReportType.SUBSCRIBERS);
        items.add(ReportType.WAITLIST);
        items.add(ReportType.SUBSCRIPTIONS);
        items.add(ReportType.OCCUPANCY);
        items.add(ReportType.UNREGISTERED);
    }
    @FXML
    public void updateTypeSelector(){
        ObservableList<Integer> items=typeSelector.getItems();
        items.clear();
        switch(reportSelector.getSelectionModel().getSelectedItem()){
            case OVERVIEW: case OCCUPANCY: case UNREGISTERED:
                typeSelector.setDisable(true);
                break;
            case SUBSCRIBERS: case WAITLIST:
                typeSelector.setDisable(false);
                ConferenceService.getIds().forEach(t->items.add(t));
                break;
            case SUBSCRIPTIONS:
                typeSelector.setDisable(false);
                UserService.getIds().forEach(t->items.add(t));
                break;
        }
        items.sort(Comparator.naturalOrder());
    }
    private void setTable(ReportType type){
        switch(type){
            case OVERVIEW: case OCCUPANCY: case UNREGISTERED:
                reportBuilder.setConfId(-1);
                reportBuilder.setUserId(-1);
                break;
            case SUBSCRIBERS: case WAITLIST:
                reportBuilder.setConfId(typeSelector.getSelectionModel().getSelectedItem());
                reportBuilder.setUserId(-1);
                break;
            case SUBSCRIPTIONS:
                reportBuilder.setConfId(-1);
                reportBuilder.setUserId(typeSelector.getSelectionModel().getSelectedItem());
                break; 
        }
        reportsTable=reportBuilder.buildReport(type);
    }
    private void populateText(){
        titleLbl.setText(I18n.translate("adminReports.titleLbl"));
        reportSelectLbl.setText(I18n.translate("adminReports.reportSelectLbl"));
        typeSelectLbl.setText(I18n.translate("adminReports.typeSelectLbl"));
        loadBttn.setText(I18n.translate("adminReports.loadBttn"));
        tableTitleLbl.setText(I18n.translate("adminReports.tableTitleLbl"));
        backBttn.setText(I18n.translate("adminReports.backBttn"));

    }
}
