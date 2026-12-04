package ca.mbernardin.model;

import ca.mbernardin.i18n.I18n;

public enum ReportType{
    OVERVIEW(I18n.translate("reportType.OVERVIEW")),
    SUBSCRIBERS(I18n.translate("reportType.SUBSCRIBERS")),
    WAITLIST(I18n.translate("reportType.WAITLIST")),
    SUBSCRIPTIONS(I18n.translate("reportType.SUBSCRIPTIONS")),
    OCCUPANCY(I18n.translate("reportType.OCCUPANCY")),
    UNREGISTERED(I18n.translate("reportType.UNREGISTERED"));
    private final String text;
    private ReportType(String text){
        this.text=text;
    }
    public String text(){return text;}
    @Override
    public String toString(){return text();}
}
