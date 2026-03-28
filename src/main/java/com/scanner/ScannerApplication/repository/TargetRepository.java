package com.scanner.ScannerApplication.repository;

import com.scanner.ScannerApplication.entity.Target;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TargetRepository extends JpaRepository<Target, Long> {
    List<Target> findByIsActiveTrue();
    List<Target> findByTargetType(Target.TargetType targetType);
    List<Target> findByAccessLevel(Target.AccessLevel accessLevel);
    Optional<Target> findByUrl(String url);

}