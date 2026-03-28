package com.scanner.ScannerApplication.controller;

import com.scanner.ScannerApplication.entity.StorageLocation;
import com.scanner.ScannerApplication.service.StorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/storages")
@RequiredArgsConstructor
public class StorageController {

    private final StorageService storageService;

    @GetMapping
    public ResponseEntity<List<StorageLocation>> getAll() {
        return ResponseEntity.ok(storageService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<StorageLocation> getById(@PathVariable Long id) {
        return ResponseEntity.ok(storageService.findById(id));
    }

    @PostMapping
    public ResponseEntity<StorageLocation> create(@RequestBody StorageLocation storage) {
        return ResponseEntity.ok(storageService.create(storage));
    }

    @PutMapping("/{id}")
    public ResponseEntity<StorageLocation> update(@PathVariable Long id, @RequestBody StorageLocation storage) {
        return ResponseEntity.ok(storageService.update(id, storage));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        storageService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/primary")
    public ResponseEntity<StorageLocation> getPrimary() {
        return ResponseEntity.ok(storageService.getPrimaryStorage());
    }

    @PostMapping("/upload")
    public ResponseEntity<Map<String, String>> uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam("subdirectory") String subdirectory) {
        String path = storageService.saveFile(file, subdirectory);
        Map<String, String> response = new HashMap<>();
        response.put("path", path);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/file")
    public ResponseEntity<byte[]> downloadFile(@RequestParam String path) {
        byte[] data = storageService.loadFile(path);
        return ResponseEntity.ok(data);
    }
}