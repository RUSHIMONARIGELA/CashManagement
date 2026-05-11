package com.cashmanagement.model;

import java.math.BigDecimal;

/**
 * Represents a CSM160 clearing main file record (90 bytes in COBOL).
 * Maps to the NCSCRC11 copybook fields.
 */
public class ClearingMainRecord {

    private String matchKey;
    private String status;
    private String language;
    private BigDecimal closingBalance = BigDecimal.ZERO;
    private String ctAccount;
    private String clAccount;
    private String corpId;
    private String regNo;
    private int liquidityInd;
    private boolean allNines;
    private boolean endOfFile;
    private long entryCount;

    public String getMatchKey() { return matchKey; }
    public void setMatchKey(String matchKey) { this.matchKey = matchKey; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }

    public BigDecimal getClosingBalance() { return closingBalance; }
    public void setClosingBalance(BigDecimal closingBalance) { this.closingBalance = closingBalance; }

    public String getCtAccount() { return ctAccount; }
    public void setCtAccount(String ctAccount) { this.ctAccount = ctAccount; }

    public String getClAccount() { return clAccount; }
    public void setClAccount(String clAccount) { this.clAccount = clAccount; }

    public String getCorpId() { return corpId; }
    public void setCorpId(String corpId) { this.corpId = corpId; }

    public String getRegNo() { return regNo; }
    public void setRegNo(String regNo) { this.regNo = regNo; }

    public int getLiquidityInd() { return liquidityInd; }
    public void setLiquidityInd(int liquidityInd) { this.liquidityInd = liquidityInd; }

    public boolean isAllNines() { return allNines; }
    public void setAllNines(boolean allNines) { this.allNines = allNines; }

    public boolean isEndOfFile() { return endOfFile; }
    public void setEndOfFile(boolean endOfFile) { this.endOfFile = endOfFile; }

    public long getEntryCount() { return entryCount; }
    public void setEntryCount(long entryCount) { this.entryCount = entryCount; }
}
