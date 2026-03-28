package com.scanner.ScannerApplication.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "scan_tasks")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ScanTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "scanner_id")
    private Scanner scanner;

    @ManyToOne
    @JoinColumn(name = "target_id")
    private Target target;

    @ManyToOne
    @JoinColumn(name = "pattern_id")
    private Pattern pattern;

    @Column(nullable = false, length = 1024)
    private String startUrl;

    private Integer depth = 3;

    @Enumerated(EnumType.STRING)
    private TaskStatus status = TaskStatus.PENDING;

    private Integer pagesScanned = 0;
    private Integer pagesWithMatches = 0;

    @CreationTimestamp
    private LocalDateTime startedAt;

    private LocalDateTime completedAt;

    private String errorMessage;

    public enum TaskStatus {
        PENDING, RUNNING, COMPLETED, FAILED
    }
}