package com.scanner.ScannerApplication.repository;

import com.scanner.ScannerApplication.entity.Pattern;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PatternRepository extends JpaRepository<Pattern, Long> {
    List<Pattern> findByIsActiveTrue();
    List<Pattern> findBySeverity(Pattern.Severity severity);
    List<Pattern> findByCategory(String category);
    Optional<Pattern> findByPatternValueAndPatternType(String patternValue, Pattern.PatternType patternType);}