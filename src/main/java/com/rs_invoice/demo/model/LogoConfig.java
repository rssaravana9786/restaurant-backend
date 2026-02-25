package com.rs_invoice.demo.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LogoConfig {
    private String path;
    private double width;
    private double height;
    private boolean showLogo;
}
