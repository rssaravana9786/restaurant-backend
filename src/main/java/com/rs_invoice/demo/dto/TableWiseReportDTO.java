package com.rs_invoice.demo.dto;

public class TableWiseReportDTO {
    private String table;
    private int numberOfBills;
    private double totalSales;
    private int totalPersons;
    private double averageBillValue;
    private String mostUsedSalesMode;
    private String mostCommonCaptain;
    private int averageOccupancyTime; // in minutes
    private double utilizationPercentage;

    // Constructors
    public TableWiseReportDTO() {}

    public TableWiseReportDTO(String table) {
        this.table = table;
    }

    // Getters and Setters
    public String getTable() {
        return table;
    }

    public void setTable(String table) {
        this.table = table;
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

    public String getMostUsedSalesMode() {
        return mostUsedSalesMode;
    }

    public void setMostUsedSalesMode(String mostUsedSalesMode) {
        this.mostUsedSalesMode = mostUsedSalesMode;
    }

    public String getMostCommonCaptain() {
        return mostCommonCaptain;
    }

    public void setMostCommonCaptain(String mostCommonCaptain) {
        this.mostCommonCaptain = mostCommonCaptain;
    }

    public int getAverageOccupancyTime() {
        return averageOccupancyTime;
    }

    public void setAverageOccupancyTime(int averageOccupancyTime) {
        this.averageOccupancyTime = averageOccupancyTime;
    }

    public double getUtilizationPercentage() {
        return utilizationPercentage;
    }

    public void setUtilizationPercentage(double utilizationPercentage) {
        this.utilizationPercentage = utilizationPercentage;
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

    public double getSalesPerHour() {
        if (averageOccupancyTime > 0) {
            return (totalSales / numberOfBills) * (60.0 / averageOccupancyTime);
        }
        return totalSales;
    }

    @Override
    public String toString() {
        return "TableWiseReportDTO{" +
                "table='" + table + '\'' +
                ", numberOfBills=" + numberOfBills +
                ", totalSales=" + totalSales +
                ", totalPersons=" + totalPersons +
                ", averageBillValue=" + getAverageBillValue() +
                ", averagePersonsPerBill=" + getAveragePersonsPerBill() +
                '}';
    }
}