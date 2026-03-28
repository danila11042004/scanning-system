package com.scanner.ScannerApplication.service;

import com.scanner.ScannerApplication.entity.Pattern;
import com.scanner.ScannerApplication.entity.Scanner;
import com.scanner.ScannerApplication.entity.Target;
import com.scanner.ScannerApplication.repository.PatternRepository;
import com.scanner.ScannerApplication.repository.ScannerRepository;
import com.scanner.ScannerApplication.repository.TargetRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class TargetService {

    private final TargetRepository targetRepository;
    private final ScannerRepository scannerRepository;
    private final PatternRepository patternRepository;

    public List<Target> findAll() {
        return targetRepository.findAll();
    }

    public Target findById(Long id) {
        return targetRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Target not found with id: " + id));
    }

    public Target create(Target target) {
        target.setCreatedAt(LocalDateTime.now());
        return targetRepository.save(target);
    }

    public Target update(Long id, Target targetDetails) {
        Target target = findById(id);
        target.setUrl(targetDetails.getUrl());
        target.setTargetType(targetDetails.getTargetType());
        target.setDescription(targetDetails.getDescription());
        target.setAccessLevel(targetDetails.getAccessLevel());
        target.setAuthLogin(targetDetails.getAuthLogin());
        target.setAuthPassword(targetDetails.getAuthPassword());
        target.setIsActive(targetDetails.getIsActive());
        return targetRepository.save(target);
    }

    public void delete(Long id) {
        targetRepository.deleteById(id);
    }

    public void assignScanner(Long targetId, Long scannerId) {
        Target target = findById(targetId);
        Scanner scanner = scannerRepository.findById(scannerId)
                .orElseThrow(() -> new RuntimeException("Scanner not found"));
        target.getScanners().add(scanner);
        targetRepository.save(target);
    }

    public void assignPattern(Long targetId, Long patternId) {
        Target target = findById(targetId);
        Pattern pattern = patternRepository.findById(patternId)
                .orElseThrow(() -> new RuntimeException("Pattern not found"));
        target.getPatterns().add(pattern);
        targetRepository.save(target);
    }

    public List<Target> findActive() {
        return targetRepository.findByIsActiveTrue();
    }
    public Target findOrCreateByUrl(String url) {
        return targetRepository.findByUrl(url)
                .orElseGet(() -> {
                    Target newTarget = new Target();
                    newTarget.setUrl(url);
                    newTarget.setTargetType(Target.TargetType.HTTP);
                    newTarget.setDescription("Auto-created from crawler");
                    newTarget.setIsActive(true);
                    return targetRepository.save(newTarget);
                });
    }
    public Target findOrCreateByUrl(String url) {
        return targetRepository.findByUrl(url)
                .orElseGet(() -> {
                    Target newTarget = new Target();
                    newTarget.setUrl(url);
                    newTarget.setTargetType(Target.TargetType.HTTP);
                    newTarget.setDescription("Auto-created from crawler at " + java.time.LocalDateTime.now());
                    newTarget.setIsActive(true);
                    newTarget.setAccessLevel(Target.AccessLevel.PUBLIC);
                    return targetRepository.save(newTarget);
                });
    }
}