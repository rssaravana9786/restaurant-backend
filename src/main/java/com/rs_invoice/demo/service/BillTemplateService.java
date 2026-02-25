package com.rs_invoice.demo.service;

import com.rs_invoice.demo.model.BillTemplate;
import com.rs_invoice.demo.model.FieldStyle;
import com.rs_invoice.demo.model.LogoConfig;
import com.rs_invoice.demo.repository.BillTemplateRepository;
import com.rs_invoice.demo.repository.BillTemplateCustomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
public class BillTemplateService {

    @Autowired
    private BillTemplateRepository billTemplateRepository;

    @Autowired
    private BillTemplateCustomRepository billTemplateCustomRepository;

    // Get all templates for a company
    public List<BillTemplate> getAllTemplates(String companyId) {
        return billTemplateRepository.findByCompanyId(companyId);
    }

    // Get template by ID
    public Optional<BillTemplate> getTemplateById(String templateId) {
        return billTemplateRepository.findById(templateId);
    }

    // Get templates by type
    public List<BillTemplate> getTemplatesByType(String companyId, String templateType) {
        return billTemplateRepository.findByCompanyIdAndTemplateType(companyId, templateType);
    }

    // Get default template
    public Optional<BillTemplate> getDefaultTemplate(String companyId, String templateType) {
        return billTemplateRepository.findByCompanyIdAndTemplateTypeAndIsDefaultTrue(
                companyId, templateType);
    }

    // Create new template
    public BillTemplate createTemplate(String companyId, BillTemplate template) {
        // Check if template name already exists
        Optional<BillTemplate> existing = billTemplateRepository
                .findByCompanyIdAndTemplateName(companyId, template.getTemplateName());

        if (existing.isPresent()) {
            throw new RuntimeException("Template with name '" + template.getTemplateName() +
                    "' already exists for this company");
        }

        // Set metadata
        template.setId(UUID.randomUUID().toString());
        template.setCompanyId(companyId);
        Date now = new Date();
        template.setCreatedAt(now);
        template.setUpdatedAt(now);
        template.setDefault(false);

        // Ensure fieldStyles is not null
        if (template.getFieldStyles() == null) {
            template.setFieldStyles(Map.of());
        }

        // Ensure fieldFonts is not null
        if (template.getFieldFonts() == null) {
            template.setFieldFonts(Map.of());
        }

        // Ensure selectedFields is not null
        if (template.getSelectedFields() == null) {
            template.setSelectedFields(List.of());
        }

        return billTemplateRepository.save(template);
    }

    // Update template
    public BillTemplate updateTemplate(String templateId, BillTemplate updatedTemplate) {
        BillTemplate existing = billTemplateRepository.findById(templateId)
                .orElseThrow(() -> new RuntimeException("Template not found with ID: " + templateId));

        // Check name uniqueness if changed
        if (!existing.getTemplateName().equals(updatedTemplate.getTemplateName())) {
            Optional<BillTemplate> nameConflict = billTemplateRepository
                    .findByCompanyIdAndTemplateName(existing.getCompanyId(),
                            updatedTemplate.getTemplateName());

            if (nameConflict.isPresent() && !nameConflict.get().getId().equals(templateId)) {
                throw new RuntimeException("Template with name '" + updatedTemplate.getTemplateName() +
                        "' already exists");
            }
        }

        // Update fields
        existing.setTemplateName(updatedTemplate.getTemplateName());
        existing.setTemplateType(updatedTemplate.getTemplateType());
        existing.setBaseTemplate(updatedTemplate.getBaseTemplate());
        existing.setHeaderText(updatedTemplate.getHeaderText());
        existing.setFooterText(updatedTemplate.getFooterText());
        existing.setLogoConfig(updatedTemplate.getLogoConfig());
        existing.setShowBorder(updatedTemplate.isShowBorder());
        existing.setShowQRCode(updatedTemplate.isShowQRCode());
        existing.setSelectedFields(updatedTemplate.getSelectedFields());
        existing.setFieldStyles(updatedTemplate.getFieldStyles());
        existing.setFieldFonts(updatedTemplate.getFieldFonts());
        existing.setUpdatedAt(new Date());
        existing.setUpdatedBy(updatedTemplate.getUpdatedBy());

        return billTemplateRepository.save(existing);
    }

