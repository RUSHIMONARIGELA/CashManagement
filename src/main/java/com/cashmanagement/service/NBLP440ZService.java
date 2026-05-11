package com.cashmanagement.service;

import com.cashmanagement.constants.ExceptionType;
import com.cashmanagement.exception.ProcessingAbortException;
import com.cashmanagement.model.ExceptionRecord;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Logger;

/**
 * NBLP440Z — Exception Report for Clearing & Central Treasury Accounts.
 *
 * Reads the sorted CSD440 exception file, groups records by exception type,
 * and produces a formatted report with headers, detail lines, and totals.
 *
 * Ported from COBOL program NBLP440Z.CBL.
 */
public class NBLP440ZService {

    private static final Logger LOG = Logger.getLogger(NBLP440ZService.class.getName());
    private static final String PROGRAM_ID = "NBLP440Z";
    private static final int MAX_LINES_PER_PAGE = 56;

    private boolean testMode;
    private String currentRunDate;

    // --- Print control ---
    private int lineCount = 99; // Start at 99 to force first page header
    private int pageCount;
    private int currentTypeNo;

    // --- Entry count validation ---
    private long csd440EntryCount;

    // --- Report output ---
    private final List<ReportLine> reportLines = new ArrayList<>();

    /**
     * A single line of the exception report output.
     */
    public static class ReportLine {
        public enum LineType { PAGE_HEADER, SECTION_HEADER, COLUMN_HEADER, DETAIL, END_OF_REPORT }

        private final LineType type;
        private final String content;

        public ReportLine(LineType type, String content) {
            this.type = type;
            this.content = content;
        }

        public LineType getType() { return type; }
        public String getContent() { return content; }

        @Override
        public String toString() { return content; }
    }

    // ========================================================================
    // 4.1–4.2 — Initialization
    // ========================================================================
    public void initialize(boolean switch7, String runDate) {
        this.testMode = switch7;
        this.currentRunDate = runDate;
        LOG.info(PROGRAM_ID + " initialized. Test mode: " + testMode);
    }

    public String getPackName() {
        return testMode ? "CATEST" : "CSPACK";
    }

    // ========================================================================
    // 4.3 — Sort error
    // ========================================================================
    public void checkSortResult(int sortReturn) {
        if (sortReturn > 0) {
            throw new ProcessingAbortException(PROGRAM_ID, "I/O ERROR ON SORT");
        }
    }

    // ========================================================================
    // 4.4 — Input validation (B-120-OPEN-FILES)
    // ========================================================================
    public void validateCSD440Leader(boolean hasData, boolean isLeader, String dateCreated) {
        if (!hasData) {
            throw new ProcessingAbortException(PROGRAM_ID, "NO DATA IN CSD440");
        }
        if (!isLeader) {
            throw new ProcessingAbortException(PROGRAM_ID, "NO LEADER RECORD CSD440");
        }
        if (!currentRunDate.equals(dateCreated)) {
            throw new ProcessingAbortException(PROGRAM_ID, "WRONG DATE CREATED CSD440");
        }
    }

    // ========================================================================
    // 4.5–4.6 — Read and match records (C-100-READ, C-110-MATCH)
    // ========================================================================

    /**
     * Process a single exception record. Returns false when trailer is reached.
     */
    public boolean processRecord(ExceptionRecord record) {
        if (record.isEndOfFile()) {
            throw new ProcessingAbortException(PROGRAM_ID, "NO TRAILER RECORD CSD440");
        }

        // 4.5 — Trailer detection
        if (record.isAllNines()) {
            return false; // No more records
        }

        csd440EntryCount++;

        // 4.6 — Exception type change detection
        if (record.getType() != currentTypeNo) {
            handleMatchingKeyChange(record.getType());
        }

        // 4.8 — Print line count check
        if (lineCount > MAX_LINES_PER_PAGE) {
            printPageHeaders();
        }

        // 4.9 — Print detail line
        printDetailLine(record);

        return true;
    }

    // ========================================================================
    // 4.7 — Trailer entry count validation (D-100-CLOSE)
    // ========================================================================
    public void validateEntryCount(long expectedCount) {
        if (expectedCount != csd440EntryCount) {
            throw new ProcessingAbortException(PROGRAM_ID, "WRONG ENTRY COUNT CSD440");
        }
    }

