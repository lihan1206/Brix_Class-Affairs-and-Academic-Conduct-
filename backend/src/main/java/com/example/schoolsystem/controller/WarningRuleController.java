package com.example.schoolsystem.controller;

import com.example.schoolsystem.entity.WarningRule;
import com.example.schoolsystem.repository.WarningRuleRepository;
import com.example.schoolsystem.service.AcademicWarningService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/warning-rules")
public class WarningRuleController {

    @Autowired
    private WarningRuleRepository warningRuleRepository;

    @Autowired
    private AcademicWarningService academicWarningService;

    @GetMapping
    public List<WarningRule> getAllRules() {
        return warningRuleRepository.findAll();
    }

    @PostMapping
    public WarningRule createRule(@RequestBody WarningRule rule) {
        return warningRuleRepository.save(rule);
    }

    @PutMapping("/{id}")
    public WarningRule updateRule(@PathVariable Long id, @RequestBody WarningRule rule) {
        rule.setId(id);
        return warningRuleRepository.save(rule);
    }

    @DeleteMapping("/{id}")
    public void deleteRule(@PathVariable Long id) {
        warningRuleRepository.deleteById(id);
    }

    @DeleteMapping("/batch")
    public void deleteBatch(@RequestBody List<Long> ids) {
        warningRuleRepository.deleteAllById(ids);
    }

    @PostMapping("/test")
    public Map<String, Object> testRule(@RequestBody WarningRule rule) {
        long matchCount = academicWarningService.testRule(rule);
        return Map.of("matchCount", matchCount);
    }
}
