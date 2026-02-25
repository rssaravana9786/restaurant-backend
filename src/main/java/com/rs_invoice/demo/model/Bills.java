package com.rs_invoice.demo.model;

import org.springframework.data.annotation.Id;
import java.util.List;

public class Bills {
    @Id
    private String id;
    private String billNo;
    private int totalQty;
    private int totalAmount;
    private double roundOff;
    private double discountPercent;
    private double discountAmount;
    private int lessAmount;
    private String salesMan;
    private String table;
    private String salesMode;
    private String captain;
    private int persons;
    private String date;
    private String time;
    private String parcelTokenNo;
    private boolean isPrinted;
    private String paymentMode;
    private List<BillItems> billItems;
    private String companyId; // Added for filtering

    // Constructors
    public Bills() {}

    public Bills(String companyId, String billNo, String date, String time,
                 String salesMode, int totalAmount) {
        this.companyId = companyId;
        this.billNo = billNo;
        this.date = date;
        this.time = time;
        this.salesMode = salesMode;
        this.totalAmount = totalAmount;
        this.isPrinted = false;
    }

    public String getCompanyId() {
        return companyId;
    }

    public void setCompanyId(String companyId) {
        this.companyId = companyId;
    }

    public String getPaymentMode() {
        return paymentMode;
    }

    public void setPaymentMode(String paymentMode) {
        this.paymentMode = paymentMode;
    }

    public List<BillItems> getBillItems() {
        return billItems;
    }

    public void setBillItems(List<BillItems> billItems) {
        this.billItems = billItems;
    }

    public boolean isPrinted() {
        return isPrinted;
    }

    public void setPrinted(boolean printed) {
        isPrinted = printed;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getBillNo() {
        return billNo;
    }

    public void setBillNo(String billNo) {
        this.billNo = billNo;
    }

    public int getTotalQty() {
        return totalQty;
    }

    public void setTotalQty(int totalQty) {
        this.totalQty = totalQty;
    }

    public String getSalesMan() {
        return salesMan;
    }

    public void setSalesMan(String salesMan) {
        this.salesMan = salesMan;
    }

    public String getTable() {
        return table;
    }

    public void setTable(String table) {
        this.table = table;
    }

    public String getSalesMode() {
        return salesMode;
    }

    public void setSalesMode(String salesMode) {
        this.salesMode = salesMode;
    }

    public String getCaptain() {
        return captain;
    }

    public void setCaptain(String captain) {
        this.captain = captain;
    }

    public int getPersons() {
        return persons;
    }

    public void setPersons(int persons) {
        this.persons = persons;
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

    public String getParcelTokenNo() {
        return parcelTokenNo;
    }

    public void setParcelTokenNo(String parcelTokenNo) {
        this.parcelTokenNo = parcelTokenNo;
    }

    public int getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(int totalAmount) {
        this.totalAmount = totalAmount;
    }

    public double getRoundOff() {
        return roundOff;
    }

    public void setRoundOff(double roundOff) {
        this.roundOff = roundOff;
    }

    public double getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(double discountPercent) {
        this.discountPercent = discountPercent;
    }

    public double getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(double discountAmount) {
        this.discountAmount = discountAmount;
    }

    public int getLessAmount() {
        return lessAmount;
    }

    public void setLessAmount(int lessAmount) {
        this.lessAmount = lessAmount;
    }
}