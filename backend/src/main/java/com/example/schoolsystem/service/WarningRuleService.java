package com.example.schoolsystem.service;

import com.example.schoolsystem.entity.WarningRule;
import com.example.schoolsystem.repository.WarningRuleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WarningRuleService {

    @Autowired
    private WarningRuleRepository warningRuleRepository;

    public List<WarningRule> findAll() {
        return warningRuleRepository.findAll();
    }

    public WarningRule save(WarningRule warningRule) {
        return warningRuleRepository.save(warningRule);
    }

    public void delete(Long id) {
        warningRuleRepository.deleteById(id);
    }
}
