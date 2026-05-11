package com.cashmanagement.service;

import com.cashmanagement.model.AccountRecord;
import com.cashmanagement.model.TransactionEntry;

/**
 * Interface for file I/O operations — abstracts COBOL sequential/relative file reads/writes.
 * Implementations can read from flat files, databases, or message queues.
 */
public interface FileService {

    /** Read next CAD020 main file record. Returns null at end-of-file. */
    AccountRecord readMainFile();

    /** Read next CAD560 waste/transaction file record. Returns null at end-of-file. */
    TransactionEntry readWasteFile();

    /** Write an output record to the merged output file (CAD600). */
    void writeOutputRecord(TransactionEntry entry);

    /** Write a reserve file entry (CSD870). */
    void writeReserveRecord(AccountRecord account);

    /** Write a clearing transaction record (CSD400). */
    void writeClearingRecord(Object record);

    /** Write an exception record (CSD440). */
    void writeExceptionRecord(Object record);
}
