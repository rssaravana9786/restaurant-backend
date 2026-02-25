package com.rs_invoice.demo.repository;

import com.rs_invoice.demo.model.Salesmans;
import java.util.List;
import java.util.Optional;

public interface SalesmansRepo {
    Salesmans createSalesman(String companyId, Salesmans salesman);
    List<Salesmans> findAllByCompanyId(String companyId);
    Optional<Salesmans> findSalesmanByNameOnCompany(String companyId, String name);
    Optional<Salesmans> findSalesmanByIdOnCompany(String companyId, String salesmanId);
    Salesmans updateSalesman(String companyId, String salesmanId, Salesmans updatedSalesman);
    boolean deleteSalesman(String companyId, String salesmanId);
    void bulkInsert(String companyId, List<Salesmans> salesmen);
    Optional<Salesmans> findSalesmanByPhoneOnCompany(String companyId, String phone);
    Optional<Salesmans> findSalesmanByEmailOnCompany(String companyId, String email);
}