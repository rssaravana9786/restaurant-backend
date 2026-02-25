package com.rs_invoice.demo.dto;

public class TimeWiseReportDTO {
    private String timeSlot;
    private int numberOfBills;
    private double totalSales;
    private double averageBillValue;
    private int totalPersons;
    private double salesPerHour;
    private String peakItem;
    private String mostActiveCaptain;

    // Getters and Setters
    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }

    public int getNumberOfBills() { return numberOfBills; }
    public void setNumberOfBills(int numberOfBills) { this.numberOfBills = numberOfBills; }

    public double getTotalSales() { return totalSales; }
    public void setTotalSales(double totalSales) { this.totalSales = totalSales; }

    public double getAverageBillValue() {
        if (numberOfBills > 0) return totalSales / numberOfBills;
        return 0;
    }
    public void setAverageBillValue(double averageBillValue) { this.averageBillValue = averageBillValue; }

    public int getTotalPersons() { return totalPersons; }
    public void setTotalPersons(int totalPersons) { this.totalPersons = totalPersons; }

    public double getSalesPerHour() { return salesPerHour; }
    public void setSalesPerHour(double salesPerHour) { this.salesPerHour = salesPerHour; }

    public String getPeakItem() { return peakItem; }
    public void setPeakItem(String peakItem) { this.peakItem = peakItem; }

    public String getMostActiveCaptain() { return mostActiveCaptain; }
    public void setMostActiveCaptain(String mostActiveCaptain) { this.mostActiveCaptain = mostActiveCaptain; }

    public double getAveragePersonsPerBill() {
        if (numberOfBills > 0) return (double) totalPersons / numberOfBills;
        return 0;
    }
}