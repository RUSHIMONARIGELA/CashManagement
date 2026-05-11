package com.cashmanagement.model;

import java.math.BigDecimal;

/**
 * Working storage accumulation fields for account-level totals during NBLP400Z processing.
 */
public class AccountTotals {

    private BigDecimal credits14 = BigDecimal.ZERO;
    private BigDecimal creditsYearly = BigDecimal.ZERO;
    private BigDecimal mtdCredits = BigDecimal.ZERO;
    private BigDecimal revCrTurnover = BigDecimal.ZERO;
    private BigDecimal interimBalance = BigDecimal.ZERO;
    private BigDecimal thirdPartyFunds = BigDecimal.ZERO;

    private int specialDepositCount;
    private boolean drMovementFlag;
    private boolean crMovementFlag;
    private int activityFlag;
    private boolean unpostableFlag;
    private String unpostableReason;
    private String lastDepositDate;
    private String lastActiveDate;

    public BigDecimal getCredits14() { return credits14; }
    public void setCredits14(BigDecimal credits14) { this.credits14 = credits14; }
    public void addCredits14(BigDecimal amount) { this.credits14 = this.credits14.add(amount); }

    public BigDecimal getCreditsYearly() { return creditsYearly; }
    public void setCreditsYearly(BigDecimal creditsYearly) { this.creditsYearly = creditsYearly; }
    public void addCreditsYearly(BigDecimal amount) { this.creditsYearly = this.creditsYearly.add(amount); }

    public BigDecimal getMtdCredits() { return mtdCredits; }
    public void setMtdCredits(BigDecimal mtdCredits) { this.mtdCredits = mtdCredits; }
    public void addMtdCredits(BigDecimal amount) { this.mtdCredits = this.mtdCredits.add(amount); }

    public BigDecimal getRevCrTurnover() { return revCrTurnover; }
    public void setRevCrTurnover(BigDecimal revCrTurnover) { this.revCrTurnover = revCrTurnover; }
    public void addRevCrTurnover(BigDecimal amount) { this.revCrTurnover = this.revCrTurnover.add(amount); }

    public BigDecimal getInterimBalance() { return interimBalance; }
    public void setInterimBalance(BigDecimal interimBalance) { this.interimBalance = interimBalance; }

    public BigDecimal getThirdPartyFunds() { return thirdPartyFunds; }
    public void setThirdPartyFunds(BigDecimal thirdPartyFunds) { this.thirdPartyFunds = thirdPartyFunds; }

    public int getSpecialDepositCount() { return specialDepositCount; }
    public void incrementSpecialDepositCount() { this.specialDepositCount++; }

    public boolean isDrMovementFlag() { return drMovementFlag; }
    public void setDrMovementFlag(boolean drMovementFlag) { this.drMovementFlag = drMovementFlag; }

    public boolean isCrMovementFlag() { return crMovementFlag; }
    public void setCrMovementFlag(boolean crMovementFlag) { this.crMovementFlag = crMovementFlag; }

    public int getActivityFlag() { return activityFlag; }
    public void setActivityFlag(int activityFlag) { this.activityFlag = activityFlag; }

    public boolean isUnpostableFlag() { return unpostableFlag; }
    public void setUnpostableFlag(boolean unpostableFlag) { this.unpostableFlag = unpostableFlag; }

    public String getUnpostableReason() { return unpostableReason; }
    public void setUnpostableReason(String unpostableReason) { this.unpostableReason = unpostableReason; }

    public String getLastDepositDate() { return lastDepositDate; }
    public void setLastDepositDate(String lastDepositDate) { this.lastDepositDate = lastDepositDate; }

    public String getLastActiveDate() { return lastActiveDate; }
    public void setLastActiveDate(String lastActiveDate) { this.lastActiveDate = lastActiveDate; }

    public void reset() {
        credits14 = BigDecimal.ZERO;
        creditsYearly = BigDecimal.ZERO;
        mtdCredits = BigDecimal.ZERO;
        revCrTurnover = BigDecimal.ZERO;
        interimBalance = BigDecimal.ZERO;
        thirdPartyFunds = BigDecimal.ZERO;
        specialDepositCount = 0;
        drMovementFlag = false;
        crMovementFlag = false;
        activityFlag = 0;
        unpostableFlag = false;
        unpostableReason = null;
        lastDepositDate = null;
        lastActiveDate = null;
    }
}
