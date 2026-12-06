package ca.mbernardin.model;

/**
 * SubscriptionReportRow
 */
public class SubscriptionReportRow implements ReportRow{
    private Conference conf;
    public SubscriptionReportRow(Conference conf){this.conf=conf;}
    @Override
    public int getId(){return conf.getConferenceId();}
    @Override
    public String getParam1(){return conf.getTitle();}
    // TODO datetime format for locale
    @Override
    public String getParam2(){return String.format("%s - %s",conf.getStartDate().toString(),conf.getEndDate().toString());}
    @Override
    public String getParam3(){return conf.getLocation();}
}
