package com.scanner.ScannerApplication.dto;

import com.scanner.ScannerApplication.entity.Incident;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class IncidentDto {
    private Long id;
    private String incidentNumber;
    private String title;
    private String description;
    private Incident.Severity severity;
    private Incident.IncidentStatus status;
    private LocalDateTime discoveredAt;
    private String analyst;
}