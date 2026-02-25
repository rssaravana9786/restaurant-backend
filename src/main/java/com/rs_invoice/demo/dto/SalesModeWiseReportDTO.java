package com.rs_invoice.demo.dto;

public class SalesModeWiseReportDTO {
    private String salesMode;
    private int numberOfBills;
    private double totalSales;
    private double averageBillValue;
    private int totalPersons;
    private double totalGST;
    private double totalDiscount;
    private double percentageOfTotalSales;
    private String mostCommonPaymentMode;

    // Constructors
    public SalesModeWiseReportDTO() {}

    public SalesModeWiseReportDTO(String salesMode) {
        this.salesMode = salesMode;
    }

    // Getters and Setters
    public String getSalesMode() {
        return salesMode;
    }

    public void setSalesMode(String salesMode) {
        this.salesMode = salesMode;
    }

    public int getNumberOfBills() {
        return numberOfBills;
    }

    public void setNumberOfBills(int numberOfBills) {
        this.numberOfBills = numberOfBills;
    }

    public double getTotalSales() {
        return totalSales;
    }

    public void setTotalSales(double totalSales) {
        this.totalSales = totalSales;
    }

    public double getAverageBillValue() {
        if (numberOfBills > 0) {
            return totalSales / numberOfBills;
        }
        return 0;
    }

    public void setAverageBillValue(double averageBillValue) {
        this.averageBillValue = averageBillValue;
    }

    public int getTotalPersons() {
        return totalPersons;
    }

    public void setTotalPersons(int totalPersons) {
        this.totalPersons = totalPersons;
    }

    public double getTotalGST() {
        return totalGST;
    }

    public void setTotalGST(double totalGST) {
        this.totalGST = totalGST;
    }

    public double getTotalDiscount() {
        return totalDiscount;
    }

    public void setTotalDiscount(double totalDiscount) {
        this.totalDiscount = totalDiscount;
    }

    public double getPercentageOfTotalSales() {
        return percentageOfTotalSales;
    }

    public void setPercentageOfTotalSales(double percentageOfTotalSales) {
        this.percentageOfTotalSales = percentageOfTotalSales;
    }

    public String getMostCommonPaymentMode() {
        return mostCommonPaymentMode;
    }

    public void setMostCommonPaymentMode(String mostCommonPaymentMode) {
        this.mostCommonPaymentMode = mostCommonPaymentMode;
    }

    public double getAveragePersonsPerBill() {
        if (numberOfBills > 0) {
            return (double) totalPersons / numberOfBills;
        }
        return 0;
    }

    public double getSalesPerPerson() {
        if (totalPersons > 0) {
            return totalSales / totalPersons;
        }
        return 0;
    }

    public double getGSTPercentage() {
        if (totalSales > 0) {
            return (totalGST / totalSales) * 100;
        }
        return 0;
    }

    @Override
    public String toString() {
        return "SalesModeWiseReportDTO{" +
                "salesMode='" + salesMode + '\'' +
                ", numberOfBills=" + numberOfBills +
                ", totalSales=" + totalSales +
                ", averageBillValue=" + getAverageBillValue() +
                ", percentageOfTotalSales=" + percentageOfTotalSales + "%" +
                '}';
    }
}