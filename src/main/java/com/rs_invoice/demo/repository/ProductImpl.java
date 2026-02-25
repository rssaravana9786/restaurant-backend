package com.rs_invoice.demo.repository;

import com.mongodb.client.result.UpdateResult;
import com.rs_invoice.demo.model.Products;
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
public class ProductImpl implements ProductsRepo {

    @Autowired
    private MongoTemplate mongoTemplate;

    @Override
    public Products createProduct(String companyId, Products product) {
        // Generate ID if not provided
        if (product.getId() == null || product.getId().isEmpty()) {
            product.setId(UUID.randomUUID().toString());
        }

        Query query = new Query(
                Criteria.where("_id").is(companyId)
        );

        Update update = new Update()
                .push("products", product);

        UpdateResult result = mongoTemplate.updateFirst(
                query,
                update,
                "company"
        );

        if (result.getMatchedCount() == 0) {
            throw new RuntimeException("Company not found with ID: " + companyId);
        }

        return product;
    }

    @Override
    public List<Products> findAllByCompanyId(String companyId) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("products"),
                Aggregation.replaceRoot("products")
        );

        return mongoTemplate.aggregate(aggregation, "company", Products.class).getMappedResults();
    }

    @Override
    public Optional<Products> findProductByCodeOnCompany(String companyId, String code) {
        // FIXED: Changed "code" to "products.code"
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("products"),
                Aggregation.match(Criteria.where("products.code").is(code)),
                Aggregation.replaceRoot("products")
        );

        List<Products> results = mongoTemplate.aggregate(aggregation, "company", Products.class).getMappedResults();
        return results.stream().findFirst();
    }

    // Alternative method to find by product ID
    public Optional<Products> findProductByIdOnCompany(String companyId, String productId) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("products"),
                Aggregation.match(Criteria.where("products._id").is(productId)),
                Aggregation.replaceRoot("products")
        );

        List<Products> results = mongoTemplate.aggregate(aggregation, "company", Products.class).getMappedResults();
        return results.stream().findFirst();
    }

    @Override
    public Products updateProduct(String companyId, String productId, Products updatedProduct) {
        // First verify the product exists
        findProductByIdOnCompany(companyId, productId)
                .orElseThrow(() -> new RuntimeException("Product not found with ID: " + productId));

        // Set the ID for the updated product
        updatedProduct.setId(productId);

        Query query = new Query(
                Criteria.where("_id").is(companyId)
                        .and("products._id").is(productId)
        );

        Update update = new Update()
                .set("products.$.code", updatedProduct.getCode())
                .set("products.$.name", updatedProduct.getName())
                .set("products.$.price", updatedProduct.getPrice())
                .set("products.$.unit", updatedProduct.getUnit())
                .set("products.$.barcode", updatedProduct.getBarcode())
                .set("products.$.active", updatedProduct.isActive());

        UpdateResult result = mongoTemplate.updateFirst(
                query,
                update,
                "company"
        );

        if (result.getMatchedCount() == 0) {
            throw new RuntimeException("Product not found for update");
        }

        return updatedProduct;
    }

    @Override
    public boolean deleteProduct(String companyId, String productId) {
        Query query = new Query(
                Criteria.where("_id").is(companyId)
        );

        // FIXED: Correct way to pull by ID
        Update update = new Update()
                .pull("products", new org.bson.Document("_id", productId));

        UpdateResult result = mongoTemplate.updateFirst(
                query,
                update,
                "company"
        );

        return result.getModifiedCount() > 0;
    }

    @Override
    public void bulkInsert(String companyId, List<Products> products) {
        // Generate IDs for products without IDs
        products.forEach(product -> {
            if (product.getId() == null || product.getId().isEmpty()) {
                product.setId(UUID.randomUUID().toString());
            }
        });

        Query query = new Query(
                Criteria.where("_id").is(companyId)
        );

        Update update = new Update()
                .push("products")
                .each(products.toArray());

        UpdateResult result = mongoTemplate.updateFirst(
                query,
                update,
                "company"
        );

        if (result.getMatchedCount() == 0) {
            throw new RuntimeException("Company not found with ID: " + companyId);
        }
    }

    // Additional helpful methods

    public List<Products> findActiveProductsByCompanyId(String companyId) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("products"),
                Aggregation.match(Criteria.where("products.active").is(true)),
                Aggregation.replaceRoot("products")
        );

        return mongoTemplate.aggregate(aggregation, "company", Products.class).getMappedResults();
    }

    public boolean toggleProductStatus(String companyId, String productId, boolean active) {
        Query query = new Query(
                Criteria.where("_id").is(companyId)
                        .and("products._id").is(productId)
        );

        Update update = new Update()
                .set("products.$.active", active);

        UpdateResult result = mongoTemplate.updateFirst(
                query,
                update,
                "company"
        );

        return result.getModifiedCount() > 0;
    }

    public long countProductsByCompanyId(String companyId) {
        Query query = new Query(
                Criteria.where("_id").is(companyId)
        );

        // Project to get products array size
        query.fields().include("products").slice("products", 1);

        List<Products> products = mongoTemplate.find(query, Products.class, "company");
        return products.size();
    }
}