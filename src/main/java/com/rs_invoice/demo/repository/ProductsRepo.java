package com.rs_invoice.demo.repository;

import com.rs_invoice.demo.model.Products;
import java.util.List;
import java.util.Optional;

public interface ProductsRepo {
    Products createProduct(String companyId, Products product);
    List<Products> findAllByCompanyId(String companyId);
    Optional<Products> findProductByCodeOnCompany(String companyId, String code);
    Products updateProduct(String companyId, String productId, Products updatedProduct);
    boolean deleteProduct(String companyId, String productId);
    void bulkInsert(String companyId, List<Products> products);
}