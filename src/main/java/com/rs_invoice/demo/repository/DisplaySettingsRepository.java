package com.rs_invoice.demo.repository;

import com.rs_invoice.demo.model.DisplaySettings;
import java.util.Optional;

public interface DisplaySettingsRepository {
    DisplaySettings createOrUpdateDisplaySettings(String companyId, DisplaySettings displaySettings);
    Optional<DisplaySettings> getDisplaySettings(String companyId);
    DisplaySettings updateDisplaySettings(String companyId, DisplaySettings displaySettings);
    DisplaySettings patchDisplaySettings(String companyId, DisplaySettings partialUpdates);
    boolean deleteDisplaySettings(String companyId);
}