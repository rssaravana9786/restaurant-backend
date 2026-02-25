package com.rs_invoice.demo.controllers;

import com.rs_invoice.demo.model.DisplaySettings;
import com.rs_invoice.demo.service.DisplaySettingsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/{companyId}/display-settings")
@CrossOrigin(origins = "*")
public class DisplaySettingsController {

    @Autowired
    private DisplaySettingsService displaySettingsService;

    /**
     * Create or update display settings
     */
    @PostMapping
    public ResponseEntity<?> createOrUpdateDisplaySettings(
            @PathVariable String companyId,
            @RequestBody DisplaySettings displaySettings) {

        try {
            DisplaySettings saved = displaySettingsService.createOrUpdateDisplaySettings(companyId, displaySettings);
            return ResponseEntity.ok(saved);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Get display settings
     */
    @GetMapping
    public ResponseEntity<?> getDisplaySettings(@PathVariable String companyId) {
        return displaySettingsService.getDisplaySettings(companyId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.ok(new DisplaySettings())); // Return defaults if not found
    }

    /**
     * Update display settings (full update)
     */
    @PutMapping
    public ResponseEntity<?> updateDisplaySettings(
            @PathVariable String companyId,
            @RequestBody DisplaySettings displaySettings) {

        try {
            DisplaySettings updated = displaySettingsService.updateDisplaySettings(companyId, displaySettings);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Patch update display settings (partial update)
     */
    @PatchMapping
    public ResponseEntity<?> patchDisplaySettings(
            @PathVariable String companyId,
            @RequestBody DisplaySettings partialUpdates) {

        try {
            DisplaySettings updated = displaySettingsService.patchDisplaySettings(companyId, partialUpdates);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Delete display settings
     */
    @DeleteMapping
    public ResponseEntity<?> deleteDisplaySettings(@PathVariable String companyId) {
        try {
            boolean deleted = displaySettingsService.deleteDisplaySettings(companyId);
            if (deleted) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "Display settings deleted successfully");
                return ResponseEntity.ok(response);
            } else {
                Map<String, String> response = new HashMap<>();
                response.put("message", "Display settings not found or already deleted");
                return ResponseEntity.ok(response);
            }
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Reset display settings to defaults
     */
    @PostMapping("/reset")
    public ResponseEntity<?> resetToDefaults(@PathVariable String companyId) {
        try {
            DisplaySettings defaults = displaySettingsService.resetToDefaults(companyId);
            return ResponseEntity.ok(defaults);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Update specific dimension
     */
    @PatchMapping("/dimensions")
    public ResponseEntity<?> updateDimensions(
            @PathVariable String companyId,
            @RequestParam(required = false) Double fontSize,
            @RequestParam(required = false) Double buttonSize,
            @RequestParam(required = false) Double itemCardHeight,
            @RequestParam(required = false) Double categoryCardWidth,
            @RequestParam(required = false) Double paddingSize,
            @RequestParam(required = false) Double borderRadius,
            @RequestParam(required = false) Double billWidth,
            @RequestParam(required = false) Double billHeight) {

        try {
            DisplaySettings partialUpdates = new DisplaySettings();

            if (fontSize != null) partialUpdates.setFontSize(fontSize);
            if (buttonSize != null) partialUpdates.setButtonSize(buttonSize);
            if (itemCardHeight != null) partialUpdates.setItemCardHeight(itemCardHeight);
            if (categoryCardWidth != null) partialUpdates.setCategoryCardWidth(categoryCardWidth);
            if (paddingSize != null) partialUpdates.setPaddingSize(paddingSize);
            if (borderRadius != null) partialUpdates.setBorderRadius(borderRadius);
            if (billWidth != null) partialUpdates.setBillWidth(billWidth);
            if (billHeight != null) partialUpdates.setBillHeight(billHeight);

            DisplaySettings updated = displaySettingsService.patchDisplaySettings(companyId, partialUpdates);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Update round off settings
     */
    @PatchMapping("/round-off")
    public ResponseEntity<?> updateRoundOffSettings(
            @PathVariable String companyId,
            @RequestParam(required = false) Boolean enableRoundOff,
            @RequestParam(required = false) Double roundOffValue,
            @RequestParam(required = false) String roundOffType) {

        try {
            DisplaySettings partialUpdates = new DisplaySettings();

            if (enableRoundOff != null) partialUpdates.setEnableRoundOff(enableRoundOff);
            if (roundOffValue != null) partialUpdates.setRoundOffValue(roundOffValue);
            if (roundOffType != null) {
                partialUpdates.setRoundOffType(com.rs_invoice.demo.model.enums.RoundOffType.valueOf(roundOffType));
            }

            DisplaySettings updated = displaySettingsService.patchDisplaySettings(companyId, partialUpdates);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Update bill number settings
     */
    @PatchMapping("/bill-number")
    public ResponseEntity<?> updateBillNumberSettings(
            @PathVariable String companyId,
            @RequestParam(required = false) String billNumberMode,
            @RequestParam(required = false) Boolean resetBillDaily,
            @RequestParam(required = false) Integer billStartNumber,
            @RequestParam(required = false) Integer kotStartNumber,
            @RequestParam(required = false) Boolean separateKOTSeries) {

        try {
            DisplaySettings partialUpdates = new DisplaySettings();

            if (billNumberMode != null) {
                partialUpdates.setBillNumberMode(com.rs_invoice.demo.model.enums.BillNumberMode.valueOf(billNumberMode));
            }
            if (resetBillDaily != null) partialUpdates.setResetBillDaily(resetBillDaily);
            if (billStartNumber != null) partialUpdates.setBillStartNumber(billStartNumber);
            if (kotStartNumber != null) partialUpdates.setKotStartNumber(kotStartNumber);
            if (separateKOTSeries != null) partialUpdates.setSeparateKOTSeries(separateKOTSeries);

            DisplaySettings updated = displaySettingsService.patchDisplaySettings(companyId, partialUpdates);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}