package com.cashmanagement.constants;

/**
 * Branch codes and department identifiers from COBOL hard-coded reference data.
 */
public final class BranchCodes {

    private BranchCodes() {}

    public static final String TRAVELLERS_JHB     = "TRAVJHB";
    public static final String LOANS_ADMIN        = "LOANSADM";
    public static final int    LOANS_ADMIN_BRANCH = 861;

    // Departments allowed for business type 8910
    public static final String CR_RISK_MNGMT      = "CRRISK";
    public static final String EBD_CASH_MAN_OPS   = "EBDCMO";
    public static final String DTP                = "DTP";
    public static final String FIN_ADMIN          = "FINADM";
}
