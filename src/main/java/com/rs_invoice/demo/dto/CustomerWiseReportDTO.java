package com.rs_invoice.demo.dto;

public class CustomerWiseReportDTO {
    private String customerPhone;
    private String customerName;
    private int numberOfVisits;
    private double totalSpent;
    private double averageSpentPerVisit;
    private String lastVisitDate;
    private String favoriteItems;
    private String preferredSalesMode;
    private double discountAvailed;

    // Getters and Setters
    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public int getNumberOfVisits() {
        return numberOfVisits;
    }

    public void setNumberOfVisits(int numberOfVisits) {
        this.numberOfVisits = numberOfVisits;
    }

    public double getTotalSpent() {
        return totalSpent;
    }

    public void setTotalSpent(double totalSpent) {
        this.totalSpent = totalSpent;
    }

    public double getAverageSpentPerVisit() {
        if (numberOfVisits > 0) return totalSpent / numberOfVisits;
        return 0;
    }

    public void setAverageSpentPerVisit(double averageSpentPerVisit) {
        this.averageSpentPerVisit = averageSpentPerVisit;
    }

    public String getLastVisitDate() {
        return lastVisitDate;
    }

    public void setLastVisitDate(String lastVisitDate) {
        this.lastVisitDate = lastVisitDate;
    }

    public String getFavoriteItems() {
        return favoriteItems;
    }

    public void setFavoriteItems(String favoriteItems) {
        this.favoriteItems = favoriteItems;
    }

    public String getPreferredSalesMode() {
        return preferredSalesMode;
    }

    public void setPreferredSalesMode(String preferredSalesMode) {
        this.preferredSalesMode = preferredSalesMode;
    }

    public double getDiscountAvailed() {
        return discountAvailed;
    }

    public void setDiscountAvailed(double discountAvailed) {
        this.discountAvailed = discountAvailed;
    }
}