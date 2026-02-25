package com.rs_invoice.demo.service;

import com.rs_invoice.demo.model.DisplaySettings;
import com.rs_invoice.demo.repository.DisplaySettingsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class DisplaySettingsService {

    @Autowired
    private DisplaySettingsRepository displaySettingsRepository;

    /**
     * Create or update display settings for a company
     */
    public DisplaySettings createOrUpdateDisplaySettings(String companyId, DisplaySettings displaySettings) {
        validateDisplaySettings(displaySettings);
        return displaySettingsRepository.createOrUpdateDisplaySettings(companyId, displaySettings);
    }

    /**
     * Get display settings for a company
     */
    public Optional<DisplaySettings> getDisplaySettings(String companyId) {
        return displaySettingsRepository.getDisplaySettings(companyId);
    }

    /**
     * Get display settings with defaults if not found
     */
    public DisplaySettings getDisplaySettingsWithDefaults(String companyId) {
        return displaySettingsRepository.getDisplaySettings(companyId)
                .orElse(new DisplaySettings());
    }

    /**
     * Update display settings (full update)
     */
    public DisplaySettings updateDisplaySettings(String companyId, DisplaySettings displaySettings) {
        validateDisplaySettings(displaySettings);
        return displaySettingsRepository.updateDisplaySettings(companyId, displaySettings);
    }

    /**
     * Patch update display settings (partial update)
     */
    public DisplaySettings patchDisplaySettings(String companyId, DisplaySettings partialUpdates) {
        validatePartialUpdates(partialUpdates);
        return displaySettingsRepository.patchDisplaySettings(companyId, partialUpdates);
    }

    /**
     * Delete display settings
     */
    public boolean deleteDisplaySettings(String companyId) {
        return displaySettingsRepository.deleteDisplaySettings(companyId);
    }

    /**
     * Reset display settings to defaults
     */
    public DisplaySettings resetToDefaults(String companyId) {
        DisplaySettings defaults = new DisplaySettings();
        return displaySettingsRepository.createOrUpdateDisplaySettings(companyId, defaults);
    }

    /**
     * Validate display settings values
     */
    private void validateDisplaySettings(DisplaySettings settings) {
        // Font size validation
        if (settings.getFontSize() < 8 || settings.getFontSize() > 72) {
            throw new RuntimeException("Font size must be between 8 and 72");
        }

        // Button size validation
        if (settings.getButtonSize() < 24 || settings.getButtonSize() > 96) {
            throw new RuntimeException("Button size must be between 24 and 96");
        }

        // Card height validation
        if (settings.getItemCardHeight() < 40 || settings.getItemCardHeight() > 200) {
            throw new RuntimeException("Item card height must be between 40 and 200");
        }

        // Category card width validation
        if (settings.getCategoryCardWidth() < 60 || settings.getCategoryCardWidth() > 300) {
            throw new RuntimeException("Category card width must be between 60 and 300");
        }

        // Padding validation
        if (settings.getPaddingSize() < 0 || settings.getPaddingSize() > 50) {
            throw new RuntimeException("Padding size must be between 0 and 50");
        }

        // Border radius validation
        if (settings.getBorderRadius() < 0 || settings.getBorderRadius() > 50) {
            throw new RuntimeException("Border radius must be between 0 and 50");
        }

        // Bill dimensions validation
        if (settings.getBillWidth() < 200 || settings.getBillWidth() > 800) {
            throw new RuntimeException("Bill width must be between 200 and 800");
        }
        if (settings.getBillHeight() < 300 || settings.getBillHeight() > 1200) {
            throw new RuntimeException("Bill height must be between 300 and 1200");
        }

        // Round off validation
        if (settings.getRoundOffValue() < 0 || settings.getRoundOffValue() > 10) {
            throw new RuntimeException("Round off value must be between 0 and 10");
        }

        // Start numbers validation
        if (settings.getBillStartNumber() < 1) {
            throw new RuntimeException("Bill start number must be at least 1");
        }
        if (settings.getKotStartNumber() < 1) {
            throw new RuntimeException("KOT start number must be at least 1");
        }
    }

    /**
     * Validate partial updates
     */
    private void validatePartialUpdates(DisplaySettings settings) {
        if (settings.getFontSize() > 0 && (settings.getFontSize() < 8 || settings.getFontSize() > 72)) {
            throw new RuntimeException("Font size must be between 8 and 72");
        }
        if (settings.getButtonSize() > 0 && (settings.getButtonSize() < 24 || settings.getButtonSize() > 96)) {
            throw new RuntimeException("Button size must be between 24 and 96");
        }
        if (settings.getItemCardHeight() > 0 && (settings.getItemCardHeight() < 40 || settings.getItemCardHeight() > 200)) {
            throw new RuntimeException("Item card height must be between 40 and 200");
        }
        if (settings.getCategoryCardWidth() > 0 && (settings.getCategoryCardWidth() < 60 || settings.getCategoryCardWidth() > 300)) {
            throw new RuntimeException("Category card width must be between 60 and 300");
        }
        if (settings.getPaddingSize() > 0 && (settings.getPaddingSize() < 0 || settings.getPaddingSize() > 50)) {
            throw new RuntimeException("Padding size must be between 0 and 50");
        }
        if (settings.getBorderRadius() > 0 && (settings.getBorderRadius() < 0 || settings.getBorderRadius() > 50)) {
            throw new RuntimeException("Border radius must be between 0 and 50");
        }
        if (settings.getBillWidth() > 0 && (settings.getBillWidth() < 200 || settings.getBillWidth() > 800)) {
            throw new RuntimeException("Bill width must be between 200 and 800");
        }
        if (settings.getBillHeight() > 0 && (settings.getBillHeight() < 300 || settings.getBillHeight() > 1200)) {
            throw new RuntimeException("Bill height must be between 300 and 1200");
        }
        if (settings.getRoundOffValue() > 0 && (settings.getRoundOffValue() < 0 || settings.getRoundOffValue() > 10)) {
            throw new RuntimeException("Round off value must be between 0 and 10");
        }
        if (settings.getBillStartNumber() > 0 && settings.getBillStartNumber() < 1) {
            throw new RuntimeException("Bill start number must be at least 1");
        }
        if (settings.getKotStartNumber() > 0 && settings.getKotStartNumber() < 1) {
            throw new RuntimeException("KOT start number must be at least 1");
        }
    }
}