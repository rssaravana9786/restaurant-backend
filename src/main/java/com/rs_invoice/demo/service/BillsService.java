package com.rs_invoice.demo.service;

import com.rs_invoice.demo.model.Bills;
import com.rs_invoice.demo.model.BillItems;
import com.rs_invoice.demo.repository.BillsRepo;
import com.rs_invoice.demo.dto.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class BillsService {

    @Autowired
    private BillsRepo billsRepository;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    public Bills createBill(String companyId, Bills bill) {
        // Validate bill items
        if (bill.getBillItems() == null || bill.getBillItems().isEmpty()) {
            throw new IllegalArgumentException("Bill must contain at least one item");
        }

        // Validate required fields
        if (bill.getSalesMode() == null || bill.getSalesMode().isEmpty()) {
            throw new IllegalArgumentException("Sales mode is required");
        }

        if (bill.getPaymentMode() == null || bill.getPaymentMode().isEmpty()) {
            throw new IllegalArgumentException("Payment mode is required");
        }

        // Validate bill items
        for (BillItems item : bill.getBillItems()) {
            if (item.getQuantity() <= 0) {
                throw new IllegalArgumentException("Item quantity must be greater than 0");
            }
            if (item.getRate() <= 0) {
                throw new IllegalArgumentException("Item rate must be greater than 0");
            }
        }

        // Check if bill number already exists
        if (bill.getBillNo() != null && !bill.getBillNo().isEmpty()) {
            Optional<Bills> existingBill = billsRepository.findBillByBillNoOnCompany(companyId, bill.getBillNo());
            if (existingBill.isPresent()) {
                throw new IllegalArgumentException("Bill number already exists: " + bill.getBillNo());
            }
        }

        return billsRepository.createBill(companyId, bill);
    }

    public List<Bills> getAllBills(String companyId) {
        List<Bills> bills = billsRepository.findAllBillsByCompanyId(companyId);
        // Sort by date and time (most recent first)
        return bills.stream()
                .sorted((b1, b2) -> {
                    int dateCompare = b2.getDate().compareTo(b1.getDate());
                    if (dateCompare == 0) {
                        return b2.getTime().compareTo(b1.getTime());
                    }
                    return dateCompare;
                })
                .collect(Collectors.toList());
    }

    public Optional<Bills> getBillById(String companyId, String billId) {
        if (billId == null || billId.isEmpty()) {
            throw new IllegalArgumentException("Bill ID cannot be null or empty");
        }
        return billsRepository.findBillByIdOnCompany(companyId, billId);
    }

    public Optional<Bills> getBillByBillNo(String companyId, String billNo) {
        if (billNo == null || billNo.isEmpty()) {
            throw new IllegalArgumentException("Bill number cannot be null or empty");
        }
        return billsRepository.findBillByBillNoOnCompany(companyId, billNo);
    }

    public Bills updateBill(String companyId, String billId, Bills updatedBill) {
        // Check if bill exists
        Optional<Bills> existingBill = billsRepository.findBillByIdOnCompany(companyId, billId);
        if (existingBill.isEmpty()) {
            throw new RuntimeException("Bill not found with id: " + billId);
        }

        // Validate bill number uniqueness if changed
        Bills currentBill = existingBill.get();
        if (updatedBill.getBillNo() != null &&
                !updatedBill.getBillNo().equals(currentBill.getBillNo())) {
            Optional<Bills> existingByBillNo = billsRepository.findBillByBillNoOnCompany(
                    companyId, updatedBill.getBillNo());
            if (existingByBillNo.isPresent() &&
                    !existingByBillNo.get().getId().equals(billId)) {
                throw new IllegalArgumentException("Bill number already exists: " + updatedBill.getBillNo());
            }
        }

        // Preserve date and time
        updatedBill.setDate(currentBill.getDate());
        updatedBill.setTime(currentBill.getTime());

        return billsRepository.updateBill(companyId, billId, updatedBill);
    }

    public boolean deleteBill(String companyId, String billId) {
        if (billId == null || billId.isEmpty()) {
            throw new IllegalArgumentException("Bill ID cannot be null or empty");
        }

        return billsRepository.deleteBill(companyId, billId);
    }

    public boolean markBillAsPrinted(String companyId, String billId) {
        if (billId == null || billId.isEmpty()) {
            throw new IllegalArgumentException("Bill ID cannot be null or empty");
        }

        return billsRepository.markBillAsPrinted(companyId, billId);
    }

    // Report methods
    public List<ItemWiseReportDTO> getItemWiseReport(String companyId, String fromDate, String toDate) {
        validateDates(fromDate, toDate);
        return billsRepository.getItemWiseReport(companyId, fromDate, toDate);
    }

    public List<BillWiseReportDTO> getBillWiseReport(String companyId, String fromDate, String toDate) {
        validateDates(fromDate, toDate);
        return billsRepository.getBillWiseReport(companyId, fromDate, toDate);
    }

    public List<SalesmanWiseReportDTO> getSalesmanWiseReport(String companyId, String fromDate, String toDate) {
        validateDates(fromDate, toDate);
        return billsRepository.getSalesmanWiseReport(companyId, fromDate, toDate);
    }

    public List<CaptainWiseReportDTO> getCaptainWiseReport(String companyId, String fromDate, String toDate) {
        validateDates(fromDate, toDate);
        return billsRepository.getCaptainWiseReport(companyId, fromDate, toDate);
    }

    public List<TableWiseReportDTO> getTableWiseReport(String companyId, String fromDate, String toDate) {
        validateDates(fromDate, toDate);
        return billsRepository.getTableWiseReport(companyId, fromDate, toDate);
    }

    public SalesTerminalReportDTO getSalesTerminalReport(String companyId, String fromDate, String toDate) {
        validateDates(fromDate, toDate);
        return billsRepository.getSalesTerminalReport(companyId, fromDate, toDate);
    }

    public List<SalesModeWiseReportDTO> getSalesModeWiseReport(String companyId, String fromDate, String toDate) {
        validateDates(fromDate, toDate);
        return billsRepository.getSalesModeWiseReport(companyId, fromDate, toDate);
    }

    public List<PaymentModeWiseReportDTO> getPaymentModeWiseReport(String companyId, String fromDate, String toDate) {
        validateDates(fromDate, toDate);
        return billsRepository.getPaymentModeWiseReport(companyId, fromDate, toDate);
    }

    // Query methods
    public List<Bills> getBillsByDateRange(String companyId, String fromDate, String toDate) {
        validateDates(fromDate, toDate);
        return billsRepository.findBillsByDateRange(companyId, fromDate, toDate);
    }

    public List<Bills> getBillsBySalesMan(String companyId, String salesMan, String fromDate, String toDate) {
        validateDates(fromDate, toDate);
        if (salesMan == null || salesMan.isEmpty()) {
            throw new IllegalArgumentException("Salesman name cannot be null or empty");
        }
        return billsRepository.findBillsBySalesMan(companyId, salesMan, fromDate, toDate);
    }

    public List<Bills> getBillsByCaptain(String companyId, String captain, String fromDate, String toDate) {
        validateDates(fromDate, toDate);
        if (captain == null || captain.isEmpty()) {
            throw new IllegalArgumentException("Captain name cannot be null or empty");
        }
        return billsRepository.findBillsByCaptain(companyId, captain, fromDate, toDate);
    }

    public List<Bills> getBillsByTable(String companyId, String table, String fromDate, String toDate) {
        validateDates(fromDate, toDate);
        if (table == null || table.isEmpty()) {
            throw new IllegalArgumentException("Table cannot be null or empty");
        }
        return billsRepository.findBillsByTable(companyId, table, fromDate, toDate);
    }

    public List<Bills> getBillsBySalesMode(String companyId, String salesMode, String fromDate, String toDate) {
        validateDates(fromDate, toDate);
        if (salesMode == null || salesMode.isEmpty()) {
            throw new IllegalArgumentException("Sales mode cannot be null or empty");
        }
        return billsRepository.findBillsBySalesMode(companyId, salesMode, fromDate, toDate);
    }

    public List<Bills> getBillsByPaymentMode(String companyId, String paymentMode, String fromDate, String toDate) {
        validateDates(fromDate, toDate);
        if (paymentMode == null || paymentMode.isEmpty()) {
            throw new IllegalArgumentException("Payment mode cannot be null or empty");
        }
        return billsRepository.findBillsByPaymentMode(companyId, paymentMode, fromDate, toDate);
    }

    public List<Bills> getTodayBills(String companyId) {
        return billsRepository.findTodayBills(companyId);
    }

    public List<Bills> getUnprintedBills(String companyId) {
        return billsRepository.findUnprintedBills(companyId);
    }

    // Statistics methods
    public double getTotalSalesAmount(String companyId, String fromDate, String toDate) {
        validateDates(fromDate, toDate);
        return billsRepository.getTotalSalesAmount(companyId, fromDate, toDate);
    }

    public int getTotalNumberOfBills(String companyId, String fromDate, String toDate) {
        validateDates(fromDate, toDate);
        return billsRepository.getTotalNumberOfBills(companyId, fromDate, toDate);
    }

    public double getTotalGSTAmount(String companyId, String fromDate, String toDate) {
        validateDates(fromDate, toDate);
        return billsRepository.getTotalGSTAmount(companyId, fromDate, toDate);
    }

    public double getTotalDiscountAmount(String companyId, String fromDate, String toDate) {
        validateDates(fromDate, toDate);
        return billsRepository.getTotalDiscountAmount(companyId, fromDate, toDate);
    }

    // Dashboard statistics
    public DashboardStatsDTO getDashboardStats(String companyId) {
        String today = LocalDate.now().format(DATE_FORMATTER);
        String yesterday = LocalDate.now().minusDays(1).format(DATE_FORMATTER);

        DashboardStatsDTO stats = new DashboardStatsDTO();

        // Today's stats
        SalesTerminalReportDTO todayReport = getSalesTerminalReport(companyId, today, today);
        stats.setTodaySales(todayReport.getTotalSalesAmount());
        stats.setTodayBills(todayReport.getNumberOfBills());
        stats.setTodayGST(todayReport.getTotalGSTAmount());
        stats.setTodayDiscount(todayReport.getTotalDiscount());

        // Yesterday's stats for comparison
        SalesTerminalReportDTO yesterdayReport = getSalesTerminalReport(companyId, yesterday, yesterday);
        stats.setYesterdaySales(yesterdayReport.getTotalSalesAmount());
        stats.setYesterdayBills(yesterdayReport.getNumberOfBills());

        // Calculate percentage changes
        if (yesterdayReport.getTotalSalesAmount() > 0) {
            double salesChange = ((todayReport.getTotalSalesAmount() - yesterdayReport.getTotalSalesAmount())
                    / yesterdayReport.getTotalSalesAmount()) * 100;
            stats.setSalesChangePercentage(salesChange);
        }

        if (yesterdayReport.getNumberOfBills() > 0) {
            double billsChange = ((todayReport.getNumberOfBills() - yesterdayReport.getNumberOfBills())
                    / (double) yesterdayReport.getNumberOfBills()) * 100;
            stats.setBillsChangePercentage(billsChange);
        }

        // Get unprinted bills count
        List<Bills> todayUnprinted = getTodayBills(companyId).stream()
                .filter(bill -> !bill.isPrinted())
                .collect(Collectors.toList());
        stats.setUnprintedBills(todayUnprinted.size());

        // Get top selling items
        List<ItemWiseReportDTO> todayItems = getItemWiseReport(companyId, today, today);
        todayItems.sort((a, b) -> Double.compare(b.getTotalAmount(), a.getTotalAmount()));
        List<ItemWiseReportDTO> topItems = todayItems.stream().limit(5).collect(Collectors.toList());
        stats.setTopSellingItems(topItems);

        // Get popular tables
        List<TableWiseReportDTO> todayTables = getTableWiseReport(companyId, today, today);
        todayTables.sort((a, b) -> Double.compare(b.getTotalSales(), a.getTotalSales()));
        List<TableWiseReportDTO> popularTables = todayTables.stream().limit(3).collect(Collectors.toList());
        stats.setPopularTables(popularTables);

        return stats;
    }

    // Bulk operations
    public void bulkInsertBills(String companyId, List<Bills> bills) {
        if (bills == null || bills.isEmpty()) {
            throw new IllegalArgumentException("Bills list cannot be null or empty");
        }

        // Validate all bills
        for (Bills bill : bills) {
            if (bill.getBillItems() == null || bill.getBillItems().isEmpty()) {
                throw new IllegalArgumentException("All bills must contain at least one item");
            }

            // Check for duplicate bill numbers
            if (bill.getBillNo() != null && !bill.getBillNo().isEmpty()) {
                Optional<Bills> existing = billsRepository.findBillByBillNoOnCompany(companyId, bill.getBillNo());
                if (existing.isPresent()) {
                    throw new IllegalArgumentException("Bill number already exists: " + bill.getBillNo());
                }
            }
        }

        billsRepository.bulkInsert(companyId, bills);
    }

    // Helper methods
    private void validateDates(String fromDate, String toDate) {
        try {
            LocalDate.parse(fromDate, DATE_FORMATTER);
            LocalDate.parse(toDate, DATE_FORMATTER);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid date format. Use yyyy-MM-dd format");
        }

        LocalDate from = LocalDate.parse(fromDate, DATE_FORMATTER);
        LocalDate to = LocalDate.parse(toDate, DATE_FORMATTER);

        if (from.isAfter(to)) {
            throw new IllegalArgumentException("From date cannot be after to date");
        }
    }

    // DTO for dashboard
    public static class DashboardStatsDTO {
        private double todaySales;
        private int todayBills;
        private double todayGST;
        private double todayDiscount;
        private double yesterdaySales;
        private int yesterdayBills;
        private double salesChangePercentage;
        private double billsChangePercentage;
        private int unprintedBills;
        private List<ItemWiseReportDTO> topSellingItems;
        private List<TableWiseReportDTO> popularTables;

        // Getters and Setters
        public double getTodaySales() { return todaySales; }
        public void setTodaySales(double todaySales) { this.todaySales = todaySales; }

        public int getTodayBills() { return todayBills; }
        public void setTodayBills(int todayBills) { this.todayBills = todayBills; }

        public double getTodayGST() { return todayGST; }
        public void setTodayGST(double todayGST) { this.todayGST = todayGST; }

        public double getTodayDiscount() { return todayDiscount; }
        public void setTodayDiscount(double todayDiscount) { this.todayDiscount = todayDiscount; }

        public double getYesterdaySales() { return yesterdaySales; }
        public void setYesterdaySales(double yesterdaySales) { this.yesterdaySales = yesterdaySales; }

        public int getYesterdayBills() { return yesterdayBills; }
        public void setYesterdayBills(int yesterdayBills) { this.yesterdayBills = yesterdayBills; }

        public double getSalesChangePercentage() { return salesChangePercentage; }
        public void setSalesChangePercentage(double salesChangePercentage) { this.salesChangePercentage = salesChangePercentage; }

        public double getBillsChangePercentage() { return billsChangePercentage; }
        public void setBillsChangePercentage(double billsChangePercentage) { this.billsChangePercentage = billsChangePercentage; }

        public int getUnprintedBills() { return unprintedBills; }
        public void setUnprintedBills(int unprintedBills) { this.unprintedBills = unprintedBills; }

        public List<ItemWiseReportDTO> getTopSellingItems() { return topSellingItems; }
        public void setTopSellingItems(List<ItemWiseReportDTO> topSellingItems) { this.topSellingItems = topSellingItems; }

        public List<TableWiseReportDTO> getPopularTables() { return popularTables; }
        public void setPopularTables(List<TableWiseReportDTO> popularTables) { this.popularTables = popularTables; }
    }
}