package com.cashmanagement.service;

import com.cashmanagement.constants.ExceptionType;
import com.cashmanagement.constants.TransactionCodes;
import com.cashmanagement.exception.ProcessingAbortException;
import com.cashmanagement.model.ClearingMainRecord;
import com.cashmanagement.model.ClearingTransactionRecord;
import com.cashmanagement.model.ExceptionRecord;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * NBLP410Z — Sort CSD400 & Generate CMS Nett Entries.
 *
 * Performs a three-way merge match between the clearing main file (CSM160)
 * and the sorted clearing transaction file (CSD400). Generates nett entries,
 * reverse entries, and writes exceptions for unmatched records.
 *
 * Ported from COBOL program NBLP410Z.CBL.
 */
public class NBLP410ZService {

    private static final Logger LOG = Logger.getLogger(NBLP410ZService.class.getName());
    private static final String PROGRAM_ID = "NBLP410Z";

    private boolean testMode;
    private boolean skipSort;
    private String currentRunDate;

    // --- Entry counts for validation ---
    private long csmEntryCount;
    private long trnEntryCount;
    private long excEntryCount;

    // --- Accumulation fields ---
    private String currentMatchingKey;
    private BigDecimal nettBalance = BigDecimal.ZERO;
    private String currentLanguage;
    private BigDecimal todCLBalance = BigDecimal.ZERO;

    // --- Sequence tracking ---
    private String prevMainSequence = "";
    private String prevOutputSequence = "";

    // --- Collected output ---
    private final List<ExceptionRecord> exceptions = new ArrayList<>();
    private final List<NettEntry> nettEntries = new ArrayList<>();

    /**
     * Represents a generated nett or reverse entry.
     */
    public static class NettEntry {
        private final long accountNo;
        private final int transCode;
        private final BigDecimal amount;
        private final String description;

        public NettEntry(long accountNo, int transCode, BigDecimal amount, String description) {
            this.accountNo = accountNo;
            this.transCode = transCode;
            this.amount = amount;
            this.description = description;
        }

        public long getAccountNo() { return accountNo; }
        public int getTransCode() { return transCode; }
        public BigDecimal getAmount() { return amount; }
        public String getDescription() { return description; }
    }

    // ========================================================================
    // 2.1–2.2 — Initialization
    // ========================================================================
    public void initialize(boolean migratorSwitch7, boolean migratorSwitch1, String runDate) {
        this.testMode = migratorSwitch7;
        this.skipSort = migratorSwitch1;
        this.currentRunDate = runDate;
        LOG.info(PROGRAM_ID + " initialized. Test mode: " + testMode + ", Skip sort: " + skipSort);
    }

    public String getPackName() {
        return testMode ? "CATEST" : "WSPACK";
    }

    public boolean shouldSort() {
        return !skipSort;
    }

    // ========================================================================
    // 2.3 — Sort error check (010-SORT-FILE)
    // ========================================================================
    public void checkSortResult(int sortReturn) {
        if (sortReturn > 0) {
            throw new ProcessingAbortException(PROGRAM_ID, "I/O ERROR ON SORT");
        }
    }

    // ========================================================================
    // 2.4 — CSM160 validation (020-OPEN-FILES)
    // ========================================================================
    public void validateCSM160Leader(boolean hasData, boolean isLeader, String version) {
        if (!hasData) {
            throw new ProcessingAbortException(PROGRAM_ID, "NO DATA IN CSM160");
        }
        if (!isLeader) {
            throw new ProcessingAbortException(PROGRAM_ID, "NO LEADER RECORD CSM160");
        }
        if (version != null && !version.isEmpty()) {
            throw new ProcessingAbortException(PROGRAM_ID,
                    "WRONG VERSION CSM160, NOT CREATED BY CSP160");
        }
    }

    // ========================================================================
    // 2.5 — CSD400 validation
    // ========================================================================
    public void validateCSD400Leader(boolean hasData, boolean isLeader, String dateCreated) {
        if (!hasData) {
            throw new ProcessingAbortException(PROGRAM_ID, "NO DATA IN CSD400");
        }
        if (!isLeader) {
            throw new ProcessingAbortException(PROGRAM_ID, "NO LEADER RECORD CSD400");
        }
        if (!currentRunDate.equals(dateCreated)) {
            throw new ProcessingAbortException(PROGRAM_ID, "WRONG DATE CREATED CSD400");
        }
    }

