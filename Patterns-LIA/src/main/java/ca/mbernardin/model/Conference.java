package ca.mbernardin.model;

import java.sql.Date;

/**
 * Conference
 */
public class Conference{
    private int conference_id;
    private String title;
    private int capacity;
    private Date start_date;
    private Date end_date;
    private String location;
    public Conference(int conference_id,String title,int capacity,Date start_date,Date end_date,String location){
        this.conference_id=conference_id;
        this.title=title;
        this.capacity=capacity;
        this.start_date=start_date;
        this.end_date=end_date;
        this.location=location;
    }
     public int getConferenceId() {
        return conference_id;
    }

    public String getTitle() {
        return title;
    }

    public int getCapacity() {
        return capacity;
    }

    public Date getStartDate() {
        return start_date;
    }

    public Date getEndDate() {
        return end_date;
    }

    public String getLocation() {
        return location;
    }
    
}
