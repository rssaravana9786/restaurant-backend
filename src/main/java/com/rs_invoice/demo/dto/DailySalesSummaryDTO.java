package com.rs_invoice.demo.dto;

import java.util.List;

public class DailySalesSummaryDTO {
    private String date;
    private int numberOfBills;
    private double totalSales;
    private double totalGST;
    private double totalDiscount;
    private int totalPersons;
    private double averageBillValue;
    private List<HourlySalesDTO> hourlyBreakdown;

    // Getters and Setters
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public int getNumberOfBills() { return numberOfBills; }
    public void setNumberOfBills(int numberOfBills) { this.numberOfBills = numberOfBills; }

    public double getTotalSales() { return totalSales; }
    public void setTotalSales(double totalSales) { this.totalSales = totalSales; }

    public double getTotalGST() { return totalGST; }
    public void setTotalGST(double totalGST) { this.totalGST = totalGST; }

    public double getTotalDiscount() { return totalDiscount; }
    public void setTotalDiscount(double totalDiscount) { this.totalDiscount = totalDiscount; }

    public int getTotalPersons() { return totalPersons; }
    public void setTotalPersons(int totalPersons) { this.totalPersons = totalPersons; }

    public double getAverageBillValue() {
        if (numberOfBills > 0) return totalSales / numberOfBills;
        return 0;
    }
    public void setAverageBillValue(double averageBillValue) { this.averageBillValue = averageBillValue; }

    public List<HourlySalesDTO> getHourlyBreakdown() { return hourlyBreakdown; }
    public void setHourlyBreakdown(List<HourlySalesDTO> hourlyBreakdown) { this.hourlyBreakdown = hourlyBreakdown; }

    public static class HourlySalesDTO {
        private String hour;
        private int numberOfBills;
        private double totalSales;

        public HourlySalesDTO() {}

        public HourlySalesDTO(String hour, int numberOfBills, double totalSales) {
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
}


