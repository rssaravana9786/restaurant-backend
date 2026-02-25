package com.rs_invoice.demo.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Printer {
    private String name;
    private String port;
    private boolean isDefault;
    private Map<String, Object> properties;
}