package ca.mbernardin.model;

/**
 * SubscriberReportRow
 */
public class SubscriberReportRow implements ReportRow{
    private User user;
    public SubscriberReportRow(User user){this.user=user;}
    public int getId(){return user.getUserId();}
    @Override
    public String getParam1(){return user.getFullName();}
    @Override
    public String getParam2(){return user.getEmail();}
    @Override
    public String getParam3(){return user.getAge()+"";}
}
