package com.scanner.ScannerApplication.controller;

import com.scanner.ScannerApplication.dto.ScanRequest;
import com.scanner.ScannerApplication.dto.ScanTaskDto;
import com.scanner.ScannerApplication.dto.DiscoveredPageDto;
import com.scanner.ScannerApplication.entity.ScanTask;
import com.scanner.ScannerApplication.entity.DiscoveredPage;
import com.scanner.ScannerApplication.mapper.EntityMapper;
import com.scanner.ScannerApplication.service.CrawlerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/crawler")
@RequiredArgsConstructor
public class CrawlerController {

    private final CrawlerService crawlerService;
    private final EntityMapper mapper;

    @PostMapping("/scan")
    public ResponseEntity<Map<String, Object>> startScan(@RequestBody ScanRequest request) {
        ScanTask task = crawlerService.startScan(
                request.getUrl(),
                request.getKeyword(),
                request.getDepth(),
                request.getScannerId()
        );

        Map<String, Object> response = new HashMap<>();
        response.put("taskId", task.getId());
        response.put("status", task.getStatus());
        response.put("message", "Сканирование запущено");
        return ResponseEntity.ok(response);
    }

    @GetMapping("/task/{taskId}")
    public ResponseEntity<ScanTaskDto> getTaskStatus(@PathVariable Long taskId) {
        ScanTask task = crawlerService.getTaskStatus(taskId);
        return ResponseEntity.ok(mapper.toDto(task));
    }

    @GetMapping("/task/{taskId}/results")
    public ResponseEntity<List<DiscoveredPageDto>> getTaskResults(@PathVariable Long taskId) {
        List<DiscoveredPage> pages = crawlerService.getTaskResults(taskId);
        return ResponseEntity.ok(mapper.toDtoList(pages));
    }

    @GetMapping("/task/{taskId}/matches")
    public ResponseEntity<List<DiscoveredPageDto>> getTaskMatches(@PathVariable Long taskId) {
        List<DiscoveredPage> pages = crawlerService.getTaskResultsWithKeyword(taskId);
        return ResponseEntity.ok(mapper.toDtoList(pages));
    }
}