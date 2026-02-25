package com.rs_invoice.demo.service;

import com.rs_invoice.demo.model.Products;
import com.rs_invoice.demo.repository.ProductImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    @Autowired
    private ProductImpl productRepository;

    public Products createProduct(String companyId, Products product) {
        // Validate product code uniqueness
        Optional<Products> existingProduct = productRepository
                .findProductByCodeOnCompany(companyId, product.getCode());

        if (existingProduct.isPresent()) {
            throw new RuntimeException("Product with code " + product.getCode() + " already exists");
        }

        // Set default values
        if (product.getUnit() == null || product.getUnit().isEmpty()) {
            product.setUnit("PCS");
        }

        if (product.getBarcode() == null || product.getBarcode().isEmpty()) {
            product.setBarcode(product.getCode());
        }

        return productRepository.createProduct(companyId, product);
    }

    public List<Products> getAllProducts(String companyId) {
        return productRepository.findAllByCompanyId(companyId);
    }

    public Optional<Products> getProductById(String companyId, String productId) {
        return productRepository.findProductByIdOnCompany(companyId, productId);
    }

    public Optional<Products> getProductByCode(String companyId, String code) {
        return productRepository.findProductByCodeOnCompany(companyId, code);
    }

    public Products updateProduct(String companyId, String productId, Products updatedProduct) {
        // Check if product exists
        getProductById(companyId, productId)
                .orElseThrow(() -> new RuntimeException("Product not found with ID: " + productId));

        // Check if new code conflicts with other products
        Optional<Products> existingWithSameCode = productRepository
                .findProductByCodeOnCompany(companyId, updatedProduct.getCode());

        if (existingWithSameCode.isPresent() &&
                !existingWithSameCode.get().getId().equals(productId)) {
            throw new RuntimeException("Another product already has code: " + updatedProduct.getCode());
        }

        return productRepository.updateProduct(companyId, productId, updatedProduct);
    }

    public boolean deleteProduct(String companyId, String productId) {
        return productRepository.deleteProduct(companyId, productId);
    }

    public void importProducts(String companyId, List<Products> products) {
        // Validate all product codes are unique in the batch
        long uniqueCodes = products.stream()
                .map(Products::getCode)
                .distinct()
                .count();

        if (uniqueCodes != products.size()) {
            throw new RuntimeException("Duplicate product codes found in import batch");
        }

        // Check for conflicts with existing products
        for (Products product : products) {
            Optional<Products> existing = productRepository
                    .findProductByCodeOnCompany(companyId, product.getCode());

            if (existing.isPresent()) {
                throw new RuntimeException(
                        "Product with code " + product.getCode() + " already exists"
                );
            }
        }

        productRepository.bulkInsert(companyId, products);
    }

    public List<Products> searchProducts(String companyId, String searchTerm) {
        List<Products> allProducts = getAllProducts(companyId);

        return allProducts.stream()
                .filter(product ->
                        product.getCode().toLowerCase().contains(searchTerm.toLowerCase()) ||
                                product.getName().toLowerCase().contains(searchTerm.toLowerCase()) ||
                                (product.getBarcode() != null &&
                                        product.getBarcode().toLowerCase().contains(searchTerm.toLowerCase()))
                )
                .toList();
    }

    public boolean toggleProductActiveStatus(String companyId, String productId, boolean active) {
        return productRepository.toggleProductStatus(companyId, productId, active);
    }
}