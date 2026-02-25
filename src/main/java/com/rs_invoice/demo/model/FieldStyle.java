package com.rs_invoice.demo.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FieldStyle {
    private double fontSize;
    private String fontFamily;
    private boolean isBold;
    private boolean isItalic;
    private String alignment; // "left", "center", "right"
}
