package com.cashmanagement;

import com.cashmanagement.model.*;
import com.cashmanagement.service.*;
import java.math.BigDecimal;
import java.util.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.io.IOException;

/**
 * Simple implementation of FileService using in-memory lists loaded from CSV files.
 */
public class InMemoryFileService implements FileService {

    private List<AccountRecord> mainRecords = new ArrayList<>();
    private List<TransactionEntry> wasteRecords = new ArrayList<>();
    private int mainIndex = 0;
    private int wasteIndex = 0;

    // Load data from CSV files
    public InMemoryFileService() {
        try {
            loadAccountsFromCSV();
            loadTransactionsFromCSV();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load CSV data", e);
        }
    }

    private void loadAccountsFromCSV() throws IOException {
        Path accountFile = Paths.get("data", "accounts.csv");
        List<String> lines = Files.readAllLines(accountFile);
        boolean headerSkipped = false;
        for (String line : lines) {
            if (!headerSkipped) {
                headerSkipped = true;
                continue; // Skip header
            }
            if (line.trim().isEmpty()) continue;
            mainRecords.add(parseAccountRecord(line));
        }
        // Add end of file marker
        AccountRecord eof = new AccountRecord();
        eof.setEndOfFile(true);
        mainRecords.add(eof);
    }

    private void loadTransactionsFromCSV() throws IOException {
        Path transactionFile = Paths.get("data", "transactions.csv");
        List<String> lines = Files.readAllLines(transactionFile);
        boolean headerSkipped = false;
        for (String line : lines) {
            if (!headerSkipped) {
                headerSkipped = true;
                continue; // Skip header
            }
            if (line.trim().isEmpty()) continue;
            wasteRecords.add(parseTransactionEntry(line));
        }
        // Add all nines marker
        TransactionEntry allNines = new TransactionEntry();
        allNines.setAllNines(true);
        wasteRecords.add(allNines);
    }

    private AccountRecord parseAccountRecord(String line) {
        String[] columns = line.split(",", -1);
        AccountRecord record = new AccountRecord();
        record.setAccountNo(parseLong(columns, 0));
        record.setStatus(columns.length > 1 ? columns[1].trim() : "");
        record.setReportingBranch(parseInt(columns, 2));
        record.setCmgNode(parseInt(columns, 3));
        record.setTopMostPoolId(parseLong(columns, 4));
        record.setCategory3(parseInt(columns, 5));
        record.setSubCategory(parseInt(columns, 6));
        record.setClosingBalance(parseBigDecimal(columns, 7));
        record.setCmgCoReg(columns.length > 8 ? columns[8].trim() : "");
        record.setCmgTransferAcc(parseLong(columns, 9));
        record.setCmgContraAccount(parseLong(columns, 10));
        record.setCmgReportOnly(parseInt(columns, 11));
        record.setLiquidityInd(parseInt(columns, 12));
        record.setTypeOfBusiness(parseInt(columns, 13));
        record.setNonResStatus(parseInt(columns, 14));
        record.setStatFreqFirst(parseInt(columns, 15));
        record.setTypeOfClient(parseInt(columns, 16));
        record.setBranchNo(columns.length > 17 ? columns[17].trim() : "");
        record.setCloseIfNil(parseInt(columns, 18));
        record.setDateOpenedInDays(parseLong(columns, 19));
        return record;
    }

    private TransactionEntry parseTransactionEntry(String line) {
        String[] columns = line.split(",", -1);
        TransactionEntry entry = new TransactionEntry();
        entry.setAccountNo(parseLong(columns, 0));
        entry.setTransCode(parseInt(columns, 1));
        entry.setTransPrefix(parseInt(columns, 2));
        entry.setAmount(parseBigDecimal(columns, 3));
        entry.setReversalCode(parseInt(columns, 4));
        entry.setPunchedBy(columns.length > 5 ? columns[5].trim() : "");
        entry.setDescription(columns.length > 6 ? columns[6].trim() : "");
        entry.setTransactionDate(columns.length > 7 ? columns[7].trim() : "");
        entry.setPriority(parseInt(columns, 8));
        entry.setSourceProgram(columns.length > 9 ? columns[9].trim() : "");
        entry.setAllNines(columns.length > 10 && Boolean.parseBoolean(columns[10]));
        entry.setEndOfFile(columns.length > 11 && Boolean.parseBoolean(columns[11]));
        return entry;
    }

    private long parseLong(String[] columns, int index) {
        if (columns.length <= index || columns[index].trim().isEmpty()) {
            return 0L;
        }
        return Long.parseLong(columns[index].trim());
    }

    private int parseInt(String[] columns, int index) {
        if (columns.length <= index || columns[index].trim().isEmpty()) {
            return 0;
        }
        return Integer.parseInt(columns[index].trim());
    }

    private BigDecimal parseBigDecimal(String[] columns, int index) {
        if (columns.length <= index || columns[index].trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(columns[index].trim());
    }

    @Override
    public AccountRecord readMainFile() {
        if (mainIndex < mainRecords.size()) {
            return mainRecords.get(mainIndex++);
        }
        return null;
    }

    @Override
    public TransactionEntry readWasteFile() {
        if (wasteIndex < wasteRecords.size()) {
            return wasteRecords.get(wasteIndex++);
        }
        return null;
    }

    @Override
    public void writeOutputRecord(TransactionEntry entry) {
        System.out.println("Output Record: " + entry.getAccountNo() + " - " + entry.getAmount());
    }

    @Override
    public void writeReserveRecord(AccountRecord account) {
        System.out.println("Reserve Record: " + account.getAccountNo());
    }

    @Override
    public void writeClearingRecord(Object record) {
        System.out.println("Clearing Record: " + record);
    }

    @Override
    public void writeExceptionRecord(Object record) {
        System.out.println("Exception Record: " + record);
    }
}