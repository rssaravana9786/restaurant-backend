package com.rs_invoice.demo.controller;

import com.rs_invoice.demo.model.Salesmans;
import com.rs_invoice.demo.service.SalesmansService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/companies/{companyId}/salesmen")
@CrossOrigin(origins = "*")
public class SalesmansController {

    @Autowired
    private SalesmansService salesmansService;

    @PostMapping
    public ResponseEntity<?> createSalesman(
            @PathVariable String companyId,
            @RequestBody Salesmans salesman) {
        try {
            Salesmans created = salesmansService.createSalesman(companyId, salesman);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllSalesmen(@PathVariable String companyId) {
        try {
            List<Salesmans> salesmen = salesmansService.getAllSalesmen(companyId);
            return ResponseEntity.ok(salesmen);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/{salesmanId}")
    public ResponseEntity<?> getSalesmanById(
            @PathVariable String companyId,
            @PathVariable String salesmanId) {
        try {
            return salesmansService.getSalesmanById(companyId, salesmanId)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<?> getSalesmanByName(
            @PathVariable String companyId,
            @PathVariable String name) {
        try {
            return salesmansService.getSalesmanByName(companyId, name)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/phone/{phone}")
    public ResponseEntity<?> getSalesmanByPhone(
            @PathVariable String companyId,
            @PathVariable String phone) {
        try {
            return salesmansService.getSalesmanByPhone(companyId, phone)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<?> getSalesmanByEmail(
            @PathVariable String companyId,
            @PathVariable String email) {
        try {
            return salesmansService.getSalesmanByEmail(companyId, email)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PutMapping("/{salesmanId}")
    public ResponseEntity<?> updateSalesman(
            @PathVariable String companyId,
            @PathVariable String salesmanId,
            @RequestBody Salesmans salesman) {
        try {
            Salesmans updated = salesmansService.updateSalesman(companyId, salesmanId, salesman);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @DeleteMapping("/{salesmanId}")
    public ResponseEntity<?> deleteSalesman(
            @PathVariable String companyId,
            @PathVariable String salesmanId) {
        try {
            boolean deleted = salesmansService.deleteSalesman(companyId, salesmanId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", deleted);
            response.put("message", deleted ?
                    "Salesman deleted successfully" :
                    "Salesman not found");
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
            @RequestBody List<Salesmans> salesmen) {
        try {
            salesmansService.importSalesmen(companyId, salesmen);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Salesmen imported successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchSalesmen(
            @PathVariable String companyId,
            @RequestParam String q) {
        try {
            List<Salesmans> results = salesmansService.searchSalesmen(companyId, q);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/commission-range")
    public ResponseEntity<?> getSalesmenByCommissionRange(
            @PathVariable String companyId,
            @RequestParam double min,
            @RequestParam double max) {
        try {
            if (min < 0 || max > 100 || min > max) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Invalid commission range. Min must be >= 0, Max must be <= 100, and Min must be <= Max");
                return ResponseEntity.badRequest().body(error);
            }

            List<Salesmans> results = salesmansService.getSalesmenByCommissionRange(companyId, min, max);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getSalesmenStats(@PathVariable String companyId) {
        try {
            List<Salesmans> allSalesmen = salesmansService.getAllSalesmen(companyId);

            Map<String, Object> stats = new HashMap<>();
            stats.put("total", allSalesmen.size());

            // Commission statistics
            double avgCommission = allSalesmen.stream()
                    .mapToDouble(Salesmans::getCommissionPercentage)
                    .average()
                    .orElse(0.0);
            stats.put("averageCommission", Math.round(avgCommission * 100.0) / 100.0);

            double maxCommission = allSalesmen.stream()
                    .mapToDouble(Salesmans::getCommissionPercentage)
                    .max()
                    .orElse(0.0);
            stats.put("maxCommission", Math.round(maxCommission * 100.0) / 100.0);

            double minCommission = allSalesmen.stream()
                    .mapToDouble(Salesmans::getCommissionPercentage)
                    .min()
                    .orElse(0.0);
            stats.put("minCommission", Math.round(minCommission * 100.0) / 100.0);

            // Count with contact info
            long withPhone = allSalesmen.stream()
                    .filter(s -> s.getPhone() != null && !s.getPhone().isEmpty())
                    .count();
            stats.put("withPhone", withPhone);

            long withEmail = allSalesmen.stream()
                    .filter(s -> s.getEmail() != null && !s.getEmail().isEmpty())
                    .count();
            stats.put("withEmail", withEmail);

            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}