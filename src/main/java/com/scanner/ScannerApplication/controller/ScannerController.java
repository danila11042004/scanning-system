package com.scanner.ScannerApplication.controller;

import com.scanner.ScannerApplication.entity.Scanner;
import com.scanner.ScannerApplication.service.ScannerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/scanners")
@RequiredArgsConstructor
public class ScannerController {

    private final ScannerService scannerService;

    @GetMapping
    public ResponseEntity<List<Scanner>> getAll() {
        return ResponseEntity.ok(scannerService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Scanner> getById(@PathVariable Long id) {
        return ResponseEntity.ok(scannerService.findById(id));
    }

    @PostMapping
    public ResponseEntity<Scanner> create(@RequestBody Scanner scanner) {
        return ResponseEntity.ok(scannerService.create(scanner));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Scanner> update(@PathVariable Long id, @RequestBody Scanner scanner) {
        return ResponseEntity.ok(scannerService.update(id, scanner));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        scannerService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/heartbeat")
    public ResponseEntity<Void> heartbeat(@PathVariable Long id) {
        scannerService.updateHeartbeat(id);
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<Void> setStatus(@PathVariable Long id, @RequestParam Scanner.ScannerStatus status) {
        scannerService.setStatus(id, status);
        return ResponseEntity.ok().build();
    }
}