package com.rs_invoice.demo.model;

import org.springframework.data.annotation.Id;

public class BillingSettings {
    @Id
    private String id;
    private String companyId;
    private String settingName; // e.g., "Default", "Restaurant", "Retail", etc.
    private String description;
    // Display Settings
    private boolean showSalesman = true;
    private boolean showTable = true;
    private boolean showMode = true;
    private boolean showCaptain = true;
    private boolean showPerson = true;
    private boolean showServiceCharge1 = true;
    private boolean showServiceCharge2 = false;
    private boolean showServiceCharge3 = false;
    private boolean showTaxAmount = true;
    private boolean showDiscount = true;
    private boolean showReduction = true;
    private boolean showRoundOff = true;
    private boolean showRemarkColumn = false;
    private boolean showAvailableStock = false;
    private boolean allowGroupwiseKOT = true;
    private boolean cashierSelectionDuringBilling = false;
    // Mode-wise rates
    private boolean useDineInRate = true;
    private boolean useTakeawayRate = true;
    private boolean useOnlineOrderRate = true;
    private boolean rateWithoutGST = false;
    private boolean rateIncludeGST = true;
    // Service charges percentages
    private double serviceCharge1 = 5.0;
    private double serviceCharge2 = 2.5;
    private double serviceCharge3 = 1.0;
    private boolean serviceCharge1Inclusive = false;
    private boolean serviceCharge2Inclusive = false;
    private boolean serviceCharge3Inclusive = false;
    // Tax settings
    private double taxAmount = 18.0;
    private boolean taxInclusive = true;
    // Commission settings
    private double salesmanCommissionDineIn = 5.0;
    private double salesmanCommissionTakeaway = 3.0;
    private double salesmanCommissionOnline = 2.0;
    private double captainCommission = 7.0;
    // Metadata
    private String createdBy;
    private String updatedBy;
    private long createdAt;
    private long updatedAt;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCompanyId() {
        return companyId;
    }

    public void setCompanyId(String companyId) {
        this.companyId = companyId;
    }

    public String getSettingName() {
        return settingName;
    }

