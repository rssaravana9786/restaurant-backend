package com.rs_invoice.demo.repository;

import com.rs_invoice.demo.model.Tables;
import java.util.List;
import java.util.Optional;

public interface TablesRepo {
    Tables createTable(String companyId, Tables table);
    List<Tables> findAllByCompanyId(String companyId);
    Optional<Tables> findTableByNameOnCompany(String companyId, String name);
    Optional<Tables> findTableByIdOnCompany(String companyId, String tableId);
    Tables updateTable(String companyId, String tableId, Tables updatedTable);
    boolean deleteTable(String companyId, String tableId);
    void bulkInsert(String companyId, List<Tables> tables);
    List<Tables> findTablesByStatus(String companyId, String status);
    List<Tables> findTablesByCapacityRange(String companyId, int minCapacity, int maxCapacity);
    boolean updateTableStatus(String companyId, String tableId, String status);
    long countTablesByCompanyId(String companyId);
}