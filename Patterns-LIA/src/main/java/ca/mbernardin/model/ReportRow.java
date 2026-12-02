package ca.mbernardin.model;

/**
 * ReportRow
 */
public class ReportRow {
    private Conference conf;
    public ReportRow(Conference conf){this.conf=conf;}
    public int getId(){return conf.getConferenceId()}
    public int getCapacity(){}
    public int getConfirmed(){}
    public int getAvailable(){}
}
