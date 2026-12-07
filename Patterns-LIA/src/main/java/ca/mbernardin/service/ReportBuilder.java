package ca.mbernardin.service;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.Comparator;
import java.util.MissingResourceException;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;

import ca.mbernardin.dao.ConferenceDatabaseAccessObject;
import ca.mbernardin.dao.SubscriptionDatabaseAccessObject;
import ca.mbernardin.i18n.I18n;
import ca.mbernardin.model.Conference;
import ca.mbernardin.model.OccupancyReportRow;
import ca.mbernardin.model.OverviewReportRow;
import ca.mbernardin.model.ReportRow;
import ca.mbernardin.model.ReportType;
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

    /**
     * Translates a column header key, falling back to the provided english text if the key is missing.
     */
    private static String label(String key,String fallback){
        try{
            return I18n.translate(key);
        }
        catch(MissingResourceException e){
            return fallback;
        }
    }

    public TableView<ReportRow> buildReport(ReportType type){
        TableView<ReportRow> tableView=new TableView<>();
        TableColumn<ReportRow,String> idCol=new TableColumn<>();
        TableColumn<ReportRow,String> param1Col=new TableColumn<>();
        TableColumn<ReportRow,String> param2Col=new TableColumn<>();
        TableColumn<ReportRow,String> param3Col=new TableColumn<>();
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        param1Col.setCellValueFactory(new PropertyValueFactory<>("param1"));
        param2Col.setCellValueFactory(new PropertyValueFactory<>("param2"));
        param3Col.setCellValueFactory(new PropertyValueFactory<>("param3"));
        boolean hideLastColumn=false;
        switch(type){
            case OVERVIEW:
                ObservableList<ReportRow> overviewReports=FXCollections.observableArrayList();
                Set<Conference> conferences=ConferenceDatabaseAccessObject.getAll();
                if(conferences!=null)for(Conference conf:conferences)overviewReports.add(new OverviewReportRow(conf));
                overviewReports.sort(Comparator.comparingInt(ReportRow::getId));
                tableView.setItems(overviewReports);
                idCol.setText(label("reportCol.id","ID"));
                param1Col.setText(label("reportCol.title","Title"));
                param2Col.setText(label("reportCol.capacity","Capacity"));
                param3Col.setText(label("reportCol.registered","Registered"));
                break;
            case SUBSCRIBERS:
                ObservableList<ReportRow> subscriberReports=FXCollections.observableArrayList();
                Set<User> subscribers=SubscriptionDatabaseAccessObject.getConfirmedSubscribers(confId);
                if(subscribers!=null)for(User subscriber:subscribers)subscriberReports.add(new SubscriberReportRow(subscriber));
                subscriberReports.sort(Comparator.comparingInt(ReportRow::getId));
                tableView.setItems(subscriberReports);
                idCol.setText(label("reportCol.id","ID"));
                param1Col.setText(label("reportCol.name","Name"));
                param2Col.setText(label("reportCol.email","Email"));
                param3Col.setText(label("reportCol.age","Age"));
                break;
            case WAITLIST:
                ObservableList<ReportRow> waitlisteeReports=FXCollections.observableArrayList();
                Set<User> waitlistees=SubscriptionDatabaseAccessObject.getWaitlistedSubscribers(confId);
                Queue<WaitlistReportRow> waitlistQueue=new PriorityQueue<>((arg0, arg1) -> Long.compare(arg0.getRegistrationUnixTime(),arg1.getRegistrationUnixTime()));
                if(waitlistees!=null)waitlistees.forEach(t->waitlistQueue.offer(new WaitlistReportRow(t,confId)));
                while(waitlistQueue.peek()!=null)waitlisteeReports.add(waitlistQueue.poll());
                tableView.setItems(waitlisteeReports);
                idCol.setText(label("reportCol.id","ID"));
                param1Col.setText(label("reportCol.name","Name"));
                param2Col.setText(label("reportCol.email","Email"));
                param3Col.setText(label("reportCol.position","Position"));
                break;
            case SUBSCRIPTIONS:
                ObservableList<ReportRow> subscriptionsReports=FXCollections.observableArrayList();
                Set<Conference> subscriptions=SubscriptionDatabaseAccessObject.getSubscriptions(userId);
                if(subscriptions!=null)for(Conference subscription:subscriptions)subscriptionsReports.add(new SubscriptionReportRow(subscription));
                subscriptionsReports.sort(Comparator.comparingInt(ReportRow::getId));
                tableView.setItems(subscriptionsReports);
                idCol.setText(label("reportCol.id","ID"));
                param1Col.setText(label("reportCol.title","Title"));
                param2Col.setText(label("reportCol.location","Location"));
                param3Col.setText(label("reportCol.capacity","Capacity"));
                break;
            case OCCUPANCY:
                ObservableList<ReportRow> occupancyReports=FXCollections.observableArrayList();
                Set<Conference> confs=ConferenceDatabaseAccessObject.getAll();
                if(confs!=null)for(Conference conf:confs)occupancyReports.add(new OccupancyReportRow(conf));
                occupancyReports.sort(Comparator.comparingInt(ReportRow::getId));
                tableView.setItems(occupancyReports);
                idCol.setText(label("reportCol.id","ID"));
                param1Col.setText(label("reportCol.title","Title"));
                param2Col.setText(label("reportCol.occupancy","Occupancy"));
                hideLastColumn=true;
                break;
            case UNREGISTERED:
                ObservableList<ReportRow> unregisteredReports=FXCollections.observableArrayList();
                Set<Conference> unregisteredConferences=ConferenceDatabaseAccessObject.getUnregsitered();
                if(unregisteredConferences!=null)for(Conference conference:unregisteredConferences)unregisteredReports.add(new UnregisteredReportRow(conference));
                unregisteredReports.sort(Comparator.comparingInt(ReportRow::getId));
                tableView.setItems(unregisteredReports);
                idCol.setText(label("reportCol.id","ID"));
                param1Col.setText(label("reportCol.title","Title"));
                param2Col.setText(label("reportCol.location","Location"));
                param3Col.setText(label("reportCol.capacity","Capacity"));
                break;
        }
        tableView.getColumns().add(idCol);
        tableView.getColumns().add(param1Col);
        tableView.getColumns().add(param2Col);
        if(!hideLastColumn)tableView.getColumns().add(param3Col);
        return tableView;
    }
}