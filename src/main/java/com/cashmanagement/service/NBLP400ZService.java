package com.cashmanagement.service;

import com.cashmanagement.constants.AccountStatus;
import com.cashmanagement.constants.BranchCodes;
import com.cashmanagement.constants.TransactionCodes;
import com.cashmanagement.exception.ProcessingAbortException;
import com.cashmanagement.model.*;

import java.math.BigDecimal;
import java.util.*;
import java.util.logging.Logger;

/**
 * NBLP400Z — Intermediate Main Update Programme (Cash Management).
 *
 * Performs a merge-match between the main account file (CAD020) and the
 * waste/transaction file (CAD560). Processes transactions per account,
 * validates posting rules, accumulates turnover totals, creates reserve
 * and company file entries, and produces a sorted clearing file (CSD400).
 *
 * Ported from COBOL program NBLP400Z.CBL.
 */
public class NBLP400ZService {

    private static final Logger LOG = Logger.getLogger(NBLP400ZService.class.getName());
    private static final String PROGRAM_ID = "NBLP400Z";
    private static final int NEW_ACCOUNT_GRACE_DAYS = 32;
    private static final int MAX_NCAPSFE_ERRORS = 500;

    // --- Narrative code flag tables (populated during initialization) ---
    private final NarrativeCodeFlags[] debitCodeFlags = new NarrativeCodeFlags[100];
    private final NarrativeCodeFlags[] creditCodeFlags = new NarrativeCodeFlags[100];

    // --- Working storage ---
    private long prevWstAccountNo;
    private long prevImfAccountNo;
    private long entryCount;
    private int ncapsfeErrorCount;
    private String currentRunDate;
    private long currentRunDateInDays;
    private int daysTillNextRun;
    private boolean testMode;

    // --- Unpostable transaction code list from NCAPSFEZ ---
    private final List<Integer> unpostableTransCodes = new ArrayList<>();

    // ========================================================================
    // 1.1 — Initialization (IDU-NBLP400Z-START)
    // ========================================================================
    public void initialize(boolean migratorSwitch7, String runDate, long runDateInDays, int daysTillNext) {
        this.testMode = migratorSwitch7;
        this.currentRunDate = runDate;
        this.currentRunDateInDays = runDateInDays;
        this.daysTillNextRun = daysTillNext;

        // 1.9 — Dating file validation
        if (daysTillNext <= 0 || daysTillNext > 5) {
            throw new ProcessingAbortException(PROGRAM_ID,
                    "ERROR ON DATCS2, INVALID DAYS TO NEXT RUN");
        }

        LOG.info(PROGRAM_ID + " initialized. Test mode: " + testMode);
    }

    /**
     * 1.2 — Returns the pack name based on migrator switch 7.
     */
    public String getPackName() {
        return testMode ? "CATEST" : "WSPACK";
    }

    // ========================================================================
    // 1.10 — Load narrative code flags from codes file
    // ========================================================================
    public void loadNarrativeCode(int transCodePrefix, int suffix,
                                   boolean noStampDuty, boolean magtape,
                                   boolean noServiceFee, boolean encashment,
                                   boolean paper) {
        NarrativeCodeFlags flags = new NarrativeCodeFlags(noStampDuty, magtape, noServiceFee, encashment, paper);
        if (transCodePrefix == TransactionCodes.DEBIT_NARRATIVE_PREFIX) {
            if (suffix >= 0 && suffix < 100) {
                debitCodeFlags[suffix] = flags;
            }
        } else if (transCodePrefix == TransactionCodes.CREDIT_NARRATIVE_PREFIX) {
            if (suffix >= 0 && suffix < 100) {
                creditCodeFlags[suffix] = flags;
            }
        } else {
            throw new ProcessingAbortException(PROGRAM_ID, "INVALID CODES FILE PLEASE RELOAD CODES");
        }
    }

