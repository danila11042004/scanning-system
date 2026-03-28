package com.scanner.ScannerApplication.service;

import com.scanner.ScannerApplication.entity.StorageLocation;
import com.scanner.ScannerApplication.repository.StorageLocationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StorageService {

    private final StorageLocationRepository storageLocationRepository;

    @Value("${app.storage.base-path:/data/scanner-storage}")
    private String baseStoragePath;

    public List<StorageLocation> findAll() {
        return storageLocationRepository.findAll();
    }

    public StorageLocation findById(Long id) {
        return storageLocationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Storage location not found"));
    }

    public StorageLocation create(StorageLocation storage) {
        // Create directory if not exists
        Path path = Paths.get(storage.getPath());
        try {
            Files.createDirectories(path);
        } catch (IOException e) {
            throw new RuntimeException("Failed to create storage directory: " + e.getMessage());
        }
        return storageLocationRepository.save(storage);
    }

    public StorageLocation update(Long id, StorageLocation storageDetails) {
        StorageLocation storage = findById(id);
        storage.setName(storageDetails.getName());
        storage.setPath(storageDetails.getPath());
        storage.setStorageType(storageDetails.getStorageType());
        storage.setTotalSpaceBytes(storageDetails.getTotalSpaceBytes());
        storage.setStatus(storageDetails.getStatus());
        return storageLocationRepository.save(storage);
    }

    public void delete(Long id) {
        storageLocationRepository.deleteById(id);
    }

    public StorageLocation getPrimaryStorage() {
        return storageLocationRepository.findByIsPrimaryTrue()
                .orElseThrow(() -> new RuntimeException("No primary storage configured"));
    }

    public String saveFile(MultipartFile file, String subdirectory) {
        StorageLocation primary = getPrimaryStorage();
        Path targetDir = Paths.get(primary.getPath(), subdirectory);

        try {
            Files.createDirectories(targetDir);
            String fileName = System.currentTimeMillis() + "_" + file.getOriginalFilename();
            Path targetPath = targetDir.resolve(fileName);
            Files.write(targetPath, file.getBytes());

            // Update used space
            long fileSize = file.getSize();
            primary.setUsedSpaceBytes(primary.getUsedSpaceBytes() + fileSize);
            storageLocationRepository.save(primary);

            return targetPath.toString();
        } catch (IOException e) {
            throw new RuntimeException("Failed to save file: " + e.getMessage());
        }
    }

    public byte[] loadFile(String filePath) {
        try {
            return Files.readAllBytes(Paths.get(filePath));
        } catch (IOException e) {
            throw new RuntimeException("Failed to load file: " + e.getMessage());
        }
    }
}