package com.scanner.ScannerApplication.service;

import com.scanner.ScannerApplication.entity.Incident;
import com.scanner.ScannerApplication.repository.IncidentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IncidentService {

    private final IncidentRepository incidentRepository;

    public List<Incident> findAll() {
        return incidentRepository.findAll();
    }

    public Incident findById(Long id) {
        return incidentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Incident not found with id: " + id));
    }

    public Incident create(Incident incident) {
        return incidentRepository.save(incident);
    }

    public Incident update(Long id, Incident incidentDetails) {
        Incident incident = findById(id);
        incident.setTitle(incidentDetails.getTitle());
        incident.setDescription(incidentDetails.getDescription());
        incident.setSeverity(incidentDetails.getSeverity());
        return incidentRepository.save(incident);
    }

    public void delete(Long id) {
        incidentRepository.deleteById(id);
    }

    public Incident changeStatus(Long id, Incident.IncidentStatus status) {
        Incident incident = findById(id);
        incident.setStatus(status);

        if (status == Incident.IncidentStatus.RESOLVED && incident.getResolvedAt() == null) {
            incident.setResolvedAt(LocalDateTime.now());
        }

        return incidentRepository.save(incident);
    }

    public Incident assignAnalyst(Long id, String analyst) {
        Incident incident = findById(id);
        incident.setAnalyst(analyst);
        return incidentRepository.save(incident);
    }

    public Incident addResolution(Long id, String resolutionNotes) {
        Incident incident = findById(id);
        incident.setResolutionNotes(resolutionNotes);
        return incidentRepository.save(incident);
    }

    public List<Incident> findByStatus(Incident.IncidentStatus status) {
        return incidentRepository.findByStatus(status);
    }
}