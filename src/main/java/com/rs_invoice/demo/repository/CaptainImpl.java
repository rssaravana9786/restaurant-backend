package com.rs_invoice.demo.repository;

import com.mongodb.client.result.UpdateResult;
import com.rs_invoice.demo.model.Captain;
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
public class CaptainImpl implements CaptainRepo {

    @Autowired
    private MongoTemplate mongoTemplate;

    @Override
    public Captain createCaptain(String companyId, Captain captain) {
        // Generate ID if not provided
        if (captain.getId() == null || captain.getId().isEmpty()) {
            captain.setId(UUID.randomUUID().toString());
        }

        Query query = new Query(
                Criteria.where("_id").is(companyId)
        );

        Update update = new Update()
                .push("captains", captain);

        UpdateResult result = mongoTemplate.updateFirst(
                query,
                update,
                "company"
        );

        if (result.getMatchedCount() == 0) {
            throw new RuntimeException("Company not found with ID: " + companyId);
        }

        return captain;
    }

    @Override
    public List<Captain> findAllByCompanyId(String companyId) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("captains"),
                Aggregation.replaceRoot("captains")
        );

        return mongoTemplate.aggregate(aggregation, "company", Captain.class).getMappedResults();
    }

    @Override
    public Optional<Captain> findCaptainByNameOnCompany(String companyId, String name) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("captains"),
                Aggregation.match(Criteria.where("captains.name").is(name)),
                Aggregation.replaceRoot("captains")
        );

        List<Captain> results = mongoTemplate.aggregate(aggregation, "company", Captain.class).getMappedResults();
        return results.stream().findFirst();
    }

    @Override
    public Optional<Captain> findCaptainByIdOnCompany(String companyId, String captainId) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("captains"),
                Aggregation.match(Criteria.where("captains._id").is(captainId)),
                Aggregation.replaceRoot("captains")
        );

        List<Captain> results = mongoTemplate.aggregate(aggregation, "company", Captain.class).getMappedResults();
        return results.stream().findFirst();
    }

    @Override
    public Optional<Captain> findCaptainByPhoneOnCompany(String companyId, String phone) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("captains"),
                Aggregation.match(Criteria.where("captains.phone").is(phone)),
                Aggregation.replaceRoot("captains")
        );

        List<Captain> results = mongoTemplate.aggregate(aggregation, "company", Captain.class).getMappedResults();
        return results.stream().findFirst();
    }

    @Override
    public Optional<Captain> findCaptainByEmailOnCompany(String companyId, String email) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("captains"),
                Aggregation.match(Criteria.where("captains.email").is(email)),
                Aggregation.replaceRoot("captains")
        );

        List<Captain> results = mongoTemplate.aggregate(aggregation, "company", Captain.class).getMappedResults();
        return results.stream().findFirst();
    }

    @Override
    public Captain updateCaptain(String companyId, String captainId, Captain updatedCaptain) {
        // First verify the captain exists
        findCaptainByIdOnCompany(companyId, captainId)
                .orElseThrow(() -> new RuntimeException("Captain not found with ID: " + captainId));

        // Set the ID for the updated captain
        updatedCaptain.setId(captainId);

        Query query = new Query(
                Criteria.where("_id").is(companyId)
                        .and("captains._id").is(captainId)
        );

        Update update = new Update()
                .set("captains.$.name", updatedCaptain.getName())
                .set("captains.$.phone", updatedCaptain.getPhone())
                .set("captains.$.email", updatedCaptain.getEmail())
                .set("captains.$.commissionPercentage", updatedCaptain.getCommissionPercentage());

        UpdateResult result = mongoTemplate.updateFirst(
                query,
                update,
                "company"
        );

        if (result.getMatchedCount() == 0) {
            throw new RuntimeException("Captain not found for update");
        }

        return updatedCaptain;
    }

    @Override
    public boolean deleteCaptain(String companyId, String captainId) {
        Query query = new Query(
                Criteria.where("_id").is(companyId)
        );

        Update update = new Update()
                .pull("captains", new org.bson.Document("_id", captainId));

        UpdateResult result = mongoTemplate.updateFirst(
                query,
                update,
                "company"
        );

        return result.getModifiedCount() > 0;
    }

    @Override
    public void bulkInsert(String companyId, List<Captain> captains) {
        // Generate IDs for captains without IDs
        captains.forEach(captain -> {
            if (captain.getId() == null || captain.getId().isEmpty()) {
                captain.setId(UUID.randomUUID().toString());
            }
        });

        Query query = new Query(
                Criteria.where("_id").is(companyId)
        );

        Update update = new Update()
                .push("captains")
                .each(captains.toArray());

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
    public List<Captain> findCaptainsByCommissionRange(String companyId, double minCommission, double maxCommission) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("captains"),
                Aggregation.match(Criteria.where("captains.commissionPercentage")
                        .gte(minCommission).lte(maxCommission)),
                Aggregation.replaceRoot("captains")
        );

        return mongoTemplate.aggregate(aggregation, "company", Captain.class).getMappedResults();
    }

    // Additional helper methods

    public List<Captain> searchCaptainsByName(String companyId, String searchTerm) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("captains"),
                Aggregation.match(Criteria.where("captains.name").regex(searchTerm, "i")),
                Aggregation.replaceRoot("captains")
        );

        return mongoTemplate.aggregate(aggregation, "company", Captain.class).getMappedResults();
    }

    public long countCaptainsByCompanyId(String companyId) {
        Query query = new Query(
                Criteria.where("_id").is(companyId)
        );

        query.fields().include("captains");

        var company = mongoTemplate.findOne(query, com.rs_invoice.demo.model.Company.class, "company");
        return company != null && company.getCaptains() != null ? company.getCaptains().size() : 0;
    }
}