package com.rs_invoice.demo.controllers;

import com.rs_invoice.demo.model.Group;
import com.rs_invoice.demo.service.GroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/companies/{companyId}/groups")
@CrossOrigin(origins = "*")
public class GroupController {

    @Autowired
    private GroupService groupService;

    @PostMapping
    public ResponseEntity<?> createGroup(
            @PathVariable String companyId,
            @RequestBody Group group) {
        try {
            Group created = groupService.createGroup(companyId, group);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllGroups(@PathVariable String companyId) {
        try {
            List<Group> groups = groupService.getAllGroups(companyId);
            return ResponseEntity.ok(groups);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/{groupId}")
    public ResponseEntity<?> getGroupById(
            @PathVariable String companyId,
            @PathVariable String groupId) {
        try {
            return groupService.getGroupById(companyId, groupId)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<?> getGroupByCode(
            @PathVariable String companyId,
            @PathVariable String code) {
        try {
            return groupService.getGroupByCode(companyId, code)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PutMapping("/{groupId}")
    public ResponseEntity<?> updateGroup(
            @PathVariable String companyId,
            @PathVariable String groupId,
            @RequestBody Group group) {
        try {
            Group updated = groupService.updateGroup(companyId, groupId, group);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @DeleteMapping("/{groupId}")
    public ResponseEntity<?> deleteGroup(
            @PathVariable String companyId,
            @PathVariable String groupId) {
        try {
            boolean deleted = groupService.deleteGroup(companyId, groupId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", deleted);
            response.put("message", deleted ?
                    "Group deleted successfully" :
                    "Group not found");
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
            @RequestBody List<Group> groups) {
        try {
            groupService.importGroups(companyId, groups);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Groups imported successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchGroups(
            @PathVariable String companyId,
            @RequestParam String q) {
        try {
            List<Group> results = groupService.searchGroups(companyId, q);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/active")
    public ResponseEntity<?> getActiveGroups(@PathVariable String companyId) {
        try {
            List<Group> activeGroups = groupService.getActiveGroups(companyId);
            return ResponseEntity.ok(activeGroups);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PatchMapping("/{groupId}/status")
    public ResponseEntity<?> updateGroupStatus(
            @PathVariable String companyId,
            @PathVariable String groupId,
            @RequestParam boolean active) {
        try {
            boolean updated = groupService.toggleGroupActiveStatus(companyId, groupId, active);
            Map<String, Object> response = new HashMap<>();
            response.put("success", updated);
            response.put("message", updated ?
                    "Group status updated" :
                    "Group not found");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/kot-printer/{printerName}")
    public ResponseEntity<?> getGroupsByKotPrinter(
            @PathVariable String companyId,
            @PathVariable String printerName) {
        try {
            List<Group> groups = groupService.getGroupsByKotPrinter(companyId, printerName);
            return ResponseEntity.ok(groups);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PostMapping("/reorder")
    public ResponseEntity<?> reorderGroups(
            @PathVariable String companyId,
            @RequestBody List<String> groupIdsInOrder) {
        try {
            groupService.reorderGroups(companyId, groupIdsInOrder);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Groups reordered successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/count")
    public ResponseEntity<?> countGroups(@PathVariable String companyId) {
        try {
            List<Group> groups = groupService.getAllGroups(companyId);
            Map<String, Object> response = new HashMap<>();
            response.put("total", groups.size());
            response.put("active", groups.stream().filter(Group::isActive).count());
            response.put("inactive", groups.stream().filter(g -> !g.isActive()).count());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}