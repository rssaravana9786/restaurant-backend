package com.rs_invoice.demo.model;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.springframework.data.annotation.Id;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BillTemplate {
    @Id
    private String id;
    private String companyId;
    private String templateName;
    private String templateType; // "bill" or "kot"
    private String baseTemplate; // "default", "simple", "detailed", "compact", "custom"
    private String headerText;
    private String footerText;
    private LogoConfig logoConfig;
    private boolean showBorder;
    private boolean showQRCode;
    private List<String> selectedFields;
    private Map<String, FieldStyle> fieldStyles;
    private Map<String, String> fieldFonts;
    private Date createdAt;
    private Date updatedAt;
    private String createdBy;
    private String updatedBy;
    private boolean isDefault;
}

