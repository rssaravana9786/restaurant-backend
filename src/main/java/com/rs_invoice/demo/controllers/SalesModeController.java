package com.rs_invoice.demo.controllers;

import com.rs_invoice.demo.model.SalesMode;
import com.rs_invoice.demo.service.SalesModeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/companies/{companyId}/sales-modes")
@CrossOrigin(origins = "*")
public class SalesModeController {

    @Autowired
    private SalesModeService salesModeService;

    @PostMapping
    public ResponseEntity<?> createSalesMode(
            @PathVariable String companyId,
            @RequestBody SalesMode salesMode) {
        try {
            SalesMode created = salesModeService.createSalesMode(companyId, salesMode);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllSalesModes(@PathVariable String companyId) {
        try {
            List<SalesMode> salesModes = salesModeService.getAllSalesModes(companyId);
            return ResponseEntity.ok(salesModes);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/{salesModeId}")
    public ResponseEntity<?> getSalesModeById(
            @PathVariable String salesModeId) {
        try {
            return salesModeService.getSalesModeById("companyId", salesModeId)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<?> getSalesModeByName(
            @PathVariable String companyId,
            @PathVariable String name) {
        try {
            return salesModeService.getSalesModeByName(companyId, name)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PutMapping("/{salesModeId}")
    public ResponseEntity<?> updateSalesMode(
            @PathVariable String companyId,
            @PathVariable String salesModeId,
            @RequestBody SalesMode salesMode) {
        try {
            SalesMode updated = salesModeService.updateSalesMode(companyId, salesModeId, salesMode);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @DeleteMapping("/{salesModeId}")
    public ResponseEntity<?> deleteSalesMode(
            @PathVariable String companyId,
            @PathVariable String salesModeId) {
        try {
            boolean deleted = salesModeService.deleteSalesMode(companyId, salesModeId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", deleted);
            response.put("message", deleted ?
                    "Sales mode deleted successfully" :
                    "Sales mode not found");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/bulk")
    public ResponseEntity<?> bulkImport(
            @PathVariable String companyId,
            @RequestBody List<SalesMode> salesModes) {
        try {
            salesModeService.importSalesModes(companyId, salesModes);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Sales modes imported successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchSalesModes(
            @PathVariable String companyId,
            @RequestParam String q) {
        try {
            List<SalesMode> results = salesModeService.searchSalesModes(companyId, q);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/tax-range")
    public ResponseEntity<?> getSalesModesByTaxRange(
            @PathVariable String companyId,
            @RequestParam double min,
            @RequestParam double max) {
        try {
            if (min < 0 || max > 100 || min > max) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Invalid tax range. Min must be >= 0, Max must be <= 100, and Min must be <= Max");
                return ResponseEntity.badRequest().body(error);
            }

            List<SalesMode> results = salesModeService.getSalesModesByTaxRange(companyId, min, max);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/default")
    public ResponseEntity<?> getDefaultSalesMode(@PathVariable String companyId) {
        try {
            SalesMode defaultSalesMode = salesModeService.getDefaultSalesMode(companyId);
            if (defaultSalesMode == null) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(defaultSalesMode);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getSalesModesStats(@PathVariable String companyId) {
        try {
            List<SalesMode> allSalesModes = salesModeService.getAllSalesModes(companyId);

            Map<String, Object> stats = new HashMap<>();
            stats.put("total", allSalesModes.size());

            if (!allSalesModes.isEmpty()) {
                // Tax statistics
                double avgTax = salesModeService.getAverageTaxPercentage(companyId);
                stats.put("averageTaxPercentage", Math.round(avgTax * 100.0) / 100.0);

                double maxTax = allSalesModes.stream()
                        .mapToDouble(SalesMode::getTaxPercentage)
                        .max()
                        .orElse(0.0);
                stats.put("maxTaxPercentage", Math.round(maxTax * 100.0) / 100.0);

                double minTax = allSalesModes.stream()
                        .mapToDouble(SalesMode::getTaxPercentage)
                        .min()
                        .orElse(0.0);
                stats.put("minTaxPercentage", Math.round(minTax * 100.0) / 100.0);

                // Count zero-tax sales modes
                long zeroTax = allSalesModes.stream()
                        .filter(sm -> sm.getTaxPercentage() == 0)
                        .count();
                stats.put("zeroTaxCount", zeroTax);

                // Count standard tax sales modes (5-18%)
                long standardTax = allSalesModes.stream()
                        .filter(sm -> sm.getTaxPercentage() >= 5 && sm.getTaxPercentage() <= 18)
                        .count();
                stats.put("standardTaxCount", standardTax);
            }

            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/common")
    public ResponseEntity<?> getCommonSalesModes(@PathVariable String companyId) {
        try {
            // Create some common sales modes if they don't exist
            List<SalesMode> allSalesModes = salesModeService.getAllSalesModes(companyId);

            // Check for common sales modes
            Map<String, Object> common = new HashMap<>();

            boolean hasDineIn = allSalesModes.stream()
                    .anyMatch(sm -> "Dine In".equalsIgnoreCase(sm.getName()));
            common.put("hasDineIn", hasDineIn);

            boolean hasTakeAway = allSalesModes.stream()
                    .anyMatch(sm -> "Take Away".equalsIgnoreCase(sm.getName()));
            common.put("hasTakeAway", hasTakeAway);

            boolean hasDelivery = allSalesModes.stream()
                    .anyMatch(sm -> "Delivery".equalsIgnoreCase(sm.getName()));
            common.put("hasDelivery", hasDelivery);

            boolean hasDriveThrough = allSalesModes.stream()
                    .anyMatch(sm -> "Drive Through".equalsIgnoreCase(sm.getName()));
            common.put("hasDriveThrough", hasDriveThrough);

            boolean hasPickup = allSalesModes.stream()
                    .anyMatch(sm -> "Pickup".equalsIgnoreCase(sm.getName()));
            common.put("hasPickup", hasPickup);

            return ResponseEntity.ok(common);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}