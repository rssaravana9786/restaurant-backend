package com.rs_invoice.demo.repository;

import com.rs_invoice.demo.model.SalesMode;
import java.util.List;
import java.util.Optional;

public interface SalesModeRepo {
    SalesMode createSalesMode(String companyId, SalesMode salesMode);
    List<SalesMode> findAllByCompanyId(String companyId);
    Optional<SalesMode> findSalesModeByNameOnCompany(String companyId, String name);
    Optional<SalesMode> findSalesModeByIdOnCompany(String companyId, String salesModeId);
    SalesMode updateSalesMode(String companyId, String salesModeId, SalesMode updatedSalesMode);
    boolean deleteSalesMode(String companyId, String salesModeId);
    void bulkInsert(String companyId, List<SalesMode> salesModes);
    List<SalesMode> findActiveSalesModesByCompanyId(String companyId);
    boolean toggleSalesModeStatus(String companyId, String salesModeId, boolean active);
}