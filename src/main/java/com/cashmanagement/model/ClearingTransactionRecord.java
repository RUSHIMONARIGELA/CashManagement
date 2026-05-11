package com.cashmanagement.model;

import java.math.BigDecimal;

/**
 * Represents a CSD400 clearing transaction record (200 bytes in COBOL).
 * Maps to the NCSCRC01 copybook fields.
 */
public class ClearingTransactionRecord {

    private String matchingKey;
    private long accountNo;
    private int transCode;
    private BigDecimal closingBalance = BigDecimal.ZERO;
    private BigDecimal amount = BigDecimal.ZERO;
    private boolean allNines;
    private boolean endOfFile;
    private long entryCount;

    public String getMatchingKey() { return matchingKey; }
    public void setMatchingKey(String matchingKey) { this.matchingKey = matchingKey; }

    public long getAccountNo() { return accountNo; }
    public void setAccountNo(long accountNo) { this.accountNo = accountNo; }

    public int getTransCode() { return transCode; }
    public void setTransCode(int transCode) { this.transCode = transCode; }

    public BigDecimal getClosingBalance() { return closingBalance; }
    public void setClosingBalance(BigDecimal closingBalance) { this.closingBalance = closingBalance; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public boolean isAllNines() { return allNines; }
    public void setAllNines(boolean allNines) { this.allNines = allNines; }

    public boolean isEndOfFile() { return endOfFile; }
    public void setEndOfFile(boolean endOfFile) { this.endOfFile = endOfFile; }

    public long getEntryCount() { return entryCount; }
    public void setEntryCount(long entryCount) { this.entryCount = entryCount; }
}
