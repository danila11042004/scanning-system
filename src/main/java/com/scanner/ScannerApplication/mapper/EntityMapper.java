package com.scanner.ScannerApplication.mapper;

import com.scanner.ScannerApplication.dto.*;
import com.scanner.ScannerApplication.entity.*;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.stream.Collectors;

@Component
public class EntityMapper {

    // ==================== SCANNER ====================

    public ScannerDto toDto(Scanner scanner) {
        if (scanner == null) return null;

        ScannerDto dto = new ScannerDto();
        dto.setId(scanner.getId());
        dto.setName(scanner.getName());
        dto.setIpAddress(scanner.getIpAddress());
        dto.setScannerType(scanner.getScannerType());
        dto.setVersion(scanner.getVersion());
        dto.setStatus(scanner.getStatus());
        // НЕ передаём: targets (список целей), createdAt, lastHeartbeat
        return dto;
    }

    public Scanner toEntity(ScannerDto dto) {
        if (dto == null) return null;

        Scanner scanner = new Scanner();
        scanner.setId(dto.getId());
        scanner.setName(dto.getName());
        scanner.setIpAddress(dto.getIpAddress());
        scanner.setScannerType(dto.getScannerType());
        scanner.setVersion(dto.getVersion());
        scanner.setStatus(dto.getStatus());
        return scanner;
    }

