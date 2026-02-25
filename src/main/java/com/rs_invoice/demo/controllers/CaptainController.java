package com.rs_invoice.demo.controllers;

import com.rs_invoice.demo.model.Captain;
import com.rs_invoice.demo.service.CaptainService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/companies/{companyId}/captains")
@CrossOrigin(origins = "*")
public class CaptainController {

    @Autowired
    private CaptainService captainService;

    @PostMapping
    public ResponseEntity<?> createCaptain(
            @PathVariable String companyId,
            @RequestBody Captain captain) {
        try {
            Captain created = captainService.createCaptain(companyId, captain);
            return ResponseEntity
                    .status(HttpStatus.CREATED)
                    .body(created);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(error);
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllCaptains(@PathVariable String companyId) {
        try {
            List<Captain> captains = captainService.getAllCaptains(companyId);

            if (captains.isEmpty()) {
                return ResponseEntity
                        .status(HttpStatus.NO_CONTENT)
                        .build();
            }

            return ResponseEntity
                    .status(HttpStatus.OK)
                    .body(captains);

        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(error);
        }
    }

    @GetMapping("/{captainId}")
    public ResponseEntity<?> getCaptainById(
            @PathVariable String companyId,
            @PathVariable String captainId) {
        try {
            return captainService.getCaptainById(companyId, captainId)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity
                            .status(HttpStatus.NOT_FOUND)
                            .body((Captain) createErrorResponse("Captain not found", "404")));
        } catch (Exception e) {
            Map<String, String> error = createErrorResponse(e.getMessage(), "500");
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(error);
        }
    }

    @GetMapping("/name/{name}")
    public ResponseEntity<?> getCaptainByName(
            @PathVariable String companyId,
            @PathVariable String name) {
        try {
            return captainService.getCaptainByName(companyId, name)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity
                            .status(HttpStatus.NOT_FOUND)
                            .body((Captain) createErrorResponse("Captain not found", "404")));
        } catch (Exception e) {
            Map<String, String> error = createErrorResponse(e.getMessage(), "500");
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(error);
        }
    }

