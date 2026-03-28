package com.scanner.ScannerApplication.dto;

import com.scanner.ScannerApplication.entity.Target;
import lombok.Data;

@Data
public class TargetDto {
    private Long id;
    private String url;
    private Target.TargetType targetType;
    private String description;
    private Target.AccessLevel accessLevel;
    private Boolean isActive;
}