    public List<ScannerDto> toDtoList(List<Scanner> scanners) {
        return scanners.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    // ==================== TARGET ====================

    public TargetDto toDto(Target target) {
        if (target == null) return null;

        TargetDto dto = new TargetDto();
        dto.setId(target.getId());
        dto.setUrl(target.getUrl());
        dto.setTargetType(target.getTargetType());
        dto.setDescription(target.getDescription());
        dto.setAccessLevel(target.getAccessLevel());
        dto.setIsActive(target.getIsActive());
        // НЕ передаём: authLogin, authPassword (безопасность!), scanners, patterns, даты
        return dto;
    }

    public Target toEntity(TargetDto dto) {
        if (dto == null) return null;

        Target target = new Target();
        target.setId(dto.getId());
        target.setUrl(dto.getUrl());
        target.setTargetType(dto.getTargetType());
        target.setDescription(dto.getDescription());
        target.setAccessLevel(dto.getAccessLevel());
        target.setIsActive(dto.getIsActive());
        return target;
    }

    // ==================== PATTERN ====================

    public PatternDto toDto(Pattern pattern) {
        if (pattern == null) return null;

        PatternDto dto = new PatternDto();
        dto.setId(pattern.getId());
        dto.setName(pattern.getName());
        dto.setPatternType(pattern.getPatternType());
        dto.setPatternValue(pattern.getPatternValue());
        dto.setCategory(pattern.getCategory());
        dto.setSeverity(pattern.getSeverity());
        dto.setIsActive(pattern.getIsActive());
        // НЕ передаём: createdBy, createdAt, targets
        return dto;
    }

    public Pattern toEntity(PatternDto dto) {
        if (dto == null) return null;

        Pattern pattern = new Pattern();
        pattern.setId(dto.getId());
        pattern.setName(dto.getName());
        pattern.setPatternType(dto.getPatternType());
        pattern.setPatternValue(dto.getPatternValue());
        pattern.setCategory(dto.getCategory());
        pattern.setSeverity(dto.getSeverity());
        pattern.setIsActive(dto.getIsActive());
        return pattern;
    }

    // ==================== STORAGE ====================

    public StorageLocationDto toDto(StorageLocation storage) {
        if (storage == null) return null;

        StorageLocationDto dto = new StorageLocationDto();
        dto.setId(storage.getId());
        dto.setName(storage.getName());
        dto.setPath(storage.getPath());
        dto.setStorageType(storage.getStorageType());
        dto.setTotalSpaceBytes(storage.getTotalSpaceBytes());
        dto.setUsedSpaceBytes(storage.getUsedSpaceBytes());
        dto.setIsPrimary(storage.getIsPrimary());
        // НЕ передаём: status, createdAt
        return dto;
    }

    public StorageLocation toEntity(StorageLocationDto dto) {
        if (dto == null) return null;

        StorageLocation storage = new StorageLocation();
        storage.setId(dto.getId());
        storage.setName(dto.getName());
        storage.setPath(dto.getPath());
        storage.setStorageType(dto.getStorageType());
        storage.setTotalSpaceBytes(dto.getTotalSpaceBytes());
        storage.setUsedSpaceBytes(dto.getUsedSpaceBytes());
        storage.setIsPrimary(dto.getIsPrimary());
        return storage;
    }

    // ==================== INCIDENT ====================

    public IncidentDto toDto(Incident incident) {
        if (incident == null) return null;

        IncidentDto dto = new IncidentDto();
        dto.setId(incident.getId());
        dto.setIncidentNumber(incident.getIncidentNumber());
        dto.setTitle(incident.getTitle());
        dto.setDescription(incident.getDescription());
        dto.setSeverity(incident.getSeverity());
        dto.setStatus(incident.getStatus());
        dto.setDiscoveredAt(incident.getDiscoveredAt());
        dto.setAnalyst(incident.getAnalyst());
        // НЕ передаём: resolvedAt, resolutionNotes
        return dto;
    }

    public Incident toEntity(IncidentDto dto) {
        if (dto == null) return null;

        Incident incident = new Incident();
        incident.setId(dto.getId());
        incident.setIncidentNumber(dto.getIncidentNumber());
        incident.setTitle(dto.getTitle());
        incident.setDescription(dto.getDescription());
        incident.setSeverity(dto.getSeverity());
        incident.setStatus(dto.getStatus());
        incident.setAnalyst(dto.getAnalyst());
        return incident;
    }

    // ==================== DISCOVERED PAGE (для результатов сканирования) ====================

    public DiscoveredPageDto toDto(DiscoveredPage page) {
        if (page == null) return null;

        DiscoveredPageDto dto = new DiscoveredPageDto();
        dto.setId(page.getId());
        dto.setUrl(page.getUrl());
        dto.setDepth(page.getDepth());
        dto.setTitle(page.getTitle());
        dto.setHasKeyword(page.getHasKeyword());
        dto.setLocalPath(page.getLocalPath());
        dto.setResponseCode(page.getResponseCode());
        dto.setContentType(page.getContentType());
        dto.setContentLength(page.getContentLength());
        dto.setDiscoveredAt(page.getDiscoveredAt());
        return dto;
    }

    public List<DiscoveredPageDto> toDtoList(List<DiscoveredPage> pages) {
        return pages.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }
    // Добавить в конец класса EntityMapper:

// ==================== SCAN TASK ====================

    public ScanTaskDto toDto(ScanTask task) {
        if (task == null) return null;

        ScanTaskDto dto = new ScanTaskDto();
        dto.setId(task.getId());
        dto.setStartUrl(task.getStartUrl());
        dto.setDepth(task.getDepth());
        dto.setStatus(task.getStatus());
        dto.setPagesScanned(task.getPagesScanned());
        dto.setPagesWithMatches(task.getPagesWithMatches());
        dto.setStartedAt(task.getStartedAt());
        dto.setCompletedAt(task.getCompletedAt());
        dto.setErrorMessage(task.getErrorMessage());
        return dto;
    }

// ==================== DISCOVERED PAGE ====================

    public DiscoveredPageDto toDto(DiscoveredPage page) {
        if (page == null) return null;

        DiscoveredPageDto dto = new DiscoveredPageDto();
        dto.setId(page.getId());
        dto.setUrl(page.getUrl());
        dto.setDepth(page.getDepth());
        dto.setTitle(page.getTitle());
        dto.setHasKeyword(page.getHasKeyword());
        dto.setLocalPath(page.getLocalPath());
        dto.setResponseCode(page.getResponseCode());
        dto.setContentType(page.getContentType());
        dto.setContentLength(page.getContentLength());
        dto.setDiscoveredAt(page.getDiscoveredAt());
        return dto;
    }

    public List<DiscoveredPageDto> toDtoList(List<DiscoveredPage> pages) {
        return pages.stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }
}