    @GetMapping("/phone/{phone}")
    public ResponseEntity<?> getCaptainByPhone(
            @PathVariable String companyId,
            @PathVariable String phone) {
        try {
            return captainService.getCaptainByPhone(companyId, phone)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity
                            .status(HttpStatus.NOT_FOUND)
                            .body((Captain) createErrorResponse("Captain not found", "404")));
        } catch (Exception e) {
            Map<String, String> error = createErrorResponse(e.getMessage(), "500");
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(error);
        }
    }

    @GetMapping("/email/{email}")
    public ResponseEntity<?> getCaptainByEmail(
            @PathVariable String companyId,
            @PathVariable String email) {
        try {
            return captainService.getCaptainByEmail(companyId, email)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity
                            .status(HttpStatus.NOT_FOUND)
                            .body((Captain) createErrorResponse("Captain not found", "404")));
        } catch (Exception e) {
            Map<String, String> error = createErrorResponse(e.getMessage(), "500");
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(error);
        }
    }

    @PutMapping("/{captainId}")
    public ResponseEntity<?> updateCaptain(
            @PathVariable String companyId,
            @PathVariable String captainId,
            @RequestBody Captain captain) {
        try {
            Captain updated = captainService.updateCaptain(companyId, captainId, captain);
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            Map<String, String> error = createErrorResponse(e.getMessage(), "400");
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(error);
        } catch (Exception e) {
            Map<String, String> error = createErrorResponse(e.getMessage(), "500");
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(error);
        }
    }

    @DeleteMapping("/{captainId}")
    public ResponseEntity<?> deleteCaptain(
            @PathVariable String companyId,
            @PathVariable String captainId) {
        try {
            boolean deleted = captainService.deleteCaptain(companyId, captainId);

            Map<String, Object> response = new HashMap<>();
            response.put("success", deleted);
            response.put("message", deleted ?
                    "Captain deleted successfully" :
                    "Captain not found");

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = createErrorResponse(e.getMessage(), "500");
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(error);
        }
    }

    @PostMapping("/bulk")
    public ResponseEntity<?> bulkImport(
            @PathVariable String companyId,
            @RequestBody List<Captain> captains) {
        try {
            captainService.importCaptains(companyId, captains);

            Map<String, String> response = new HashMap<>();
            response.put("message", "Captains imported successfully");
            response.put("count", String.valueOf(captains.size()));

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = createErrorResponse(e.getMessage(), "400");
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(error);
        }
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchCaptains(
            @PathVariable String companyId,
            @RequestParam String q) {
        try {
            List<Captain> results = captainService.searchCaptains(companyId, q);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            Map<String, String> error = createErrorResponse(e.getMessage(), "500");
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(error);
        }
    }

    @GetMapping("/commission-range")
    public ResponseEntity<?> getCaptainsByCommissionRange(
            @PathVariable String companyId,
            @RequestParam double min,
            @RequestParam double max) {
        try {
            if (min < 0 || max > 100 || min > max) {
                Map<String, String> error = new HashMap<>();
                error.put("error", "Invalid commission range. Min must be >= 0, Max must be <= 100, and Min must be <= Max");
                error.put("code", "400");
                return ResponseEntity
                        .status(HttpStatus.BAD_REQUEST)
                        .body(error);
            }

            List<Captain> results = captainService.getCaptainsByCommissionRange(companyId, min, max);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            Map<String, String> error = createErrorResponse(e.getMessage(), "500");
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(error);
        }
    }

    @GetMapping("/high-commission/{minCommission}")
    public ResponseEntity<?> getCaptainsWithHighCommission(
            @PathVariable String companyId,
            @PathVariable double minCommission) {
        try {
            List<Captain> results = captainService.getCaptainsWithHighCommission(companyId, minCommission);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            Map<String, String> error = createErrorResponse(e.getMessage(), "500");
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(error);
        }
    }

    @GetMapping("/low-commission/{maxCommission}")
    public ResponseEntity<?> getCaptainsWithLowCommission(
            @PathVariable String companyId,
            @PathVariable double maxCommission) {
        try {
            List<Captain> results = captainService.getCaptainsWithLowCommission(companyId, maxCommission);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            Map<String, String> error = createErrorResponse(e.getMessage(), "500");
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(error);
        }
    }

    @GetMapping("/highest-commission")
    public ResponseEntity<?> getCaptainWithHighestCommission(@PathVariable String companyId) {
        try {
            Captain captain = captainService.getCaptainWithHighestCommission(companyId);

            if (captain == null) {
                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(createErrorResponse("No captains found", "404"));
            }

            return ResponseEntity.ok(captain);
        } catch (Exception e) {
            Map<String, String> error = createErrorResponse(e.getMessage(), "500");
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(error);
        }
    }

    @GetMapping("/lowest-commission")
    public ResponseEntity<?> getCaptainWithLowestCommission(@PathVariable String companyId) {
        try {
            Captain captain = captainService.getCaptainWithLowestCommission(companyId);

            if (captain == null) {
                return ResponseEntity
                        .status(HttpStatus.NOT_FOUND)
                        .body(createErrorResponse("No captains found", "404"));
            }

            return ResponseEntity.ok(captain);
        } catch (Exception e) {
            Map<String, String> error = createErrorResponse(e.getMessage(), "500");
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(error);
        }
    }

    @GetMapping("/stats")
    public ResponseEntity<?> getCaptainsStats(@PathVariable String companyId) {
        try {
            List<Captain> allCaptains = captainService.getAllCaptains(companyId);

            Map<String, Object> stats = new HashMap<>();
            stats.put("total", allCaptains.size());

            if (!allCaptains.isEmpty()) {
                // Commission statistics
                double avgCommission = captainService.getAverageCommission(companyId);
                stats.put("averageCommission", Math.round(avgCommission * 100.0) / 100.0);

                Captain highestCommission = captainService.getCaptainWithHighestCommission(companyId);
                stats.put("highestCommission", highestCommission != null ?
                        Math.round(highestCommission.getCommissionPercentage() * 100.0) / 100.0 : 0);

                Captain lowestCommission = captainService.getCaptainWithLowestCommission(companyId);
                stats.put("lowestCommission", lowestCommission != null ?
                        Math.round(lowestCommission.getCommissionPercentage() * 100.0) / 100.0 : 0);

                // Contact info statistics
                long withPhone = allCaptains.stream()
                        .filter(c -> c.getPhone() != null && !c.getPhone().isEmpty())
                        .count();
                stats.put("withPhone", withPhone);

                long withEmail = allCaptains.stream()
                        .filter(c -> c.getEmail() != null && !c.getEmail().isEmpty())
                        .count();
                stats.put("withEmail", withEmail);

                long withBothContact = allCaptains.stream()
                        .filter(c -> (c.getPhone() != null && !c.getPhone().isEmpty()) &&
                                (c.getEmail() != null && !c.getEmail().isEmpty()))
                        .count();
                stats.put("withBothContact", withBothContact);

                // Commission ranges
                long zeroCommission = allCaptains.stream()
                        .filter(c -> c.getCommissionPercentage() == 0)
                        .count();
                stats.put("zeroCommission", zeroCommission);

                long lowCommission = allCaptains.stream()
                        .filter(c -> c.getCommissionPercentage() > 0 && c.getCommissionPercentage() <= 5)
                        .count();
                stats.put("lowCommission", lowCommission);

                long mediumCommission = allCaptains.stream()
                        .filter(c -> c.getCommissionPercentage() > 5 && c.getCommissionPercentage() <= 15)
                        .count();
                stats.put("mediumCommission", mediumCommission);

                long highCommission = allCaptains.stream()
                        .filter(c -> c.getCommissionPercentage() > 15)
                        .count();
                stats.put("highCommission", highCommission);
            }

            return ResponseEntity.ok(stats);
        } catch (Exception e) {
            Map<String, String> error = createErrorResponse(e.getMessage(), "500");
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(error);
        }
    }

    @GetMapping("/with-contact")
    public ResponseEntity<?> getCaptainsWithContactInfo(@PathVariable String companyId) {
        try {
            List<Captain> captains = captainService.getCaptainsWithContactInfo(companyId);
            return ResponseEntity.ok(captains);
        } catch (Exception e) {
            Map<String, String> error = createErrorResponse(e.getMessage(), "500");
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(error);
        }
    }

    private Map<String, String> createErrorResponse(String error, String code) {
        Map<String, String> response = new HashMap<>();
        response.put("error", error);
        response.put("code", code);
        return response;
    }
}