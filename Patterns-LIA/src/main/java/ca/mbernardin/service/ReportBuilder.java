package ca.mbernardin.service;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;

import ca.mbernardin.dao.ConferenceDatabaseAccessObject;
import ca.mbernardin.dao.SubscriptionDatabaseAccessObject;
import ca.mbernardin.model.Conference;
import ca.mbernardin.model.OccupancyReportRow;
import ca.mbernardin.model.OverviewReportRow;
import ca.mbernardin.model.ReportRow;
import ca.mbernardin.model.ReportTypes;
import ca.mbernardin.model.SubscriberReportRow;
import ca.mbernardin.model.SubscriptionReportRow;
import ca.mbernardin.model.UnregisteredReportRow;
import ca.mbernardin.model.User;
import ca.mbernardin.model.WaitlistReportRow;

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
                // TODO check this sorts properly
                Queue<WaitlistReportRow> waitlistQueue=new PriorityQueue<>((arg0, arg1) -> arg0.getRegistrationUnixTime()>=arg1.getRegistrationUnixTime()?1:0);
                waitlistees.forEach(t->waitlistQueue.offer(new WaitlistReportRow(t,confId)));
                while(waitlistQueue.peek()!=null)waitlisteeReports.add(waitlistQueue.poll());
                tableView.setItems(waitlisteeReports);
                // TODO code to set column names
                break;
            case SUBSCRIPTIONS:
                ObservableList<ReportRow> subscriptionsReports=FXCollections.observableArrayList();
                Set<Conference> subscriptions=SubscriptionDatabaseAccessObject.getSubscriptions(userId);
                for(Conference subscription:subscriptions)subscriptionsReports.add(new SubscriptionReportRow(subscription));
                subscriptionsReports.sort(Comparator.comparingInt(ReportRow::getId));
                tableView.setItems(subscriptionsReports);
                // TODO code to set column names
                break;
            case OCCUPANCY:
                ObservableList<ReportRow> occupancyReports=FXCollections.observableArrayList();
                Set<Conference> confs=ConferenceDatabaseAccessObject.getAll();
                for(Conference conf:confs)occupancyReports.add(new OccupancyReportRow(conf));
                occupancyReports.sort(Comparator.comparingInt(ReportRow::getId));
                tableView.setItems(occupancyReports);
                // remove the last column
                tableView.getColumns().remove(tableView.getColumns().size()-1);
                // TODO code to set column names
                break;
            case UNREGISTERED:
                ObservableList<ReportRow> unregisteredReports=FXCollections.observableArrayList();
                Set<Conference> unregisteredConferences=ConferenceDatabaseAccessObject.getUnregsitered();
                for(Conference conference:unregisteredConferences)unregisteredConferences.add(new UnregisteredReportRow(conference));
                unregisteredReports.sort(Comparator.comparingInt(ReportRow::getId));
                tableView.setItems(unregisteredReports);
                break;
        }
        tableView.getColumns().add(idCol);
        tableView.getColumns().add(param1Col);
        tableView.getColumns().add(param2Col);
        tableView.getColumns().add(param3Col);
        return tableView;
    }
}
