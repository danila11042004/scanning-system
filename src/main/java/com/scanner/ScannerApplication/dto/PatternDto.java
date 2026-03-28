package com.scanner.ScannerApplication.dto;

import com.scanner.ScannerApplication.entity.Pattern;
import lombok.Data;

@Data
public class PatternDto {
    private Long id;
    private String name;
    private Pattern.PatternType patternType;
    private String patternValue;
    private String category;
    private Pattern.Severity severity;
    private Boolean isActive;
}