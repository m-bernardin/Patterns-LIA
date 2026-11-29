package ca.mbernardin.model;

import java.sql.Date;

/**
 * ConferenceRow
 */
public class ConferenceRow {
    private Conference conference;
    public ConferenceRow(Conference conference){this.conference=conference;}
    public int getConferenceId(){return conference.getConferenceId();}
    public String getTitle(){return conference.getTitle();}
    public int getCapacity(){return conference.getCapacity();}
    public Date getStartDate(){return conference.getStartDate();}
    public Date getEndDate(){return conference.getEndDate();}
    public String getLocation(){return conference.getLocation();}
    public Conference getRaw(){return conference;}
}