    // ========================================================================
    // 2.6 — Main file sequence check (030-READ-MAIN-FILE)
    // ========================================================================
    public void validateMainFileSequence(ClearingMainRecord record) {
        if (record.isAllNines()) return; // End of file marker

        if (record.getMatchKey().compareTo(prevMainSequence) <= 0) {
            throw new ProcessingAbortException(PROGRAM_ID, "CSM160 INPUT, OUT OF SEQUENCE");
        }
        prevMainSequence = record.getMatchKey();
        csmEntryCount++;
    }

    // ========================================================================
    // 2.7 — Transaction file read (040-READ-TRANS-FILE)
    // ========================================================================
    public void validateTransFileRead(ClearingTransactionRecord record) {
        if (record.isEndOfFile()) {
            throw new ProcessingAbortException(PROGRAM_ID, "NO TRAILER RECORD CSD400");
        }
        trnEntryCount++;
    }

    // ========================================================================
    // 2.8 — Output sequence check (050-WRITE-MAIN-FILE)
    // ========================================================================
    public void validateOutputSequence(String matchKey) {
        if (matchKey.compareTo(prevOutputSequence) <= 0) {
            throw new ProcessingAbortException(PROGRAM_ID, "CSM160 OUTPUT, OUT OF SEQUENCE");
        }
        prevOutputSequence = matchKey;
    }

    // ========================================================================
    // 2.9 — Core matching logic (075-MATCH)
    // ========================================================================

    public enum MatchResult {
        BOTH_EXHAUSTED,
        MATCHED,
        MAIN_SMALLER,
        EXCEPTION_TYPE_1
    }

    public MatchResult match(ClearingMainRecord mainRec, ClearingTransactionRecord transRec) {
        boolean mainDone = mainRec.isAllNines() || mainRec.isEndOfFile();
        boolean transDone = transRec.isAllNines() || transRec.isEndOfFile();

        // Both files exhausted
        if (mainDone && transDone) {
            return MatchResult.BOTH_EXHAUSTED;
        }

        String mainKey = mainDone ? "\uFFFF" : mainRec.getMatchKey();
        String transKey = transDone ? "\uFFFF" : transRec.getMatchingKey();

        int cmp = mainKey.compareTo(transKey);
        if (cmp == 0) {
            return MatchResult.MATCHED;
        } else if (cmp < 0) {
            return MatchResult.MAIN_SMALLER;
        } else {
            return MatchResult.EXCEPTION_TYPE_1;
        }
    }

    // ========================================================================
    // 2.10 — Entry count validation (080-CLOSE-FILES)
    // ========================================================================
    public void validateEntryCounts(long expectedCsm, long expectedTrn) {
        if (expectedCsm != csmEntryCount) {
            throw new ProcessingAbortException(PROGRAM_ID, "WRONG ENTRY COUNT CSM160");
        }
        if (expectedTrn != trnEntryCount) {
            throw new ProcessingAbortException(PROGRAM_ID, "WRONG ENTRY COUNT CSD400");
        }
    }

    // ========================================================================
    // 2.11 — Accumulate matched records (315-LOOP)
    // ========================================================================
    public boolean accumulateMatchedRecord(ClearingTransactionRecord transRec) {
        if (currentMatchingKey != null
                && transRec.getMatchingKey().equals(currentMatchingKey)) {
            nettBalance = nettBalance.add(transRec.getClosingBalance());
            return true; // Continue accumulating
        }
        return false; // Matching key changed
    }

    public void startNewAccumulation(ClearingTransactionRecord transRec, ClearingMainRecord mainRec) {
        currentMatchingKey = transRec.getMatchingKey();
        nettBalance = transRec.getClosingBalance();
        currentLanguage = mainRec.getLanguage();
    }

    // ========================================================================
    // 2.12 — Deletion status handling (320-MATCHING-KEY-CHANGE)
    // ========================================================================
    public ClearingMainRecord handleMatchingKeyChange(ClearingMainRecord mainRec) {
        if ("D".equals(mainRec.getStatus())) {
            mainRec.setStatus("O");
            writeException(ExceptionType.TYPE_2, mainRec, null);
        }
        return mainRec;
    }

    // ========================================================================
    // 2.13 — Main file smaller — reverse logic (330-MAIN-FILE-SMALLER)
    // ========================================================================
    public boolean handleMainFileSmaller(ClearingMainRecord mainRec) {
        if ("D".equals(mainRec.getStatus())) {
            // Generate reverse entries
            generateReverseEntries(mainRec);
            return true; // Record handled
        }
        // Write exception type 3 (no transaction accounts linked)
        writeException(ExceptionType.TYPE_3, mainRec, null);
        return false;
    }

