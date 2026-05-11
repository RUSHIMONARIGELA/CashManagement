package com.cashmanagement.model;

import java.math.BigDecimal;

/**
 * Represents a CAD020 main account record (550 bytes in COBOL).
 * Maps to the NCACR020 copybook fields.
 */
public class AccountRecord {

    private long accountNo;
    private String status;
    private int reportingBranch;
    private int cmgNode;
    private long topMostPoolId;
    private int category3;
    private int subCategory;
    private BigDecimal closingBalance = BigDecimal.ZERO;
    private String cmgCoReg;
    private long cmgTransferAcc;
    private long cmgContraAccount;
    private int cmgReportOnly;
    private int liquidityInd;
    private int typeOfBusiness;
    private int nonResStatus;
    private int statFreqFirst;
    private int typeOfClient;
    private String branchNo;
    private int closeIfNil;
    private long dateOpenedInDays;
    private boolean endOfFile;

    public long getAccountNo() { return accountNo; }
    public void setAccountNo(long accountNo) { this.accountNo = accountNo; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getReportingBranch() { return reportingBranch; }
    public void setReportingBranch(int reportingBranch) { this.reportingBranch = reportingBranch; }

    public int getCmgNode() { return cmgNode; }
    public void setCmgNode(int cmgNode) { this.cmgNode = cmgNode; }

    public long getTopMostPoolId() { return topMostPoolId; }
    public void setTopMostPoolId(long topMostPoolId) { this.topMostPoolId = topMostPoolId; }

    public int getCategory3() { return category3; }
    public void setCategory3(int category3) { this.category3 = category3; }

    public int getSubCategory() { return subCategory; }
    public void setSubCategory(int subCategory) { this.subCategory = subCategory; }

    public BigDecimal getClosingBalance() { return closingBalance; }
    public void setClosingBalance(BigDecimal closingBalance) { this.closingBalance = closingBalance; }

    public String getCmgCoReg() { return cmgCoReg; }
    public void setCmgCoReg(String cmgCoReg) { this.cmgCoReg = cmgCoReg; }

    public long getCmgTransferAcc() { return cmgTransferAcc; }
    public void setCmgTransferAcc(long cmgTransferAcc) { this.cmgTransferAcc = cmgTransferAcc; }

    public long getCmgContraAccount() { return cmgContraAccount; }
    public void setCmgContraAccount(long cmgContraAccount) { this.cmgContraAccount = cmgContraAccount; }

    public int getCmgReportOnly() { return cmgReportOnly; }
    public void setCmgReportOnly(int cmgReportOnly) { this.cmgReportOnly = cmgReportOnly; }

    public int getLiquidityInd() { return liquidityInd; }
    public void setLiquidityInd(int liquidityInd) { this.liquidityInd = liquidityInd; }

    public int getTypeOfBusiness() { return typeOfBusiness; }
    public void setTypeOfBusiness(int typeOfBusiness) { this.typeOfBusiness = typeOfBusiness; }

    public int getNonResStatus() { return nonResStatus; }
    public void setNonResStatus(int nonResStatus) { this.nonResStatus = nonResStatus; }

    public int getStatFreqFirst() { return statFreqFirst; }
    public void setStatFreqFirst(int statFreqFirst) { this.statFreqFirst = statFreqFirst; }

    public int getTypeOfClient() { return typeOfClient; }
    public void setTypeOfClient(int typeOfClient) { this.typeOfClient = typeOfClient; }

    public String getBranchNo() { return branchNo; }
    public void setBranchNo(String branchNo) { this.branchNo = branchNo; }

    public int getCloseIfNil() { return closeIfNil; }
    public void setCloseIfNil(int closeIfNil) { this.closeIfNil = closeIfNil; }

    public long getDateOpenedInDays() { return dateOpenedInDays; }
    public void setDateOpenedInDays(long dateOpenedInDays) { this.dateOpenedInDays = dateOpenedInDays; }

    public boolean isEndOfFile() { return endOfFile; }
    public void setEndOfFile(boolean endOfFile) { this.endOfFile = endOfFile; }

    public boolean isCmgAccount() {
        return cmgNode != 0 || topMostPoolId != 0;
    }

    public boolean isStaffPension() {
        return typeOfClient == 1 || typeOfClient == 2 || typeOfClient == 26;
    }
}
