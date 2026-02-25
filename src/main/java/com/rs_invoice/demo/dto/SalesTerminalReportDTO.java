package com.rs_invoice.demo.dto;

import java.util.List;
import java.util.Map;

public class SalesTerminalReportDTO {
    private String fromDate;
    private String toDate;
    private int numberOfBills;
    private double totalSalesAmount;
    private double totalGSTAmount;
    private double totalCGST;
    private double totalSGST;
    private double averageBillValue;
    private double totalDiscount;
    private double totalRoundOff;
    private double totalLessAmount;
    private int totalPersons;
    private Map<String, Integer> salesModeDistribution;
    private Map<String, Integer> paymentModeDistribution;
    private List<TopItemDTO> topSellingItems;
    private List<TopSalesmanDTO> topSalesmen;
    private PeakHourDTO peakHour;

    // Constructors
    public SalesTerminalReportDTO() {}

    public SalesTerminalReportDTO(String fromDate, String toDate) {
        this.fromDate = fromDate;
        this.toDate = toDate;
    }

    // Getters and Setters
    public String getFromDate() {
        return fromDate;
    }

    public void setFromDate(String fromDate) {
        this.fromDate = fromDate;
    }

    public String getToDate() {
        return toDate;
    }

    public void setToDate(String toDate) {
        this.toDate = toDate;
    }

    public int getNumberOfBills() {
        return numberOfBills;
    }

    public void setNumberOfBills(int numberOfBills) {
        this.numberOfBills = numberOfBills;
    }

    public double getTotalSalesAmount() {
        return totalSalesAmount;
    }

    public void setTotalSalesAmount(double totalSalesAmount) {
        this.totalSalesAmount = totalSalesAmount;
    }

    public double getTotalGSTAmount() {
        return totalGSTAmount;
    }

    public void setTotalGSTAmount(double totalGSTAmount) {
        this.totalGSTAmount = totalGSTAmount;
    }

    public double getTotalCGST() {
        return totalCGST;
    }

    public void setTotalCGST(double totalCGST) {
        this.totalCGST = totalCGST;
    }

    public double getTotalSGST() {
        return totalSGST;
    }

    public void setTotalSGST(double totalSGST) {
        this.totalSGST = totalSGST;
    }

    public double getAverageBillValue() {
        if (numberOfBills > 0) {
            return totalSalesAmount / numberOfBills;
        }
        return 0;
    }

    public void setAverageBillValue(double averageBillValue) {
        this.averageBillValue = averageBillValue;
    }

    public double getTotalDiscount() {
        return totalDiscount;
    }

    public void setTotalDiscount(double totalDiscount) {
        this.totalDiscount = totalDiscount;
    }

    public double getTotalRoundOff() {
        return totalRoundOff;
    }

    public void setTotalRoundOff(double totalRoundOff) {
        this.totalRoundOff = totalRoundOff;
    }

    public double getTotalLessAmount() {
        return totalLessAmount;
    }

    public void setTotalLessAmount(double totalLessAmount) {
        this.totalLessAmount = totalLessAmount;
    }

    public int getTotalPersons() {
        return totalPersons;
    }

    public void setTotalPersons(int totalPersons) {
        this.totalPersons = totalPersons;
    }

    public Map<String, Integer> getSalesModeDistribution() {
        return salesModeDistribution;
    }

    public void setSalesModeDistribution(Map<String, Integer> salesModeDistribution) {
        this.salesModeDistribution = salesModeDistribution;
    }

    public Map<String, Integer> getPaymentModeDistribution() {
        return paymentModeDistribution;
    }

    public void setPaymentModeDistribution(Map<String, Integer> paymentModeDistribution) {
        this.paymentModeDistribution = paymentModeDistribution;
    }

    public List<TopItemDTO> getTopSellingItems() {
        return topSellingItems;
    }

