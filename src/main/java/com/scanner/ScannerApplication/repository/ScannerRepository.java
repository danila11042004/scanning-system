package com.scanner.ScannerApplication.repository;

import com.scanner.ScannerApplication.entity.Scanner;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScannerRepository extends JpaRepository<Scanner, Long> {
    List<Scanner> findByStatus(Scanner.ScannerStatus status);
    List<Scanner> findByScannerType(Scanner.ScannerType scannerType);
    boolean existsByName(String name);
}