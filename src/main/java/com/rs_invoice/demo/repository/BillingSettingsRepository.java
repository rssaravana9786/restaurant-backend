package com.rs_invoice.demo.repository;

import com.rs_invoice.demo.model.BillingSettings;
import java.util.List;
import java.util.Optional;

public interface BillingSettingsRepository {
    BillingSettings createBillingSettings(String companyId, BillingSettings billingSettings);
    Optional<BillingSettings> findBillingSettingsById(String companyId, String settingsId);
    List<BillingSettings> findAllByCompanyId(String companyId);
    Optional<BillingSettings> findBillingSettingsByName(String companyId, String settingName);
    BillingSettings updateBillingSettings(String companyId, String settingsId, BillingSettings billingSettings);
    BillingSettings patchBillingSettings(String companyId, String settingsId, BillingSettings partialUpdates);
    boolean deleteBillingSettings(String companyId, String settingsId);
    BillingSettings getDefaultSettings(String companyId);
}