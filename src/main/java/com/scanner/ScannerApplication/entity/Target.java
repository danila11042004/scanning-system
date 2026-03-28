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
@Table(name = "targets")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Target {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 512)
    private String url;

    @Column(name = "target_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private TargetType targetType;

    private String description;

    @Column(name = "access_level")
    @Enumerated(EnumType.STRING)
    private AccessLevel accessLevel = AccessLevel.PUBLIC;

    @Column(name = "auth_login")
    private String authLogin;

    @Column(name = "auth_password")
    private String authPassword;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "last_scan_at")
    private LocalDateTime lastScanAt;

    @ManyToMany(mappedBy = "targets")
    private List<Scanner> scanners = new ArrayList<>();

    @ManyToMany
    @JoinTable(
            name = "target_patterns",
            joinColumns = @JoinColumn(name = "target_id"),
            inverseJoinColumns = @JoinColumn(name = "pattern_id")
    )
    private List<Pattern> patterns = new ArrayList<>();

    public enum TargetType {
        HTTP, HTTPS, FTP, TOR, TELEGRAM
    }

    public enum AccessLevel {
        PUBLIC, AUTH_REQUIRED, RESTRICTED
    }
}