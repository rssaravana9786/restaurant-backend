package com.rs_invoice.demo.repository;

import com.mongodb.client.result.UpdateResult;
import com.rs_invoice.demo.model.Tables;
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
public class TablesImpl implements TablesRepo {

    @Autowired
    private MongoTemplate mongoTemplate;

    @Override
    public Tables createTable(String companyId, Tables table) {
        // Generate ID if not provided
        if (table.getId() == null || table.getId().isEmpty()) {
            table.setId(UUID.randomUUID().toString());
        }

        Query query = new Query(
                Criteria.where("_id").is(companyId)
        );

        Update update = new Update()
                .push("tables", table);

        UpdateResult result = mongoTemplate.updateFirst(
                query,
                update,
                "company"
        );

        if (result.getMatchedCount() == 0) {
            throw new RuntimeException("Company not found with ID: " + companyId);
        }

        return table;
    }

    @Override
    public List<Tables> findAllByCompanyId(String companyId) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("tables"),
                Aggregation.replaceRoot("tables")
        );

        return mongoTemplate.aggregate(aggregation, "company", Tables.class).getMappedResults();
    }

    @Override
    public Optional<Tables> findTableByNameOnCompany(String companyId, String name) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("tables"),
                Aggregation.match(Criteria.where("tables.name").is(name)),
                Aggregation.replaceRoot("tables")
        );

        List<Tables> results = mongoTemplate.aggregate(aggregation, "company", Tables.class).getMappedResults();
        return results.stream().findFirst();
    }

    @Override
    public Optional<Tables> findTableByIdOnCompany(String companyId, String tableId) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("tables"),
                Aggregation.match(Criteria.where("tables._id").is(tableId)),
                Aggregation.replaceRoot("tables")
        );

        List<Tables> results = mongoTemplate.aggregate(aggregation, "company", Tables.class).getMappedResults();
        return results.stream().findFirst();
    }

    @Override
    public Tables updateTable(String companyId, String tableId, Tables updatedTable) {
        // First verify the table exists
        findTableByIdOnCompany(companyId, tableId)
                .orElseThrow(() -> new RuntimeException("Table not found with ID: " + tableId));

        // Set the ID for the updated table
        updatedTable.setId(tableId);

        Query query = new Query(
                Criteria.where("_id").is(companyId)
                        .and("tables._id").is(tableId)
        );

        Update update = new Update()
                .set("tables.$.name", updatedTable.getName())
                .set("tables.$.capacity", updatedTable.getCapacity())
                .set("tables.$.status", updatedTable.getStatus());

        UpdateResult result = mongoTemplate.updateFirst(
                query,
                update,
                "company"
        );

        if (result.getMatchedCount() == 0) {
            throw new RuntimeException("Table not found for update");
        }

        return updatedTable;
    }

    @Override
    public boolean deleteTable(String companyId, String tableId) {
        Query query = new Query(
                Criteria.where("_id").is(companyId)
        );

        Update update = new Update()
                .pull("tables", new org.bson.Document("_id", tableId));

        UpdateResult result = mongoTemplate.updateFirst(
                query,
                update,
                "company"
        );

        return result.getModifiedCount() > 0;
    }

    @Override
    public void bulkInsert(String companyId, List<Tables> tables) {
        // Generate IDs for tables without IDs
        tables.forEach(table -> {
            if (table.getId() == null || table.getId().isEmpty()) {
                table.setId(UUID.randomUUID().toString());
            }
        });

        Query query = new Query(
                Criteria.where("_id").is(companyId)
        );

        Update update = new Update()
                .push("tables")
                .each(tables.toArray());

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
    public List<Tables> findTablesByStatus(String companyId, String status) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("tables"),
                Aggregation.match(Criteria.where("tables.status").is(status)),
                Aggregation.replaceRoot("tables")
        );

        return mongoTemplate.aggregate(aggregation, "company", Tables.class).getMappedResults();
    }

    @Override
    public List<Tables> findTablesByCapacityRange(String companyId, int minCapacity, int maxCapacity) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("tables"),
                Aggregation.match(Criteria.where("tables.capacity")
                        .gte(minCapacity).lte(maxCapacity)),
                Aggregation.replaceRoot("tables")
        );

        return mongoTemplate.aggregate(aggregation, "company", Tables.class).getMappedResults();
    }

    @Override
    public boolean updateTableStatus(String companyId, String tableId, String status) {
        Query query = new Query(
                Criteria.where("_id").is(companyId)
                        .and("tables._id").is(tableId)
        );

        Update update = new Update()
                .set("tables.$.status", status);

        UpdateResult result = mongoTemplate.updateFirst(
                query,
                update,
                "company"
        );

        return result.getModifiedCount() > 0;
    }

    @Override
    public long countTablesByCompanyId(String companyId) {
        Query query = new Query(
                Criteria.where("_id").is(companyId)
        );

        query.fields().include("tables");

        var company = mongoTemplate.findOne(query, com.rs_invoice.demo.model.Company.class, "company");
        return company != null && company.getTables() != null ? company.getTables().size() : 0;
    }

    // Additional helper methods

    public List<Tables> findAvailableTables(String companyId) {
        return findTablesByStatus(companyId, "Available");
    }

    public List<Tables> findOccupiedTables(String companyId) {
        return findTablesByStatus(companyId, "Occupied");
    }

    public List<Tables> findReservedTables(String companyId) {
        return findTablesByStatus(companyId, "Reserved");
    }

    public List<Tables> searchTablesByName(String companyId, String searchTerm) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("tables"),
                Aggregation.match(Criteria.where("tables.name").regex(searchTerm, "i")),
                Aggregation.replaceRoot("tables")
        );

        return mongoTemplate.aggregate(aggregation, "company", Tables.class).getMappedResults();
    }
}