package com.scanner.ScannerApplication.dto;

import com.scanner.ScannerApplication.entity.StorageLocation;
import lombok.Data;

@Data
public class StorageLocationDto {
    private Long id;
    private String name;
    private String path;
    private StorageLocation.StorageType storageType;
    private Long totalSpaceBytes;
    private Long usedSpaceBytes;
    private Boolean isPrimary;
}