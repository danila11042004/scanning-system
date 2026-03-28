package com.scanner.ScannerApplication.repository;

import com.scanner.ScannerApplication.entity.DiscoveredPage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DiscoveredPageRepository extends JpaRepository<DiscoveredPage, Long> {
    List<DiscoveredPage> findByScanTaskId(Long scanTaskId);
    List<DiscoveredPage> findByHasKeywordTrue();
    List<DiscoveredPage> findByScanTaskIdAndHasKeywordTrue(Long scanTaskId);
}