package com.cashmanagement.model;

import java.math.BigDecimal;

/**
 * Represents a CSD420 adjustment file record (90 bytes in COBOL).
 * Maps to the NCSCRC03 copybook fields.
 */
public class AdjustmentRecord {

    private long accountNo;
    private int accountNoPrefix;
    private int transCode;
    private BigDecimal amount = BigDecimal.ZERO;
    private String punchedBy;
    private String description;
    private String transactionDate;
    private int priority;
    private String caFlag;   // "Y" = current account entry
    private boolean allNines;
    private boolean endOfFile;
    private long entryCount;

    public long getAccountNo() { return accountNo; }
    public void setAccountNo(long accountNo) { this.accountNo = accountNo; }

    public int getAccountNoPrefix() { return accountNoPrefix; }
    public void setAccountNoPrefix(int accountNoPrefix) { this.accountNoPrefix = accountNoPrefix; }

    public int getTransCode() { return transCode; }
    public void setTransCode(int transCode) { this.transCode = transCode; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getPunchedBy() { return punchedBy; }
    public void setPunchedBy(String punchedBy) { this.punchedBy = punchedBy; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getTransactionDate() { return transactionDate; }
    public void setTransactionDate(String transactionDate) { this.transactionDate = transactionDate; }

    public int getPriority() { return priority; }
    public void setPriority(int priority) { this.priority = priority; }

    public String getCaFlag() { return caFlag; }
    public void setCaFlag(String caFlag) { this.caFlag = caFlag; }

    public boolean isCurrentAccountEntry() { return "Y".equals(caFlag); }

    public boolean isAllNines() { return allNines; }
    public void setAllNines(boolean allNines) { this.allNines = allNines; }

    public boolean isEndOfFile() { return endOfFile; }
    public void setEndOfFile(boolean endOfFile) { this.endOfFile = endOfFile; }

    public long getEntryCount() { return entryCount; }
    public void setEntryCount(long entryCount) { this.entryCount = entryCount; }
}
