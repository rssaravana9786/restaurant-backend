package com.rs_invoice.demo.repository;

import com.mongodb.client.result.UpdateResult;
import com.rs_invoice.demo.model.Bills;
import com.rs_invoice.demo.model.BillItems;
import com.rs_invoice.demo.dto.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Repository
public class BillsImpl implements BillsRepo {

    @Autowired
    private MongoTemplate mongoTemplate;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Override
    public Bills createBill(String companyId, Bills bill) {
        // Generate ID if not provided
        if (bill.getId() == null || bill.getId().isEmpty()) {
            bill.setId(UUID.randomUUID().toString());
        }

        // Generate bill number if not provided
        if (bill.getBillNo() == null || bill.getBillNo().isEmpty()) {
            String billNo = generateBillNumber(companyId);
            bill.setBillNo(billNo);
        }

        // Set current date and time if not provided
        if (bill.getDate() == null || bill.getDate().isEmpty()) {
            bill.setDate(LocalDate.now().format(DATE_FORMATTER));
        }
        if (bill.getTime() == null || bill.getTime().isEmpty()) {
            bill.setTime(LocalDate.now().format(DateTimeFormatter.ofPattern("HH:mm:ss")));
        }

        // Calculate totals if not provided
        calculateAndSetTotals(bill);

        Query query = new Query(Criteria.where("_id").is(companyId));
        Update update = new Update().push("bills", bill);

        UpdateResult result = mongoTemplate.updateFirst(query, update, "company");

        if (result.getMatchedCount() == 0) {
            throw new RuntimeException("Company not found with ID: " + companyId);
        }

        return bill;
    }

    private String generateBillNumber(String companyId) {
        LocalDate today = LocalDate.now();
        String datePrefix = today.format(DateTimeFormatter.ofPattern("yyMMdd"));

        List<Bills> todayBills = findTodayBills(companyId);
        int sequence = todayBills.size() + 1;
        return datePrefix + String.format("%04d", sequence);
    }

    private void calculateAndSetTotals(Bills bill) {
        if (bill.getBillItems() != null && !bill.getBillItems().isEmpty()) {
            // Calculate total quantity
            int totalQty = bill.getBillItems().stream()
                    .mapToInt(BillItems::getQuantity)
                    .sum();
            bill.setTotalQty(totalQty);

            // Calculate total amount
            double totalAmount = bill.getBillItems().stream()
                    .mapToDouble(item -> item.getQuantity() * item.getRate())
                    .sum();

            // Apply discounts
            if (bill.getDiscountPercent() > 0) {
                double discountAmount = totalAmount * (bill.getDiscountPercent() / 100);
                bill.setDiscountAmount(discountAmount);
                totalAmount -= discountAmount;
            } else if (bill.getDiscountAmount() > 0) {
                totalAmount -= bill.getDiscountAmount();
            }

            // Apply less amount
            if (bill.getLessAmount() > 0) {
                totalAmount -= bill.getLessAmount();
            }

            // Apply round off
            if (bill.getRoundOff() != 0) {
                totalAmount += bill.getRoundOff();
            }

            bill.setTotalAmount((int) Math.round(totalAmount));
        }
    }

