package com.rs_invoice.demo.controllers;

import com.rs_invoice.demo.model.Products;
import com.rs_invoice.demo.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/companies/{companyId}/products")
@CrossOrigin(origins = "*")
public class ProductController {

    @Autowired
    private ProductService productService;

    @PostMapping
    public ResponseEntity<?> createProduct(
            @PathVariable String companyId,
            @RequestBody Products product) {
        try {
            Products created = productService.createProduct(companyId, product);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllProducts(@PathVariable String companyId) {
        try {
            List<Products> products = productService.getAllProducts(companyId);
            return ResponseEntity.ok(products);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/{productId}")
    public ResponseEntity<?> getProductById(
            @PathVariable String companyId,
            @PathVariable String productId) {
        try {
            return productService.getProductById(companyId, productId)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<?> getProductByCode(
            @PathVariable String companyId,
            @PathVariable String code) {
        try {
            return productService.getProductByCode(companyId, code)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PutMapping("/{productId}")
    public ResponseEntity<?> updateProduct(
            @PathVariable String companyId,
            @PathVariable String productId,
            @RequestBody Products product) {
        try {
            Products updated = productService.updateProduct(companyId, productId, product);
            return ResponseEntity.ok(updated);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @DeleteMapping("/{productId}")
    public ResponseEntity<?> deleteProduct(
            @PathVariable String companyId,
            @PathVariable String productId) {
        try {
            boolean deleted = productService.deleteProduct(companyId, productId);
            Map<String, Object> response = new HashMap<>();
            response.put("success", deleted);
            response.put("message", deleted ?
                    "Product deleted successfully" :
                    "Product not found");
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
            @RequestBody List<Products> products) {
        try {
            productService.importProducts(companyId, products);
            Map<String, String> response = new HashMap<>();
            response.put("message", "Products imported successfully");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/search")
    public ResponseEntity<?> searchProducts(
            @PathVariable String companyId,
            @RequestParam String q) {
        try {
            List<Products> results = productService.searchProducts(companyId, q);
            return ResponseEntity.ok(results);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PatchMapping("/{productId}/status")
    public ResponseEntity<?> updateProductStatus(
            @PathVariable String companyId,
            @PathVariable String productId,
            @RequestParam boolean active) {
        try {
            boolean updated = productService.toggleProductActiveStatus(companyId, productId, active);
            Map<String, Object> response = new HashMap<>();
            response.put("success", updated);
            response.put("message", updated ?
                    "Product status updated" :
                    "Product not found");
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping("/active")
    public ResponseEntity<?> getActiveProducts(@PathVariable String companyId) {
        try {
            List<Products> activeProducts = productService.getAllProducts(companyId)
                    .stream()
                    .filter(Products::isActive)
                    .toList();
            return ResponseEntity.ok(activeProducts);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}