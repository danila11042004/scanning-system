package com.scanner.ScannerApplication.dto;

import lombok.Data;

@Data
public class ScanRequest {
    private String url;
    private String keyword;
    private int depth = 3;
    private Long scannerId;
}