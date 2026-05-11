package com.cashmanagement.model;

/**
 * Narrative code flags loaded from the codes file.
 * Each transaction code has associated processing flags.
 */
public class NarrativeCodeFlags {

    private boolean noStampDuty;
    private boolean magtape;
    private boolean noServiceFee;
    private boolean encashment;
    private boolean paper;

    public NarrativeCodeFlags() {}

    public NarrativeCodeFlags(boolean noStampDuty, boolean magtape,
                               boolean noServiceFee, boolean encashment, boolean paper) {
        this.noStampDuty = noStampDuty;
        this.magtape = magtape;
        this.noServiceFee = noServiceFee;
        this.encashment = encashment;
        this.paper = paper;
    }

    public boolean isNoStampDuty() { return noStampDuty; }
    public void setNoStampDuty(boolean noStampDuty) { this.noStampDuty = noStampDuty; }

    public boolean isMagtape() { return magtape; }
    public void setMagtape(boolean magtape) { this.magtape = magtape; }

    public boolean isNoServiceFee() { return noServiceFee; }
    public void setNoServiceFee(boolean noServiceFee) { this.noServiceFee = noServiceFee; }

    public boolean isEncashment() { return encashment; }
    public void setEncashment(boolean encashment) { this.encashment = encashment; }

    public boolean isPaper() { return paper; }
    public void setPaper(boolean paper) { this.paper = paper; }
}