    // ========================================================================
    // 4.8 — Page header printing
    // ========================================================================
    private void printPageHeaders() {
        pageCount++;
        lineCount = 0;

        reportLines.add(new ReportLine(ReportLine.LineType.PAGE_HEADER,
                String.format("%-8s  %-40s  PAGE %4d",
                        PROGRAM_ID, "EXCEPTION REPORT - CLEARING & CENTRAL TREASURY", pageCount)));
        reportLines.add(new ReportLine(ReportLine.LineType.PAGE_HEADER,
                String.format("RUN DATE: %s", currentRunDate)));

        // 4.12 — Sub-title / column headers based on exception type
        printColumnHeaders();
        lineCount += 4;
    }

    // ========================================================================
    // 4.9 — Print detail lines (Type 1 vs Other Types)
    // ========================================================================
    private void printDetailLine(ExceptionRecord record) {
        String line;

        if (record.getType() == 1) {
            // Type 1: transaction file data
            line = String.format("TRN  CT:%-10s  CL:%-10s  CORP:%-8s  REG:%-12s  ACCT:%-10d  OPEN:%12s  CLOSE:%12s",
                    nvl(record.getCtAccount()),
                    nvl(record.getClAccount()),
                    nvl(record.getCorpId()),
                    nvl(record.getRegNo()),
                    record.getTrnAccountNo(),
                    formatAmount(record.getOpeningBalance()),
                    formatAmount(record.getClosingBalance()));
        } else {
            // Types 2-4: main file data
            line = String.format("MNF  CT:%-10s  CL:%-10s  CORP:%-8s  REG:%-12s  YES-CL:%12s  TOD-CL:%12s",
                    nvl(record.getCtAccount()),
                    nvl(record.getClAccount()),
                    nvl(record.getCorpId()),
                    nvl(record.getRegNo()),
                    formatAmount(record.getYesCLBalance()),
                    formatAmount(record.getTodCLBalance()));
        }

        // 4.10 — Liquidity indicator display
        if (record.getLiquidityInd() > 0) {
            line += " /" + record.getLiquidityInd();
        }

        reportLines.add(new ReportLine(ReportLine.LineType.DETAIL, line));
        lineCount++;
    }

    // ========================================================================
    // 4.11 — Section headers by exception type (F-MATCHING-KEY-CHANGE)
    // ========================================================================
    private void handleMatchingKeyChange(int newType) {
        currentTypeNo = newType;

        ExceptionType excType = ExceptionType.fromCode(newType);

        // Force new page for each section
        lineCount = MAX_LINES_PER_PAGE + 1;

        reportLines.add(new ReportLine(ReportLine.LineType.SECTION_HEADER,
                "--- EXCEPTION TYPE " + newType + " ---"));
        reportLines.add(new ReportLine(ReportLine.LineType.SECTION_HEADER,
                excType.getTitle()));

        if (excType.getNote() != null) {
            reportLines.add(new ReportLine(ReportLine.LineType.SECTION_HEADER,
                    "NOTE: " + excType.getNote()));
        }
    }

    // ========================================================================
    // 4.12 — Column headers (Z-815-HEADINGS)
    // ========================================================================
    private void printColumnHeaders() {
        if (currentTypeNo == 1) {
            reportLines.add(new ReportLine(ReportLine.LineType.COLUMN_HEADER,
                    "TYPE  CT-ACCOUNT   CL-ACCOUNT   CORP-ID    REG-NO         TRN-ACCOUNT   OPENING-BAL    CLOSING-BAL"));
        } else {
            reportLines.add(new ReportLine(ReportLine.LineType.COLUMN_HEADER,
                    "TYPE  CT-ACCOUNT   CL-ACCOUNT   CORP-ID    REG-NO         YES-CL-BAL     TOD-CL-BAL"));
        }
    }

    /**
     * Finalize the report — print end-of-report marker.
     */
    public void finalizeReport() {
        reportLines.add(new ReportLine(ReportLine.LineType.END_OF_REPORT,
                "*** END OF REPORT " + PROGRAM_ID + " ***"));
    }

    public List<ReportLine> getReportLines() {
        return reportLines;
    }

    // --- Formatting helpers ---

    private String formatAmount(BigDecimal amount) {
        if (amount == null) return "0.00";
        return String.format("%,12.2f", amount);
    }

    private String nvl(String value) {
        return value != null ? value : "";
    }
}