    // ========================================================================
    // 1.11 — Leader record validation
    // ========================================================================
    public void validateLeaderRecord(String dateCreated) {
        if (dateCreated == null || !dateCreated.equals(currentRunDate)) {
            throw new ProcessingAbortException(PROGRAM_ID, "WRONG DATE CREATED CAD560");
        }
    }

    // ========================================================================
    // 1.3–1.5 — Main comparison loop (001-MAIN-COMPARE)
    // ========================================================================

    /**
     * Result of the main compare step — determines which file to advance.
     */
    public enum CompareAction {
        END_OF_PROGRAM,
        READ_NEXT_WASTE,
        RELEASE_AND_READ_NEXT_MAIN,
        PROCESS_MATCHED_ACCOUNT,
        SKIP_NON_CMG
    }

    public CompareAction mainCompare(AccountRecord mainRec, TransactionEntry wasteRec) {
        // 1.3 — Both files exhausted
        if (mainRec.isEndOfFile() && (wasteRec.isAllNines() || wasteRec.isEndOfFile())) {
            return CompareAction.END_OF_PROGRAM;
        }

        // 1.4 — Skip non-CMG accounts
        if (!mainRec.isEndOfFile() && !mainRec.isCmgAccount()) {
            return CompareAction.SKIP_NON_CMG;
        }

        long mainAcct = mainRec.isEndOfFile() ? Long.MAX_VALUE : mainRec.getAccountNo();
        long wasteAcct = (wasteRec.isAllNines() || wasteRec.isEndOfFile()) ? Long.MAX_VALUE : wasteRec.getAccountNo();

        // 1.5 — Account number sequencing
        if (mainAcct > wasteAcct) {
            return CompareAction.READ_NEXT_WASTE;
        }
        if (mainAcct < wasteAcct) {
            return CompareAction.RELEASE_AND_READ_NEXT_MAIN;
        }
        return CompareAction.PROCESS_MATCHED_ACCOUNT;
    }

    // ========================================================================
    // 1.7 — Read CAD560 sequence validation (010-READ-CAD560-FILE)
    // ========================================================================
    public void validateWasteSequence(TransactionEntry entry) {
        if (entry.isEndOfFile()) {
            throw new ProcessingAbortException(PROGRAM_ID, "NO TRAILER RECORD CAD560");
        }
        if (!entry.isAllNines() && entry.getAccountNo() < prevWstAccountNo) {
            throw new ProcessingAbortException(PROGRAM_ID, "SEQUENCE ERROR ON CAD560");
        }
        prevWstAccountNo = entry.getAccountNo();
    }

    // ========================================================================
    // 1.8 — Read main file sequence validation (030-READ-MAIN-FILE)
    // ========================================================================
    public void validateMainSequence(AccountRecord record) {
        if (record.isEndOfFile()) {
            throw new ProcessingAbortException(PROGRAM_ID, "NO TRAILER RECORD CAD020");
        }
        if (record.getAccountNo() <= prevImfAccountNo) {
            throw new ProcessingAbortException(PROGRAM_ID, "SEQUENCE ERROR ON CAD020");
        }
        prevImfAccountNo = record.getAccountNo();
    }

    // ========================================================================
    // 1.12 — Travellers JHB branch override (350-INITIATE-ACCOUNT)
    // ========================================================================
    public void initiateAccount(AccountRecord account) {
        if (String.valueOf(account.getReportingBranch()).equals(BranchCodes.TRAVELLERS_JHB)) {
            if (!AccountStatus.ACTIVE_HOLD.equals(account.getStatus())) {
                account.setStatus(AccountStatus.QUARANTINE);
            }
        }
    }

    // ========================================================================
    // 1.13 — Waste entry matching (500-READ-ENTRIES-PER-ACCOUNT)
    // ========================================================================

    /**
     * Result of matching a waste entry to the current account.
     */
    public enum EntryMatchResult {
        NO_ENTRIES,
        SKIP_1599,
        UNPOSTABLE_SKIP,
        PROCESS_ENTRY
    }

