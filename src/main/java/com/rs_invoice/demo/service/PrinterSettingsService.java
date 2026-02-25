package com.rs_invoice.demo.service;

import com.rs_invoice.demo.model.PrinterSettings;
import com.rs_invoice.demo.repository.PrinterSettingsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class PrinterSettingsService {

    @Autowired
    private PrinterSettingsRepository printerSettingsRepository;

    /**
     * Create or update printer settings for a company
     */
    public PrinterSettings createOrUpdatePrinterSettings(String companyId, PrinterSettings printerSettings) {
        validatePrinterSettings(printerSettings);
        return printerSettingsRepository.createOrUpdatePrinterSettings(companyId, printerSettings);
    }

    /**
     * Get printer settings for a company
     */
    public Optional<PrinterSettings> getPrinterSettings(String companyId) {
        return printerSettingsRepository.getPrinterSettings(companyId);
    }

    /**
     * Get printer settings with defaults if not found
     */
    public PrinterSettings getPrinterSettingsWithDefaults(String companyId) {
        return printerSettingsRepository.getPrinterSettings(companyId)
                .orElse(new PrinterSettings());
    }

    /**
     * Update printer settings (full update)
     */
    public PrinterSettings updatePrinterSettings(String companyId, PrinterSettings printerSettings) {
        validatePrinterSettings(printerSettings);
        return printerSettingsRepository.updatePrinterSettings(companyId, printerSettings);
    }

    /**
     * Patch update printer settings (partial update)
     */
    public PrinterSettings patchPrinterSettings(String companyId, PrinterSettings partialUpdates) {
        validatePartialUpdates(partialUpdates);
        return printerSettingsRepository.patchPrinterSettings(companyId, partialUpdates);
    }

    /**
     * Delete printer settings
     */
    public boolean deletePrinterSettings(String companyId) {
        return printerSettingsRepository.deletePrinterSettings(companyId);
    }

    /**
     * Reset printer settings to defaults
     */
    public PrinterSettings resetToDefaults(String companyId) {
        PrinterSettings defaults = new PrinterSettings();
        return printerSettingsRepository.createOrUpdatePrinterSettings(companyId, defaults);
    }

    /**
     * Validate printer settings values
     */
    private void validatePrinterSettings(PrinterSettings settings) {
        // Paper width validation
        if (settings.getPaperWidth() < 40 || settings.getPaperWidth() > 120) {
            throw new RuntimeException("Paper width must be between 40 and 120 mm");
        }

        // Print DPI validation
        if (settings.getPrintDPI() < 100 || settings.getPrintDPI() > 600) {
            throw new RuntimeException("Print DPI must be between 100 and 600");
        }

        // Copies validation
        if (settings.getCopies() < 1 || settings.getCopies() > 10) {
            throw new RuntimeException("Number of copies must be between 1 and 10");
        }

        // Template validation
        if (settings.getBillTemplate() != null) {
            validateTemplate(settings.getBillTemplate());
        }
        if (settings.getKotTemplate() != null) {
            validateTemplate(settings.getKotTemplate());
        }
    }

    /**
     * Validate partial updates
     */
    private void validatePartialUpdates(PrinterSettings settings) {
        if (settings.getPaperWidth() > 0 && (settings.getPaperWidth() < 40 || settings.getPaperWidth() > 120)) {
            throw new RuntimeException("Paper width must be between 40 and 120 mm");
        }
        if (settings.getPrintDPI() > 0 && (settings.getPrintDPI() < 100 || settings.getPrintDPI() > 600)) {
            throw new RuntimeException("Print DPI must be between 100 and 600");
        }
        if (settings.getCopies() > 0 && (settings.getCopies() < 1 || settings.getCopies() > 10)) {
            throw new RuntimeException("Number of copies must be between 1 and 10");
        }
        if (settings.getBillTemplate() != null) {
            validateTemplate(settings.getBillTemplate());
        }
        if (settings.getKotTemplate() != null) {
            validateTemplate(settings.getKotTemplate());
        }
    }

    /**
     * Validate template name
     */
    private void validateTemplate(String template) {
        if (template != null && !template.isEmpty()) {
            java.util.List<String> validTemplates = java.util.Arrays.asList(
                    "default", "simple", "detailed", "compact", "custom"
            );
            if (!validTemplates.contains(template)) {
                throw new RuntimeException("Invalid template: " + template +
                        ". Valid templates are: default, simple, detailed, compact, custom");
            }
        }
    }
}