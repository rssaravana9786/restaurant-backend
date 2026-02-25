package com.rs_invoice.demo.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PrinterSettings {
    private String salesPrinterName;
    private String kotPrinterName;

    // Print settings
    private String billTemplate = "default";
    private String kotTemplate = "default";
    private double paperWidth = 80.0;
    private int printDPI = 203;
    private int copies = 1;
    private boolean printBill = true;
    private boolean printKOT = true;
    private boolean printSummary = false;
}