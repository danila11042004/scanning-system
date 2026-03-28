package com.scanner.ScannerApplication.service;

import com.scanner.ScannerApplication.entity.Pattern;
import com.scanner.ScannerApplication.repository.PatternRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.regex.PatternSyntaxException;

@Service
@RequiredArgsConstructor
public class PatternService {

    private final PatternRepository patternRepository;

    public List<Pattern> findAll() {
        return patternRepository.findAll();
    }

    public Pattern findById(Long id) {
        return patternRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pattern not found with id: " + id));
    }

    public Pattern create(Pattern pattern) {
        // Validate regex if type is REGEX
        if (pattern.getPatternType() == Pattern.PatternType.REGEX) {
            try {
                java.util.regex.Pattern.compile(pattern.getPatternValue());
            } catch (PatternSyntaxException e) {
                throw new RuntimeException("Invalid regex pattern: " + e.getMessage());
            }
        }
        return patternRepository.save(pattern);
    }

    public Pattern update(Long id, Pattern patternDetails) {
        Pattern pattern = findById(id);
        pattern.setName(patternDetails.getName());
        pattern.setPatternType(patternDetails.getPatternType());
        pattern.setPatternValue(patternDetails.getPatternValue());
        pattern.setCategory(patternDetails.getCategory());
        pattern.setSeverity(patternDetails.getSeverity());
        pattern.setIsActive(patternDetails.getIsActive());
        return patternRepository.save(pattern);
    }

    public void delete(Long id) {
        patternRepository.deleteById(id);
    }

    public List<Pattern> findActive() {
        return patternRepository.findByIsActiveTrue();
    }

    public boolean testPattern(String patternValue, String testText) {
        try {
            java.util.regex.Pattern pattern = java.util.regex.Pattern.compile(patternValue);
            return pattern.matcher(testText).find();
        } catch (PatternSyntaxException e) {
            return testText.contains(patternValue);
        }
    }
    public Pattern findOrCreateByKeyword(String keyword) {
        return patternRepository.findByPatternValueAndPatternType(keyword, Pattern.PatternType.KEYWORD)
                .orElseGet(() -> {
                    Pattern newPattern = new Pattern();
                    newPattern.setName("Keyword: " + keyword);
                    newPattern.setPatternType(Pattern.PatternType.KEYWORD);
                    newPattern.setPatternValue(keyword);
                    newPattern.setCategory("USER_DEFINED");
                    newPattern.setSeverity(Pattern.Severity.MEDIUM);
                    newPattern.setIsActive(true);
                    newPattern.setCreatedBy("system");
                    return patternRepository.save(newPattern);
                });
    }
    public Pattern findOrCreateByKeyword(String keyword) {
        return patternRepository.findByPatternValueAndPatternType(keyword, Pattern.PatternType.KEYWORD)
                .orElseGet(() -> {
                    Pattern newPattern = new Pattern();
                    newPattern.setName("Keyword: " + keyword);
                    newPattern.setPatternType(Pattern.PatternType.KEYWORD);
                    newPattern.setPatternValue(keyword);
                    newPattern.setCategory("USER_DEFINED");
                    newPattern.setSeverity(Pattern.Severity.MEDIUM);
                    newPattern.setIsActive(true);
                    newPattern.setCreatedBy("system");
                    return patternRepository.save(newPattern);
                });
    }
}