package com.rs_invoice.demo.dto;

public class ItemWiseReportDTO {
    private String itemCode;
    private String itemName;
    private int totalQuantity;
    private double totalAmount;
    private double totalGST;
    private double totalCGST;
    private double totalSGST;
    private double averagePrice;

    // Constructors
    public ItemWiseReportDTO() {}

    public ItemWiseReportDTO(String itemCode, String itemName) {
        this.itemCode = itemCode;
        this.itemName = itemName;
    }

    // Getters and Setters
    public String getItemCode() {
        return itemCode;
    }

    public void setItemCode(String itemCode) {
        this.itemCode = itemCode;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public int getTotalQuantity() {
        return totalQuantity;
    }

    public void setTotalQuantity(int totalQuantity) {
        this.totalQuantity = totalQuantity;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public double getTotalGST() {
        return totalGST;
    }

    public void setTotalGST(double totalGST) {
        this.totalGST = totalGST;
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

    public double getAveragePrice() {
        if (totalQuantity > 0) {
            return totalAmount / totalQuantity;
        }
        return 0;
    }

    public void setAveragePrice(double averagePrice) {
        this.averagePrice = averagePrice;
    }

    @Override
    public String toString() {
        return "ItemWiseReportDTO{" +
                "itemCode='" + itemCode + '\'' +
                ", itemName='" + itemName + '\'' +
                ", totalQuantity=" + totalQuantity +
                ", totalAmount=" + totalAmount +
                ", totalGST=" + totalGST +
                ", averagePrice=" + getAveragePrice() +
                '}';
    }
}