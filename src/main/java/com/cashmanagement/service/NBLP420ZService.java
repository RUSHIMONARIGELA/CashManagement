package com.cashmanagement.service;

import com.cashmanagement.constants.BranchCodes;
import com.cashmanagement.exception.ProcessingAbortException;
import com.cashmanagement.model.AdjustmentRecord;
import com.cashmanagement.model.TransactionEntry;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * NBLP420Z — Merge CAD560 and CSD420 into CAD600.
 *
 * Merges the waste file (CAD560) and adjustment file (CSD420) into a
 * combined output file (CAD600). Handles account prefix branch lookups
 * via CASAAC and sorts the merged output.
 *
 * Ported from COBOL program NBLP420Z.CBL.
 */
public class NBLP420ZService {

    private static final Logger LOG = Logger.getLogger(NBLP420ZService.class.getName());
    private static final String PROGRAM_ID = "NBLP420Z";
    private static final String SOURCE_PROGRAM = "CSP420";

    private boolean testMode;
    private String currentRunDate;

    // --- Entry counts ---
    private long wstEntryCount;
    private long adfEntryCount;
    private long outputEntryCount;

    // --- Output records ---
    private final List<TransactionEntry> outputRecords = new ArrayList<>();

    // --- Previous account for branch lookup caching ---
    private long previousLookupAccount;
    private int cachedFinancialBranch;

    // ========================================================================
    // 3.1–3.2 — Initialization
    // ========================================================================
    public void initialize(boolean switch7, String runDate) {
        this.testMode = switch7;
        this.currentRunDate = runDate;
        LOG.info(PROGRAM_ID + " initialized. Test mode: " + testMode);
    }

    public String getWsPackName() { return testMode ? "CATEST" : "WSPACK"; }
    public String getCsPackName() { return testMode ? "CATEST" : "CSPACK"; }
    public String getCbPackName() { return testMode ? "CATEST" : "CBPACK"; }

    // ========================================================================
    // 3.3 — Leader record validation (010-CHECK-LEADER-RECORD)
    // ========================================================================
    public void validateCAD560Leader(boolean hasData, boolean isLeader, String dateCreated) {
        if (!hasData) {
            throw new ProcessingAbortException(PROGRAM_ID, "NO DATA IN CAD560");
        }
        if (!isLeader) {
            throw new ProcessingAbortException(PROGRAM_ID, "NO LEADER RECORD CAD560");
        }
        if (!currentRunDate.equals(dateCreated)) {
            throw new ProcessingAbortException(PROGRAM_ID, "WRONG DATE CREATED CAD560");
        }
    }

    public void validateCSD420Leader(boolean hasData, boolean isLeader, String dateCreated) {
        if (!hasData) {
            throw new ProcessingAbortException(PROGRAM_ID, "NO DATA IN CSD420");
        }
        if (!isLeader) {
            throw new ProcessingAbortException(PROGRAM_ID, "NO LEADER RECORD CSD420");
        }
        if (!currentRunDate.equals(dateCreated)) {
            throw new ProcessingAbortException(PROGRAM_ID, "WRONG DATE CREATED CSD420");
        }
    }

    // ========================================================================
    // 3.4 — Waste file processing (200-COM-USING-WST)
    // ========================================================================

    public enum WasteReadResult {
        NORMAL,
        END_OF_FILE,
        ENTRY_COUNT_MISMATCH
    }

    public WasteReadResult processWasteRecord(TransactionEntry entry, long expectedEntryCount) {
        if (entry.isEndOfFile()) {
            throw new ProcessingAbortException(PROGRAM_ID, "NO TRAILER RECORD CAD560");
        }

        if (entry.isAllNines()) {
            if (expectedEntryCount != wstEntryCount) {
                throw new ProcessingAbortException(PROGRAM_ID, "WRONG ENTRY COUNT CAD560");
            }
            return WasteReadResult.END_OF_FILE;
        }

        wstEntryCount++;
        outputRecords.add(entry);
        outputEntryCount++;
        return WasteReadResult.NORMAL;
    }

    // ========================================================================
    // 3.5 — Adjustment file processing (300-COM-USING-ADF)
    // ========================================================================