    public EntryMatchResult matchWasteEntry(AccountRecord account, TransactionEntry entry,
                                             AccountTotals totals) {
        // No entries for this account
        if (entry.getAccountNo() != account.getAccountNo()) {
            return EntryMatchResult.NO_ENTRIES;
        }

        // 1.13 — Skip trans code 1599 (filler/placeholder)
        if (entry.getTransCode() == TransactionCodes.SKIP_FILLER) {
            return EntryMatchResult.SKIP_1599;
        }

        // 1.14 — Unpostable check
        if (totals.isUnpostableFlag()) {
            return EntryMatchResult.UNPOSTABLE_SKIP;
        }

        return EntryMatchResult.PROCESS_ENTRY;
    }

    // ========================================================================
    // 1.15 — Load code flags based on transaction prefix
    // ========================================================================
    public NarrativeCodeFlags getCodeFlags(TransactionEntry entry) {
        int suffix = entry.getTransCode() % 100;
        if (entry.getTransPrefix() == TransactionCodes.CREDIT_PREFIX) {
            return creditCodeFlags[suffix];
        }
        return debitCodeFlags[suffix];
    }

    // ========================================================================
    // 1.16–1.20 — Add entry to totals (560-ADD-ENTRY-TO-TOTALS)
    // ========================================================================
    public void addEntryToTotals(AccountRecord account, TransactionEntry entry,
                                  AccountTotals totals, String runDate) {
        int tc = entry.getTransCode();

        // 1.16 — Active date update (excluded codes do NOT update last-active)
        if (!isExcludedFromActiveDate(tc)) {
            totals.setLastActiveDate(runDate);
        }

        // 1.17 — Route to credit or debit processing
        if (tc > TransactionCodes.DR_CREDIT_BOUNDARY) {
            processDebitEntry(account, entry, totals);
        } else {
            processCreditEntry(account, entry, totals);
        }
    }

    private boolean isExcludedFromActiveDate(int transCode) {
        return transCode == 1303 || transCode == 1306 || transCode == 1321
                || transCode == 1340 || transCode == 1404 || transCode == 1405
                || transCode == 1410 || transCode == 1435 || transCode == 1440
                || transCode == 1456;
    }

    // ========================================================================
    // 1.18 — Credit entry processing (561-CR-ENTRY)
    // ========================================================================
    private void processCreditEntry(AccountRecord account, TransactionEntry entry,
                                     AccountTotals totals) {
        int tc = entry.getTransCode();

        // Set last-deposit and CR-movement flags for most credits
        if (tc != 1303 && tc != 1306 && tc != 1310 && tc != 1321 && tc != 1340) {
            totals.setLastDepositDate(currentRunDate);
            totals.setCrMovementFlag(true);
        }

        // Special deposit codes
        if (tc == 1301 || tc == 1311 || tc == 1351) {
            totals.incrementSpecialDepositCount();
            totals.addCredits14(entry.getAmount());
            totals.addCreditsYearly(entry.getAmount());
            totals.addMtdCredits(entry.getAmount());
        }

        // Revenue credit turnover — exclude category 3 (liquidity/pool)
        if (account.getCategory3() != 3) {
            totals.addRevCrTurnover(entry.getAmount());
        }

        // 1.19 — Credit exit codes (early returns for specific trans codes)
        // These transactions need no further processing beyond accumulation
    }

