package ca.mbernardin.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import ca.mbernardin.model.Report;
import ca.mbernardin.model.User;
import ca.mbernardin.dao.ConferenceDatabaseAccessObject;
import ca.mbernardin.model.OverviewReportRow;
import ca.mbernardin.model.Conference;

/**
 * ReportBuilder
 */
public class ReportBuilder{
    private ReportType type;
    private int confId;
    private int userId;
    public enum ReportType{
        OVERVIEW,
        SUBSCRIBERS,
        WAITLIST,
        SUBSCRIPTIONS,
        OCCUPANCY,
        UNREGISTERED
    }
    public void setType(ReportType type){
        this.type=type;
    }
    public void setConfId(int confId){this.confId=confId;}
    public void setUserId(int userId){this.userId=userId;}
    public Report buildReport(){
        switch(type){
            case OVERVIEW:
                List<OverviewReportRow> reports=new ArrayList<>();
                Set<Conference> conferences=ConferenceDatabaseAccessObject.getAll();
                for(Conference conf:conferences)reports.add(new OverviewReportRow(conf));
                reports.sort(Comparator.comparingInt(OverviewReportRow::getId));
                // TODO code to return??
                break;
            case SUBSCRIBERS:
                 
                break;
            case WAITLIST:
                break;
            case SUBSCRIPTIONS:
                break;
            case OCCUPANCY:
                break;
            case UNREGISTERED:
                break;
        }
        return null;
    }
}
