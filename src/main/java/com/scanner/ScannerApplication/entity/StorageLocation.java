package com.scanner.ScannerApplication.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@Entity
@Table(name = "storage_locations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class StorageLocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, length = 512)
    private String path;

    @Column(name = "storage_type")
    @Enumerated(EnumType.STRING)
    private StorageType storageType = StorageType.LOCAL;

    @Column(name = "total_space_bytes")
    private Long totalSpaceBytes;

    @Column(name = "used_space_bytes")
    private Long usedSpaceBytes = 0L;

    @Column(name = "is_primary")
    private Boolean isPrimary = false;

    @Enumerated(EnumType.STRING)
    private StorageStatus status = StorageStatus.ACTIVE;

    @CreationTimestamp
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    public enum StorageType {
        LOCAL, NETWORK, CLOUD
    }

    public enum StorageStatus {
        ACTIVE, FULL, MAINTENANCE
    }
}