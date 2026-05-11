package com.cashmanagement.constants;

/**
 * Exception types used in CSD440 reporting (NBLP410Z / NBLP440Z).
 */
public enum ExceptionType {

    TYPE_1(1, "TRANSACTION FILE'S CL AND CT ACCOUNTS ARE NOT ON THE REGMF",
              "ENTRIES HAVE NOT BEEN PASSED"),
    TYPE_2(2, "CL AND CT ACCOUNTS MARKED FOR DELETION BUT NOT YET DELETED",
              "ENTRIES HAVE BEEN PASSED"),
    TYPE_3(3, "CL AND CT ACCOUNTS ON REGMF BUT NO TRANSACTION ACCOUNTS LINKED",
              null),
    TYPE_4(4, "CL AND CT ACCOUNTS ON REGMF BUT NOT BOTH ON CORPACC OR CURRENT ACCOUNTS",
              "ENTRIES HAVE NOT BEEN PASSED");

    private final int code;
    private final String title;
    private final String note;

    ExceptionType(int code, String title, String note) {
        this.code = code;
        this.title = title;
        this.note = note;
    }

    public int getCode() { return code; }
    public String getTitle() { return title; }
    public String getNote() { return note; }

    public static ExceptionType fromCode(int code) {
        for (ExceptionType t : values()) {
            if (t.code == code) return t;
        }
        throw new IllegalArgumentException("Unknown exception type: " + code);
    }
}
