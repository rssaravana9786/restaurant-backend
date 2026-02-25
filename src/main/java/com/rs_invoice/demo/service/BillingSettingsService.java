package com.rs_invoice.demo.service;

import com.rs_invoice.demo.model.BillingSettings;
import com.rs_invoice.demo.repository.BillingSettingsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class BillingSettingsService {

    @Autowired
    private BillingSettingsRepository billingSettingsRepository;

    /**
     * Create new billing settings
     */
    public BillingSettings createBillingSettings(String companyId, BillingSettings billingSettings) {
        // Validate setting name
        if (billingSettings.getSettingName() == null || billingSettings.getSettingName().trim().isEmpty()) {
            throw new RuntimeException("Setting name is required");
        }

        // Check if setting name already exists
        Optional<BillingSettings> existingSettings = billingSettingsRepository
                .findBillingSettingsByName(companyId, billingSettings.getSettingName());

        if (existingSettings.isPresent()) {
            throw new RuntimeException("Billing settings with name '" + billingSettings.getSettingName() + "' already exists");
        }

        // Validate numeric values
        validateNumericValues(billingSettings);

        return billingSettingsRepository.createBillingSettings(companyId, billingSettings);
    }

    /**
     * Get all billing settings for a company
     */
    public List<BillingSettings> getAllBillingSettings(String companyId) {
        return billingSettingsRepository.findAllByCompanyId(companyId);
    }

    /**
     * Get billing settings by ID
     */
    public Optional<BillingSettings> getBillingSettingsById(String companyId, String settingsId) {
        return billingSettingsRepository.findBillingSettingsById(companyId, settingsId);
    }

    /**
     * Get billing settings by name
     */
    public Optional<BillingSettings> getBillingSettingsByName(String companyId, String settingName) {
        return billingSettingsRepository.findBillingSettingsByName(companyId, settingName);
    }

    /**
     * Get default billing settings (creates if not exists)
     */
    public BillingSettings getDefaultBillingSettings(String companyId) {
        return billingSettingsRepository.getDefaultSettings(companyId);
    }

    /**
     * Update billing settings completely
     */
    public BillingSettings updateBillingSettings(String companyId, String settingsId, BillingSettings updatedSettings) {
        // Check if settings exist
        getBillingSettingsById(companyId, settingsId)
                .orElseThrow(() -> new RuntimeException("Billing settings not found with ID: " + settingsId));

        // Check if new setting name conflicts with existing settings
        if (updatedSettings.getSettingName() != null && !updatedSettings.getSettingName().trim().isEmpty()) {
            Optional<BillingSettings> existingWithSameName = billingSettingsRepository
                    .findBillingSettingsByName(companyId, updatedSettings.getSettingName());

            if (existingWithSameName.isPresent() &&
                    !existingWithSameName.get().getId().equals(settingsId)) {
                throw new RuntimeException("Another billing settings already exists with name: " + updatedSettings.getSettingName());
            }
        }

        // Validate numeric values
        validateNumericValues(updatedSettings);

        return billingSettingsRepository.updateBillingSettings(companyId, settingsId, updatedSettings);
    }

    /**
     * Update billing settings by name
     */
    public BillingSettings updateBillingSettingsByName(String companyId, String settingName, BillingSettings updatedSettings) {
        BillingSettings existing = getBillingSettingsByName(companyId, settingName)
                .orElseThrow(() -> new RuntimeException("Billing settings not found with name: " + settingName));

        return updateBillingSettings(companyId, existing.getId(), updatedSettings);
    }

    /**
     * Patch update billing settings (partial update)
     */
    public BillingSettings patchBillingSettings(String companyId, String settingsId, BillingSettings partialUpdates) {
        // Check if settings exist
        getBillingSettingsById(companyId, settingsId)
                .orElseThrow(() -> new RuntimeException("Billing settings not found with ID: " + settingsId));

        // Validate numeric values if provided
        validateNumericValuesForPatch(partialUpdates);

        return billingSettingsRepository.patchBillingSettings(companyId, settingsId, partialUpdates);
    }

    /**
     * Patch update billing settings by name
     */
    public BillingSettings patchBillingSettingsByName(String companyId, String settingName, BillingSettings partialUpdates) {
        BillingSettings existing = getBillingSettingsByName(companyId, settingName)
                .orElseThrow(() -> new RuntimeException("Billing settings not found with name: " + settingName));

        return patchBillingSettings(companyId, existing.getId(), partialUpdates);
    }

    /**
     * Delete billing settings
     */
    public boolean deleteBillingSettings(String companyId, String settingsId) {
        // Prevent deletion of default settings
        BillingSettings settings = getBillingSettingsById(companyId, settingsId)
                .orElseThrow(() -> new RuntimeException("Billing settings not found with ID: " + settingsId));

        if ("Default".equals(settings.getSettingName())) {
            throw new RuntimeException("Cannot delete default billing settings");
        }

        return billingSettingsRepository.deleteBillingSettings(companyId, settingsId);
    }

    /**
     * Delete billing settings by name
     */
    public boolean deleteBillingSettingsByName(String companyId, String settingName) {
        if ("Default".equals(settingName)) {
            throw new RuntimeException("Cannot delete default billing settings");
        }

        BillingSettings existing = getBillingSettingsByName(companyId, settingName)
                .orElseThrow(() -> new RuntimeException("Billing settings not found with name: " + settingName));

        return deleteBillingSettings(companyId, existing.getId());
    }

    /**
     * Validate numeric values for full update
     */
    private void validateNumericValues(BillingSettings settings) {
        // Service charges
        if (settings.getServiceCharge1() < 0 || settings.getServiceCharge1() > 100) {
            throw new RuntimeException("Service Charge 1 must be between 0 and 100");
        }
        if (settings.getServiceCharge2() < 0 || settings.getServiceCharge2() > 100) {
            throw new RuntimeException("Service Charge 2 must be between 0 and 100");
        }
        if (settings.getServiceCharge3() < 0 || settings.getServiceCharge3() > 100) {
            throw new RuntimeException("Service Charge 3 must be between 0 and 100");
        }

        // Tax
        if (settings.getTaxAmount() < 0 || settings.getTaxAmount() > 100) {
            throw new RuntimeException("Tax amount must be between 0 and 100");
        }

        // Commissions
        if (settings.getSalesmanCommissionDineIn() < 0 || settings.getSalesmanCommissionDineIn() > 100) {
            throw new RuntimeException("Salesman commission (Dine-in) must be between 0 and 100");
        }
        if (settings.getSalesmanCommissionTakeaway() < 0 || settings.getSalesmanCommissionTakeaway() > 100) {
            throw new RuntimeException("Salesman commission (Takeaway) must be between 0 and 100");
        }
        if (settings.getSalesmanCommissionOnline() < 0 || settings.getSalesmanCommissionOnline() > 100) {
            throw new RuntimeException("Salesman commission (Online) must be between 0 and 100");
        }
        if (settings.getCaptainCommission() < 0 || settings.getCaptainCommission() > 100) {
            throw new RuntimeException("Captain commission must be between 0 and 100");
        }
    }

    /**
     * Validate numeric values for patch update
     */
    private void validateNumericValuesForPatch(BillingSettings settings) {
        if (settings.getServiceCharge1() > 0 && (settings.getServiceCharge1() < 0 || settings.getServiceCharge1() > 100)) {
            throw new RuntimeException("Service Charge 1 must be between 0 and 100");
        }
        if (settings.getServiceCharge2() > 0 && (settings.getServiceCharge2() < 0 || settings.getServiceCharge2() > 100)) {
            throw new RuntimeException("Service Charge 2 must be between 0 and 100");
        }
        if (settings.getServiceCharge3() > 0 && (settings.getServiceCharge3() < 0 || settings.getServiceCharge3() > 100)) {
            throw new RuntimeException("Service Charge 3 must be between 0 and 100");
        }
        if (settings.getTaxAmount() > 0 && (settings.getTaxAmount() < 0 || settings.getTaxAmount() > 100)) {
            throw new RuntimeException("Tax amount must be between 0 and 100");
        }
        if (settings.getSalesmanCommissionDineIn() >= 0 &&
                (settings.getSalesmanCommissionDineIn() < 0 || settings.getSalesmanCommissionDineIn() > 100)) {
            throw new RuntimeException("Salesman commission (Dine-in) must be between 0 and 100");
        }
        if (settings.getSalesmanCommissionTakeaway() >= 0 &&
                (settings.getSalesmanCommissionTakeaway() < 0 || settings.getSalesmanCommissionTakeaway() > 100)) {
            throw new RuntimeException("Salesman commission (Takeaway) must be between 0 and 100");
        }
        if (settings.getSalesmanCommissionOnline() >= 0 &&
                (settings.getSalesmanCommissionOnline() < 0 || settings.getSalesmanCommissionOnline() > 100)) {
            throw new RuntimeException("Salesman commission (Online) must be between 0 and 100");
        }
        if (settings.getCaptainCommission() >= 0 &&
                (settings.getCaptainCommission() < 0 || settings.getCaptainCommission() > 100)) {
            throw new RuntimeException("Captain commission must be between 0 and 100");
        }
    }
}