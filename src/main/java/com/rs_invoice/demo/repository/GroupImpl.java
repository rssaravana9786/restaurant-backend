package com.rs_invoice.demo.repository;

import com.mongodb.client.result.UpdateResult;
import com.rs_invoice.demo.model.Group;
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
public class GroupImpl implements GroupRepo {

    @Autowired
    private MongoTemplate mongoTemplate;

    @Override
    public Group createGroup(String companyId, Group group) {
        // Generate ID if not provided
        if (group.getId() == null || group.getId().isEmpty()) {
            group.setId(UUID.randomUUID().toString());
        }

        Query query = new Query(
                Criteria.where("_id").is(companyId)
        );

        Update update = new Update()
                .push("groups", group);

        UpdateResult result = mongoTemplate.updateFirst(
                query,
                update,
                "company"
        );

        if (result.getMatchedCount() == 0) {
            throw new RuntimeException("Company not found with ID: " + companyId);
        }

        return group;
    }

    @Override
    public List<Group> findAllByCompanyId(String companyId) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("groups"),
                Aggregation.replaceRoot("groups")
        );

        return mongoTemplate.aggregate(aggregation, "company", Group.class).getMappedResults();
    }

    @Override
    public Optional<Group> findGroupByCodeOnCompany(String companyId, String code) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("groups"),
                Aggregation.match(Criteria.where("groups.code").is(code)),
                Aggregation.replaceRoot("groups")
        );

        List<Group> results = mongoTemplate.aggregate(aggregation, "company", Group.class).getMappedResults();
        return results.stream().findFirst();
    }

    @Override
    public Optional<Group> findGroupByIdOnCompany(String companyId, String groupId) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("groups"),
                Aggregation.match(Criteria.where("groups._id").is(groupId)),
                Aggregation.replaceRoot("groups")
        );

        List<Group> results = mongoTemplate.aggregate(aggregation, "company", Group.class).getMappedResults();
        return results.stream().findFirst();
    }

    @Override
    public Group updateGroup(String companyId, String groupId, Group updatedGroup) {
        // First verify the group exists
        findGroupByIdOnCompany(companyId, groupId)
                .orElseThrow(() -> new RuntimeException("Group not found with ID: " + groupId));

        // Set the ID for the updated group
        updatedGroup.setId(groupId);

        Query query = new Query(
                Criteria.where("_id").is(companyId)
                        .and("groups._id").is(groupId)
        );

        Update update = new Update()
                .set("groups.$.code", updatedGroup.getCode())
                .set("groups.$.name", updatedGroup.getName())
                .set("groups.$.kotPrinter", updatedGroup.getKotPrinter());
        UpdateResult result = mongoTemplate.updateFirst(
                query,
                update,
                "company"
        );

        if (result.getMatchedCount() == 0) {
            throw new RuntimeException("Group not found for update");
        }

        return updatedGroup;
    }

    @Override
    public boolean deleteGroup(String companyId, String groupId) {
        Query query = new Query(
                Criteria.where("_id").is(companyId)
        );

        Update update = new Update()
                .pull("groups", new org.bson.Document("_id", groupId));

        UpdateResult result = mongoTemplate.updateFirst(
                query,
                update,
                "company"
        );

        return result.getModifiedCount() > 0;
    }

    @Override
    public void bulkInsert(String companyId, List<Group> groups) {
        // Generate IDs for groups without IDs
        groups.forEach(group -> {
            if (group.getId() == null || group.getId().isEmpty()) {
                group.setId(UUID.randomUUID().toString());
            }
        });

        Query query = new Query(
                Criteria.where("_id").is(companyId)
        );

        Update update = new Update()
                .push("groups")
                .each(groups.toArray());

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
    public List<Group> findActiveGroupsByCompanyId(String companyId) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("groups"),
                Aggregation.match(Criteria.where("groups.active").is(true)),
                Aggregation.sort(
                        org.springframework.data.domain.Sort.by(
                                org.springframework.data.domain.Sort.Direction.ASC,
                                "groups.displayOrder", "groups.name"
                        )
                ),
                Aggregation.replaceRoot("groups")
        );

        return mongoTemplate.aggregate(aggregation, "company", Group.class).getMappedResults();
    }

    @Override
    public boolean toggleGroupStatus(String companyId, String groupId, boolean active) {
        Query query = new Query(
                Criteria.where("_id").is(companyId)
                        .and("groups._id").is(groupId)
        );

        Update update = new Update()
                .set("groups.$.active", active);

        UpdateResult result = mongoTemplate.updateFirst(
                query,
                update,
                "company"
        );

        return result.getModifiedCount() > 0;
    }

    // Additional helper methods

    public List<Group> findGroupsByKotPrinter(String companyId, String kotPrinter) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("groups"),
                Aggregation.match(Criteria.where("groups.kotPrinter").is(kotPrinter)),
                Aggregation.replaceRoot("groups")
        );

        return mongoTemplate.aggregate(aggregation, "company", Group.class).getMappedResults();
    }

    public long countGroupsByCompanyId(String companyId) {
        Query query = new Query(
                Criteria.where("_id").is(companyId)
        );

        query.fields().include("groups");

        var company = mongoTemplate.findOne(query, com.rs_invoice.demo.model.Company.class, "company");
        return company != null && company.getGroups() != null ? company.getGroups().size() : 0;
    }
}