    // Patch template (partial update)
    public BillTemplate patchTemplate(String templateId, Map<String, Object> updates) {
        BillTemplate existing = billTemplateRepository.findById(templateId)
                .orElseThrow(() -> new RuntimeException("Template not found with ID: " + templateId));

        boolean hasUpdates = false;

        // Apply updates
        if (updates.containsKey("templateName")) {
            String newName = updates.get("templateName").toString();

            // Check uniqueness
            Optional<BillTemplate> nameConflict = billTemplateRepository
                    .findByCompanyIdAndTemplateName(existing.getCompanyId(), newName);

            if (nameConflict.isPresent() && !nameConflict.get().getId().equals(templateId)) {
                throw new RuntimeException("Template with name '" + newName + "' already exists");
            }

            existing.setTemplateName(newName);
            hasUpdates = true;
        }

        if (updates.containsKey("templateType")) {
            existing.setTemplateType(updates.get("templateType").toString());
            hasUpdates = true;
        }

        if (updates.containsKey("baseTemplate")) {
            existing.setBaseTemplate(updates.get("baseTemplate").toString());
            hasUpdates = true;
        }

        if (updates.containsKey("headerText")) {
            existing.setHeaderText(updates.get("headerText").toString());
            hasUpdates = true;
        }

        if (updates.containsKey("footerText")) {
            existing.setFooterText(updates.get("footerText").toString());
            hasUpdates = true;
        }

        if (updates.containsKey("logoConfig")) {
            @SuppressWarnings("unchecked")
            Map<String, Object> logoConfigMap = (Map<String, Object>) updates.get("logoConfig");
            LogoConfig logoConfig = mapToLogoConfig(logoConfigMap);
            existing.setLogoConfig(logoConfig);
            hasUpdates = true;
        }

        if (updates.containsKey("showBorder")) {
            existing.setShowBorder((Boolean) updates.get("showBorder"));
            hasUpdates = true;
        }

        if (updates.containsKey("showQRCode")) {
            existing.setShowQRCode((Boolean) updates.get("showQRCode"));
            hasUpdates = true;
        }

        if (updates.containsKey("selectedFields")) {
            @SuppressWarnings("unchecked")
            List<String> selectedFields = (List<String>) updates.get("selectedFields");
            existing.setSelectedFields(selectedFields);
            hasUpdates = true;
        }

        if (updates.containsKey("fieldStyles")) {
            @SuppressWarnings("unchecked")
            Map<String, FieldStyle> fieldStyles = (Map<String, FieldStyle>) updates.get("fieldStyles");
            existing.setFieldStyles(fieldStyles);
            hasUpdates = true;
        }

        if (updates.containsKey("fieldFonts")) {
            @SuppressWarnings("unchecked")
            Map<String, String> fieldFonts = (Map<String, String>) updates.get("fieldFonts");
            existing.setFieldFonts(fieldFonts);
            hasUpdates = true;
        }

        if (updates.containsKey("isDefault")) {
            existing.setDefault((Boolean) updates.get("isDefault"));
            hasUpdates = true;
        }

        if (hasUpdates) {
            existing.setUpdatedAt(new Date());
            if (updates.containsKey("updatedBy")) {
                existing.setUpdatedBy(updates.get("updatedBy").toString());
            }
            return billTemplateRepository.save(existing);
        }

        return existing;
    }

    // Helper method to convert Map to LogoConfig
    private LogoConfig mapToLogoConfig(Map<String, Object> map) {
        LogoConfig config = new LogoConfig();
        if (map.containsKey("path")) {
            config.setPath(map.get("path") != null ? map.get("path").toString() : null);
        }
        if (map.containsKey("width")) {
            config.setWidth(((Number) map.get("width")).doubleValue());
        }
        if (map.containsKey("height")) {
            config.setHeight(((Number) map.get("height")).doubleValue());
        }
        if (map.containsKey("showLogo")) {
            config.setShowLogo((Boolean) map.get("showLogo"));
        }
        return config;
    }

