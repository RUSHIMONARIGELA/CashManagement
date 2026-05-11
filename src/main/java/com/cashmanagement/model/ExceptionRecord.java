package com.cashmanagement.model;

import java.math.BigDecimal;

/**
 * Represents a CSD440 exception record (220 bytes in COBOL).
 * Maps to the NCSCRC04 copybook fields.
 */
public class ExceptionRecord {

    private int type;
    private String ctAccount;
    private String clAccount;
    private String corpId;
    private String regNo;
    private long trnAccountNo;
    private BigDecimal openingBalance = BigDecimal.ZERO;
    private BigDecimal closingBalance = BigDecimal.ZERO;
    private BigDecimal yesCLBalance = BigDecimal.ZERO;
    private BigDecimal todCLBalance = BigDecimal.ZERO;
    private int liquidityInd;
    private String dateCreated;
    private boolean allZeros;
    private boolean allNines;
    private boolean endOfFile;
    private long entryCount;

    public int getType() { return type; }
    public void setType(int type) { this.type = type; }

    public String getCtAccount() { return ctAccount; }
    public void setCtAccount(String ctAccount) { this.ctAccount = ctAccount; }

    public String getClAccount() { return clAccount; }
    public void setClAccount(String clAccount) { this.clAccount = clAccount; }

    public String getCorpId() { return corpId; }
    public void setCorpId(String corpId) { this.corpId = corpId; }

    public String getRegNo() { return regNo; }
    public void setRegNo(String regNo) { this.regNo = regNo; }

    public long getTrnAccountNo() { return trnAccountNo; }
    public void setTrnAccountNo(long trnAccountNo) { this.trnAccountNo = trnAccountNo; }

    public BigDecimal getOpeningBalance() { return openingBalance; }
    public void setOpeningBalance(BigDecimal openingBalance) { this.openingBalance = openingBalance; }

    public BigDecimal getClosingBalance() { return closingBalance; }
    public void setClosingBalance(BigDecimal closingBalance) { this.closingBalance = closingBalance; }

    public BigDecimal getYesCLBalance() { return yesCLBalance; }
    public void setYesCLBalance(BigDecimal yesCLBalance) { this.yesCLBalance = yesCLBalance; }

    public BigDecimal getTodCLBalance() { return todCLBalance; }
    public void setTodCLBalance(BigDecimal todCLBalance) { this.todCLBalance = todCLBalance; }

    public int getLiquidityInd() { return liquidityInd; }
    public void setLiquidityInd(int liquidityInd) { this.liquidityInd = liquidityInd; }

    public String getDateCreated() { return dateCreated; }
    public void setDateCreated(String dateCreated) { this.dateCreated = dateCreated; }

    public boolean isAllZeros() { return allZeros; }
    public void setAllZeros(boolean allZeros) { this.allZeros = allZeros; }

    public boolean isAllNines() { return allNines; }
    public void setAllNines(boolean allNines) { this.allNines = allNines; }

    public boolean isEndOfFile() { return endOfFile; }
    public void setEndOfFile(boolean endOfFile) { this.endOfFile = endOfFile; }

    public long getEntryCount() { return entryCount; }
    public void setEntryCount(long entryCount) { this.entryCount = entryCount; }
}
