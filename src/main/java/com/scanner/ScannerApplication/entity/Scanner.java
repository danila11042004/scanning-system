package com.scanner.ScannerApplication.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "scanners")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Scanner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(name = "ip_address")
    private String ipAddress;

    @Column(name = "scanner_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private ScannerType scannerType;

    private String version;

    @Enumerated(EnumType.STRING)
    private ScannerStatus status = ScannerStatus.OFFLINE;

    @Column(name = "last_heartbeat")
    private LocalDateTime lastHeartbeat;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @ManyToMany
    @JoinTable(
            name = "scanner_targets",
            joinColumns = @JoinColumn(name = "scanner_id"),
            inverseJoinColumns = @JoinColumn(name = "target_id")
    )
    private List<Target> targets = new ArrayList<>();

    public enum ScannerType {
        HTTP, FTP, TOR, TELEGRAM
    }

    public enum ScannerStatus {
        ONLINE, OFFLINE, MAINTENANCE
    }
}