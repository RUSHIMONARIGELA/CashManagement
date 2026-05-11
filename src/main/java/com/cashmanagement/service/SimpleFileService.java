package com.cashmanagement.service;

import com.cashmanagement.model.AccountRecord;
import com.cashmanagement.model.TransactionEntry;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;


public class SimpleFileService implements FileService, AutoCloseable {

    private final BufferedReader mainReader;
    private final BufferedReader wasteReader;
    private final BufferedWriter outputWriter;
    private final BufferedWriter reserveWriter;
    private final BufferedWriter clearingWriter;
    private final BufferedWriter exceptionWriter;
    private boolean mainHeaderSkipped;
    private boolean wasteHeaderSkipped;

    public SimpleFileService(Path mainFile, Path wasteFile, Path outputDirectory) throws IOException {
        Objects.requireNonNull(mainFile, "mainFile must not be null");
        Objects.requireNonNull(wasteFile, "wasteFile must not be null");
        Objects.requireNonNull(outputDirectory, "outputDirectory must not be null");

        mainReader = Files.newBufferedReader(mainFile);
        wasteReader = Files.newBufferedReader(wasteFile);
        Files.createDirectories(outputDirectory);
        outputWriter = Files.newBufferedWriter(outputDirectory.resolve("CAD600.txt"));
        reserveWriter = Files.newBufferedWriter(outputDirectory.resolve("CSD870.txt"));
        clearingWriter = Files.newBufferedWriter(outputDirectory.resolve("CSD400.txt"));
        exceptionWriter = Files.newBufferedWriter(outputDirectory.resolve("CSD440.txt"));
    }

    @Override
    public AccountRecord readMainFile() {
        try {
            String line = readNextLine(mainReader, true);
            if (line == null) {
                AccountRecord eof = new AccountRecord();
                eof.setEndOfFile(true);
                return eof;
            }
            return parseAccountRecord(line);
        } catch (IOException e) {
            throw new RuntimeException("Unable to read main file", e);
        }
    }

    @Override
    public TransactionEntry readWasteFile() {
        try {
            String line = readNextLine(wasteReader, false);
            if (line == null) {
                TransactionEntry eof = new TransactionEntry();
                eof.setAllNines(true);
                eof.setEndOfFile(true);
                return eof;
            }
            return parseTransactionEntry(line);
        } catch (IOException e) {
            throw new RuntimeException("Unable to read waste file", e);
        }
    }

    @Override
    public void writeOutputRecord(TransactionEntry entry) {
        writeLine(outputWriter, entryToCsv(entry));
    }

    @Override
    public void writeReserveRecord(AccountRecord account) {
        writeLine(reserveWriter, accountToCsv(account));
    }

    @Override
    public void writeClearingRecord(Object record) {
        writeLine(clearingWriter, String.valueOf(record));
    }

    @Override
    public void writeExceptionRecord(Object record) {
        writeLine(exceptionWriter, String.valueOf(record));
    }

    @Override
    public void close() throws IOException {
        mainReader.close();
        wasteReader.close();
        outputWriter.close();
        reserveWriter.close();
        clearingWriter.close();
        exceptionWriter.close();
    }

    private String readNextLine(BufferedReader reader, boolean isMain) throws IOException {
        String line;
        while ((line = reader.readLine()) != null) {
            if (line.trim().isEmpty()) {
                continue;
            }
            if (isMain && !mainHeaderSkipped) {
                mainHeaderSkipped = true;
                if (line.trim().startsWith("accountNo") || line.trim().startsWith("AccountNo")) {
                    continue;
                }
            }
            if (!isMain && !wasteHeaderSkipped) {
                wasteHeaderSkipped = true;
                if (line.trim().startsWith("accountNo") || line.trim().startsWith("AccountNo")) {
                    continue;
                }
            }
            return line;
        }
        return null;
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

    private void writeLine(BufferedWriter writer, String line) {
        try {
            writer.write(line);
            writer.newLine();
            writer.flush();
        } catch (IOException e) {
            throw new RuntimeException("Unable to write output file", e);
        }
    }

    private String entryToCsv(TransactionEntry entry) {
        return String.join(",",
                String.valueOf(entry.getAccountNo()),
                String.valueOf(entry.getTransCode()),
                String.valueOf(entry.getTransPrefix()),
                String.valueOf(entry.getAmount()),
                String.valueOf(entry.getReversalCode()),
                safe(entry.getPunchedBy()),
                safe(entry.getDescription()),
                safe(entry.getTransactionDate()),
                String.valueOf(entry.getPriority()),
                safe(entry.getSourceProgram()),
                String.valueOf(entry.isAllNines()),
                String.valueOf(entry.isEndOfFile())
        );
    }

    private String accountToCsv(AccountRecord account) {
        return String.join(",",
                String.valueOf(account.getAccountNo()),
                safe(account.getStatus()),
                String.valueOf(account.getReportingBranch()),
                String.valueOf(account.getCmgNode()),
                String.valueOf(account.getTopMostPoolId()),
                String.valueOf(account.getCategory3()),
                String.valueOf(account.getSubCategory()),
                String.valueOf(account.getClosingBalance()),
                safe(account.getCmgCoReg()),
                String.valueOf(account.getCmgTransferAcc()),
                String.valueOf(account.getCmgContraAccount()),
                String.valueOf(account.getCmgReportOnly()),
                String.valueOf(account.getLiquidityInd()),
                String.valueOf(account.getTypeOfBusiness()),
                String.valueOf(account.getNonResStatus()),
                String.valueOf(account.getStatFreqFirst()),
                String.valueOf(account.getTypeOfClient()),
                safe(account.getBranchNo()),
                String.valueOf(account.getCloseIfNil()),
                String.valueOf(account.getDateOpenedInDays())
        );
    }

    private String safe(String value) {
        return value == null ? "" : value.replace(',', ' ');
    }
}
