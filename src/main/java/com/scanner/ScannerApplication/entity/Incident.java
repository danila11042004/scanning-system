package com.scanner.ScannerApplication.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "incidents")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Incident {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "incident_number", unique = true, nullable = false)
    private String incidentNumber;

    @Column(nullable = false, length = 500)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    private Severity severity;

    @Enumerated(EnumType.STRING)
    private IncidentStatus status = IncidentStatus.NEW;

    @CreationTimestamp
    @Column(name = "discovered_at")
    private LocalDateTime discoveredAt;

    @Column(name = "resolved_at")
    private LocalDateTime resolvedAt;

    private String analyst;

    @Column(name = "resolution_notes", columnDefinition = "TEXT")
    private String resolutionNotes;

    public enum Severity {
        LOW, MEDIUM, HIGH, CRITICAL
    }

    public enum IncidentStatus {
        NEW, ANALYZING, CONFIRMED, FALSE_POSITIVE, RESOLVED
    }

    @PrePersist
    public void generateIncidentNumber() {
        if (this.incidentNumber == null) {
            String year = String.valueOf(java.time.Year.now().getValue());
            this.incidentNumber = "INC-" + year + "-" + System.currentTimeMillis();
        }
    }
}