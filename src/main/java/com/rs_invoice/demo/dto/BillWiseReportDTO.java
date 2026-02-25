package com.rs_invoice.demo.dto;

public class BillWiseReportDTO {
    private String billNo;
    private String date;
    private String time;
    private String salesMode;
    private String table;
    private int persons;
    private String salesman;
    private String captain;
    private double totalAmount;
    private double discount;
    private double gstAmount;
    private String paymentMode;
    private int totalItems;

    // Constructors
    public BillWiseReportDTO() {}

    public BillWiseReportDTO(String billNo, String date, String salesman, double totalAmount) {
        this.billNo = billNo;
        this.date = date;
        this.salesman = salesman;
        this.totalAmount = totalAmount;
    }

    // Getters and Setters
    public String getBillNo() {
        return billNo;
    }

    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getTime() {
        return time;
    }

    public void setTime(String time) {
        this.time = time;
    }

    public String getSalesMode() {
        return salesMode;
    }

    public void setSalesMode(String salesMode) {
        this.salesMode = salesMode;
    }

    public String getTable() {
        return table;
    }

    public void setTable(String table) {
        this.table = table;
    }

    public int getPersons() {
        return persons;
    }

    public void setPersons(int persons) {
        this.persons = persons;
    }

    public String getSalesman() {
        return salesman;
    }

    public void setSalesman(String salesman) {
        this.salesman = salesman;
    }

    public String getCaptain() {
        return captain;
    }

    public void setCaptain(String captain) {
        this.captain = captain;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public double getDiscount() {
        return discount;
    }

    public void setDiscount(double discount) {
        this.discount = discount;
    }

    public double getGstAmount() {
        return gstAmount;
    }

    public void setGstAmount(double gstAmount) {
        this.gstAmount = gstAmount;
    }

    public String getPaymentMode() {
        return paymentMode;
    }

    public void setPaymentMode(String paymentMode) {
        this.paymentMode = paymentMode;
    }

    public int getTotalItems() {
        return totalItems;
    }

    public void setTotalItems(int totalItems) {
        this.totalItems = totalItems;
    }

    public double getNetAmount() {
        return totalAmount - discount;
    }

    @Override
    public String toString() {
        return "BillWiseReportDTO{" +
                "billNo='" + billNo + '\'' +
                ", date='" + date + '\'' +
                ", salesman='" + salesman + '\'' +
                ", totalAmount=" + totalAmount +
                ", discount=" + discount +
                ", netAmount=" + getNetAmount() +
                '}';
    }
}