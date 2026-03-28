package com.scanner.ScannerApplication.repository;

import com.scanner.ScannerApplication.entity.StorageLocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StorageLocationRepository extends JpaRepository<StorageLocation, Long> {
    Optional<StorageLocation> findByIsPrimaryTrue();
    List<StorageLocation> findByStatus(StorageLocation.StorageStatus status);
}