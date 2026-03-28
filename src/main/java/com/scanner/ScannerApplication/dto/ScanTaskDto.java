package com.scanner.ScannerApplication.dto;

import com.scanner.ScannerApplication.entity.ScanTask;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class ScanTaskDto {
    private Long id;
    private String startUrl;
    private Integer depth;
    private ScanTask.TaskStatus status;
    private Integer pagesScanned;
    private Integer pagesWithMatches;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private String errorMessage;
}