    // ========================================================================
    // 1.20 — Debit entry processing (563-DR-ENTRY)
    // ========================================================================
    private void processDebitEntry(AccountRecord account, TransactionEntry entry,
                                    AccountTotals totals) {
        int tc = entry.getTransCode();

        // Skip internal transfer
        if (tc == TransactionCodes.DR_INTERNAL_TRANSFER) return;

        // 1405/1440 with reversal code 9 — skip unless loans admin
        if (tc == TransactionCodes.DR_DEBIT_ORDER || tc == TransactionCodes.DR_DEBIT_440) {
            if (entry.getReversalCode() == 9) {
                String branch = String.valueOf(account.getReportingBranch());
                if (!BranchCodes.LOANS_ADMIN.equals(branch)
                        && account.getReportingBranch() != BranchCodes.LOANS_ADMIN_BRANCH) {
                    return;
                }
            }
        }

        if (tc == TransactionCodes.DR_DEBIT_406) return;
        if (tc == TransactionCodes.DR_DEBIT_420) return;
        if (tc == TransactionCodes.DR_DEBIT_431) return;

        // 1435 — Cash withdrawal with amount threshold R500.01
        if (tc == TransactionCodes.DR_CASH_WITHDRAWAL) {
            if (entry.getAmount().abs().compareTo(BigDecimal.valueOf(TransactionCodes.CASH_WITHDRAWAL_THRESHOLD)) < 0) {
                return;
            }
        }

        if (tc == TransactionCodes.DR_DEBIT_452) return;

        // If we reach here, the debit entry is processed for further accumulation
        totals.setDrMovementFlag(true);
    }

    // ========================================================================
    // 1.21 — Create company file (1040-CREATE-COMPANY-FILE)
    // ========================================================================
    public boolean shouldCreateCompanyFile(AccountRecord account) {
        if (account.getCmgCoReg() == null || "0".equals(account.getCmgCoReg())
                || account.getCmgCoReg().trim().isEmpty()) {
            return false;
        }
        return account.getCmgTransferAcc() != 0 && account.getCmgContraAccount() != 0;
    }

    // ========================================================================
    // 1.22 — Create reserve file (700/1050)
    // ========================================================================
    public boolean shouldCreateReserveFile(AccountRecord account) {
        return account.getCmgReportOnly() == 0
                && (account.getLiquidityInd() == 0
                    || account.getLiquidityInd() == 1
                    || account.getLiquidityInd() == 2);
    }

    /**
     * Determine DR/CR balance split from closing balance.
     * Returns [drBalance, crBalance].
     */
    public BigDecimal[] splitBalance(BigDecimal closingBalance) {
        if (closingBalance.compareTo(BigDecimal.ZERO) < 0) {
            return new BigDecimal[]{ closingBalance, BigDecimal.ZERO };
        }
        return new BigDecimal[]{ BigDecimal.ZERO, closingBalance };
    }

    // ========================================================================
    // 1.23 — Entry count validation (9000-END-OF-PROGRAM)
    // ========================================================================
    public void validateEntryCount(long expected, long actual) {
        if (expected != actual) {
            throw new ProcessingAbortException(PROGRAM_ID, "WRONG ENTRY COUNT CAD020");
        }
    }

    // ========================================================================
    // 1.24 — Core unpostable transaction validation (Z999-CHECK-FOR-UNPOSTABLE)
    // ========================================================================
    public void checkForUnpostable(AccountRecord account, TransactionEntry entry,
                                    AccountTotals totals) {
        int tc = entry.getTransCode();

        // Account status "A" → UNPOSTABLE
        if (AccountStatus.ACTIVE_HOLD.equals(account.getStatus())) {
            totals.setUnpostableFlag(true);
            return;
        }

        // Statement frequency 37 → UNPOSTABLE, reason "X"
        if (account.getStatFreqFirst() == 37) {
            totals.setUnpostableFlag(true);
            totals.setUnpostableReason("X");
            return;
        }

        // Staff/pension restricted transactions
        if (account.isStaffPension()) {
            if (tc == TransactionCodes.DR_DEBIT_407 || tc == TransactionCodes.DR_CASH_WITHDRAWAL) {
                totals.setUnpostableFlag(true);
                totals.setUnpostableReason("Z");
                return;
            }
        }

        // Business type 8910 — restricted to specific departments
        if (account.getTypeOfBusiness() == 8910) {
            if (entry.getReversalCode() != 9) {
                String punchedBy = entry.getPunchedBy();
                if (!BranchCodes.CR_RISK_MNGMT.equals(punchedBy)
                        && !BranchCodes.EBD_CASH_MAN_OPS.equals(punchedBy)
                        && !BranchCodes.DTP.equals(punchedBy)
                        && !BranchCodes.FIN_ADMIN.equals(punchedBy)) {
                    totals.setUnpostableFlag(true);
                    return;
                }
            }
        }

        // Non-resident status 04 or 05
        if (account.getNonResStatus() == 4 || account.getNonResStatus() == 5) {
            if (entry.getReversalCode() != 9) {
                totals.setUnpostableFlag(true);
                return;
            }
        }

        // 1.26 — Unpostable transaction code search from NCAPSFEZ list
        if (!unpostableTransCodes.isEmpty()) {
            if (unpostableTransCodes.contains(tc)) {
                totals.setUnpostableFlag(true);
                totals.setUnpostableReason("L");
                return;
            }
        }

        // 1.27 — Status-based posting rules
        checkStatusBasedRules(account, entry, totals);
    }