    public void setTopSellingItems(List<TopItemDTO> topSellingItems) {
        this.topSellingItems = topSellingItems;
    }

    public List<TopSalesmanDTO> getTopSalesmen() {
        return topSalesmen;
    }

    public void setTopSalesmen(List<TopSalesmanDTO> topSalesmen) {
        this.topSalesmen = topSalesmen;
    }

    public PeakHourDTO getPeakHour() {
        return peakHour;
    }

    public void setPeakHour(PeakHourDTO peakHour) {
        this.peakHour = peakHour;
    }

    public double getNetSales() {
        return totalSalesAmount - totalDiscount - totalLessAmount + totalRoundOff;
    }

    public double getAveragePersonsPerBill() {
        if (numberOfBills > 0) {
            return (double) totalPersons / numberOfBills;
        }
        return 0;
    }

    public double getGSTPercentage() {
        if (totalSalesAmount > 0) {
            return (totalGSTAmount / totalSalesAmount) * 100;
        }
        return 0;
    }

    public double getDiscountPercentage() {
        if (totalSalesAmount > 0) {
            return (totalDiscount / totalSalesAmount) * 100;
        }
        return 0;
    }

    // Inner DTO classes
    public static class TopItemDTO {
        private String itemCode;
        private String itemName;
        private int quantity;
        private double amount;

        public TopItemDTO() {}

        public TopItemDTO(String itemCode, String itemName, int quantity, double amount) {
            this.itemCode = itemCode;
            this.itemName = itemName;
            this.quantity = quantity;
            this.amount = amount;
        }

        // Getters and Setters
        public String getItemCode() { return itemCode; }
        public void setItemCode(String itemCode) { this.itemCode = itemCode; }

        public String getItemName() { return itemName; }
        public void setItemName(String itemName) { this.itemName = itemName; }

        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }

        public double getAmount() { return amount; }
        public void setAmount(double amount) { this.amount = amount; }
    }

    public static class TopSalesmanDTO {
        private String salesman;
        private int numberOfBills;
        private double totalSales;

        public TopSalesmanDTO() {}

        public TopSalesmanDTO(String salesman, int numberOfBills, double totalSales) {
            this.salesman = salesman;
            this.numberOfBills = numberOfBills;
            this.totalSales = totalSales;
        }

        // Getters and Setters
        public String getSalesman() { return salesman; }
        public void setSalesman(String salesman) { this.salesman = salesman; }

        public int getNumberOfBills() { return numberOfBills; }
        public void setNumberOfBills(int numberOfBills) { this.numberOfBills = numberOfBills; }

        public double getTotalSales() { return totalSales; }
        public void setTotalSales(double totalSales) { this.totalSales = totalSales; }
    }

    public static class PeakHourDTO {
        private String hour;
        private int numberOfBills;
        private double totalSales;

        public PeakHourDTO() {}

        public PeakHourDTO(String hour, int numberOfBills, double totalSales) {
            this.hour = hour;
            this.numberOfBills = numberOfBills;
            this.totalSales = totalSales;
        }

        // Getters and Setters
        public String getHour() { return hour; }
        public void setHour(String hour) { this.hour = hour; }

        public int getNumberOfBills() { return numberOfBills; }
        public void setNumberOfBills(int numberOfBills) { this.numberOfBills = numberOfBills; }

        public double getTotalSales() { return totalSales; }
        public void setTotalSales(double totalSales) { this.totalSales = totalSales; }
    }

    @Override
    public String toString() {
        return "SalesTerminalReportDTO{" +
                "fromDate='" + fromDate + '\'' +
                ", toDate='" + toDate + '\'' +
                ", numberOfBills=" + numberOfBills +
                ", totalSalesAmount=" + totalSalesAmount +
                ", totalGSTAmount=" + totalGSTAmount +
                ", averageBillValue=" + getAverageBillValue() +
                ", netSales=" + getNetSales() +
                '}';
    }
}