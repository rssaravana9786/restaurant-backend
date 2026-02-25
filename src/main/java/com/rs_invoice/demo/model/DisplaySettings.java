package com.rs_invoice.demo.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.rs_invoice.demo.model.enums.RoundOffType;
import com.rs_invoice.demo.model.enums.BillNumberMode;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DisplaySettings {
    private double fontSize = 14.0;
    private double buttonSize = 48.0;
    private double itemCardHeight = 60.0;
    private double categoryCardWidth = 120.0;
    private double paddingSize = 12.0;
    private double borderRadius = 8.0;
    private double billWidth = 300.0;
    private double billHeight = 400.0;

    // Round off settings
    private boolean enableRoundOff = true;
    private double roundOffValue = 0.5;
    private RoundOffType roundOffType = RoundOffType.nearest;

    // Bill number settings
    private BillNumberMode billNumberMode = BillNumberMode.daily;
    private boolean resetBillDaily = true;
    private int billStartNumber = 1;
    private int kotStartNumber = 1;
    private boolean separateKOTSeries = false;
}