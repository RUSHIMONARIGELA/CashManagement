package com.cashmanagement;

import com.cashmanagement.constants.TransactionCodes;
import com.cashmanagement.exception.ProcessingAbortException;
import com.cashmanagement.model.AccountRecord;
import com.cashmanagement.model.AccountTotals;
import com.cashmanagement.model.TransactionEntry;
import com.cashmanagement.service.SimpleFileService;
import com.cashmanagement.service.NBLP400ZService;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * Main class to run the cash management processing.
 */
public class Main {

    public static void main(String[] args) {
        Path accountFile = Paths.get("data", "accounts.csv");
        Path wasteFile = Paths.get("data", "transactions.csv");
        Path outputDir = Paths.get("output");

        NBLP400ZService service = new NBLP400ZService();
        service.initialize(false, "20260504", 20000L, 1);
        service.loadNarrativeCode(TransactionCodes.CREDIT_NARRATIVE_PREFIX, 1, false, false, false, false, false);
        service.registerUnpostableTransCodes(List.of(1599));

        try (SimpleFileService fileService = new SimpleFileService(accountFile, wasteFile, outputDir)) {
            AccountRecord mainRec = fileService.readMainFile();
            TransactionEntry wasteRec = fileService.readWasteFile();

            try {
                while (true) {
                    NBLP400ZService.CompareAction action = service.mainCompare(mainRec, wasteRec);

                    switch (action) {
                        case END_OF_PROGRAM:
                            System.out.println("Processing complete.");
                            return;
                        case READ_NEXT_WASTE:
                            wasteRec = fileService.readWasteFile();
                            break;
                        case RELEASE_AND_READ_NEXT_MAIN:
                            mainRec = fileService.readMainFile();
                            break;
                        case PROCESS_MATCHED_ACCOUNT:
                            service.validateMainSequence(mainRec);
                            service.validateWasteSequence(wasteRec);
                            service.initiateAccount(mainRec);

                            TransactionEntry entry = wasteRec;
                            while (entry != null && entry.getAccountNo() == mainRec.getAccountNo()) {
                                NBLP400ZService.EntryMatchResult match = service.matchWasteEntry(mainRec, entry, new AccountTotals());
                                if (match == NBLP400ZService.EntryMatchResult.PROCESS_ENTRY) {
                                    service.addEntryToTotals(mainRec, entry, new AccountTotals(), "20260504");
                                    fileService.writeOutputRecord(entry);
                                }
                                entry = fileService.readWasteFile();
                            }

                            if (service.shouldCreateReserveFile(mainRec)) {
                                fileService.writeReserveRecord(mainRec);
                            }
                            if (service.shouldCreateCompanyFile(mainRec)) {
                                fileService.writeClearingRecord(mainRec.getAccountNo());
                            }
                            mainRec = fileService.readMainFile();
                            break;
                        case SKIP_NON_CMG:
                            mainRec = fileService.readMainFile();
                            break;
                    }
                }
            } catch (ProcessingAbortException e) {
                System.err.println("Processing abort: " + e);
                fileService.writeExceptionRecord(e.toString());
            } catch (Exception e) {
                System.err.println("Unexpected error: " + e);
                fileService.writeExceptionRecord("ERROR: " + e.toString());
            }
        } catch (IOException e) {
            System.err.println("Unable to open files: " + e.getMessage());
            e.printStackTrace();
        }
    }
}