    public void setSettingName(String settingName) {
        this.settingName = settingName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isShowSalesman() {
        return showSalesman;
    }

    public void setShowSalesman(boolean showSalesman) {
        this.showSalesman = showSalesman;
    }

    public boolean isShowTable() {
        return showTable;
    }

    public void setShowTable(boolean showTable) {
        this.showTable = showTable;
    }

    public boolean isShowMode() {
        return showMode;
    }

    public void setShowMode(boolean showMode) {
        this.showMode = showMode;
    }

    public boolean isShowCaptain() {
        return showCaptain;
    }

    public void setShowCaptain(boolean showCaptain) {
        this.showCaptain = showCaptain;
    }

    public boolean isShowPerson() {
        return showPerson;
    }

    public void setShowPerson(boolean showPerson) {
        this.showPerson = showPerson;
    }

    public boolean isShowServiceCharge1() {
        return showServiceCharge1;
    }

    public void setShowServiceCharge1(boolean showServiceCharge1) {
        this.showServiceCharge1 = showServiceCharge1;
    }

    public boolean isShowServiceCharge2() {
        return showServiceCharge2;
    }

    public void setShowServiceCharge2(boolean showServiceCharge2) {
        this.showServiceCharge2 = showServiceCharge2;
    }

    public boolean isShowServiceCharge3() {
        return showServiceCharge3;
    }

    public void setShowServiceCharge3(boolean showServiceCharge3) {
        this.showServiceCharge3 = showServiceCharge3;
    }

    public boolean isShowTaxAmount() {
        return showTaxAmount;
    }

    public void setShowTaxAmount(boolean showTaxAmount) {
        this.showTaxAmount = showTaxAmount;
    }

    public boolean isShowDiscount() {
        return showDiscount;
    }

    public void setShowDiscount(boolean showDiscount) {
        this.showDiscount = showDiscount;
    }

    public boolean isShowReduction() {
        return showReduction;
    }

    public void setShowReduction(boolean showReduction) {
        this.showReduction = showReduction;
    }

    public boolean isShowRoundOff() {
        return showRoundOff;
    }

    public void setShowRoundOff(boolean showRoundOff) {
        this.showRoundOff = showRoundOff;
    }

    public boolean isShowRemarkColumn() {
        return showRemarkColumn;
    }

    public void setShowRemarkColumn(boolean showRemarkColumn) {
        this.showRemarkColumn = showRemarkColumn;
    }

    public boolean isShowAvailableStock() {
        return showAvailableStock;
    }

    public void setShowAvailableStock(boolean showAvailableStock) {
        this.showAvailableStock = showAvailableStock;
    }

    public boolean isAllowGroupwiseKOT() {
        return allowGroupwiseKOT;
    }

    public void setAllowGroupwiseKOT(boolean allowGroupwiseKOT) {
        this.allowGroupwiseKOT = allowGroupwiseKOT;
    }

    public boolean isCashierSelectionDuringBilling() {
        return cashierSelectionDuringBilling;
    }

    public void setCashierSelectionDuringBilling(boolean cashierSelectionDuringBilling) {
        this.cashierSelectionDuringBilling = cashierSelectionDuringBilling;
    }

    public boolean isUseDineInRate() {
        return useDineInRate;
    }

    public void setUseDineInRate(boolean useDineInRate) {
        this.useDineInRate = useDineInRate;
    }

    public boolean isUseTakeawayRate() {
        return useTakeawayRate;
    }

    public void setUseTakeawayRate(boolean useTakeawayRate) {
        this.useTakeawayRate = useTakeawayRate;
    }

    public boolean isUseOnlineOrderRate() {
        return useOnlineOrderRate;
    }

    public void setUseOnlineOrderRate(boolean useOnlineOrderRate) {
        this.useOnlineOrderRate = useOnlineOrderRate;
    }

    public boolean isRateWithoutGST() {
        return rateWithoutGST;
    }

    public void setRateWithoutGST(boolean rateWithoutGST) {
        this.rateWithoutGST = rateWithoutGST;
    }

    public boolean isRateIncludeGST() {
        return rateIncludeGST;
    }

    public void setRateIncludeGST(boolean rateIncludeGST) {
        this.rateIncludeGST = rateIncludeGST;
    }

    public double getServiceCharge1() {
        return serviceCharge1;
    }

    public void setServiceCharge1(double serviceCharge1) {
        this.serviceCharge1 = serviceCharge1;
    }

    public double getServiceCharge2() {
        return serviceCharge2;
    }

    public void setServiceCharge2(double serviceCharge2) {
        this.serviceCharge2 = serviceCharge2;
    }

    public double getServiceCharge3() {
        return serviceCharge3;
    }

    public void setServiceCharge3(double serviceCharge3) {
        this.serviceCharge3 = serviceCharge3;
    }

    public boolean isServiceCharge1Inclusive() {
        return serviceCharge1Inclusive;
    }

    public void setServiceCharge1Inclusive(boolean serviceCharge1Inclusive) {
        this.serviceCharge1Inclusive = serviceCharge1Inclusive;
    }

    public boolean isServiceCharge2Inclusive() {
        return serviceCharge2Inclusive;
    }

    public void setServiceCharge2Inclusive(boolean serviceCharge2Inclusive) {
        this.serviceCharge2Inclusive = serviceCharge2Inclusive;
    }

    public boolean isServiceCharge3Inclusive() {
        return serviceCharge3Inclusive;
    }

    public void setServiceCharge3Inclusive(boolean serviceCharge3Inclusive) {
        this.serviceCharge3Inclusive = serviceCharge3Inclusive;
    }

    public double getTaxAmount() {
        return taxAmount;
    }

    public void setTaxAmount(double taxAmount) {
        this.taxAmount = taxAmount;
    }

    public boolean isTaxInclusive() {
        return taxInclusive;
    }

    public void setTaxInclusive(boolean taxInclusive) {
        this.taxInclusive = taxInclusive;
    }

    public double getSalesmanCommissionDineIn() {
        return salesmanCommissionDineIn;
    }

    public void setSalesmanCommissionDineIn(double salesmanCommissionDineIn) {
        this.salesmanCommissionDineIn = salesmanCommissionDineIn;
    }

    public double getSalesmanCommissionTakeaway() {
        return salesmanCommissionTakeaway;
    }

    public void setSalesmanCommissionTakeaway(double salesmanCommissionTakeaway) {
        this.salesmanCommissionTakeaway = salesmanCommissionTakeaway;
    }

    public double getSalesmanCommissionOnline() {
        return salesmanCommissionOnline;
    }

    public void setSalesmanCommissionOnline(double salesmanCommissionOnline) {
        this.salesmanCommissionOnline = salesmanCommissionOnline;
    }

    public double getCaptainCommission() {
        return captainCommission;
    }

    public void setCaptainCommission(double captainCommission) {
        this.captainCommission = captainCommission;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(String updatedBy) {
        this.updatedBy = updatedBy;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }

    public long getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(long updatedAt) {
        this.updatedAt = updatedAt;
    }
}