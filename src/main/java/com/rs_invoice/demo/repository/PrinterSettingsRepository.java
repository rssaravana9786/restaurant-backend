package com.rs_invoice.demo.repository;

import com.rs_invoice.demo.model.PrinterSettings;
import java.util.Optional;

public interface PrinterSettingsRepository {
    PrinterSettings createOrUpdatePrinterSettings(String companyId, PrinterSettings printerSettings);
    Optional<PrinterSettings> getPrinterSettings(String companyId);
    PrinterSettings updatePrinterSettings(String companyId, PrinterSettings printerSettings);
    PrinterSettings patchPrinterSettings(String companyId, PrinterSettings partialUpdates);
    boolean deletePrinterSettings(String companyId);
}