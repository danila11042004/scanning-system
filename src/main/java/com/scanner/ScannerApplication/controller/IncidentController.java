package com.scanner.ScannerApplication.controller;

import com.scanner.ScannerApplication.entity.Incident;
import com.scanner.ScannerApplication.service.IncidentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/incidents")
@RequiredArgsConstructor
public class IncidentController {

    private final IncidentService incidentService;

    @GetMapping
    public ResponseEntity<List<Incident>> getAll() {
        return ResponseEntity.ok(incidentService.findAll());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Incident> getById(@PathVariable Long id) {
        return ResponseEntity.ok(incidentService.findById(id));
    }

    @PostMapping
    public ResponseEntity<Incident> create(@RequestBody Incident incident) {
        return ResponseEntity.ok(incidentService.create(incident));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Incident> update(@PathVariable Long id, @RequestBody Incident incident) {
        return ResponseEntity.ok(incidentService.update(id, incident));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        incidentService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Incident> changeStatus(
            @PathVariable Long id,
            @RequestParam Incident.IncidentStatus status) {
        return ResponseEntity.ok(incidentService.changeStatus(id, status));
    }

    @PatchMapping("/{id}/assign")
    public ResponseEntity<Incident> assignAnalyst(
            @PathVariable Long id,
            @RequestParam String analyst) {
        return ResponseEntity.ok(incidentService.assignAnalyst(id, analyst));
    }

    @PatchMapping("/{id}/resolve")
    public ResponseEntity<Incident> resolve(
            @PathVariable Long id,
            @RequestParam String notes) {
        Incident incident = incidentService.addResolution(id, notes);
        return ResponseEntity.ok(incidentService.changeStatus(id, Incident.IncidentStatus.RESOLVED));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<Incident>> getByStatus(@PathVariable Incident.IncidentStatus status) {
        return ResponseEntity.ok(incidentService.findByStatus(status));
    }
}