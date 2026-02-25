package com.rs_invoice.demo.repository;

import com.mongodb.client.result.UpdateResult;
import com.rs_invoice.demo.model.Salesmans;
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
public class SalesmansImpl implements SalesmansRepo {

    @Autowired
    private MongoTemplate mongoTemplate;

    @Override
    public Salesmans createSalesman(String companyId, Salesmans salesman) {
        // Generate ID if not provided
        if (salesman.getId() == null || salesman.getId().isEmpty()) {
            salesman.setId(UUID.randomUUID().toString());
        }

        Query query = new Query(
                Criteria.where("_id").is(companyId)
        );

        Update update = new Update()
                .push("salesmans", salesman);

        UpdateResult result = mongoTemplate.updateFirst(
                query,
                update,
                "company"
        );

        if (result.getMatchedCount() == 0) {
            throw new RuntimeException("Company not found with ID: " + companyId);
        }

        return salesman;
    }

    @Override
    public List<Salesmans> findAllByCompanyId(String companyId) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("salesmans"),
                Aggregation.replaceRoot("salesmans")
        );

        return mongoTemplate.aggregate(aggregation, "company", Salesmans.class).getMappedResults();
    }

    @Override
    public Optional<Salesmans> findSalesmanByNameOnCompany(String companyId, String name) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("salesmans"),
                Aggregation.match(Criteria.where("salesmans.name").is(name)),
                Aggregation.replaceRoot("salesmans")
        );

        List<Salesmans> results = mongoTemplate.aggregate(aggregation, "company", Salesmans.class).getMappedResults();
        return results.stream().findFirst();
    }

    @Override
    public Optional<Salesmans> findSalesmanByIdOnCompany(String companyId, String salesmanId) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("salesmans"),
                Aggregation.match(Criteria.where("salesmans._id").is(salesmanId)),
                Aggregation.replaceRoot("salesmans")
        );

        List<Salesmans> results = mongoTemplate.aggregate(aggregation, "company", Salesmans.class).getMappedResults();
        return results.stream().findFirst();
    }

    @Override
    public Optional<Salesmans> findSalesmanByPhoneOnCompany(String companyId, String phone) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("salesmans"),
                Aggregation.match(Criteria.where("salesmans.phone").is(phone)),
                Aggregation.replaceRoot("salesmans")
        );

        List<Salesmans> results = mongoTemplate.aggregate(aggregation, "company", Salesmans.class).getMappedResults();
        return results.stream().findFirst();
    }

    @Override
    public Optional<Salesmans> findSalesmanByEmailOnCompany(String companyId, String email) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("salesmans"),
                Aggregation.match(Criteria.where("salesmans.email").is(email)),
                Aggregation.replaceRoot("salesmans")
        );

        List<Salesmans> results = mongoTemplate.aggregate(aggregation, "company", Salesmans.class).getMappedResults();
        return results.stream().findFirst();
    }

    @Override
    public Salesmans updateSalesman(String companyId, String salesmanId, Salesmans updatedSalesman) {
        // First verify the salesman exists
        findSalesmanByIdOnCompany(companyId, salesmanId)
                .orElseThrow(() -> new RuntimeException("Salesman not found with ID: " + salesmanId));

        // Set the ID for the updated salesman
        updatedSalesman.setId(salesmanId);

        Query query = new Query(
                Criteria.where("_id").is(companyId)
                        .and("salesmans._id").is(salesmanId)
        );

        Update update = new Update()
                .set("salesmans.$.name", updatedSalesman.getName())
                .set("salesmans.$.phone", updatedSalesman.getPhone())
                .set("salesmans.$.email", updatedSalesman.getEmail())
                .set("salesmans.$.commissionPercentage", updatedSalesman.getCommissionPercentage());

        UpdateResult result = mongoTemplate.updateFirst(
                query,
                update,
                "company"
        );

        if (result.getMatchedCount() == 0) {
            throw new RuntimeException("Salesman not found for update");
        }

        return updatedSalesman;
    }

    @Override
    public boolean deleteSalesman(String companyId, String salesmanId) {
        Query query = new Query(
                Criteria.where("_id").is(companyId)
        );

        Update update = new Update()
                .pull("salesmans", new org.bson.Document("_id", salesmanId));

        UpdateResult result = mongoTemplate.updateFirst(
                query,
                update,
                "company"
        );

        return result.getModifiedCount() > 0;
    }

    @Override
    public void bulkInsert(String companyId, List<Salesmans> salesmen) {
        // Generate IDs for salesmen without IDs
        salesmen.forEach(salesman -> {
            if (salesman.getId() == null || salesman.getId().isEmpty()) {
                salesman.setId(UUID.randomUUID().toString());
            }
        });

        Query query = new Query(
                Criteria.where("_id").is(companyId)
        );

        Update update = new Update()
                .push("salesmans")
                .each(salesmen.toArray());

        UpdateResult result = mongoTemplate.updateFirst(
                query,
                update,
                "company"
        );

        if (result.getMatchedCount() == 0) {
            throw new RuntimeException("Company not found with ID: " + companyId);
        }
    }
}