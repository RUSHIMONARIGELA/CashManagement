package com.cashmanagement.model;

import java.math.BigDecimal;

/**
 * Represents a CAD150/CAD560 waste file transaction entry record (368 bytes in COBOL).
 * Maps to the NCACR150 copybook fields.
 */
public class TransactionEntry {

    private long accountNo;
    private int transCode;
    private int transPrefix;
    private BigDecimal amount = BigDecimal.ZERO;
    private int reversalCode;
    private String punchedBy;
    private String description;
    private String transactionDate;
    private int priority;
    private String sourceProgram;
    private boolean allNines;
    private boolean endOfFile;

    public long getAccountNo() { return accountNo; }
    public void setAccountNo(long accountNo) { this.accountNo = accountNo; }

    public int getTransCode() { return transCode; }
    public void setTransCode(int transCode) { this.transCode = transCode; }

    public int getTransPrefix() { return transPrefix; }
    public void setTransPrefix(int transPrefix) { this.transPrefix = transPrefix; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public int getReversalCode() { return reversalCode; }
    public void setReversalCode(int reversalCode) { this.reversalCode = reversalCode; }

    public String getPunchedBy() { return punchedBy; }
    public void setPunchedBy(String punchedBy) { this.punchedBy = punchedBy; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getTransactionDate() { return transactionDate; }
    public void setTransactionDate(String transactionDate) { this.transactionDate = transactionDate; }

    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }

    public String getSourceProgram() { return sourceProgram; }
    public void setSourceProgram(String sourceProgram) { this.sourceProgram = sourceProgram; }

    public boolean isAllNines() { return allNines; }
    public void setAllNines(boolean allNines) { this.allNines = allNines; }

    public boolean isEndOfFile() { return endOfFile; }
    public void setEndOfFile(boolean endOfFile) { this.endOfFile = endOfFile; }

    public boolean isCredit() {
        return transPrefix == 13 || transCode <= 1399;
    }

    public boolean isDebit() {
        return transCode > 1399;
    }
}
