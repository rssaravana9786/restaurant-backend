package com.rs_invoice.demo.dto;

public class SalesmanWiseReportDTO {
    private String salesman;
    private int numberOfBills;
    private double totalSales;
    private double averageBillValue;
    private double totalGST;
    private double totalDiscount;
    private int totalPersons;
    private double highestBillValue;
    private double lowestBillValue;

    // Constructors
    public SalesmanWiseReportDTO() {}

    public SalesmanWiseReportDTO(String salesman) {
        this.salesman = salesman;
    }

    // Getters and Setters
    public String getSalesman() {
        return salesman;
    }

    public void setSalesman(String salesman) {
        this.salesman = salesman;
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

    public int getTotalPersons() {
        return totalPersons;
    }

    public void setTotalPersons(int totalPersons) {
        this.totalPersons = totalPersons;
    }

    public double getHighestBillValue() {
        return highestBillValue;
    }

    public void setHighestBillValue(double highestBillValue) {
        this.highestBillValue = highestBillValue;
    }

    public double getLowestBillValue() {
        return lowestBillValue;
    }

    public void setLowestBillValue(double lowestBillValue) {
        this.lowestBillValue = lowestBillValue;
    }

    public double getAveragePersonsPerBill() {
        if (numberOfBills > 0) {
            return (double) totalPersons / numberOfBills;
        }
        return 0;
    }

    @Override
    public String toString() {
        return "SalesmanWiseReportDTO{" +
                "salesman='" + salesman + '\'' +
                ", numberOfBills=" + numberOfBills +
                ", totalSales=" + totalSales +
                ", averageBillValue=" + getAverageBillValue() +
                ", totalGST=" + totalGST +
                '}';
    }
}