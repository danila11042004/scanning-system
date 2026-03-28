package com.scanner.ScannerApplication.dto;

import com.scanner.ScannerApplication.entity.Scanner;
import lombok.Data;

@Data
public class ScannerDto {
    private Long id;
    private String name;
    private String ipAddress;
    private Scanner.ScannerType scannerType;
    private String version;
    private Scanner.ScannerStatus status;
}