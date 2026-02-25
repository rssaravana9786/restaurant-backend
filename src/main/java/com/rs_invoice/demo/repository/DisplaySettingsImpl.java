package com.rs_invoice.demo.repository;

import com.mongodb.client.result.UpdateResult;
import com.rs_invoice.demo.model.Company;
import com.rs_invoice.demo.model.DisplaySettings;
import com.rs_invoice.demo.repository.DisplaySettingsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class DisplaySettingsImpl implements DisplaySettingsRepository {

    @Autowired
    private MongoTemplate mongoTemplate;

    private static final String COLLECTION_NAME = "company";

    @Override
    public DisplaySettings createOrUpdateDisplaySettings(String companyId, DisplaySettings displaySettings) {
        Query query = new Query(Criteria.where("_id").is(companyId));

        // Check if company exists
        boolean companyExists = mongoTemplate.exists(query, COLLECTION_NAME);

        if (!companyExists) {
            throw new RuntimeException("Company not found with ID: " + companyId);
        }

        Update update = new Update().set("displaySettings", displaySettings);

        UpdateResult result = mongoTemplate.updateFirst(query, update, COLLECTION_NAME);

        if (result.getMatchedCount() == 0) {
            throw new RuntimeException("Failed to update display settings");
        }

        return displaySettings;
    }

    @Override
    public Optional<DisplaySettings> getDisplaySettings(String companyId) {
        Query query = new Query(Criteria.where("_id").is(companyId));
        query.fields().include("displaySettings");

        Company company = mongoTemplate.findOne(query, Company.class, COLLECTION_NAME);

        if (company != null && company.getDisplaySettings() != null) {
            return Optional.of((DisplaySettings) company.getDisplaySettings());
        }

        return Optional.empty();
    }

    @Override
    public DisplaySettings updateDisplaySettings(String companyId, DisplaySettings displaySettings) {
        return createOrUpdateDisplaySettings(companyId, displaySettings);
    }

    @Override
    public DisplaySettings patchDisplaySettings(String companyId, DisplaySettings partialUpdates) {
        // First get existing settings
        DisplaySettings existing = getDisplaySettings(companyId)
                .orElse(new DisplaySettings()); // Use defaults if not exists

        // Apply partial updates
        if (partialUpdates.getFontSize() > 0) {
            existing.setFontSize(partialUpdates.getFontSize());
        }
        if (partialUpdates.getButtonSize() > 0) {
            existing.setButtonSize(partialUpdates.getButtonSize());
        }
        if (partialUpdates.getItemCardHeight() > 0) {
            existing.setItemCardHeight(partialUpdates.getItemCardHeight());
        }
        if (partialUpdates.getCategoryCardWidth() > 0) {
            existing.setCategoryCardWidth(partialUpdates.getCategoryCardWidth());
        }
        if (partialUpdates.getPaddingSize() > 0) {
            existing.setPaddingSize(partialUpdates.getPaddingSize());
        }
        if (partialUpdates.getBorderRadius() > 0) {
            existing.setBorderRadius(partialUpdates.getBorderRadius());
        }
        if (partialUpdates.getBillWidth() > 0) {
            existing.setBillWidth(partialUpdates.getBillWidth());
        }
        if (partialUpdates.getBillHeight() > 0) {
            existing.setBillHeight(partialUpdates.getBillHeight());
        }

        // Boolean fields
        existing.setEnableRoundOff(partialUpdates.isEnableRoundOff());
        existing.setResetBillDaily(partialUpdates.isResetBillDaily());
        existing.setSeparateKOTSeries(partialUpdates.isSeparateKOTSeries());

        // Round off settings
        if (partialUpdates.getRoundOffValue() > 0) {
            existing.setRoundOffValue(partialUpdates.getRoundOffValue());
        }
        if (partialUpdates.getRoundOffType() != null) {
            existing.setRoundOffType(partialUpdates.getRoundOffType());
        }

        // Bill number settings
        if (partialUpdates.getBillNumberMode() != null) {
            existing.setBillNumberMode(partialUpdates.getBillNumberMode());
        }
        if (partialUpdates.getBillStartNumber() > 0) {
            existing.setBillStartNumber(partialUpdates.getBillStartNumber());
        }
        if (partialUpdates.getKotStartNumber() > 0) {
            existing.setKotStartNumber(partialUpdates.getKotStartNumber());
        }

        return createOrUpdateDisplaySettings(companyId, existing);
    }

    @Override
    public boolean deleteDisplaySettings(String companyId) {
        Query query = new Query(Criteria.where("_id").is(companyId));
        Update update = new Update().unset("displaySettings");

        UpdateResult result = mongoTemplate.updateFirst(query, update, COLLECTION_NAME);

        return result.getModifiedCount() > 0;
    }
}