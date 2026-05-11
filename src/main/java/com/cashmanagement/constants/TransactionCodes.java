package com.cashmanagement.constants;

/**
 * Transaction code constants extracted from COBOL business logic.
 * Credit codes: 13xx range. Debit codes: 14xx range.
 */
public final class TransactionCodes {

    private TransactionCodes() {}

    // --- Credit Transaction Codes (13xx) ---
    public static final int CR_SPECIAL_DEPOSIT       = 1301;
    public static final int CR_BANK_TRANSFER         = 1302;
    public static final int CR_INTEREST_CREDIT       = 1303;
    public static final int CR_CREDIT_305            = 1305;
    public static final int CR_CREDIT_306            = 1306;
    public static final int CR_CREDIT_310            = 1310;
    public static final int CR_CREDIT_311            = 1311;
    public static final int CR_CREDIT_319            = 1319;
    public static final int CR_CREDIT_321            = 1321;
    public static final int CR_CREDIT_328            = 1328;
    public static final int CR_CREDIT_329            = 1329;
    public static final int CR_CREDIT_340            = 1340;
    public static final int CR_CREDIT_342            = 1342;
    public static final int CR_CREDIT_346            = 1346;
    public static final int CR_DIVIDEND              = 1350;
    public static final int CR_CREDIT_351            = 1351;
    public static final int CR_CREDIT_352            = 1352;
    public static final int CR_CMS_TRANSFER_CONTRA   = 1353;
    public static final int CR_CREDIT_359            = 1359;
    public static final int CR_REMAP_TO_1301         = 1360;
    public static final int CR_CREDIT_384            = 1384;
    public static final int CR_CREDIT_394            = 1394;
    public static final int CR_CREDIT_398            = 1398;

    // --- Debit Transaction Codes (14xx) ---
    public static final int DR_CREDIT_BOUNDARY       = 1399;
    public static final int DR_CREDIT_401            = 1401;
    public static final int DR_SERVICE_CHARGE        = 1402;
    public static final int DR_INTERNAL_TRANSFER     = 1404;
    public static final int DR_DEBIT_ORDER           = 1405;
    public static final int DR_DEBIT_406             = 1406;
    public static final int DR_DEBIT_407             = 1407;
    public static final int DR_DEBIT_410             = 1410;
    public static final int DR_DEBIT_411             = 1411;
    public static final int DR_DEBIT_419             = 1419;
    public static final int DR_DEBIT_420             = 1420;
    public static final int DR_DEBIT_428             = 1428;
    public static final int DR_DEBIT_431             = 1431;
    public static final int DR_DEBIT_433             = 1433;
    public static final int DR_CASH_WITHDRAWAL       = 1435;
    public static final int DR_DEBIT_437             = 1437;
    public static final int DR_DEBIT_440             = 1440;
    public static final int DR_DEBIT_452             = 1452;
    public static final int DR_DEBIT_453             = 1453;
    public static final int DR_DEBIT_456             = 1456;
    public static final int DR_DEBIT_457             = 1457;
    public static final int DR_DEBIT_465             = 1465;
    public static final int DR_CMS_TRANSFER_CONTRA   = 1498;

    // --- Special Codes ---
    public static final int SKIP_FILLER              = 1599;

    // --- Threshold ---
    public static final double CASH_WITHDRAWAL_THRESHOLD = 500.01;

    // --- Prefix boundaries ---
    public static final int CREDIT_PREFIX = 13;
    public static final int DEBIT_NARRATIVE_PREFIX = 14;
    public static final int CREDIT_NARRATIVE_PREFIX = 63;
}
