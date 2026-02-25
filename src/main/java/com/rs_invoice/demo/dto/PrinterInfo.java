package com.rs_invoice.demo.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PrinterInfo {
    private String name;
    private String port;
    private boolean isDefault;
    private String status;
    private Map<String, Object> capabilities;
}