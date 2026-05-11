package com.cashmanagement.constants;

/**
 * Account status codes and their descriptions, extracted from COBOL business logic.
 */
public final class AccountStatus {

    private AccountStatus() {}

    public static final String ACTIVE_HOLD = "A";
    public static final String DORMANT     = "D";
    public static final String NO_POSTING  = "N";
    public static final String FROZEN      = "K";
    public static final String MONITORED   = "M";
    public static final String LEGAL       = "L";
    public static final String QUARANTINE  = "Q";
    public static final String OPEN        = "O";

    // Restricted statuses where only trans 1402 is allowed
    public static final String[] RESTRICTED_STATUSES = {"B", "E", "F", "G", "H", "K", "L", "U", "C", "R", "S", "T"};

    // Review statuses — transfer check only
    public static final String[] REVIEW_STATUSES = {"R", "S", "T", "U"};

    // Staff/pension skip statuses
    public static final String[] STAFF_PENSION_SKIP_STATUSES = {
        "0", "I", "P", "Q", "V", "E", "F", "G", "H", "K", "L", "C", "R", "S", "T", "U"
    };
}
