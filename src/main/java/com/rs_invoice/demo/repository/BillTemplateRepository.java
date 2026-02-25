package com.rs_invoice.demo.repository;

import com.rs_invoice.demo.model.BillTemplate;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BillTemplateRepository extends MongoRepository<BillTemplate, String> {

    // Find all templates by company ID
    List<BillTemplate> findByCompanyId(String companyId);

    // Find templates by company ID and template type
    List<BillTemplate> findByCompanyIdAndTemplateType(String companyId, String templateType);

    // Find default template by company ID and template type
    Optional<BillTemplate> findByCompanyIdAndTemplateTypeAndIsDefaultTrue(
            String companyId, String templateType);

    // Find template by name (for uniqueness check)
    Optional<BillTemplate> findByCompanyIdAndTemplateName(
            String companyId, String templateName);

    // Delete all templates by company ID
    void deleteByCompanyId(String companyId);
}