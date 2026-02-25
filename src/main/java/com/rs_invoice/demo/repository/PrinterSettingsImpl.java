package com.rs_invoice.demo.repository;

import com.mongodb.client.result.UpdateResult;
import com.rs_invoice.demo.model.Company;
import com.rs_invoice.demo.model.PrinterSettings;
import com.rs_invoice.demo.repository.PrinterSettingsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public class PrinterSettingsImpl implements PrinterSettingsRepository {

    @Autowired
    private MongoTemplate mongoTemplate;

    private static final String COLLECTION_NAME = "company";

    @Override
    public PrinterSettings createOrUpdatePrinterSettings(String companyId, PrinterSettings printerSettings) {
        Query query = new Query(Criteria.where("_id").is(companyId));

        // Check if company exists
        boolean companyExists = mongoTemplate.exists(query, COLLECTION_NAME);

        if (!companyExists) {
            throw new RuntimeException("Company not found with ID: " + companyId);
        }

        Update update = new Update().set("printerSettings", printerSettings);

        UpdateResult result = mongoTemplate.updateFirst(query, update, COLLECTION_NAME);

        if (result.getMatchedCount() == 0) {
            throw new RuntimeException("Failed to update printer settings");
        }

        return printerSettings;
    }

    @Override
    public Optional<PrinterSettings> getPrinterSettings(String companyId) {
        Query query = new Query(Criteria.where("_id").is(companyId));
        query.fields().include("printerSettings");

        Company company = mongoTemplate.findOne(query, Company.class, COLLECTION_NAME);

        if (company != null && company.getPrinterSettings() != null) {
            return Optional.of(company.getPrinterSettings());
        }

        return Optional.empty();
    }

    @Override
    public PrinterSettings updatePrinterSettings(String companyId, PrinterSettings printerSettings) {
        return createOrUpdatePrinterSettings(companyId, printerSettings);
    }

    @Override
    public PrinterSettings patchPrinterSettings(String companyId, PrinterSettings partialUpdates) {
        // First get existing settings
        PrinterSettings existing = getPrinterSettings(companyId)
                .orElse(new PrinterSettings()); // Use defaults if not exists

        // Apply partial updates
        if (partialUpdates.getSalesPrinterName() != null) {
            existing.setSalesPrinterName(partialUpdates.getSalesPrinterName());
        }
        if (partialUpdates.getKotPrinterName() != null) {
            existing.setKotPrinterName(partialUpdates.getKotPrinterName());
        }
        if (partialUpdates.getBillTemplate() != null) {
            existing.setBillTemplate(partialUpdates.getBillTemplate());
        }
        if (partialUpdates.getKotTemplate() != null) {
            existing.setKotTemplate(partialUpdates.getKotTemplate());
        }
        if (partialUpdates.getPaperWidth() > 0) {
            existing.setPaperWidth(partialUpdates.getPaperWidth());
        }
        if (partialUpdates.getPrintDPI() > 0) {
            existing.setPrintDPI(partialUpdates.getPrintDPI());
        }
        if (partialUpdates.getCopies() > 0) {
            existing.setCopies(partialUpdates.getCopies());
        }

        // Boolean fields
        existing.setPrintBill(partialUpdates.isPrintBill());
        existing.setPrintKOT(partialUpdates.isPrintKOT());
        existing.setPrintSummary(partialUpdates.isPrintSummary());

        return createOrUpdatePrinterSettings(companyId, existing);
    }

    @Override
    public boolean deletePrinterSettings(String companyId) {
        Query query = new Query(Criteria.where("_id").is(companyId));
        Update update = new Update().unset("printerSettings");

        UpdateResult result = mongoTemplate.updateFirst(query, update, COLLECTION_NAME);

        return result.getModifiedCount() > 0;
    }
}