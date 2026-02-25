package com.rs_invoice.demo.controllers;

import com.rs_invoice.demo.model.Tables;
import com.rs_invoice.demo.service.TablesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/companies/{companyId}/tables")
@CrossOrigin(origins = "*")
public class TablesController {

    @Autowired
    private TablesService tablesService;

    // POST - Create table
    @PostMapping
    public ResponseEntity<?> createTable(
            @PathVariable String companyId,
            @RequestBody Tables table) {
        try {
            Tables created = tablesService.createTable(companyId, table);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // GET - Get all tables
    @GetMapping
    public ResponseEntity<?> getAllTables(@PathVariable String companyId) {
        try {
            List<Tables> tables = tablesService.getAllTables(companyId);
            return ResponseEntity.ok(tables);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // GET - Get table by ID
    @GetMapping("/{tableId}")
    public ResponseEntity<?> getTableById(
            @PathVariable String companyId,
            @PathVariable String tableId) {
        try {
            return tablesService.getTableById(companyId, tableId)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // GET - Get table by name
    @GetMapping("/name/{name}")
    public ResponseEntity<?> getTableByName(
            @PathVariable String companyId,
            @PathVariable String name) {
        try {
            return tablesService.getTableByName(companyId, name)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // PUT - Update table
    @PutMapping("/{tableId}")
    public ResponseEntity<?> updateTable(
            @PathVariable String companyId,
            @PathVariable String tableId,
            @RequestBody Tables table) {
        try {
            Tables updated = tablesService.updateTable(companyId, tableId, table);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // DELETE - Delete table
    @DeleteMapping("/{tableId}")
    public ResponseEntity<?> deleteTable(
            @PathVariable String companyId,
            @PathVariable String tableId) {
        try {
            boolean deleted = tablesService.deleteTable(companyId, tableId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", deleted);
            response.put("message", deleted ?
                    "Table deleted successfully" :
                    "Table not found");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // POST - Bulk import
    @PostMapping("/bulk")
    public ResponseEntity<?> bulkImport(
            @PathVariable String companyId,
            @RequestBody List<Tables> tables) {
        try {
            tablesService.importTables(companyId, tables);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Tables imported successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // GET - Search tables
    @GetMapping("/search")
    public ResponseEntity<?> searchTables(
            @PathVariable String companyId,
            @RequestParam String q) {
        try {
            List<Tables> results = tablesService.searchTables(companyId, q);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // GET - Tables by status
    @GetMapping("/status/{status}")
    public ResponseEntity<?> getTablesByStatus(
            @PathVariable String companyId,
            @PathVariable String status) {
        try {
            List<Tables> tables = tablesService.getTablesByStatus(companyId, status);
            return ResponseEntity.ok(tables);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // GET - Available tables
    @GetMapping("/available")
    public ResponseEntity<?> getAvailableTables(@PathVariable String companyId) {
        try {
            List<Tables> tables = tablesService.getAvailableTables(companyId);
            return ResponseEntity.ok(tables);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // GET - Occupied tables
    @GetMapping("/occupied")
    public ResponseEntity<?> getOccupiedTables(@PathVariable String companyId) {
        try {
            List<Tables> tables = tablesService.getOccupiedTables(companyId);
            return ResponseEntity.ok(tables);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // GET - Reserved tables
    @GetMapping("/reserved")
    public ResponseEntity<?> getReservedTables(@PathVariable String companyId) {
        try {
            List<Tables> tables = tablesService.getReservedTables(companyId);
            return ResponseEntity.ok(tables);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // GET - Tables by capacity range
    @GetMapping("/capacity-range")
    public ResponseEntity<?> getTablesByCapacityRange(
            @PathVariable String companyId,
            @RequestParam int min,
            @RequestParam int max) {
        try {
            List<Tables> results = tablesService.getTablesByCapacityRange(companyId, min, max);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // PATCH - Update table status
    @PatchMapping("/{tableId}/status")
    public ResponseEntity<?> updateTableStatus(
            @PathVariable String companyId,
            @PathVariable String tableId,
            @RequestParam String status) {
        try {
            boolean updated = tablesService.updateTableStatus(companyId, tableId, status);
            Map<String, Object> response = new HashMap<>();
            response.put("success", updated);
            response.put("message", updated ?
                    "Table status updated" :
                    "Table not found");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // PATCH - Occupy table
    @PatchMapping("/{tableId}/occupy")
    public ResponseEntity<?> occupyTable(
            @PathVariable String companyId,
            @PathVariable String tableId) {
        try {
            Tables table = tablesService.occupyTable(companyId, tableId);
            return ResponseEntity.ok(table);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // PATCH - Reserve table
    @PatchMapping("/{tableId}/reserve")
    public ResponseEntity<?> reserveTable(
            @PathVariable String companyId,
            @PathVariable String tableId) {
        try {
            Tables table = tablesService.reserveTable(companyId, tableId);
            return ResponseEntity.ok(table);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // PATCH - Free table
    @PatchMapping("/{tableId}/free")
    public ResponseEntity<?> freeTable(
            @PathVariable String companyId,
            @PathVariable String tableId) {
        try {
            Tables table = tablesService.freeTable(companyId, tableId);
            return ResponseEntity.ok(table);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // GET - Tables for specific capacity
    @GetMapping("/for-capacity/{numberOfPeople}")
    public ResponseEntity<?> getTablesForCapacity(
            @PathVariable String companyId,
            @PathVariable int numberOfPeople) {
        try {
            if (numberOfPeople <= 0) {
                throw new RuntimeException("Number of people must be greater than 0");
            }

            List<Tables> tables = tablesService.getTablesForCapacity(companyId, numberOfPeople);
            return ResponseEntity.ok(tables);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // GET - Statistics
    @GetMapping("/stats")
    public ResponseEntity<?> getTablesStats(@PathVariable String companyId) {
        try {
            List<Tables> allTables = tablesService.getAllTables(companyId);

            Map<String, Object> stats = new HashMap<>();
            stats.put("totalTables", allTables.size());

            if (!allTables.isEmpty()) {
                // Status counts
                long available = allTables.stream()
                        .filter(t -> "Available".equals(t.getStatus()))
                        .count();
                stats.put("available", available);

                long occupied = allTables.stream()
                        .filter(t -> "Occupied".equals(t.getStatus()))
                        .count();
                stats.put("occupied", occupied);

                long reserved = allTables.stream()
                        .filter(t -> "Reserved".equals(t.getStatus()))
                        .count();
                stats.put("reserved", reserved);

                long maintenance = allTables.stream()
                        .filter(t -> "Maintenance".equals(t.getStatus()))
                        .count();
                stats.put("maintenance", maintenance);

                // Capacity statistics
                int totalCapacity = tablesService.getTotalSeatingCapacity(companyId);
                stats.put("totalSeatingCapacity", totalCapacity);

                int availableCapacity = tablesService.getAvailableSeatingCapacity(companyId);
                stats.put("availableSeatingCapacity", availableCapacity);

                double avgCapacity = allTables.stream()
                        .mapToInt(Tables::getCapacity)
                        .average()
                        .orElse(0.0);
                stats.put("averageCapacity", Math.round(avgCapacity * 10.0) / 10.0);

                int maxCapacity = allTables.stream()
                        .mapToInt(Tables::getCapacity)
                        .max()
                        .orElse(0);
                stats.put("maxCapacity", maxCapacity);

                int minCapacity = allTables.stream()
                        .mapToInt(Tables::getCapacity)
                        .min()
                        .orElse(0);
                stats.put("minCapacity", minCapacity);

                // Large vs small tables
                long largeTables = allTables.stream()
                        .filter(t -> t.getCapacity() > 6)
                        .count();
                stats.put("largeTables", largeTables);

                long mediumTables = allTables.stream()
                        .filter(t -> t.getCapacity() >= 3 && t.getCapacity() <= 6)
                        .count();
                stats.put("mediumTables", mediumTables);

                long smallTables = allTables.stream()
                        .filter(t -> t.getCapacity() < 3)
                        .count();
                stats.put("smallTables", smallTables);
            }

            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // GET - Large tables
    @GetMapping("/large/{minCapacity}")
    public ResponseEntity<?> getLargeTables(
            @PathVariable String companyId,
            @PathVariable int minCapacity) {
        try {
            List<Tables> tables = tablesService.getLargeTables(companyId, minCapacity);
            return ResponseEntity.ok(tables);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    // GET - Small tables
    @GetMapping("/small/{maxCapacity}")
    public ResponseEntity<?> getSmallTables(
            @PathVariable String companyId,
            @PathVariable int maxCapacity) {
        try {
            List<Tables> tables = tablesService.getSmallTables(companyId, maxCapacity);
            return ResponseEntity.ok(tables);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}