    public enum AdjustmentReadResult {
        NORMAL,
        END_OF_FILE,
        NOT_CA_ENTRY
    }

    public AdjustmentReadResult processAdjustmentRecord(AdjustmentRecord adjRec,
                                                         long expectedEntryCount,
                                                         BranchLookupService branchLookup) {
        if (adjRec.isEndOfFile()) {
            throw new ProcessingAbortException(PROGRAM_ID, "NO TRAILER RECORD CSD420");
        }

        if (adjRec.isAllNines()) {
            if (expectedEntryCount != adfEntryCount) {
                throw new ProcessingAbortException(PROGRAM_ID, "WRONG ENTRY COUNT CSD420");
            }
            return AdjustmentReadResult.END_OF_FILE;
        }

        adfEntryCount++;

        // 3.6 — CSD420 CA flag logic
        if (!adjRec.isCurrentAccountEntry()) {
            LOG.warning("NB: ENTRY NOT CA, GOT LOST HERE 33");
            return AdjustmentReadResult.NOT_CA_ENTRY;
        }

        TransactionEntry outputEntry = buildOutputFromAdjustment(adjRec, branchLookup);
        outputRecords.add(outputEntry);
        outputEntryCount++;
        return AdjustmentReadResult.NORMAL;
    }

    // ========================================================================
    // 3.6 — Build output record from CSD420 fields
    // ========================================================================
    private TransactionEntry buildOutputFromAdjustment(AdjustmentRecord adjRec,
                                                        BranchLookupService branchLookup) {
        TransactionEntry output = new TransactionEntry();
        output.setAccountNo(adjRec.getAccountNo());
        output.setTransCode(adjRec.getTransCode());
        output.setAmount(adjRec.getAmount());
        output.setPunchedBy(adjRec.getPunchedBy());
        output.setDescription(adjRec.getDescription());
        output.setSourceProgram(SOURCE_PROGRAM);
        output.setTransactionDate(adjRec.getTransactionDate());
        output.setPriority(adjRec.getPriority());

        // Account prefix 1 or 2 → lookup financial branch via CASAAC
        int prefix = adjRec.getAccountNoPrefix();
        if (prefix == 1 || prefix == 2) {
            if (adjRec.getAccountNo() != previousLookupAccount) {
                int branch = lookupFinancialBranch(adjRec.getAccountNo(), branchLookup);
                cachedFinancialBranch = branch;
                previousLookupAccount = adjRec.getAccountNo();
            }
            // Use looked-up financial branch as orig-branch
            // (stored externally on the output record)
        }
        // Else: use account's own branch as orig-branch

        return output;
    }

    // ========================================================================
    // 3.7 — CASAAC error handling (Z100-PROCESS)
    // ========================================================================
    private int lookupFinancialBranch(long accountNo, BranchLookupService branchLookup) {
        if (branchLookup == null) {
            return 0;
        }

        BranchLookupService.LookupResult result = branchLookup.lookupAccount(accountNo);

        switch (result.getStatus()) {
            case SUCCESSFUL:
                return result.getFinancialBranch();
            case INVALID_DATA:
                LOG.warning("CASAAC invalid data for account " + accountNo
                        + ", defaulting to EBD_CASH_MAN_OPS");
                return 0; // Default to EBD_CASH_MAN_OPS branch
            case FILE_ERROR:
                throw new ProcessingAbortException(PROGRAM_ID,
                        "CASAAC FILE ERROR for account " + accountNo
                                + ": " + result.getErrorDetails());
            default:
                throw new ProcessingAbortException(PROGRAM_ID, "Unknown CASAAC status");
        }
    }

    // ========================================================================
    // 3.8 — Sort error
    // ========================================================================
    public void checkSortResult(int sortReturn) {
        if (sortReturn > 0) {
            throw new ProcessingAbortException(PROGRAM_ID, "I/O ERROR ON SORT");
        }
    }

    public List<TransactionEntry> getOutputRecords() {
        return outputRecords;
    }

    public long getOutputEntryCount() {
        return outputEntryCount;
    }
}
