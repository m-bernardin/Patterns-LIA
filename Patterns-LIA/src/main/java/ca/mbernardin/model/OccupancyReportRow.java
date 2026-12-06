package ca.mbernardin.model;

import ca.mbernardin.dao.SubscriptionDatabaseAccessObject;

/**
 * OccupancyReportRow
 */
public class OccupancyReportRow implements ReportRow{
    private Conference conf;
    public OccupancyReportRow(Conference conf){this.conf=conf;}
    @Override
    public int getId(){return conf.getConferenceId();}
    private int getTakenSeats(){return SubscriptionDatabaseAccessObject.getConfirmedSubscribers(getId()).size();}
    @Override
    public String getParam1(){return getTakenSeats()+"";}
    @Override
    public String getParam2(){return getTakenSeats()*100/conf.getCapacity()+"";}
    @Override
    public String getParam3(){return null;}
}
