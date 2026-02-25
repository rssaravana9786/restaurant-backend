package com.rs_invoice.demo.model;

public class UserRights {
    boolean companyInfoShow;
    boolean tableInfoShow;
    boolean waiterInfoShow;
    boolean rateInfoShow;
    boolean isProductInfoShow;
    boolean isModeInfoShow;
    boolean salesReportShow;
    boolean stockReportShow;
    boolean kotReportShow;
    boolean billingShow;
    boolean billViewShow;
    boolean cashEntryShow;
    boolean salesStockEntryShow;
    boolean salesStockDelivery;
    boolean salesStockWastageShow;
    boolean salesStockDeliveryReturnShow;

    public boolean isCompanyInfoShow() {
        return companyInfoShow;
    }

    public void setCompanyInfoShow(boolean companyInfoShow) {
        this.companyInfoShow = companyInfoShow;
    }

    public boolean isTableInfoShow() {
        return tableInfoShow;
    }

    public void setTableInfoShow(boolean tableInfoShow) {
        this.tableInfoShow = tableInfoShow;
    }

    public boolean isWaiterInfoShow() {
        return waiterInfoShow;
    }

    public void setWaiterInfoShow(boolean waiterInfoShow) {
        this.waiterInfoShow = waiterInfoShow;
    }

    public boolean isRateInfoShow() {
        return rateInfoShow;
    }

    public void setRateInfoShow(boolean rateInfoShow) {
        this.rateInfoShow = rateInfoShow;
    }

    public void setBillViewShow(boolean billViewShow) {
        this.billViewShow = billViewShow;
    }

    public boolean isBillViewShow() {
        return billViewShow;
    }

    public void setBillingShow(boolean billingShow) {
        this.billingShow = billingShow;
    }

    public boolean isBillingShow() {
        return billingShow;
    }

    public void setCashEntryShow(boolean cashEntryShow) {
        this.cashEntryShow = cashEntryShow;
    }

    public boolean isCashEntryShow() {
        return cashEntryShow;
    }

    public void setKotReportShow(boolean kotReportShow) {
        this.kotReportShow = kotReportShow;
    } 

    public boolean isKotReportShow() {
        return kotReportShow;
    }

    public void setSalesReportShow(boolean salesReportShow) {
        this.salesReportShow = salesReportShow;
    }

    public boolean isSalesReportShow() {
        return salesReportShow;
    }

    public void setSalesStockDelivery(boolean salesStockDelivery) {
        this.salesStockDelivery = salesStockDelivery;
    }


    public boolean isSalesStockDelivery() {
        return salesStockDelivery;
    }
    public void setSalesStockDeliveryReturnShow(boolean salesStockDeliveryReturnShow) {
        this.salesStockDeliveryReturnShow = salesStockDeliveryReturnShow;
    }
    public boolean isSalesStockDeliveryReturnShow() {
        return salesStockDeliveryReturnShow;
    }
    public void setSalesStockEntryShow(boolean salesStockEntryShow) {
        this.salesStockEntryShow = salesStockEntryShow;
    }
    public boolean isSalesStockEntryShow() {
        return salesStockEntryShow;
    }
    public void setSalesStockWastageShow(boolean salesStockWastageShow) {
        this.salesStockWastageShow = salesStockWastageShow;
    }
    public boolean isSalesStockWastageShow() {
        return salesStockWastageShow;
    }
    public void setStockReportShow(boolean stockReportShow) {
        this.stockReportShow = stockReportShow;
    }
    public boolean isStockReportShow() {
        return stockReportShow;
    }
   
    public void setModeInfoShow(boolean isModeInfoShow) {
        this.isModeInfoShow = isModeInfoShow;
    }

    public void setProductInfoShow(boolean isProductInfoShow) {
        this.isProductInfoShow = isProductInfoShow;
    }

    public boolean isModeInfoShow() {
        return isModeInfoShow;
    }
    public boolean isProductInfoShow() {
        return isProductInfoShow;
    }

}
