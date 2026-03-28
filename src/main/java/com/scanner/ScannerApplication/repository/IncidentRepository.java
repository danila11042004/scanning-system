package com.scanner.ScannerApplication.repository;

import com.scanner.ScannerApplication.entity.Incident;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IncidentRepository extends JpaRepository<Incident, Long> {
    List<Incident> findByStatus(Incident.IncidentStatus status);
    List<Incident> findBySeverity(Incident.Severity severity);
    List<Incident> findByAnalyst(String analyst);
}