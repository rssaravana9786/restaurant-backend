package com.rs_invoice.demo.repository;

import com.mongodb.client.result.UpdateResult;
import com.rs_invoice.demo.model.BillTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import java.util.Date;

@Repository
public class BillTemplateCustomRepository {

    @Autowired
    private MongoTemplate mongoTemplate;

    public BillTemplate setDefaultTemplate(String templateId, String companyId, String templateType) {
        // First, remove default flag from all templates of this type
        Query clearQuery = new Query(
                Criteria.where("companyId").is(companyId)
                        .and("templateType").is(templateType)
        );
        Update clearUpdate = new Update().set("isDefault", false);
        mongoTemplate.updateMulti(clearQuery, clearUpdate, BillTemplate.class);

        // Then set this template as default
        Query setQuery = new Query(Criteria.where("id").is(templateId));
        Update setUpdate = new Update()
                .set("isDefault", true)
                .set("updatedAt", new Date());

        UpdateResult result = mongoTemplate.updateFirst(setQuery, setUpdate, BillTemplate.class);

        if (result.getMatchedCount() == 0) {
            throw new RuntimeException("Template not found with ID: " + templateId);
        }

        return mongoTemplate.findById(templateId, BillTemplate.class);
    }
}