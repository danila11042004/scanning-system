package com.scanner.ScannerApplication.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class DiscoveredPageDto {
    private Long id;
    private String url;
    private Integer depth;
    private String title;
    private Boolean hasKeyword;
    private String localPath;
    private Integer responseCode;
    private String contentType;
    private Long contentLength;
    private LocalDateTime discoveredAt;
}