package com.rs_invoice.demo.controllers;

import com.rs_invoice.demo.model.BillingSettings;
import com.rs_invoice.demo.service.BillingSettingsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/{companyId}/billing-settings")
@CrossOrigin(origins = "*")
public class BillingSettingsController {

    @Autowired
    private BillingSettingsService billingSettingsService;

    /**
     * Create new billing settings
     */
    @PostMapping
    public ResponseEntity<?> createBillingSettings(
            @PathVariable String companyId,
            @RequestBody BillingSettings billingSettings,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {

        try {
            billingSettings.setCreatedBy(userId);
            billingSettings.setUpdatedBy(userId);

            BillingSettings created = billingSettingsService.createBillingSettings(companyId, billingSettings);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Get all billing settings for a company
     */
    @GetMapping
    public ResponseEntity<List<BillingSettings>> getAllBillingSettings(
            @PathVariable String companyId) {
        List<BillingSettings> settings = billingSettingsService.getAllBillingSettings(companyId);
        return ResponseEntity.ok(settings);
    }

    /**
     * Get billing settings by ID
     */
    @GetMapping("/{settingsId}")
    public ResponseEntity<?> getBillingSettingsById(
            @PathVariable String companyId,
            @PathVariable String settingsId) {

        Optional<BillingSettings> settings = billingSettingsService.getBillingSettingsById(companyId, settingsId);

        if (settings.isPresent()) {
            return ResponseEntity.ok(settings.get());
        } else {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Billing settings not found with ID: " + settingsId);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    /**
     * Get billing settings by name
     */
    @GetMapping("/name/{settingName}")
    public ResponseEntity<?> getBillingSettingsByName(
            @PathVariable String companyId,
            @PathVariable String settingName) {

        Optional<BillingSettings> settings = billingSettingsService.getBillingSettingsByName(companyId, settingName);

        if (settings.isPresent()) {
            return ResponseEntity.ok(settings.get());
        } else {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Billing settings not found with name: " + settingName);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    /**
     * Get default billing settings
     */
    @GetMapping("/default")
    public ResponseEntity<BillingSettings> getDefaultBillingSettings(
            @PathVariable String companyId) {
        BillingSettings defaultSettings = billingSettingsService.getDefaultBillingSettings(companyId);
        return ResponseEntity.ok(defaultSettings);
    }

    /**
     * Update billing settings completely (PUT)
     */
    @PutMapping("/{settingsId}")
    public ResponseEntity<?> updateBillingSettings(
            @PathVariable String companyId,
            @PathVariable String settingsId,
            @RequestBody BillingSettings updatedSettings,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {

        try {
            updatedSettings.setUpdatedBy(userId);
            BillingSettings updated = billingSettingsService.updateBillingSettings(companyId, settingsId, updatedSettings);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Update billing settings by name (PUT)
     */
    @PutMapping("/name/{settingName}")
    public ResponseEntity<?> updateBillingSettingsByName(
            @PathVariable String companyId,
            @PathVariable String settingName,
            @RequestBody BillingSettings updatedSettings,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {

        try {
            updatedSettings.setUpdatedBy(userId);
            BillingSettings updated = billingSettingsService.updateBillingSettingsByName(companyId, settingName, updatedSettings);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Patch update billing settings (PATCH)
     */
    @PatchMapping("/{settingsId}")
    public ResponseEntity<?> patchBillingSettings(
            @PathVariable String companyId,
            @PathVariable String settingsId,
            @RequestBody BillingSettings partialUpdates,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {

        try {
            partialUpdates.setUpdatedBy(userId);
            BillingSettings updated = billingSettingsService.patchBillingSettings(companyId, settingsId, partialUpdates);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Patch update billing settings by name (PATCH)
     */
    @PatchMapping("/name/{settingName}")
    public ResponseEntity<?> patchBillingSettingsByName(
            @PathVariable String companyId,
            @PathVariable String settingName,
            @RequestBody BillingSettings partialUpdates,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {

        try {
            partialUpdates.setUpdatedBy(userId);
            BillingSettings updated = billingSettingsService.patchBillingSettingsByName(companyId, settingName, partialUpdates);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Delete billing settings
     */
    @DeleteMapping("/{settingsId}")
    public ResponseEntity<?> deleteBillingSettings(
            @PathVariable String companyId,
            @PathVariable String settingsId) {

        try {
            boolean deleted = billingSettingsService.deleteBillingSettings(companyId, settingsId);
            if (deleted) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "Billing settings deleted successfully");
                return ResponseEntity.ok(response);
            } else {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Failed to delete billing settings");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
            }
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    /**
     * Delete billing settings by name
     */
    @DeleteMapping("/name/{settingName}")
    public ResponseEntity<?> deleteBillingSettingsByName(
            @PathVariable String companyId,
            @PathVariable String settingName) {

        try {
            boolean deleted = billingSettingsService.deleteBillingSettingsByName(companyId, settingName);
            if (deleted) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "Billing settings deleted successfully");
                return ResponseEntity.ok(response);
            } else {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Failed to delete billing settings");
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
            }
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}