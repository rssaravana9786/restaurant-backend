package com.rs_invoice.demo.repository;

import com.mongodb.client.result.UpdateResult;
import com.rs_invoice.demo.model.BillingSettings;
import com.rs_invoice.demo.repository.BillingSettingsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class BillingSettingsImpl implements BillingSettingsRepository {

    @Autowired
    private MongoTemplate mongoTemplate;

    private static final String COLLECTION_NAME = "company";

    @Override
    public BillingSettings createBillingSettings(String companyId, BillingSettings billingSettings) {
        // Generate ID if not provided
        if (billingSettings.getId() == null || billingSettings.getId().isEmpty()) {
            billingSettings.setId(UUID.randomUUID().toString());
        }

        // Set timestamps
        long currentTime = System.currentTimeMillis();
        billingSettings.setCreatedAt(currentTime);
        billingSettings.setUpdatedAt(currentTime);
        billingSettings.setCompanyId(companyId);

        // Validate setting name uniqueness
        if (billingSettings.getSettingName() != null) {
            Optional<BillingSettings> existing = findBillingSettingsByName(companyId, billingSettings.getSettingName());
            if (existing.isPresent()) {
                throw new RuntimeException("Billing settings with name '" + billingSettings.getSettingName() + "' already exists");
            }
        }

        Query query = new Query(Criteria.where("_id").is(companyId));
        Update update = new Update().push("billingSettings", billingSettings);

        UpdateResult result = mongoTemplate.updateFirst(query, update, COLLECTION_NAME);

        if (result.getMatchedCount() == 0) {
            throw new RuntimeException("Company not found with ID: " + companyId);
        }

        return billingSettings;
    }

    @Override
    public Optional<BillingSettings> findBillingSettingsById(String companyId, String settingsId) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("billingSettings"),
                Aggregation.match(Criteria.where("billingSettings._id").is(settingsId)),
                Aggregation.replaceRoot("billingSettings")
        );

        List<BillingSettings> results = mongoTemplate.aggregate(aggregation, COLLECTION_NAME, BillingSettings.class)
                .getMappedResults();
        return results.stream().findFirst();
    }

    @Override
    public List<BillingSettings> findAllByCompanyId(String companyId) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("billingSettings"),
                Aggregation.replaceRoot("billingSettings")
        );

        return mongoTemplate.aggregate(aggregation, COLLECTION_NAME, BillingSettings.class)
                .getMappedResults();
    }

    @Override
    public Optional<BillingSettings> findBillingSettingsByName(String companyId, String settingName) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("billingSettings"),
                Aggregation.match(Criteria.where("billingSettings.settingName").is(settingName)),
                Aggregation.replaceRoot("billingSettings")
        );

        List<BillingSettings> results = mongoTemplate.aggregate(aggregation, COLLECTION_NAME, BillingSettings.class)
                .getMappedResults();
        return results.stream().findFirst();
    }

    @Override
    public BillingSettings updateBillingSettings(String companyId, String settingsId, BillingSettings updatedSettings) {
        // Verify the settings exist
        findBillingSettingsById(companyId, settingsId)
                .orElseThrow(() -> new RuntimeException("Billing settings not found with ID: " + settingsId));

        // Set the ID and update timestamp
        updatedSettings.setId(settingsId);
        updatedSettings.setCompanyId(companyId);
        updatedSettings.setUpdatedAt(System.currentTimeMillis());

        Query query = new Query(
                Criteria.where("_id").is(companyId)
                        .and("billingSettings._id").is(settingsId)
        );

        Update update = new Update()
                .set("billingSettings.$.settingName", updatedSettings.getSettingName())
                .set("billingSettings.$.description", updatedSettings.getDescription())

                // Display Settings
                .set("billingSettings.$.showSalesman", updatedSettings.isShowSalesman())
                .set("billingSettings.$.showTable", updatedSettings.isShowTable())
                .set("billingSettings.$.showMode", updatedSettings.isShowMode())
                .set("billingSettings.$.showCaptain", updatedSettings.isShowCaptain())
                .set("billingSettings.$.showPerson", updatedSettings.isShowPerson())
                .set("billingSettings.$.showServiceCharge1", updatedSettings.isShowServiceCharge1())
                .set("billingSettings.$.showServiceCharge2", updatedSettings.isShowServiceCharge2())
                .set("billingSettings.$.showServiceCharge3", updatedSettings.isShowServiceCharge3())
                .set("billingSettings.$.showTaxAmount", updatedSettings.isShowTaxAmount())
                .set("billingSettings.$.showDiscount", updatedSettings.isShowDiscount())
                .set("billingSettings.$.showReduction", updatedSettings.isShowReduction())
                .set("billingSettings.$.showRoundOff", updatedSettings.isShowRoundOff())
                .set("billingSettings.$.showRemarkColumn", updatedSettings.isShowRemarkColumn())
                .set("billingSettings.$.showAvailableStock", updatedSettings.isShowAvailableStock())
                .set("billingSettings.$.allowGroupwiseKOT", updatedSettings.isAllowGroupwiseKOT())
                .set("billingSettings.$.cashierSelectionDuringBilling", updatedSettings.isCashierSelectionDuringBilling())

                // Mode-wise rates
                .set("billingSettings.$.useDineInRate", updatedSettings.isUseDineInRate())
                .set("billingSettings.$.useTakeawayRate", updatedSettings.isUseTakeawayRate())
                .set("billingSettings.$.useOnlineOrderRate", updatedSettings.isUseOnlineOrderRate())
                .set("billingSettings.$.rateWithoutGST", updatedSettings.isRateWithoutGST())
                .set("billingSettings.$.rateIncludeGST", updatedSettings.isRateIncludeGST())

                // Service charges percentages
                .set("billingSettings.$.serviceCharge1", updatedSettings.getServiceCharge1())
                .set("billingSettings.$.serviceCharge2", updatedSettings.getServiceCharge2())
                .set("billingSettings.$.serviceCharge3", updatedSettings.getServiceCharge3())
                .set("billingSettings.$.serviceCharge1Inclusive", updatedSettings.isServiceCharge1Inclusive())
                .set("billingSettings.$.serviceCharge2Inclusive", updatedSettings.isServiceCharge2Inclusive())
                .set("billingSettings.$.serviceCharge3Inclusive", updatedSettings.isServiceCharge3Inclusive())

                // Tax settings
                .set("billingSettings.$.taxAmount", updatedSettings.getTaxAmount())
                .set("billingSettings.$.taxInclusive", updatedSettings.isTaxInclusive())

                // Commission settings
                .set("billingSettings.$.salesmanCommissionDineIn", updatedSettings.getSalesmanCommissionDineIn())
                .set("billingSettings.$.salesmanCommissionTakeaway", updatedSettings.getSalesmanCommissionTakeaway())
                .set("billingSettings.$.salesmanCommissionOnline", updatedSettings.getSalesmanCommissionOnline())
                .set("billingSettings.$.captainCommission", updatedSettings.getCaptainCommission())

                // Metadata
                .set("billingSettings.$.updatedAt", updatedSettings.getUpdatedAt())
                .set("billingSettings.$.updatedBy", updatedSettings.getUpdatedBy());

        UpdateResult result = mongoTemplate.updateFirst(query, update, COLLECTION_NAME);

        if (result.getMatchedCount() == 0) {
            throw new RuntimeException("Billing settings not found for update");
        }

        return updatedSettings;
    }

    @Override
    public BillingSettings patchBillingSettings(String companyId, String settingsId, BillingSettings partialUpdates) {
        BillingSettings existing = findBillingSettingsById(companyId, settingsId)
                .orElseThrow(() -> new RuntimeException("Billing settings not found with ID: " + settingsId));

        Query query = new Query(
                Criteria.where("_id").is(companyId)
                        .and("billingSettings._id").is(settingsId)
        );

        Update update = new Update();
        boolean hasUpdates = false;

        // Apply partial updates only for non-null fields
        if (partialUpdates.getSettingName() != null) {
            // Check uniqueness
            Optional<BillingSettings> existingWithSameName = findBillingSettingsByName(companyId, partialUpdates.getSettingName());
            if (existingWithSameName.isPresent() && !existingWithSameName.get().getId().equals(settingsId)) {
                throw new RuntimeException("Another billing settings already exists with name: " + partialUpdates.getSettingName());
            }
            update.set("billingSettings.$.settingName", partialUpdates.getSettingName());
            hasUpdates = true;
        }

        if (partialUpdates.getDescription() != null) {
            update.set("billingSettings.$.description", partialUpdates.getDescription());
            hasUpdates = true;
        }

        // Display Settings - Boolean fields
        hasUpdates |= updateBooleanField(update, "billingSettings.$.showSalesman",
                partialUpdates.isShowSalesman(), existing.isShowSalesman());
        hasUpdates |= updateBooleanField(update, "billingSettings.$.showTable",
                partialUpdates.isShowTable(), existing.isShowTable());
        hasUpdates |= updateBooleanField(update, "billingSettings.$.showMode",
                partialUpdates.isShowMode(), existing.isShowMode());
        hasUpdates |= updateBooleanField(update, "billingSettings.$.showCaptain",
                partialUpdates.isShowCaptain(), existing.isShowCaptain());
        hasUpdates |= updateBooleanField(update, "billingSettings.$.showPerson",
                partialUpdates.isShowPerson(), existing.isShowPerson());
        hasUpdates |= updateBooleanField(update, "billingSettings.$.showServiceCharge1",
                partialUpdates.isShowServiceCharge1(), existing.isShowServiceCharge1());
        hasUpdates |= updateBooleanField(update, "billingSettings.$.showServiceCharge2",
                partialUpdates.isShowServiceCharge2(), existing.isShowServiceCharge2());
        hasUpdates |= updateBooleanField(update, "billingSettings.$.showServiceCharge3",
                partialUpdates.isShowServiceCharge3(), existing.isShowServiceCharge3());
        hasUpdates |= updateBooleanField(update, "billingSettings.$.showTaxAmount",
                partialUpdates.isShowTaxAmount(), existing.isShowTaxAmount());
        hasUpdates |= updateBooleanField(update, "billingSettings.$.showDiscount",
                partialUpdates.isShowDiscount(), existing.isShowDiscount());
        hasUpdates |= updateBooleanField(update, "billingSettings.$.showReduction",
                partialUpdates.isShowReduction(), existing.isShowReduction());
        hasUpdates |= updateBooleanField(update, "billingSettings.$.showRoundOff",
                partialUpdates.isShowRoundOff(), existing.isShowRoundOff());
        hasUpdates |= updateBooleanField(update, "billingSettings.$.showRemarkColumn",
                partialUpdates.isShowRemarkColumn(), existing.isShowRemarkColumn());
        hasUpdates |= updateBooleanField(update, "billingSettings.$.showAvailableStock",
                partialUpdates.isShowAvailableStock(), existing.isShowAvailableStock());
        hasUpdates |= updateBooleanField(update, "billingSettings.$.allowGroupwiseKOT",
                partialUpdates.isAllowGroupwiseKOT(), existing.isAllowGroupwiseKOT());
        hasUpdates |= updateBooleanField(update, "billingSettings.$.cashierSelectionDuringBilling",
                partialUpdates.isCashierSelectionDuringBilling(), existing.isCashierSelectionDuringBilling());

        // Mode-wise rates
        hasUpdates |= updateBooleanField(update, "billingSettings.$.useDineInRate",
                partialUpdates.isUseDineInRate(), existing.isUseDineInRate());
        hasUpdates |= updateBooleanField(update, "billingSettings.$.useTakeawayRate",
                partialUpdates.isUseTakeawayRate(), existing.isUseTakeawayRate());
        hasUpdates |= updateBooleanField(update, "billingSettings.$.useOnlineOrderRate",
                partialUpdates.isUseOnlineOrderRate(), existing.isUseOnlineOrderRate());
        hasUpdates |= updateBooleanField(update, "billingSettings.$.rateWithoutGST",
                partialUpdates.isRateWithoutGST(), existing.isRateWithoutGST());
        hasUpdates |= updateBooleanField(update, "billingSettings.$.rateIncludeGST",
                partialUpdates.isRateIncludeGST(), existing.isRateIncludeGST());

        // Double fields - check if they are provided and different
        if (partialUpdates.getServiceCharge1() > 0 &&
                Double.compare(partialUpdates.getServiceCharge1(), existing.getServiceCharge1()) != 0) {
            update.set("billingSettings.$.serviceCharge1", partialUpdates.getServiceCharge1());
            hasUpdates = true;
        }

        if (partialUpdates.getServiceCharge2() > 0 &&
                Double.compare(partialUpdates.getServiceCharge2(), existing.getServiceCharge2()) != 0) {
            update.set("billingSettings.$.serviceCharge2", partialUpdates.getServiceCharge2());
            hasUpdates = true;
        }

        if (partialUpdates.getServiceCharge3() > 0 &&
                Double.compare(partialUpdates.getServiceCharge3(), existing.getServiceCharge3()) != 0) {
            update.set("billingSettings.$.serviceCharge3", partialUpdates.getServiceCharge3());
            hasUpdates = true;
        }

        // Service charge inclusive flags
        hasUpdates |= updateBooleanField(update, "billingSettings.$.serviceCharge1Inclusive",
                partialUpdates.isServiceCharge1Inclusive(), existing.isServiceCharge1Inclusive());
        hasUpdates |= updateBooleanField(update, "billingSettings.$.serviceCharge2Inclusive",
                partialUpdates.isServiceCharge2Inclusive(), existing.isServiceCharge2Inclusive());
        hasUpdates |= updateBooleanField(update, "billingSettings.$.serviceCharge3Inclusive",
                partialUpdates.isServiceCharge3Inclusive(), existing.isServiceCharge3Inclusive());

        // Tax settings
        if (partialUpdates.getTaxAmount() > 0 &&
                Double.compare(partialUpdates.getTaxAmount(), existing.getTaxAmount()) != 0) {
            update.set("billingSettings.$.taxAmount", partialUpdates.getTaxAmount());
            hasUpdates = true;
        }
        hasUpdates |= updateBooleanField(update, "billingSettings.$.taxInclusive",
                partialUpdates.isTaxInclusive(), existing.isTaxInclusive());

        // Commission settings
        if (partialUpdates.getSalesmanCommissionDineIn() >= 0 &&
                Double.compare(partialUpdates.getSalesmanCommissionDineIn(), existing.getSalesmanCommissionDineIn()) != 0) {
            update.set("billingSettings.$.salesmanCommissionDineIn", partialUpdates.getSalesmanCommissionDineIn());
            hasUpdates = true;
        }

        if (partialUpdates.getSalesmanCommissionTakeaway() >= 0 &&
                Double.compare(partialUpdates.getSalesmanCommissionTakeaway(), existing.getSalesmanCommissionTakeaway()) != 0) {
            update.set("billingSettings.$.salesmanCommissionTakeaway", partialUpdates.getSalesmanCommissionTakeaway());
            hasUpdates = true;
        }

        if (partialUpdates.getSalesmanCommissionOnline() >= 0 &&
                Double.compare(partialUpdates.getSalesmanCommissionOnline(), existing.getSalesmanCommissionOnline()) != 0) {
            update.set("billingSettings.$.salesmanCommissionOnline", partialUpdates.getSalesmanCommissionOnline());
            hasUpdates = true;
        }

        if (partialUpdates.getCaptainCommission() >= 0 &&
                Double.compare(partialUpdates.getCaptainCommission(), existing.getCaptainCommission()) != 0) {
            update.set("billingSettings.$.captainCommission", partialUpdates.getCaptainCommission());
            hasUpdates = true;
        }

        // Update timestamp if any changes
        if (hasUpdates) {
            update.set("billingSettings.$.updatedAt", System.currentTimeMillis());
            if (partialUpdates.getUpdatedBy() != null) {
                update.set("billingSettings.$.updatedBy", partialUpdates.getUpdatedBy());
            }

            UpdateResult result = mongoTemplate.updateFirst(query, update, COLLECTION_NAME);

            if (result.getMatchedCount() == 0) {
                throw new RuntimeException("Billing settings not found for patch update");
            }
        }

        // Return updated settings
        return findBillingSettingsById(companyId, settingsId)
                .orElseThrow(() -> new RuntimeException("Failed to retrieve updated billing settings"));
    }

    private boolean updateBooleanField(Update update, String fieldPath, boolean newValue, boolean currentValue) {
        if (newValue != currentValue) {
            update.set(fieldPath, newValue);
            return true;
        }
        return false;
    }

    @Override
    public boolean deleteBillingSettings(String companyId, String settingsId) {
        Query query = new Query(Criteria.where("_id").is(companyId));
        Update update = new Update().pull("billingSettings", new org.bson.Document("_id", settingsId));

        UpdateResult result = mongoTemplate.updateFirst(query, update, COLLECTION_NAME);
        return result.getModifiedCount() > 0;
    }

    @Override
    public BillingSettings getDefaultSettings(String companyId) {
        // Try to find default settings
        Optional<BillingSettings> defaultSettings = findBillingSettingsByName(companyId, "Default");

        if (defaultSettings.isPresent()) {
            return defaultSettings.get();
        }

        // Create default settings if not exists
        BillingSettings settings = new BillingSettings();
        settings.setId(UUID.randomUUID().toString());
        settings.setCompanyId(companyId);
        settings.setSettingName("Default");
        settings.setDescription("Default billing settings");

        long currentTime = System.currentTimeMillis();
        settings.setCreatedAt(currentTime);
        settings.setUpdatedAt(currentTime);

        return createBillingSettings(companyId, settings);
    }
}