    @Override
    public List<Bills> findAllBillsByCompanyId(String companyId) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("bills"),
                Aggregation.replaceRoot("bills")
        );

        return mongoTemplate.aggregate(aggregation, "company", Bills.class).getMappedResults();
    }

    @Override
    public Optional<Bills> findBillByIdOnCompany(String companyId, String billId) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("bills"),
                Aggregation.match(Criteria.where("bills._id").is(billId)),
                Aggregation.replaceRoot("bills")
        );

        List<Bills> results = mongoTemplate.aggregate(aggregation, "company", Bills.class).getMappedResults();
        return results.stream().findFirst();
    }

    @Override
    public Optional<Bills> findBillByBillNoOnCompany(String companyId, String billNo) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("bills"),
                Aggregation.match(Criteria.where("bills.billNo").is(billNo)),
                Aggregation.replaceRoot("bills")
        );

        List<Bills> results = mongoTemplate.aggregate(aggregation, "company", Bills.class).getMappedResults();
        return results.stream().findFirst();
    }

    @Override
    public Bills updateBill(String companyId, String billId, Bills updatedBill) {
        // First verify the bill exists
        findBillByIdOnCompany(companyId, billId)
                .orElseThrow(() -> new RuntimeException("Bill not found with ID: " + billId));

        // Set the ID for the updated bill
        updatedBill.setId(billId);

        // Recalculate totals
        calculateAndSetTotals(updatedBill);

        Query query = new Query(
                Criteria.where("_id").is(companyId)
                        .and("bills._id").is(billId)
        );

        Update update = new Update()
                .set("bills.$.billNo", updatedBill.getBillNo())
                .set("bills.$.totalQty", updatedBill.getTotalQty())
                .set("bills.$.totalAmount", updatedBill.getTotalAmount())
                .set("bills.$.roundOff", updatedBill.getRoundOff())
                .set("bills.$.discountPercent", updatedBill.getDiscountPercent())
                .set("bills.$.discountAmount", updatedBill.getDiscountAmount())
                .set("bills.$.lessAmount", updatedBill.getLessAmount())
                .set("bills.$.salesMan", updatedBill.getSalesMan())
                .set("bills.$.table", updatedBill.getTable())
                .set("bills.$.salesMode", updatedBill.getSalesMode())
                .set("bills.$.captain", updatedBill.getCaptain())
                .set("bills.$.persons", updatedBill.getPersons())
                .set("bills.$.parcelTokenNo", updatedBill.getParcelTokenNo())
                .set("bills.$.isPrinted", updatedBill.isPrinted())
                .set("bills.$.paymentMode", updatedBill.getPaymentMode())
                .set("bills.$.billItems", updatedBill.getBillItems());

        UpdateResult result = mongoTemplate.updateFirst(query, update, "company");

        if (result.getMatchedCount() == 0) {
            throw new RuntimeException("Bill not found for update");
        }

        return updatedBill;
    }

    @Override
    public boolean deleteBill(String companyId, String billId) {
        Query query = new Query(Criteria.where("_id").is(companyId));

        Update update = new Update()
                .pull("bills", new org.bson.Document("_id", billId));

        UpdateResult result = mongoTemplate.updateFirst(query, update, "company");

        return result.getModifiedCount() > 0;
    }

    @Override
    public boolean markBillAsPrinted(String companyId, String billId) {
        Query query = new Query(
                Criteria.where("_id").is(companyId)
                        .and("bills._id").is(billId)
        );

        Update update = new Update().set("bills.$.isPrinted", true);

        UpdateResult result = mongoTemplate.updateFirst(query, update, "company");

        return result.getModifiedCount() > 0;
    }

    @Override
    public List<Bills> findBillsByDateRange(String companyId, String fromDate, String toDate) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("bills"),
                Aggregation.match(Criteria.where("bills.date").gte(fromDate).lte(toDate)),
                Aggregation.replaceRoot("bills")
        );

        return mongoTemplate.aggregate(aggregation, "company", Bills.class).getMappedResults();
    }

    @Override
    public List<Bills> findBillsBySalesMan(String companyId, String salesMan, String fromDate, String toDate) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("bills"),
                Aggregation.match(Criteria.where("bills.salesMan").is(salesMan)
                        .and("bills.date").gte(fromDate).lte(toDate)),
                Aggregation.replaceRoot("bills")
        );

        return mongoTemplate.aggregate(aggregation, "company", Bills.class).getMappedResults();
    }

    @Override
    public List<Bills> findBillsByCaptain(String companyId, String captain, String fromDate, String toDate) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("bills"),
                Aggregation.match(Criteria.where("bills.captain").is(captain)
                        .and("bills.date").gte(fromDate).lte(toDate)),
                Aggregation.replaceRoot("bills")
        );

        return mongoTemplate.aggregate(aggregation, "company", Bills.class).getMappedResults();
    }

    @Override
    public List<Bills> findBillsByTable(String companyId, String table, String fromDate, String toDate) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("bills"),
                Aggregation.match(Criteria.where("bills.table").is(table)
                        .and("bills.date").gte(fromDate).lte(toDate)),
                Aggregation.replaceRoot("bills")
        );

        return mongoTemplate.aggregate(aggregation, "company", Bills.class).getMappedResults();
    }

    @Override
    public List<Bills> findBillsBySalesMode(String companyId, String salesMode, String fromDate, String toDate) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("bills"),
                Aggregation.match(Criteria.where("bills.salesMode").is(salesMode)
                        .and("bills.date").gte(fromDate).lte(toDate)),
                Aggregation.replaceRoot("bills")
        );

        return mongoTemplate.aggregate(aggregation, "company", Bills.class).getMappedResults();
    }

    @Override
    public List<Bills> findBillsByPaymentMode(String companyId, String paymentMode, String fromDate, String toDate) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("bills"),
                Aggregation.match(Criteria.where("bills.paymentMode").is(paymentMode)
                        .and("bills.date").gte(fromDate).lte(toDate)),
                Aggregation.replaceRoot("bills")
        );

        return mongoTemplate.aggregate(aggregation, "company", Bills.class).getMappedResults();
    }

    @Override
    public List<Bills> findTodayBills(String companyId) {
        String today = LocalDate.now().format(DATE_FORMATTER);
        return findBillsByDateRange(companyId, today, today);
    }

    @Override
    public List<Bills> findUnprintedBills(String companyId) {
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("bills"),
                Aggregation.match(Criteria.where("bills.isPrinted").is(false)),
                Aggregation.replaceRoot("bills")
        );

        return mongoTemplate.aggregate(aggregation, "company", Bills.class).getMappedResults();
    }

    // REPORT METHODS
    @Override
    public List<ItemWiseReportDTO> getItemWiseReport(String companyId, String fromDate, String toDate) {
        List<Bills> bills = findBillsByDateRange(companyId, fromDate, toDate);

        Map<String, ItemWiseReportDTO> itemMap = new HashMap<>();

        for (Bills bill : bills) {
            if (bill.getBillItems() != null) {
                for (BillItems item : bill.getBillItems()) {
                    String key = item.getProductCode() + "|" + item.getProductName();

                    ItemWiseReportDTO report = itemMap.getOrDefault(key, new ItemWiseReportDTO());
                    report.setItemCode(item.getProductCode());
                    report.setItemName(item.getProductName());
                    report.setTotalQuantity(report.getTotalQuantity() + item.getQuantity());
                    report.setTotalAmount(report.getTotalAmount() + (item.getQuantity() * item.getRate()));
                    report.setTotalGST(report.getTotalGST() + item.getGstAmount());
                    report.setTotalCGST(report.getTotalCGST() + (item.getGstAmount() / 2));
                    report.setTotalSGST(report.getTotalSGST() + (item.getGstAmount() / 2));

                    itemMap.put(key, report);
                }
            }
        }

        return new ArrayList<>(itemMap.values());
    }

    @Override
    public List<BillWiseReportDTO> getBillWiseReport(String companyId, String fromDate, String toDate) {
        List<Bills> bills = findBillsByDateRange(companyId, fromDate, toDate);

        return bills.stream().map(bill -> {
            BillWiseReportDTO report = new BillWiseReportDTO();
            report.setBillNo(bill.getBillNo());
            report.setDate(bill.getDate());
            report.setTime(bill.getTime());
            report.setSalesMode(bill.getSalesMode());
            report.setTable(bill.getTable());
            report.setPersons(bill.getPersons());
            report.setSalesman(bill.getSalesMan());
            report.setCaptain(bill.getCaptain());
            report.setTotalAmount(bill.getTotalAmount());
            report.setDiscount(bill.getDiscountAmount());
            report.setPaymentMode(bill.getPaymentMode());

            double gstAmount = 0;
            if (bill.getBillItems() != null) {
                gstAmount = bill.getBillItems().stream()
                        .mapToDouble(BillItems::getGstAmount)
                        .sum();
            }
            report.setGstAmount(gstAmount);

            return report;
        }).collect(Collectors.toList());
    }

    @Override
    public List<SalesmanWiseReportDTO> getSalesmanWiseReport(String companyId, String fromDate, String toDate) {
        List<Bills> bills = findBillsByDateRange(companyId, fromDate, toDate);

        Map<String, SalesmanWiseReportDTO> salesmanMap = new HashMap<>();

        for (Bills bill : bills) {
            String salesman = bill.getSalesMan() != null ? bill.getSalesMan() : "Unknown";

            SalesmanWiseReportDTO report = salesmanMap.getOrDefault(salesman, new SalesmanWiseReportDTO());
            report.setSalesman(salesman);
            report.setNumberOfBills(report.getNumberOfBills() + 1);
            report.setTotalSales(report.getTotalSales() + bill.getTotalAmount());

            double gstAmount = 0;
            if (bill.getBillItems() != null) {
                gstAmount = bill.getBillItems().stream()
                        .mapToDouble(BillItems::getGstAmount)
                        .sum();
            }
            report.setTotalGST(report.getTotalGST() + gstAmount);

            salesmanMap.put(salesman, report);
        }

        salesmanMap.values().forEach(report -> {
            if (report.getNumberOfBills() > 0) {
                report.setAverageBillValue(report.getTotalSales() / report.getNumberOfBills());
            }
        });

        return new ArrayList<>(salesmanMap.values());
    }

    @Override
    public List<CaptainWiseReportDTO> getCaptainWiseReport(String companyId, String fromDate, String toDate) {
        List<Bills> bills = findBillsByDateRange(companyId, fromDate, toDate);

        Map<String, CaptainWiseReportDTO> captainMap = new HashMap<>();

        for (Bills bill : bills) {
            String captain = bill.getCaptain() != null ? bill.getCaptain() : "Unknown";

            CaptainWiseReportDTO report = captainMap.getOrDefault(captain, new CaptainWiseReportDTO());
            report.setCaptain(captain);
            report.setNumberOfBills(report.getNumberOfBills() + 1);
            report.setTotalSales(report.getTotalSales() + bill.getTotalAmount());
            report.setTotalPersons(report.getTotalPersons() + bill.getPersons());

            captainMap.put(captain, report);
        }

        captainMap.values().forEach(report -> {
            if (report.getNumberOfBills() > 0) {
                report.setAverageBillValue(report.getTotalSales() / report.getNumberOfBills());
            }
        });

        return new ArrayList<>(captainMap.values());
    }

    @Override
    public List<TableWiseReportDTO> getTableWiseReport(String companyId, String fromDate, String toDate) {
        List<Bills> bills = findBillsByDateRange(companyId, fromDate, toDate);

        Map<String, TableWiseReportDTO> tableMap = new HashMap<>();
        Map<String, Map<String, Integer>> tableSalesModeMap = new HashMap<>();

        for (Bills bill : bills) {
            String table = bill.getTable() != null ? bill.getTable() : "Unknown";

            TableWiseReportDTO report = tableMap.getOrDefault(table, new TableWiseReportDTO());
            report.setTable(table);
            report.setNumberOfBills(report.getNumberOfBills() + 1);
            report.setTotalSales(report.getTotalSales() + bill.getTotalAmount());
            report.setTotalPersons(report.getTotalPersons() + bill.getPersons());

            Map<String, Integer> salesModeCount = tableSalesModeMap.getOrDefault(table, new HashMap<>());
            String salesMode = bill.getSalesMode() != null ? bill.getSalesMode() : "Unknown";
            salesModeCount.put(salesMode, salesModeCount.getOrDefault(salesMode, 0) + 1);
            tableSalesModeMap.put(table, salesModeCount);

            tableMap.put(table, report);
        }

        tableMap.values().forEach(report -> {
            if (report.getNumberOfBills() > 0) {
                report.setAverageBillValue(report.getTotalSales() / report.getNumberOfBills());
            }

            Map<String, Integer> salesModeCount = tableSalesModeMap.get(report.getTable());
            if (salesModeCount != null && !salesModeCount.isEmpty()) {
                String mostUsed = salesModeCount.entrySet().stream()
                        .max(Map.Entry.comparingByValue())
                        .map(Map.Entry::getKey)
                        .orElse("Unknown");
                report.setMostUsedSalesMode(mostUsed);
            }
        });

        return new ArrayList<>(tableMap.values());
    }

    @Override
    public SalesTerminalReportDTO getSalesTerminalReport(String companyId, String fromDate, String toDate) {
        List<Bills> bills = findBillsByDateRange(companyId, fromDate, toDate);

        SalesTerminalReportDTO report = new SalesTerminalReportDTO();
        report.setFromDate(fromDate);
        report.setToDate(toDate);
        report.setNumberOfBills(bills.size());

        double totalSales = 0;
        double totalGST = 0;
        double totalDiscount = 0;

        for (Bills bill : bills) {
            totalSales += bill.getTotalAmount();
            totalDiscount += bill.getDiscountAmount();

            if (bill.getBillItems() != null) {
                double gstAmount = bill.getBillItems().stream()
                        .mapToDouble(BillItems::getGstAmount)
                        .sum();
                totalGST += gstAmount;
            }
        }

        report.setTotalSalesAmount(totalSales);
        report.setTotalGSTAmount(totalGST);
        report.setTotalCGST(totalGST / 2);
        report.setTotalSGST(totalGST / 2);
        report.setTotalDiscount(totalDiscount);

        if (bills.size() > 0) {
            report.setAverageBillValue(totalSales / bills.size());
        }

        return report;
    }

    @Override
    public List<SalesModeWiseReportDTO> getSalesModeWiseReport(String companyId, String fromDate, String toDate) {
        List<Bills> bills = findBillsByDateRange(companyId, fromDate, toDate);

        Map<String, SalesModeWiseReportDTO> salesModeMap = new HashMap<>();

        for (Bills bill : bills) {
            String salesMode = bill.getSalesMode() != null ? bill.getSalesMode() : "Unknown";

            SalesModeWiseReportDTO report = salesModeMap.getOrDefault(salesMode, new SalesModeWiseReportDTO());
            report.setSalesMode(salesMode);
            report.setNumberOfBills(report.getNumberOfBills() + 1);
            report.setTotalSales(report.getTotalSales() + bill.getTotalAmount());
            report.setTotalPersons(report.getTotalPersons() + bill.getPersons());

            salesModeMap.put(salesMode, report);
        }

        salesModeMap.values().forEach(report -> {
            if (report.getNumberOfBills() > 0) {
                report.setAverageBillValue(report.getTotalSales() / report.getNumberOfBills());
            }
        });

        return new ArrayList<>(salesModeMap.values());
    }

    @Override
    public List<PaymentModeWiseReportDTO> getPaymentModeWiseReport(String companyId, String fromDate, String toDate) {
        List<Bills> bills = findBillsByDateRange(companyId, fromDate, toDate);

        Map<String, PaymentModeWiseReportDTO> paymentModeMap = new HashMap<>();

        for (Bills bill : bills) {
            String paymentMode = bill.getPaymentMode() != null ? bill.getPaymentMode() : "Unknown";

            PaymentModeWiseReportDTO report = paymentModeMap.getOrDefault(paymentMode, new PaymentModeWiseReportDTO());
            report.setPaymentMode(paymentMode);
            report.setNumberOfBills(report.getNumberOfBills() + 1);
            report.setTotalAmount(report.getTotalAmount() + bill.getTotalAmount());

            paymentModeMap.put(paymentMode, report);
        }

        paymentModeMap.values().forEach(report -> {
            if (report.getNumberOfBills() > 0) {
                report.setAverageBillValue(report.getTotalAmount() / report.getNumberOfBills());
            }
        });

        return new ArrayList<>(paymentModeMap.values());
    }

    @Override
    public double getTotalSalesAmount(String companyId, String fromDate, String toDate) {
        List<Bills> bills = findBillsByDateRange(companyId, fromDate, toDate);
        return bills.stream()
                .mapToDouble(Bills::getTotalAmount)
                .sum();
    }

    @Override
    public int getTotalNumberOfBills(String companyId, String fromDate, String toDate) {
        List<Bills> bills = findBillsByDateRange(companyId, fromDate, toDate);
        return bills.size();
    }

    @Override
    public double getTotalGSTAmount(String companyId, String fromDate, String toDate) {
        List<Bills> bills = findBillsByDateRange(companyId, fromDate, toDate);

        double totalGST = 0;
        for (Bills bill : bills) {
            if (bill.getBillItems() != null) {
                totalGST += bill.getBillItems().stream()
                        .mapToDouble(BillItems::getGstAmount)
                        .sum();
            }
        }
        return totalGST;
    }

    @Override
    public double getTotalDiscountAmount(String companyId, String fromDate, String toDate) {
        List<Bills> bills = findBillsByDateRange(companyId, fromDate, toDate);
        return bills.stream()
                .mapToDouble(Bills::getDiscountAmount)
                .sum();
    }

    @Override
    public void bulkInsert(String companyId, List<Bills> bills) {
        // Generate IDs and bill numbers for bills without them
        bills.forEach(bill -> {
            if (bill.getId() == null || bill.getId().isEmpty()) {
                bill.setId(UUID.randomUUID().toString());
            }
            if (bill.getBillNo() == null || bill.getBillNo().isEmpty()) {
                String billNo = generateBillNumber(companyId);
                bill.setBillNo(billNo);
            }
            if (bill.getDate() == null || bill.getDate().isEmpty()) {
                bill.setDate(LocalDate.now().format(DATE_FORMATTER));
            }
            calculateAndSetTotals(bill);
        });

        Query query = new Query(Criteria.where("_id").is(companyId));
        Update update = new Update()
                .push("bills")
                .each(bills.toArray());

        UpdateResult result = mongoTemplate.updateFirst(query, update, "company");

        if (result.getMatchedCount() == 0) {
            throw new RuntimeException("Company not found with ID: " + companyId);
        }
    }

    // Additional helper methods
    public List<Bills> searchBillsByCustomerPhone(String companyId, String phone) {
        // This assumes phone might be stored somewhere, you can adapt this
        Aggregation aggregation = Aggregation.newAggregation(
                Aggregation.match(Criteria.where("_id").is(companyId)),
                Aggregation.unwind("bills"),
                Aggregation.match(Criteria.where("bills.customerPhone").is(phone)),
                Aggregation.replaceRoot("bills")
        );

        return mongoTemplate.aggregate(aggregation, "company", Bills.class).getMappedResults();
    }

    public long countBillsByCompanyId(String companyId) {
        Query query = new Query(Criteria.where("_id").is(companyId));
        query.fields().include("bills");

        var company = mongoTemplate.findOne(query, com.rs_invoice.demo.model.Company.class, "company");
        return company != null && company.getSales() != null ? company.getSales().size() : 0;
    }
}