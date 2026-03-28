package com.scanner.ScannerApplication.controller;

import com.scanner.ScannerApplication.entity.Target;
import com.scanner.ScannerApplication.service.TargetService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/targets")
@RequiredArgsConstructor
public class TargetController {

    private final TargetService targetService;

    @GetMapping
    public ResponseEntity<List<Target>> getAll() {
        return ResponseEntity.ok(targetService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Target> getById(@PathVariable Long id) {
        return ResponseEntity.ok(targetService.findById(id));
    }

    @PostMapping
    public ResponseEntity<Target> create(@RequestBody Target target) {
        return ResponseEntity.ok(targetService.create(target));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Target> update(@PathVariable Long id, @RequestBody Target target) {
        return ResponseEntity.ok(targetService.update(id, target));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        targetService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{targetId}/scanners/{scannerId}")
    public ResponseEntity<Void> assignScanner(@PathVariable Long targetId, @PathVariable Long scannerId) {
        targetService.assignScanner(targetId, scannerId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{targetId}/patterns/{patternId}")
    public ResponseEntity<Void> assignPattern(@PathVariable Long targetId, @PathVariable Long patternId) {
        targetService.assignPattern(targetId, patternId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/active")
    public ResponseEntity<List<Target>> getActive() {
        return ResponseEntity.ok(targetService.findActive());
    }
}