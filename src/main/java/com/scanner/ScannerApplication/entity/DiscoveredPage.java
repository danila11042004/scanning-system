package com.scanner.ScannerApplication.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "discovered_pages")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DiscoveredPage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "scan_task_id")
    private ScanTask scanTask;

    @ManyToOne
    @JoinColumn(name = "storage_id")
    private StorageLocation storage;

    @Column(nullable = false, length = 1024)
    private String url;

    private Integer depth;

    @Column(columnDefinition = "TEXT")
    private String title;

    @Column(name = "has_keyword")
    private Boolean hasKeyword = false;

    @Column(name = "local_path", length = 512)
    private String localPath;

    @Column(name = "response_code")
    private Integer responseCode;

    @Column(name = "content_type")
    private String contentType;

    @Column(name = "content_length")
    private Long contentLength;

    @CreationTimestamp
    private LocalDateTime discoveredAt;
}