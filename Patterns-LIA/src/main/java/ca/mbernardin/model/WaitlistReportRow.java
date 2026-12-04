package ca.mbernardin.model;

import ca.mbernardin.dao.SubscriptionDatabaseAccessObject;

/**
 * WaitlistReportRow
 */
public class WaitlistReportRow implements ReportRow{
    private User user;
    private int confId;
    public WaitlistReportRow(User user,int confId){
        this.user=user;
        this.confId=confId;
    }
    @Override
    public int getId(){return user.getUserId();}
    @Override
    public String getParam1(){return user.getFullName();}
    @Override
    public String getParam2(){return user.getEmail();}
    @Override
    public String getParam3(){return user.getAge()+"";}
    public long getRegistrationUnixTime(){return SubscriptionDatabaseAccessObject.getSubscription(user.getUserId(),confId).getWaitinglistPosition().getTime();}
}