    /**
     * Register unpostable transaction codes from the NCAPSFEZ call result.
     */
    public void registerUnpostableTransCodes(List<Integer> codes) {
        unpostableTransCodes.clear();
        if (codes != null) {
            unpostableTransCodes.addAll(codes);
        }
    }

    // ========================================================================
    // 1.25 — NCAPSFEZ call — Category/Sub-Category logic
    // ========================================================================
    public int getEffectiveSubCategory(int category3, int subCategory) {
        if (category3 == 23 && subCategory == 1) {
            return 0;
        }
        return subCategory;
    }

    public void handleNcapsfeError(int capsfeStatus, String errorDetails) {
        if (capsfeStatus != 0) {
            ncapsfeErrorCount++;
            LOG.warning("NCAPSFEZ error #" + ncapsfeErrorCount + ": " + errorDetails);
            if (ncapsfeErrorCount >= MAX_NCAPSFE_ERRORS) {
                LOG.severe("MORE THAN 500 ERRORS");
            }
        }
    }

    // ========================================================================
    // 1.27 — Status-based transaction posting rules (Z999-CARRY-ON)
    // ========================================================================
    private void checkStatusBasedRules(AccountRecord account, TransactionEntry entry,
                                        AccountTotals totals) {
        String status = account.getStatus();
        int tc = entry.getTransCode();

        // Loans Admin Branch — always allow
        if (BranchCodes.LOANS_ADMIN.equals(account.getBranchNo())
                || String.valueOf(BranchCodes.LOANS_ADMIN_BRANCH).equals(account.getBranchNo())) {
            totals.setActivityFlag(1);
            return;
        }

        // Status "K" or "M" (Frozen/Monitored)
        if (AccountStatus.FROZEN.equals(status) || AccountStatus.MONITORED.equals(status)) {
            if (isAllowedForFrozenMonitored(tc)) {
                totals.setActivityFlag(1);
            } else {
                totals.setUnpostableFlag(true);
            }
            return;
        }

        // Status "L" (Legal)
        if (AccountStatus.LEGAL.equals(status)) {
            if (isAllowedForLegal(tc)) {
                totals.setActivityFlag(1);
            } else {
                totals.setUnpostableFlag(true);
            }
            return;
        }

        // Staff/Pension accounts
        if (account.isStaffPension()) {
            totals.setActivityFlag(1);
            return;
        }

        // Category 3 — special handling
        if (account.getCategory3() == 3) {
            totals.setActivityFlag(3);
            return;
        }

        // Numeric status — new account grace period
        if (isNumericStatus(status)) {
            long daysSinceOpened = currentRunDateInDays - account.getDateOpenedInDays();
            if (daysSinceOpened < NEW_ACCOUNT_GRACE_DAYS) {
                totals.setActivityFlag(2);
            } else {
                if (account.getCloseIfNil() == 0) {
                    totals.setActivityFlag(1);
                } else {
                    totals.setActivityFlag(1);
                }
            }
            return;
        }

        // Status "D" or "N" (Dormant/No-Posting) → transfer check
        if (AccountStatus.DORMANT.equals(status) || AccountStatus.NO_POSTING.equals(status)) {
            // Transfer check handled externally
            return;
        }

        // Status "B/E/F/G/H/K/L/U/C/R/S/T" — only trans 1402 allowed
        if (isRestrictedStatus(status)) {
            if (tc == TransactionCodes.DR_SERVICE_CHARGE) {
                totals.setActivityFlag(1);
            } else {
                // Status "R/S/T/U" → transfer check
                if (isReviewStatus(status)) {
                    return;
                }
                // Status > "H" → activity
                if (status.compareTo("H") > 0) {
                    totals.setActivityFlag(1);
                }
            }
        }
    }

