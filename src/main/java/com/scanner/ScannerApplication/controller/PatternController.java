package com.scanner.ScannerApplication.controller;

import com.scanner.ScannerApplication.entity.Pattern;
import com.scanner.ScannerApplication.service.PatternService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/patterns")
@RequiredArgsConstructor
public class PatternController {

    private final PatternService patternService;

    @GetMapping
    public ResponseEntity<List<Pattern>> getAll() {
        return ResponseEntity.ok(patternService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Pattern> getById(@PathVariable Long id) {
        return ResponseEntity.ok(patternService.findById(id));
    }

    @PostMapping
    public ResponseEntity<Pattern> create(@RequestBody Pattern pattern) {
        return ResponseEntity.ok(patternService.create(pattern));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Pattern> update(@PathVariable Long id, @RequestBody Pattern pattern) {
        return ResponseEntity.ok(patternService.update(id, pattern));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        patternService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/active")
    public ResponseEntity<List<Pattern>> getActive() {
        return ResponseEntity.ok(patternService.findActive());
    }

    @PostMapping("/test")
    public ResponseEntity<Map<String, Boolean>> test(@RequestBody TestRequest request) {
        boolean matches = patternService.testPattern(request.getPattern(), request.getText());
        Map<String, Boolean> response = new HashMap<>();
        response.put("matches", matches);
        return ResponseEntity.ok(response);
    }

    @Data
    public static class TestRequest {
        private String pattern;
        private String text;
    }
}