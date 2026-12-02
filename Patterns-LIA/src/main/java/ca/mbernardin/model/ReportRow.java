package ca.mbernardin.model;

import ca.mbernardin.dao.ConferenceDatabaseAccessObject;
import ca.mbernardin.dao.SubscriptionDatabaseAccessObject;

/**
 * ReportRow
 */
public class ReportRow {
    private Conference conf;
    public ReportRow(Conference conf){this.conf=conf;}
    public int getId(){return conf.getConferenceId()}
    public int getCapacity(){return conf.getCapacity();}
    public int getConfirmed(){return SubscriptionDatabaseAccessObject.getConfirmedSubscribers(this.getId()).size();}
    public int getAvailable(){return this.getCapacity()-this.getConfirmed();}
}
