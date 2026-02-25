package com.rs_invoice.demo.model;

import java.util.List;

public class Products {
    String id;
    String code;
    String name;
    String groupId;
    double price;
    String unit;
    String barcode;
    boolean isActive;
    boolean allowGST;
    List<RateInfo> modeRate;

    public List<RateInfo> getModeRate() {
        return modeRate;
    }

    public void setModeRate(List<RateInfo> modeRate) {
        this.modeRate = modeRate;
    }

    public boolean isAllowGST() {
        return allowGST;
    }
    public void setAllowGST(boolean allowGST) {
        this.allowGST = allowGST;
    }
    public boolean isActive() {
        return isActive;
    }
    public void setActive(boolean isActive) {
        this.isActive = isActive;
    }

    public String getCode() {
        return code;
    }
    public void setCode(String code) {
        this.code = code;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getGroupId() {
        return groupId;
    }

    public void setGroupId(String groupId) {
        this.groupId = groupId;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }
}
