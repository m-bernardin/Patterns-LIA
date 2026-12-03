package ca.mbernardin.model;

import ca.mbernardin.dao.SubscriptionDatabaseAccessObject;

/**
 * OverviewReportRow
 * Models a conference row displayed in the AdminReports page.
 * @author Mathieu Bernardin
 */
public class OverviewReportRow{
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
    public int getId(){return conf.getConferenceId();}
    /**
     * Gets the capacity of the modeled conference.
     * @return {@link #conf}'s capacity.
     */
    public int getCapacity(){return conf.getCapacity();}
    /**
     * Gets the number of confirmed (non-waitlisted) participants for the modeled conference.
     * @return {@link #conf}'s number of confirmed subscribers.
     */
    public int getConfirmed(){return SubscriptionDatabaseAccessObject.getConfirmedSubscribers(this.getId()).size();}
    /**
     * Gets the number of available seats for the modeled conference.
     * @return {@link #conf}'s remaining capacity.
     */
    public int getAvailable(){return this.getCapacity()-this.getConfirmed();}
}
