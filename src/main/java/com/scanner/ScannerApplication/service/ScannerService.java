package com.scanner.ScannerApplication.service;

import com.scanner.ScannerApplication.entity.Scanner;
import com.scanner.ScannerApplication.repository.ScannerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ScannerService {

    private final ScannerRepository scannerRepository;

    public List<Scanner> findAll() {
        return scannerRepository.findAll();
    }

    public Scanner findById(Long id) {
        return scannerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Scanner not found with id: " + id));
    }

    public Scanner create(Scanner scanner) {
        if (scannerRepository.existsByName(scanner.getName())) {
            throw new RuntimeException("Scanner with name " + scanner.getName() + " already exists");
        }
        scanner.setStatus(Scanner.ScannerStatus.OFFLINE);
        return scannerRepository.save(scanner);
    }

    public Scanner update(Long id, Scanner scannerDetails) {
        Scanner scanner = findById(id);
        scanner.setName(scannerDetails.getName());
        scanner.setIpAddress(scannerDetails.getIpAddress());
        scanner.setScannerType(scannerDetails.getScannerType());
        scanner.setVersion(scannerDetails.getVersion());
        return scannerRepository.save(scanner);
    }

    public void delete(Long id) {
        scannerRepository.deleteById(id);
    }

    public void updateHeartbeat(Long id) {
        Scanner scanner = findById(id);
        scanner.setLastHeartbeat(LocalDateTime.now());
        scanner.setStatus(Scanner.ScannerStatus.ONLINE);
        scannerRepository.save(scanner);
    }

    public void setStatus(Long id, Scanner.ScannerStatus status) {
        Scanner scanner = findById(id);
        scanner.setStatus(status);
        scannerRepository.save(scanner);
    }
}