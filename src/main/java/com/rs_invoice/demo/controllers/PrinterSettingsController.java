package com.rs_invoice.demo.controllers;

import com.rs_invoice.demo.model.PrinterSettings;
import com.rs_invoice.demo.service.PrinterSettingsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/{companyId}/printer-settings")
@CrossOrigin(origins = "*")
public class PrinterSettingsController {

    @Autowired
    private PrinterSettingsService printerSettingsService;

    /**
     * Create or update printer settings
     */
    @PostMapping
    public ResponseEntity<?> createOrUpdatePrinterSettings(
            @PathVariable String companyId,
            @RequestBody PrinterSettings printerSettings) {

        try {
            PrinterSettings saved = printerSettingsService.createOrUpdatePrinterSettings(companyId, printerSettings);
            return ResponseEntity.ok(saved);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Get printer settings
     */
    @GetMapping
    public ResponseEntity<?> getPrinterSettings(@PathVariable String companyId) {
        return printerSettingsService.getPrinterSettings(companyId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.ok(new PrinterSettings())); // Return defaults if not found
    }

    /**
     * Update printer settings (full update)
     */
    @PutMapping
    public ResponseEntity<?> updatePrinterSettings(
            @PathVariable String companyId,
            @RequestBody PrinterSettings printerSettings) {

        try {
            PrinterSettings updated = printerSettingsService.updatePrinterSettings(companyId, printerSettings);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Patch update printer settings (partial update)
     */
    @PatchMapping
    public ResponseEntity<?> patchPrinterSettings(
            @PathVariable String companyId,
            @RequestBody PrinterSettings partialUpdates) {

        try {
            PrinterSettings updated = printerSettingsService.patchPrinterSettings(companyId, partialUpdates);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Delete printer settings
     */
    @DeleteMapping
    public ResponseEntity<?> deletePrinterSettings(@PathVariable String companyId) {
        try {
            boolean deleted = printerSettingsService.deletePrinterSettings(companyId);
            if (deleted) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "Printer settings deleted successfully");
                return ResponseEntity.ok(response);
            } else {
                Map<String, String> response = new HashMap<>();
                response.put("message", "Printer settings not found or already deleted");
                return ResponseEntity.ok(response);
            }
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Reset printer settings to defaults
     */
    @PostMapping("/reset")
    public ResponseEntity<?> resetToDefaults(@PathVariable String companyId) {
        try {
            PrinterSettings defaults = printerSettingsService.resetToDefaults(companyId);
            return ResponseEntity.ok(defaults);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Update sales printer only
     */
    @PatchMapping("/sales-printer")
    public ResponseEntity<?> updateSalesPrinter(
            @PathVariable String companyId,
            @RequestParam String printerName) {

        try {
            PrinterSettings partialUpdates = new PrinterSettings();
            partialUpdates.setSalesPrinterName(printerName);

            PrinterSettings updated = printerSettingsService.patchPrinterSettings(companyId, partialUpdates);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Update KOT printer only
     */
    @PatchMapping("/kot-printer")
    public ResponseEntity<?> updateKotPrinter(
            @PathVariable String companyId,
            @RequestParam String printerName) {

        try {
            PrinterSettings partialUpdates = new PrinterSettings();
            partialUpdates.setKotPrinterName(printerName);

            PrinterSettings updated = printerSettingsService.patchPrinterSettings(companyId, partialUpdates);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Update print settings (templates, dimensions, etc.)
     */
    @PatchMapping("/print-settings")
    public ResponseEntity<?> updatePrintSettings(
            @PathVariable String companyId,
            @RequestParam(required = false) String billTemplate,
            @RequestParam(required = false) String kotTemplate,
            @RequestParam(required = false) Double paperWidth,
            @RequestParam(required = false) Integer printDPI,
            @RequestParam(required = false) Integer copies,
            @RequestParam(required = false) Boolean printBill,
            @RequestParam(required = false) Boolean printKOT,
            @RequestParam(required = false) Boolean printSummary) {

        try {
            PrinterSettings partialUpdates = new PrinterSettings();

            if (billTemplate != null) partialUpdates.setBillTemplate(billTemplate);
            if (kotTemplate != null) partialUpdates.setKotTemplate(kotTemplate);
            if (paperWidth != null) partialUpdates.setPaperWidth(paperWidth);
            if (printDPI != null) partialUpdates.setPrintDPI(printDPI);
            if (copies != null) partialUpdates.setCopies(copies);
            if (printBill != null) partialUpdates.setPrintBill(printBill);
            if (printKOT != null) partialUpdates.setPrintKOT(printKOT);
            if (printSummary != null) partialUpdates.setPrintSummary(printSummary);

            PrinterSettings updated = printerSettingsService.patchPrinterSettings(companyId, partialUpdates);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}