    // ========================================================================
    // 1.28 — Authorized transaction codes (Z999-CHECK-FOR-AUTHORISED)
    // ========================================================================
    private static final Set<Integer> AUTHORIZED_TRANS_CODES = Set.of(
            1303, 1305, 1310, 1319, 1321, 1329, 1342, 1346,
            1350, 1359, 1360, 1384, 1394, 1398,
            1401, 1404, 1405, 1406, 1407, 1411, 1419, 1420,
            1428, 1433, 1435, 1437, 1440, 1453, 1456, 1457, 1465
    );

    public boolean isAuthorizedTransCode(int transCode) {
        return AUTHORIZED_TRANS_CODES.contains(transCode);
    }

    /**
     * Check if a transaction code is authorized. If not, mark as UNPOSTABLE.
     */
    public void checkForAuthorised(TransactionEntry entry, AccountTotals totals) {
        if (AUTHORIZED_TRANS_CODES.contains(entry.getTransCode())) {
            totals.setActivityFlag(1);
        } else {
            totals.setUnpostableFlag(true);
        }
    }

    // ========================================================================
    // 1.29 — Staff/pension transfer check
    // ========================================================================
    public boolean shouldSkipStaffPensionTransfer(AccountRecord account) {
        if (!account.isStaffPension()) return false;
        String status = account.getStatus();
        for (String skipStatus : AccountStatus.STAFF_PENSION_SKIP_STATUSES) {
            if (skipStatus.equals(status)) return true;
        }
        return false;
    }

    // ========================================================================
    // Allowed transaction code sets for specific statuses
    // ========================================================================
    private static final Set<Integer> FROZEN_MONITORED_ALLOWED = Set.of(
            1402, 1405, 1406, 1407, 1411, 1428, 1433, 1435,
            1453, 1456, 1404, 1301, 1303, 1305, 1310,
            1321, 1329, 1342, 1350, 1360, 1384
    );

    private static final Set<Integer> LEGAL_ALLOWED = Set.of(
            1405, 1406, 1407, 1411, 1428, 1433, 1435, 1453,
            1456, 1303, 1305, 1310, 1321, 1329, 1342,
            1350, 1360, 1384
    );

    private boolean isAllowedForFrozenMonitored(int transCode) {
        return FROZEN_MONITORED_ALLOWED.contains(transCode);
    }

    private boolean isAllowedForLegal(int transCode) {
        return LEGAL_ALLOWED.contains(transCode);
    }

    private boolean isRestrictedStatus(String status) {
        for (String s : AccountStatus.RESTRICTED_STATUSES) {
            if (s.equals(status)) return true;
        }
        return false;
    }

    private boolean isReviewStatus(String status) {
        for (String s : AccountStatus.REVIEW_STATUSES) {
            if (s.equals(status)) return true;
        }
        return false;
    }

    private boolean isNumericStatus(String status) {
        if (status == null || status.isEmpty()) return false;
        return Character.isDigit(status.charAt(0));
    }
}
