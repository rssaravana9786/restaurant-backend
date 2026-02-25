package com.rs_invoice.demo.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.List;

@Document(collection = "company")
public class Company {
    List<BillingSettings> billingSettingsList;
    List<Tables> tables;
    List<Bills> sales;
    private @Id
    String id;
    private String name;
    private String address;
    private String phone;
    private String email;
    private String gstin;
    private String pan;
    private String logo;
    private List<Group> groups;
    private List<Branch> branches;
    private List<Captain> captains;
    private List<Salesmans> salesmans;
    private List<Products> products;
    private List<RateInfo> rateInfos;
    private List<SalesMode> salesModes;
    private DisplaySettings displaySettings;
    private PrinterSettings printerSettings;
    private BillTemplate salesBillTemplate;
    private BillTemplate kotTemplate;

    public BillTemplate getSalesBillTemplate() {
        return salesBillTemplate;
    }

    public void setSalesBillTemplate(BillTemplate salesBillTemplate) {
        this.salesBillTemplate = salesBillTemplate;
    }

    public BillTemplate getKotTemplate() {
        return kotTemplate;
    }

    public void setKotTemplate(BillTemplate kotTemplate) {
        this.kotTemplate = kotTemplate;
    }

    public PrinterSettings getPrinterSettings() {
        return printerSettings;
    }

    public void setPrinterSettings(PrinterSettings printerSettings) {
        this.printerSettings = printerSettings;
    }

    public DisplaySettings getDisplaySettings() {
        return displaySettings;
    }

    public void setDisplaySettings(DisplaySettings displaySettings) {
        this.displaySettings = displaySettings;
    }

    public List<BillingSettings> getBillingSettingsList() {
        return billingSettingsList;
    }

    public void setBillingSettingsList(List<BillingSettings> billingSettingsList) {
        this.billingSettingsList = billingSettingsList;
    }

    public List<Bills> getSales() {
        return sales;
    }

    public void setSales(List<Bills> sales) {
        this.sales = sales;
    }

    public List<Branch> getBranches() {
        return branches;
    }

    public void setBranches(List<Branch> branches) {
        this.branches = branches;
    }

    public List<Captain> getCaptains() {
        return captains;
    }

    public void setCaptains(List<Captain> captains) {
        this.captains = captains;
    }

    public List<Group> getGroups() {
        return groups;
    }

    public void setGroups(List<Group> groups) {
        this.groups = groups;
    }

    public List<Products> getProducts() {
        return products;
    }

    public void setProducts(List<Products> products) {
        this.products = products;
    }

    public List<RateInfo> getRateInfos() {
        return rateInfos;
    }

    public void setRateInfos(List<RateInfo> rateInfos) {
        this.rateInfos = rateInfos;
    }

    public List<SalesMode> getSalesModes() {
        return salesModes;
    }

    public void setSalesModes(List<SalesMode> salesModes) {
        this.salesModes = salesModes;
    }

    public List<Salesmans> getSalesmans() {
        return salesmans;
    }

    public void setSalesmans(List<Salesmans> salesmans) {
        this.salesmans = salesmans;
    }

    public List<Tables> getTables() {
        return tables;
    }

    public void setTables(List<Tables> tables) {
        this.tables = tables;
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

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getGstin() {
        return gstin;
    }

    public void setGstin(String gstin) {
        this.gstin = gstin;
    }

    public String getPan() {
        return pan;
    }

    public void setPan(String pan) {
        this.pan = pan;
    }

    public String getLogo() {
        return logo;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }


}
