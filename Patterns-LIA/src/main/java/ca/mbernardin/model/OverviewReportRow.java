package ca.mbernardin.model;

import ca.mbernardin.dao.SubscriptionDatabaseAccessObject;

/**
 * OverviewReportRow
 * Models a overview report row displayed in the AdminReports page.
 * @author Mathieu Bernardin
 */
public class OverviewReportRow implements ReportRow{
    /**
     * Holds the conference this row models.
     */
    private Conference conf;
    /**
     * Constructor which initializes {@link #conf}.
     */
    public OverviewReportRow(Conference conf){this.conf=conf;}
    /**
     * Gets the ID of the modeled conference.
     * @return {@link #conf}'s ID. 
     */
    @Override
    public int getId(){return conf.getConferenceId();}
    /**
     * Gets the capacity of the modeled conference.
     * @return {@link #conf}'s capacity.
     */
    private int getCapacity(){return conf.getCapacity();}
    /**
     * Gets the number of confirmed (non-waitlisted) participants for the modeled conference.
     * @return {@link #conf}'s number of confirmed subscribers.
     */
    private int getConfirmed(){return SubscriptionDatabaseAccessObject.getConfirmedSubscribers(this.getId()).size();}
    /**
     * Gets the number of available seats for the modeled conference.
     * @return {@link #conf}'s remaining capacity.
     */
    private int getAvailable(){return this.getCapacity()-this.getConfirmed();}
    @Override
    public String getParam1(){return getCapacity()+"";}
    @Override
    public String getParam2(){return getConfirmed()+"";}
    @Override
    public String getParam3(){return getAvailable()+"";}
}