    // ========================================================================
    // 2.14 — Nett entry creation (340-CREATE-ENTRIES)
    // ========================================================================
    public List<NettEntry> createNettEntries(BigDecimal entryAmount, String language,
                                              long clAccountNo, long ctAccountNo) {
        List<NettEntry> entries = new ArrayList<>();

        if (entryAmount.compareTo(BigDecimal.ZERO) == 0) {
            return entries; // No entry needed
        }

        String description = "A".equals(language) ? "KBD OORPLASING" : "CMS TRANSFER";

        // 2.16 — Determine debit/credit direction
        if (entryAmount.compareTo(BigDecimal.ZERO) < 0) {
            // Negative: Debit CL (1498), Credit CT (1353)
            entries.add(new NettEntry(clAccountNo, TransactionCodes.DR_CMS_TRANSFER_CONTRA,
                    entryAmount.abs(), description));
            entries.add(new NettEntry(ctAccountNo, TransactionCodes.CR_CMS_TRANSFER_CONTRA,
                    entryAmount.abs(), description));
        } else {
            // Positive: Credit CL (1353), Debit CT (1498)
            entries.add(new NettEntry(clAccountNo, TransactionCodes.CR_CMS_TRANSFER_CONTRA,
                    entryAmount, description));
            entries.add(new NettEntry(ctAccountNo, TransactionCodes.DR_CMS_TRANSFER_CONTRA,
                    entryAmount, description));
        }

        return entries;
    }

    // ========================================================================
    // 2.15 — Reverse entry (360-REVERSE-ENTRIES)
    // ========================================================================
    private void generateReverseEntries(ClearingMainRecord mainRec) {
        BigDecimal amount = mainRec.getClosingBalance();
        if (amount.compareTo(BigDecimal.ZERO) == 0) return;

        String description = "CMS REVERSE";
        // Reverse entries use opposite logic to nett entries
        nettEntries.add(new NettEntry(0, TransactionCodes.DR_CMS_TRANSFER_CONTRA,
                amount.negate(), description));
    }

    // ========================================================================
    // 2.16 — Error check before writing (370-MOVE-ENTRIES)
    // ========================================================================
    public List<NettEntry> moveEntries(boolean hasError, ClearingMainRecord mainRec) {
        if (hasError) {
            writeException(ExceptionType.TYPE_4, mainRec, null);
            return List.of();
        }
        return createNettEntries(nettBalance, currentLanguage, 0, 0);
    }

    // ========================================================================
    // 2.17 — Exception file classification (440-WRITE-EXCEPTION-FILE)
    // ========================================================================
    private void writeException(ExceptionType type, ClearingMainRecord mainRec,
                                 ClearingTransactionRecord transRec) {
        ExceptionRecord exc = new ExceptionRecord();
        exc.setType(type.getCode());

        if (type == ExceptionType.TYPE_2 || type == ExceptionType.TYPE_3
                || type == ExceptionType.TYPE_4) {
            // Use main-file fields
            if (mainRec != null) {
                exc.setCtAccount(mainRec.getCtAccount());
                exc.setClAccount(mainRec.getClAccount());
                exc.setCorpId(mainRec.getCorpId());
                exc.setRegNo(mainRec.getRegNo());
                exc.setLiquidityInd(mainRec.getLiquidityInd());
            }
        } else {
            // Type 1 — use transaction-file fields
            if (transRec != null) {
                exc.setTrnAccountNo(transRec.getAccountNo());
                exc.setClosingBalance(transRec.getClosingBalance());
            }
        }

        if (type == ExceptionType.TYPE_2 && mainRec != null) {
            todCLBalance = todCLBalance.add(nettBalance);
        }

        exceptions.add(exc);
        excEntryCount++;
    }

    public void writeExceptionType1(ClearingTransactionRecord transRec) {
        ExceptionRecord exc = new ExceptionRecord();
        exc.setType(ExceptionType.TYPE_1.getCode());
        if (transRec != null) {
            exc.setTrnAccountNo(transRec.getAccountNo());
            exc.setClosingBalance(transRec.getClosingBalance());
        }
        exceptions.add(exc);
        excEntryCount++;
    }

    public List<ExceptionRecord> getExceptions() {
        return exceptions;
    }

    public List<NettEntry> getNettEntries() {
        return nettEntries;
    }

    public BigDecimal getNettBalance() {
        return nettBalance;
    }

    public BigDecimal getTodCLBalance() {
        return todCLBalance;
    }
}
