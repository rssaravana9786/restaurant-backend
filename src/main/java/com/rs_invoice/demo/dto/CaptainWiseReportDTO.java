package com.rs_invoice.demo.dto;

public class CaptainWiseReportDTO {
    private String captain;
    private int numberOfBills;
    private double totalSales;
    private int totalPersons;
    private double averageBillValue;
    private double totalGST;
    private double totalDiscount;
    private double averagePersonsPerBill;
    private String mostCommonTable;

    // Constructors
    public CaptainWiseReportDTO() {}

    public CaptainWiseReportDTO(String captain) {
        this.captain = captain;
    }

    // Getters and Setters
    public String getCaptain() {
        return captain;
    }

    public void setCaptain(String captain) {
        this.captain = captain;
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

    public int getTotalPersons() {
        return totalPersons;
    }

    public void setTotalPersons(int totalPersons) {
        this.totalPersons = totalPersons;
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

    public double getAveragePersonsPerBill() {
        if (numberOfBills > 0) {
            return (double) totalPersons / numberOfBills;
        }
        return 0;
    }

    public void setAveragePersonsPerBill(double averagePersonsPerBill) {
        this.averagePersonsPerBill = averagePersonsPerBill;
    }

    public String getMostCommonTable() {
        return mostCommonTable;
    }

    public void setMostCommonTable(String mostCommonTable) {
        this.mostCommonTable = mostCommonTable;
    }

    public double getSalesPerPerson() {
        if (totalPersons > 0) {
            return totalSales / totalPersons;
        }
        return 0;
    }

    @Override
    public String toString() {
        return "CaptainWiseReportDTO{" +
                "captain='" + captain + '\'' +
                ", numberOfBills=" + numberOfBills +
                ", totalSales=" + totalSales +
                ", totalPersons=" + totalPersons +
                ", averageBillValue=" + getAverageBillValue() +
                ", salesPerPerson=" + getSalesPerPerson() +
                '}';
    }
}