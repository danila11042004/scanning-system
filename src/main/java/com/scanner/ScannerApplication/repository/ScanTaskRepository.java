package com.scanner.ScannerApplication.repository;

import com.scanner.ScannerApplication.entity.ScanTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ScanTaskRepository extends JpaRepository<ScanTask, Long> {
    List<ScanTask> findByStatus(ScanTask.TaskStatus status);
    List<ScanTask> findByScannerId(Long scannerId);
    List<ScanTask> findByTargetId(Long targetId);
}