package com.cashmanagement.service;

/**
 * Interface for CASAAC account lookup — maps to the CASAAC COBOL subroutine call.
 * Retrieves the financial branch for a given account number.
 */
public interface BranchLookupService {

    enum LookupStatus {
        SUCCESSFUL,
        INVALID_DATA,
        FILE_ERROR
    }

    class LookupResult {
        private final LookupStatus status;
        private final int financialBranch;
        private final String errorDetails;

        public LookupResult(LookupStatus status, int financialBranch, String errorDetails) {
            this.status = status;
            this.financialBranch = financialBranch;
            this.errorDetails = errorDetails;
        }

        public static LookupResult success(int financialBranch) {
            return new LookupResult(LookupStatus.SUCCESSFUL, financialBranch, null);
        }

        public static LookupResult invalidData() {
            return new LookupResult(LookupStatus.INVALID_DATA, 0, null);
        }

        public static LookupResult fileError(String details) {
            return new LookupResult(LookupStatus.FILE_ERROR, 0, details);
        }

        public LookupStatus getStatus() { return status; }
        public int getFinancialBranch() { return financialBranch; }
        public String getErrorDetails() { return errorDetails; }
    }

    LookupResult lookupAccount(long accountNo);
}
