package com.rs_invoice.demo.model;

import org.springframework.data.annotation.Id;

public class Group {
    @Id
    private String id;
    private String code;
    private String name;
    private String description;
    private String kotPrinter;
    private int displayOrder;
    private boolean active;

    // Constructors
    public Group() {}

    public Group(String code, String name, String description, String kotPrinter, int displayOrder, boolean active) {
        this.code = code;
        this.name = name;
        this.description = description;
        this.kotPrinter = kotPrinter;
        this.displayOrder = displayOrder;
        this.active = active;
    }

    // Getters and Setters
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getKotPrinter() {
        return kotPrinter;
    }

    public void setKotPrinter(String kotPrinter) {
        this.kotPrinter = kotPrinter;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}