    // Delete template
    public boolean deleteTemplate(String templateId) {
        if (!billTemplateRepository.existsById(templateId)) {
            return false;
        }
        billTemplateRepository.deleteById(templateId);
        return true;
    }

    // Clone template
    public BillTemplate cloneTemplate(String templateId, String newName, String clonedBy) {
        BillTemplate original = billTemplateRepository.findById(templateId)
                .orElseThrow(() -> new RuntimeException("Template not found with ID: " + templateId));

        // Check if name already exists
        Optional<BillTemplate> existing = billTemplateRepository
                .findByCompanyIdAndTemplateName(original.getCompanyId(), newName);

        if (existing.isPresent()) {
            throw new RuntimeException("Template with name '" + newName + "' already exists");
        }

        // Create clone
        BillTemplate clone = new BillTemplate();
        clone.setId(UUID.randomUUID().toString());
        clone.setCompanyId(original.getCompanyId());
        clone.setTemplateName(newName);
        clone.setTemplateType(original.getTemplateType());
        clone.setBaseTemplate(original.getBaseTemplate());
        clone.setHeaderText(original.getHeaderText());
        clone.setFooterText(original.getFooterText());
        clone.setLogoConfig(original.getLogoConfig());
        clone.setShowBorder(original.isShowBorder());
        clone.setShowQRCode(original.isShowQRCode());
        clone.setSelectedFields(original.getSelectedFields());
        clone.setFieldStyles(original.getFieldStyles());
        clone.setFieldFonts(original.getFieldFonts());
        clone.setDefault(false);

        Date now = new Date();
        clone.setCreatedAt(now);
        clone.setUpdatedAt(now);
        clone.setCreatedBy(clonedBy);
        clone.setUpdatedBy(clonedBy);

        return billTemplateRepository.save(clone);
    }

    // Set as default template
    public BillTemplate setAsDefault(String templateId, String templateType) {
        BillTemplate template = billTemplateRepository.findById(templateId)
                .orElseThrow(() -> new RuntimeException("Template not found with ID: " + templateId));

        return billTemplateCustomRepository.setDefaultTemplate(
                templateId, template.getCompanyId(), templateType);
    }

    // Create default template if none exists
    public BillTemplate createDefaultTemplate(String companyId, String templateType) {
        // Check if default already exists
        Optional<BillTemplate> existingDefault = getDefaultTemplate(companyId, templateType);
        if (existingDefault.isPresent()) {
            return existingDefault.get();
        }

        // Create default template
        BillTemplate defaultTemplate = new BillTemplate();
        defaultTemplate.setId(UUID.randomUUID().toString());
        defaultTemplate.setCompanyId(companyId);
        defaultTemplate.setTemplateName("Default " + templateType + " Template");
        defaultTemplate.setTemplateType(templateType);
        defaultTemplate.setBaseTemplate("default");
        defaultTemplate.setHeaderText("Welcome to Our Restaurant");
        defaultTemplate.setFooterText("Thank you for visiting!");

        LogoConfig logoConfig = new LogoConfig();
        logoConfig.setShowLogo(true);
        logoConfig.setWidth(100.0);
        logoConfig.setHeight(50.0);
        defaultTemplate.setLogoConfig(logoConfig);

        defaultTemplate.setShowBorder(true);
        defaultTemplate.setShowQRCode(false);

        // Default selected fields
        defaultTemplate.setSelectedFields(List.of(
                "Restaurant Name", "Address", "Bill_No", "Date", "Time",
                "Table_No", "Waiter Name", "Item List", "Quantity",
                "Price", "Total", "Subtotal", "Tax", "Grand Total",
                "Thank You Message"
        ));

        defaultTemplate.setFieldStyles(Map.of());
        defaultTemplate.setFieldFonts(Map.of());
        defaultTemplate.setDefault(true);

        Date now = new Date();
        defaultTemplate.setCreatedAt(now);
        defaultTemplate.setUpdatedAt(now);
        defaultTemplate.setCreatedBy("system");
        defaultTemplate.setUpdatedBy("system");

        return billTemplateRepository.save(defaultTemplate);
    }
}