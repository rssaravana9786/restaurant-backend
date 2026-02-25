package com.rs_invoice.demo.repository;

import com.rs_invoice.demo.model.Bills;
import com.rs_invoice.demo.dto.*;
import java.util.List;
import java.util.Optional;

public interface BillsRepo {
    // Basic CRUD operations
    Bills createBill(String companyId, Bills bill);
    List<Bills> findAllBillsByCompanyId(String companyId);
    Optional<Bills> findBillByIdOnCompany(String companyId, String billId);
    Optional<Bills> findBillByBillNoOnCompany(String companyId, String billNo);
    Bills updateBill(String companyId, String billId, Bills updatedBill);
    boolean deleteBill(String companyId, String billId);
    boolean markBillAsPrinted(String companyId, String billId);

    // Report Methods
    List<ItemWiseReportDTO> getItemWiseReport(String companyId, String fromDate, String toDate);
    List<BillWiseReportDTO> getBillWiseReport(String companyId, String fromDate, String toDate);
    List<SalesmanWiseReportDTO> getSalesmanWiseReport(String companyId, String fromDate, String toDate);
    List<CaptainWiseReportDTO> getCaptainWiseReport(String companyId, String fromDate, String toDate);
    List<TableWiseReportDTO> getTableWiseReport(String companyId, String fromDate, String toDate);
    SalesTerminalReportDTO getSalesTerminalReport(String companyId, String fromDate, String toDate);
    List<SalesModeWiseReportDTO> getSalesModeWiseReport(String companyId, String fromDate, String toDate);
    List<PaymentModeWiseReportDTO> getPaymentModeWiseReport(String companyId, String fromDate, String toDate);

    // Additional query methods
    List<Bills> findBillsByDateRange(String companyId, String fromDate, String toDate);
    List<Bills> findBillsBySalesMan(String companyId, String salesMan, String fromDate, String toDate);
    List<Bills> findBillsByCaptain(String companyId, String captain, String fromDate, String toDate);
    List<Bills> findBillsByTable(String companyId, String table, String fromDate, String toDate);
    List<Bills> findBillsBySalesMode(String companyId, String salesMode, String fromDate, String toDate);
    List<Bills> findBillsByPaymentMode(String companyId, String paymentMode, String fromDate, String toDate);
    List<Bills> findTodayBills(String companyId);
    List<Bills> findUnprintedBills(String companyId);

    // Statistics methods
    double getTotalSalesAmount(String companyId, String fromDate, String toDate);
    int getTotalNumberOfBills(String companyId, String fromDate, String toDate);
    double getTotalGSTAmount(String companyId, String fromDate, String toDate);
    double getTotalDiscountAmount(String companyId, String fromDate, String toDate);

    // Bulk operations
    void bulkInsert(String companyId, List<Bills> bills);
}