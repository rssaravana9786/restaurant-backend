package com.rs_invoice.demo.dto;

public class PaymentModeWiseReportDTO {
    private String paymentMode;
    private int numberOfBills;
    private double totalAmount;
    private double averageBillValue;
    private double percentageOfTotalSales;
    private String mostCommonSalesMode;
    private double averageTransactionValue;
    private int numberOfTransactions;

    // Constructors
    public PaymentModeWiseReportDTO() {}

    public PaymentModeWiseReportDTO(String paymentMode) {
        this.paymentMode = paymentMode;
    }

    // Getters and Setters
    public String getPaymentMode() {
        return paymentMode;
    }

    public void setPaymentMode(String paymentMode) {
        this.paymentMode = paymentMode;
    }

    public int getNumberOfBills() {
        return numberOfBills;
    }

    public void setNumberOfBills(int numberOfBills) {
        this.numberOfBills = numberOfBills;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public double getAverageBillValue() {
        if (numberOfBills > 0) {
            return totalAmount / numberOfBills;
        }
        return 0;
    }

    public void setAverageBillValue(double averageBillValue) {
        this.averageBillValue = averageBillValue;
    }

    public double getPercentageOfTotalSales() {
        return percentageOfTotalSales;
    }

    public void setPercentageOfTotalSales(double percentageOfTotalSales) {
        this.percentageOfTotalSales = percentageOfTotalSales;
    }

    public String getMostCommonSalesMode() {
        return mostCommonSalesMode;
    }

    public void setMostCommonSalesMode(String mostCommonSalesMode) {
        this.mostCommonSalesMode = mostCommonSalesMode;
    }

    public double getAverageTransactionValue() {
        return averageTransactionValue;
    }

    public void setAverageTransactionValue(double averageTransactionValue) {
        this.averageTransactionValue = averageTransactionValue;
    }

    public int getNumberOfTransactions() {
        return numberOfTransactions;
    }

    public void setNumberOfTransactions(int numberOfTransactions) {
        this.numberOfTransactions = numberOfTransactions;
    }

    public double getPercentageOfBills() {
        return percentageOfTotalSales; // Reusing same percentage for bills
    }

    @Override
    public String toString() {
        return "PaymentModeWiseReportDTO{" +
                "paymentMode='" + paymentMode + '\'' +
                ", numberOfBills=" + numberOfBills +
                ", totalAmount=" + totalAmount +
                ", averageBillValue=" + getAverageBillValue() +
                ", percentageOfTotalSales=" + percentageOfTotalSales + "%" +
                '}';
    }
}