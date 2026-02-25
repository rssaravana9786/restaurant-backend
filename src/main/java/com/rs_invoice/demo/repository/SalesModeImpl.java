package com.rs_invoice.demo.repository;

import com.mongodb.client.result.UpdateResult;
import com.rs_invoice.demo.model.SalesMode;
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
public class SalesModeImpl implements SalesModeRepo {

    @Autowired
    private MongoTemplate mongoTemplate;

    @Override
    public SalesMode createSalesMode(String companyId, SalesMode salesMode) {
        // Generate ID if not provided
        if (salesMode.getId() == null || salesMode.getId().isEmpty()) {
            salesMode.setId(UUID.randomUUID().toString());
        }

        Query query = new Query(
                Criteria.where("_id").is(companyId)
        );

        Update update = new Update()
                .push("salesModes", salesMode);

        UpdateResult result = mongoTemplate.updateFirst(
                query,
                update,
                "company"
        );

        if (result.getMatchedCount() == 0) {
            throw new RuntimeException("Company not found with ID: " + companyId);
        }

        return salesMode;
    }

    @Override
    public List<SalesMode> findAllByCompanyId(String companyId) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("salesModes"),
                Aggregation.replaceRoot("salesModes")
        );

        return mongoTemplate.aggregate(aggregation, "company", SalesMode.class).getMappedResults();
    }

    @Override
    public Optional<SalesMode> findSalesModeByNameOnCompany(String companyId, String name) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("salesModes"),
                Aggregation.match(Criteria.where("salesModes.name").is(name)),
                Aggregation.replaceRoot("salesModes")
        );

        List<SalesMode> results = mongoTemplate.aggregate(aggregation, "company", SalesMode.class).getMappedResults();
        return results.stream().findFirst();
    }

    @Override
    public Optional<SalesMode> findSalesModeByIdOnCompany(String companyId, String salesModeId) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("salesModes"),
                Aggregation.match(Criteria.where("salesModes._id").is(salesModeId)),
                Aggregation.replaceRoot("salesModes")
        );

        List<SalesMode> results = mongoTemplate.aggregate(aggregation, "company", SalesMode.class).getMappedResults();
        return results.stream().findFirst();
    }

    @Override
    public SalesMode updateSalesMode(String companyId, String salesModeId, SalesMode updatedSalesMode) {
        // First verify the sales mode exists
        findSalesModeByIdOnCompany(companyId, salesModeId)
                .orElseThrow(() -> new RuntimeException("Sales mode not found with ID: " + salesModeId));

        // Set the ID for the updated sales mode
        updatedSalesMode.setId(salesModeId);

        Query query = new Query(
                Criteria.where("_id").is(companyId)
                        .and("salesModes._id").is(salesModeId)
        );

        Update update = new Update()
                .set("salesModes.$.name", updatedSalesMode.getName())
                .set("salesModes.$.taxPercentage", updatedSalesMode.getTaxPercentage());

        UpdateResult result = mongoTemplate.updateFirst(
                query,
                update,
                "company"
        );

        if (result.getMatchedCount() == 0) {
            throw new RuntimeException("Sales mode not found for update");
        }

        return updatedSalesMode;
    }

    @Override
    public boolean deleteSalesMode(String companyId, String salesModeId) {
        Query query = new Query(
                Criteria.where("_id").is(companyId)
        );

        Update update = new Update()
                .pull("salesModes", new org.bson.Document("_id", salesModeId));

        UpdateResult result = mongoTemplate.updateFirst(
                query,
                update,
                "company"
        );

        return result.getModifiedCount() > 0;
    }

    @Override
    public void bulkInsert(String companyId, List<SalesMode> salesModes) {
        // Generate IDs for sales modes without IDs
        salesModes.forEach(salesMode -> {
            if (salesMode.getId() == null || salesMode.getId().isEmpty()) {
                salesMode.setId(UUID.randomUUID().toString());
            }
        });

        Query query = new Query(
                Criteria.where("_id").is(companyId)
        );

        Update update = new Update()
                .push("salesModes")
                .each(salesModes.toArray());

        UpdateResult result = mongoTemplate.updateFirst(
                query,
                update,
                "company"
        );

        if (result.getMatchedCount() == 0) {
            throw new RuntimeException("Company not found with ID: " + companyId);
        }
    }

    @Override
    public List<SalesMode> findActiveSalesModesByCompanyId(String companyId) {
        return findAllByCompanyId(companyId);
    }

    @Override
    public boolean toggleSalesModeStatus(String companyId, String salesModeId, boolean active) {
        // SalesMode model doesn't have active field, so this is a placeholder
        // You might want to add an active field to the model
        return true;
    }

    // Additional helper methods

    public List<SalesMode> findSalesModesByTaxRange(String companyId, double minTax, double maxTax) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("salesModes"),
                Aggregation.match(Criteria.where("salesModes.taxPercentage")
                        .gte(minTax).lte(maxTax)),
                Aggregation.replaceRoot("salesModes")
        );

        return mongoTemplate.aggregate(aggregation, "company", SalesMode.class).getMappedResults();
    }

    public long countSalesModesByCompanyId(String companyId) {
        Query query = new Query(
                Criteria.where("_id").is(companyId)
        );

        query.fields().include("salesModes");

        var company = mongoTemplate.findOne(query, com.rs_invoice.demo.model.Company.class, "company");
        return company != null && company.getSalesModes() != null ? company.getSalesModes().size() : 0;
    }
}