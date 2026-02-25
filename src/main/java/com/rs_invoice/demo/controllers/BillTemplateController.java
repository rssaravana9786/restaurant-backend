package com.rs_invoice.demo.controllers;

import com.rs_invoice.demo.model.BillTemplate;
import com.rs_invoice.demo.service.BillTemplateService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bill-templates")
@CrossOrigin(origins = "*")
public class BillTemplateController {

    @Autowired
    private BillTemplateService billTemplateService;

    // Get all templates for a company
    @GetMapping("/company/{companyId}")
    public ResponseEntity<List<BillTemplate>> getAllTemplates(
            @PathVariable String companyId) {
        List<BillTemplate> templates = billTemplateService.getAllTemplates(companyId);
        return ResponseEntity.ok(templates);
    }

    // Get template by ID
    @GetMapping("/{templateId}")
    public ResponseEntity<?> getTemplateById(@PathVariable String templateId) {
        return billTemplateService.getTemplateById(templateId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // Get templates by type
    @GetMapping("/company/{companyId}/type/{templateType}")
    public ResponseEntity<List<BillTemplate>> getTemplatesByType(
            @PathVariable String companyId,
            @PathVariable String templateType) {
        List<BillTemplate> templates = billTemplateService.getTemplatesByType(companyId, templateType);
        return ResponseEntity.ok(templates);
    }

    // Get default template
    @GetMapping("/company/{companyId}/default/{templateType}")
    public ResponseEntity<?> getDefaultTemplate(
            @PathVariable String companyId,
            @PathVariable String templateType) {
        return billTemplateService.getDefaultTemplate(companyId, templateType)
                .map(ResponseEntity::ok)
                .orElseGet(() -> {
                    // Create default template if not exists
                    BillTemplate defaultTemplate = billTemplateService.createDefaultTemplate(
                            companyId, templateType);
                    return ResponseEntity.ok(defaultTemplate);
                });
    }

    // Create new template
    @PostMapping("/company/{companyId}")
    public ResponseEntity<?> createTemplate(
            @PathVariable String companyId,
            @RequestBody BillTemplate template,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {

        try {
            template.setCreatedBy(userId);
            template.setUpdatedBy(userId);
            BillTemplate created = billTemplateService.createTemplate(companyId, template);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // Update template
    @PutMapping("/{templateId}")
    public ResponseEntity<?> updateTemplate(
            @PathVariable String templateId,
            @RequestBody BillTemplate template,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {

        try {
            template.setUpdatedBy(userId);
            BillTemplate updated = billTemplateService.updateTemplate(templateId, template);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // Patch template
    @PatchMapping("/{templateId}")
    public ResponseEntity<?> patchTemplate(
            @PathVariable String templateId,
            @RequestBody Map<String, Object> updates,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {

        try {
            if (userId != null) {
                updates.put("updatedBy", userId);
            }
            BillTemplate updated = billTemplateService.patchTemplate(templateId, updates);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // Delete template
    @DeleteMapping("/{templateId}")
    public ResponseEntity<?> deleteTemplate(@PathVariable String templateId) {
        try {
            boolean deleted = billTemplateService.deleteTemplate(templateId);
            if (deleted) {
                Map<String, String> response = new HashMap<>();
                response.put("message", "Template deleted successfully");
                return ResponseEntity.ok(response);
            } else {
                Map<String, String> response = new HashMap<>();
                response.put("message", "Template not found");
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
            }
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // Clone template
    @PostMapping("/{templateId}/clone")
    public ResponseEntity<?> cloneTemplate(
            @PathVariable String templateId,
            @RequestParam String newName,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {

        try {
            BillTemplate cloned = billTemplateService.cloneTemplate(templateId, newName, userId);
            return ResponseEntity.ok(cloned);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // Set as default template
    @PostMapping("/{templateId}/set-default")
    public ResponseEntity<?> setAsDefault(
            @PathVariable String templateId,
            @RequestParam String templateType) {

        try {
            BillTemplate template = billTemplateService.setAsDefault(templateId, templateType);
            return ResponseEntity.ok(template);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // Create default template
    @PostMapping("/company/{companyId}/default/{templateType}")
    public ResponseEntity<BillTemplate> createDefaultTemplate(
            @PathVariable String companyId,
            @PathVariable String templateType) {
        BillTemplate defaultTemplate = billTemplateService.createDefaultTemplate(companyId, templateType);
        return ResponseEntity.ok(defaultTemplate);
    }

    // Get all template types for a company
    @GetMapping("/company/{companyId}/types")
    public ResponseEntity<List<String>> getTemplateTypes(@PathVariable String companyId) {
        List<BillTemplate> templates = billTemplateService.getAllTemplates(companyId);
        List<String> types = templates.stream()
                .map(BillTemplate::getTemplateType)
                .distinct()
                .toList();
        return ResponseEntity.ok(types);
    }
}