package com.cashmanagement.exception;

/**
 * Thrown when a COBOL-equivalent ABEND condition is encountered.
 * Maps to STOP RUN / GOBACK with error message in the original programs.
 */
public class ProcessingAbortException extends RuntimeException {

    private final String programId;
    private final String errorCode;

    public ProcessingAbortException(String programId, String message) {
        super(message);
        this.programId = programId;
        this.errorCode = null;
    }

    public ProcessingAbortException(String programId, String message, String errorCode) {
        super(message);
        this.programId = programId;
        this.errorCode = errorCode;
    }

    public String getProgramId() { return programId; }
    public String getErrorCode() { return errorCode; }

    @Override
    public String toString() {
        return programId + " ABEND: " + getMessage()
                + (errorCode != null ? " [" + errorCode + "]" : "");
    }
}
