package ca.mbernardin.service;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import ca.mbernardin.dao.ConferenceDatabaseAccessObject;
import ca.mbernardin.dao.SubscriptionDatabaseAccessObject;
import ca.mbernardin.model.Conference;
import ca.mbernardin.model.OverviewReportRow;
import ca.mbernardin.model.ReportRow;
import ca.mbernardin.model.ReportTypes;
import ca.mbernardin.model.SubscriberReportRow;
import ca.mbernardin.model.User;

/**
 * ReportBuilder
 */
public class ReportBuilder{
    private int confId;
    private int userId;
    public void setConfId(int confId){this.confId=confId;}
    public void setUserId(int userId){this.userId=userId;}
    public TableView<ReportRow> buildReport(ReportTypes type){
        TableView<ReportRow> tableView=new TableView<>();
        TableColumn<ReportRow,String> idCol=new TableColumn<>();
        TableColumn<ReportRow,String> param1Col=new TableColumn<>();
        TableColumn<ReportRow,String> param2Col=new TableColumn<>();
        TableColumn<ReportRow,String> param3Col=new TableColumn<>();
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        param1Col.setCellValueFactory(new PropertyValueFactory<>("param1"));
        param2Col.setCellValueFactory(new PropertyValueFactory<>("param2"));
        param3Col.setCellValueFactory(new PropertyValueFactory<>("param3"));
        switch(type){
            case OVERVIEW:
                ObservableList<ReportRow> overviewReports=FXCollections.observableArrayList();
                Set<Conference> conferences=ConferenceDatabaseAccessObject.getAll();
                for(Conference conf:conferences)overviewReports.add(new OverviewReportRow(conf));
                overviewReports.sort(Comparator.comparingInt(ReportRow::getId));
                tableView.setItems(overviewReports);
                // TODO code to set column names
                break;
            case SUBSCRIBERS:
                ObservableList<ReportRow> subscriberReports=FXCollections.observableArrayList();
                Set<User> subscribers=SubscriptionDatabaseAccessObject.getConfirmedSubscribers(confId);
                for(User subscriber:subscribers)subscriberReports.add(new SubscriberReportRow(subscriber));
                subscriberReports.sort(Comparator.comparingInt(ReportRow::getId));
                tableView.setItems(subscriberReports);
                // TODO code to set column names
                break;
            case WAITLIST:
                ObservableList<ReportRow> waitlisteeReports=FXCollections.observableArrayList();
                Set<User> waitlistees=SubscriptionDatabaseAccessObject.getWaitlistedSubscribers(confId);
                for(User waitlistee:waitlistees)waitlisteeReports.add(new WaitlistReportRow(waitlistee));
                // TODO sort by queue order
                waitlisteeReports.sort(Comparator.comparingInt(ReportRow::getId));
                tableView.setItems(waitlisteeReports);
                // TODO code to set column names
                break;
            case SUBSCRIPTIONS:
                break;
            case OCCUPANCY:
                break;
            case UNREGISTERED:
                break;
        }
        tableView.getColumns().add(idCol);
        tableView.getColumns().add(param1Col);
        tableView.getColumns().add(param2Col);
        tableView.getColumns().add(param3Col);
        return tableView;
    }
}
